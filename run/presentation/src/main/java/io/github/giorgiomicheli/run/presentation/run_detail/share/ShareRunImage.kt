package io.github.giorgiomicheli.run.presentation.run_detail.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import io.github.giorgiomicheli.run.presentation.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Saves the image in the cache of the app and opens the share menu of Android
 */
suspend fun Context.shareRunImage(bitmap: Bitmap) {
    val uri = try {
        saveInCache(bitmap)
    } catch (_: IOException) {
        Toast.makeText(this, R.string.error_share_image, Toast.LENGTH_LONG).show()
        return
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        // Used by Android to show the image in the share menu
        clipData = ClipData.newRawUri(null, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(intent, null))
}

private suspend fun Context.saveInCache(bitmap: Bitmap): Uri = withContext(Dispatchers.IO) {
    // Same folder as in res/xml/shared_files.xml
    val folder = File(cacheDir, "shared_runs")
    folder.mkdirs()
    // A new name every time, otherwise the other apps could show the previous image
    val file = File(folder, "runly_${System.currentTimeMillis()}.png")

    file.outputStream().use { stream ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
    }
    FileProvider.getUriForFile(this@saveInCache, "$packageName.fileprovider", file)
}
