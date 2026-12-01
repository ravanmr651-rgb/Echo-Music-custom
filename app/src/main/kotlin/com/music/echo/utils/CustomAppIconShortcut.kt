package echo.music.iad1tya.utils

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Rect
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

/**
 * Builds a private, adaptive-icon-sized image and asks Android's launcher to pin it as
 * an AURA Music Home-screen shortcut. Android does not allow apps to replace their
 * manifest launcher icon with a runtime bitmap, so this is the supported user-custom icon path.
 */
object CustomAppIconShortcut {
  private const val ICON_FILE_NAME = "aura_custom_launcher_icon.png"
  private const val ICON_SIZE = 512
  private const val SAFE_PADDING = 64

  fun saveImage(context: Context, sourceUri: Uri): File? {
    return try {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(sourceUri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
      }

      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

      var sampleSize = 1
      while (max(bounds.outWidth, bounds.outHeight) / sampleSize > 2048) {
        sampleSize *= 2
      }

      val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val source =
        context.contentResolver.openInputStream(sourceUri)?.use {
          BitmapFactory.decodeStream(it, null, options)
        } ?: return null

      val side = min(source.width, source.height)
      val left = (source.width - side) / 2
      val top = (source.height - side) / 2
      val output = Bitmap.createBitmap(ICON_SIZE, ICON_SIZE, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(output)
      canvas.drawColor(android.graphics.Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
      canvas.drawBitmap(
        source,
        Rect(left, top, left + side, top + side),
        Rect(SAFE_PADDING, SAFE_PADDING, ICON_SIZE - SAFE_PADDING, ICON_SIZE - SAFE_PADDING),
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
      )
      source.recycle()

      val file = File(context.filesDir, ICON_FILE_NAME)
      FileOutputStream(file).use { stream ->
        output.compress(Bitmap.CompressFormat.PNG, 100, stream)
      }
      output.recycle()
      file.takeIf { it.exists() && it.length() > 0L }
    } catch (_: Exception) {
      null
    }
  }

  fun requestHomeScreenShortcut(context: Context, iconFile: File): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !iconFile.exists()) return false

    return try {
      val shortcutManager = context.getSystemService(ShortcutManager::class.java) ?: return false
      if (!shortcutManager.isRequestPinShortcutSupported) return false

      val bitmap = BitmapFactory.decodeFile(iconFile.absolutePath) ?: return false
      val launchIntent =
        context.packageManager.getLaunchIntentForPackage(context.packageName)
          ?: Intent(Intent.ACTION_MAIN).setClassName(
            context,
            "${context.packageName}.MainActivity",
          ).addCategory(Intent.CATEGORY_LAUNCHER)
      launchIntent.action = Intent.ACTION_MAIN
      launchIntent.addCategory(Intent.CATEGORY_LAUNCHER)
      launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

      val shortcut =
        ShortcutInfo.Builder(context, "aura_custom_photo_icon")
          .setShortLabel("AURA Music")
          .setLongLabel("AURA Music")
          .setIcon(Icon.createWithAdaptiveBitmap(bitmap))
          .setIntent(launchIntent)
          .build()

      val requested = shortcutManager.requestPinShortcut(shortcut, null)
      bitmap.recycle()
      requested
    } catch (_: Exception) {
      false
    }
  }
}
