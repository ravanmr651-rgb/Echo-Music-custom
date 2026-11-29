package echo.music.iad1tya.ui.screens.equalizer.axion

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import echo.music.dsp.controller.DspController
import echo.music.dsp.core.models.FilterType
import echo.music.dsp.core.models.ParametricEQBand
import echo.music.dsp.core.models.SavedEQProfile
import echo.music.dsp.data.EQProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AxionEqViewModel
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val dspController: DspController,
  private val eqProfileRepository: EQProfileRepository,
) : ViewModel() {

  private val prefs = context.getSharedPreferences("echo_eq_prefs", Context.MODE_PRIVATE)
  private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
  private val _currentOutputDevice = MutableStateFlow(resolveOutputDevice())
  val currentOutputDevice = _currentOutputDevice.asStateFlow()

  private val _autoDeviceProfilesEnabled =
    MutableStateFlow(prefs.getBoolean("auto_device_profiles_enabled", false))
  val autoDeviceProfilesEnabled = _autoDeviceProfilesEnabled.asStateFlow()

  private val audioDeviceCallback =
    object : AudioDeviceCallback() {
      override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
        refreshOutputDevice()
      }

      override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
        refreshOutputDevice()
      }
    }

  private val _enabled = MutableStateFlow(prefs.getBoolean("enabled", false))
  val enabled = _enabled.asStateFlow()

  private val _preampDb = MutableStateFlow(prefs.getFloat("preamp_db", 0f).coerceIn(-12f, 12f))
  val preampDb = _preampDb.asStateFlow()

  private val _qFactor = MutableStateFlow(prefs.getFloat("q_factor", 1.41f).coerceIn(0.3f, 5f))
  val qFactor = _qFactor.asStateFlow()

  private val _stereoWidthEnabled = MutableStateFlow(prefs.getBoolean("stereo_width_enabled", false))
  val stereoWidthEnabled = _stereoWidthEnabled.asStateFlow()

  private val _stereoWidth = MutableStateFlow(prefs.getFloat("stereo_width", 1f).coerceIn(1f, 2f))
  val stereoWidth = _stereoWidth.asStateFlow()

  private val bandFrequencies =
    doubleArrayOf(31.0, 62.0, 125.0, 250.0, 500.0, 1000.0, 2000.0, 4000.0, 8000.0, 16000.0)

  private val _bandGains = MutableStateFlow(FloatArray(10) { prefs.getFloat("band_$it", 0f) })
  val bandGains = _bandGains.asStateFlow()

  private val _mode = MutableStateFlow(prefs.getInt("mode", 0))
  val mode = _mode.asStateFlow()

  private val _isDirty = MutableStateFlow(false)
  val isDirty = _isDirty.asStateFlow()

  val customProfiles =
    eqProfileRepository.profiles
      .map { profiles -> profiles.filter { it.isCustom && it.id != "echo_tuning" } }
      .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

  init {
    audioManager.registerAudioDeviceCallback(audioDeviceCallback, Handler(Looper.getMainLooper()))
    dspController.setStereoWidth(if (_stereoWidthEnabled.value) _stereoWidth.value else 1f)
    if (_enabled.value) {
      if (_autoDeviceProfilesEnabled.value) {
        applyMatchingDeviceProfile(_currentOutputDevice.value)
      } else {
        applyToService()
      }
    }
  }

  override fun onCleared() {
    runCatching { audioManager.unregisterAudioDeviceCallback(audioDeviceCallback) }
    super.onCleared()
  }

  fun setAutoDeviceProfilesEnabled(enabled: Boolean) {
    _autoDeviceProfilesEnabled.value = enabled
    prefs.edit().putBoolean("auto_device_profiles_enabled", enabled).apply()
    if (enabled) {
      applyMatchingDeviceProfile(_currentOutputDevice.value)
    } else if (_enabled.value) {
      applyToService()
    }
  }

  private fun refreshOutputDevice() {
    val newDevice = resolveOutputDevice()
    if (newDevice == _currentOutputDevice.value) return
    _currentOutputDevice.value = newDevice
    applyMatchingDeviceProfile(newDevice)
  }

  private fun resolveOutputDevice(): String {
    val outputs = runCatching {
      audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
    }.getOrDefault(emptyList())

    val preferredTypes =
      setOf(
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
      )
    val externalOutputs = outputs.filter { it.type in preferredTypes }
    // Do not guess the active route when Android reports multiple external outputs.
    if (externalOutputs.size > 1) return "Multiple outputs connected"
    val device =
      externalOutputs.singleOrNull()
        ?: outputs.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
        ?: outputs.firstOrNull()

    if (device == null) return "Default output"
    val typeName =
      when (device.type) {
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER -> "Bluetooth"
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE -> "USB audio"
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired audio"
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Phone speaker"
        else -> "Audio output"
      }
    val product = runCatching { device.productName.toString().trim() }.getOrDefault("")
    return if (product.isNotBlank() && !product.equals("unknown", ignoreCase = true)) {
      "$typeName · $product"
    } else {
      typeName
    }
  }

  private fun applyMatchingDeviceProfile(deviceModel: String) {
    if (!_enabled.value || !_autoDeviceProfilesEnabled.value) return
    viewModelScope.launch {
      val profile =
        eqProfileRepository.getAllProfiles().lastOrNull {
          it.isCustom && it.deviceModel.equals(deviceModel, ignoreCase = true)
        }
      if (profile == null) {
        applyToService()
        return@launch
      }
      _preampDb.value = profile.preamp.toFloat().coerceIn(-12f, 12f)
      val restoredGains =
        FloatArray(bandFrequencies.size) { index ->
          val band =
            profile.bands.firstOrNull {
              kotlin.math.abs(it.frequency - bandFrequencies[index]) < 1.0
            }
          ((band?.gain ?: 0.0) * 50.0).toFloat().coerceIn(-600f, 600f)
        }
      _bandGains.value = restoredGains
      val restoredQ = profile.bands.map { it.q }.average().toFloat().coerceIn(0.3f, 5f)
      _qFactor.value = restoredQ
      val editor =
        prefs.edit()
          .putFloat("preamp_db", _preampDb.value)
          .putFloat("q_factor", restoredQ)
      restoredGains.forEachIndexed { index, gain -> editor.putFloat("band_$index", gain) }
      editor.apply()
      _isDirty.value = false
      eqProfileRepository.setActiveProfile(profile.id)
      dspController.applyProfile(profile)
    }
  }

  fun setEnabled(enabled: Boolean) {
    _enabled.value = enabled
    prefs.edit().putBoolean("enabled", enabled).apply()
    if (enabled) {
      if (_autoDeviceProfilesEnabled.value) {
        applyMatchingDeviceProfile(_currentOutputDevice.value)
      } else {
        applyToService()
      }
    } else {
      viewModelScope.launch { eqProfileRepository.setActiveProfile(null) }
      dspController.disableEqualizer()
    }
  }

  fun setPreampDb(value: Float) {
    val clamped = value.coerceIn(-12f, 12f)
    _preampDb.value = clamped
    prefs.edit().putFloat("preamp_db", clamped).apply()
    _isDirty.value = true
    if (_enabled.value) applyToService()
  }

  fun setQFactor(value: Float) {
    val clamped = value.coerceIn(0.3f, 5f)
    _qFactor.value = clamped
    prefs.edit().putFloat("q_factor", clamped).apply()
    _isDirty.value = true
    if (_enabled.value) applyToService()
  }

  fun setStereoWidthEnabled(enabled: Boolean) {
    _stereoWidthEnabled.value = enabled
    prefs.edit().putBoolean("stereo_width_enabled", enabled).apply()
    dspController.setStereoWidth(if (enabled) _stereoWidth.value else 1f)
  }

  fun setStereoWidth(value: Float) {
    val clamped = value.coerceIn(1f, 2f)
    _stereoWidth.value = clamped
    prefs.edit().putFloat("stereo_width", clamped).apply()
    if (_stereoWidthEnabled.value) dspController.setStereoWidth(clamped)
  }

  fun setMode(mode: Int) {
    _mode.value = mode
    prefs.edit().putInt("mode", mode).apply()
    _isDirty.value = false
  }

  fun setBandGain(index: Int, gain: Float) {
    val newGains = _bandGains.value.copyOf()
    newGains[index] = gain
    _bandGains.value = newGains
    prefs.edit().putFloat("band_$index", gain).apply()
    _isDirty.value = true
    if (_enabled.value) {
      applyToService()
    }
  }

  fun setBandsGains(gains: FloatArray, fromUser: Boolean = false) {
    _bandGains.value = gains
    val editor = prefs.edit()
    gains.forEachIndexed { index, f -> editor.putFloat("band_$index", f) }
    editor.apply()
    _isDirty.value = fromUser
    if (_enabled.value) {
      applyToService()
    }
  }

  fun reset() {
    val flat = FloatArray(10) { 0f }
    setPreampDb(0f)
    setBandsGains(flat)
  }

  fun saveCustomProfile(name: String) {
    viewModelScope.launch {
      val bands =
        _bandGains.value.mapIndexed { index, f ->
          ParametricEQBand(
            frequency = bandFrequencies[index],
            gain = f.toDouble() / 50.0,
            q = _qFactor.value.toDouble(),
            filterType = FilterType.PK,
            enabled = true,
          )
        }

      val id = "custom_${System.currentTimeMillis()}"
      val profile =
        SavedEQProfile(
          id = id,
          name = name,
          deviceModel = _currentOutputDevice.value,
          bands = bands,
          preamp = _preampDb.value.toDouble(),
          isCustom = true,
          isActive = true,
        )

      eqProfileRepository.saveProfile(profile)
      eqProfileRepository.setActiveProfile(profile.id)
      _isDirty.value = false
    }
  }

  fun deleteProfiles(ids: List<String>) {
    viewModelScope.launch { ids.forEach { id -> eqProfileRepository.deleteProfile(id) } }
  }

  private fun applyToService() {
    viewModelScope.launch {
      val bands =
        _bandGains.value.mapIndexed { index, f ->
          ParametricEQBand(
            frequency = bandFrequencies[index],
            gain = f.toDouble() / 50.0,
            q = _qFactor.value.toDouble(),
            filterType = FilterType.PK,
            enabled = true,
          )
        }

      val profile =
        SavedEQProfile(
          id = "echo_tuning",
          name = "AURA Tuning",
          deviceModel = "Equalizer",
          bands = bands,
          preamp = _preampDb.value.toDouble(),
          isCustom = false,
          isActive = true,
        )

      eqProfileRepository.saveProfile(profile)
      eqProfileRepository.setActiveProfile(profile.id)

      dspController.applyProfile(profile)
    }
  }
}
