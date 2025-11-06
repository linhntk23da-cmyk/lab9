package com.example.lab9bluromatic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.FileOutputStream

class BlurWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {

    override fun doWork(): Result {
        val imageUriStr = inputData.getString("image_uri") ?: return Result.failure()
        return try {
            val resolver = applicationContext.contentResolver
            val inputStream = resolver.openInputStream(Uri.parse(imageUriStr))
                ?: return Result.failure()

            val original = BitmapFactory.decodeStream(inputStream) ?: return Result.failure()


            val blurred = blurSimple(original)


            val outDir = File(applicationContext.cacheDir, "blur_output")
            if (!outDir.exists()) outDir.mkdirs()
            val outFile = File(outDir, "blurred_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { fos ->
                blurred.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }

            val outUri = Uri.fromFile(outFile).toString()
            Result.success(workDataOf("blurred_uri" to outUri))
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }

    private fun blurSimple(bitmap: Bitmap): Bitmap {
        val scale = 0.1f
        val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val small = Bitmap.createScaledBitmap(bitmap, w, h, true)
        val output = Bitmap.createScaledBitmap(small, bitmap.width, bitmap.height, true)
        small.recycle()

        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        return output.copy(config, true)
    }
}
