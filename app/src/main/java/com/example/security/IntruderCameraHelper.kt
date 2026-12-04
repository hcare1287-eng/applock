package com.example.security

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

object IntruderCameraHelper {

  fun hasCameraPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
      PackageManager.PERMISSION_GRANTED
  }

  suspend fun captureIntruderPhoto(
    context: Context,
    lifecycleOwner: LifecycleOwner,
  ): String? {
    if (!hasCameraPermission(context)) return null

    return withTimeoutOrNull(4500L) {
      suspendCancellableCoroutine { continuation ->
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)

        cameraProviderFuture.addListener(
          {
            try {
              val cameraProvider = cameraProviderFuture.get()
              val selector =
                when {
                  cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                    CameraSelector.DEFAULT_FRONT_CAMERA
                  cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                    CameraSelector.DEFAULT_BACK_CAMERA
                  else -> {
                    if (continuation.isActive) continuation.resume(null)
                    return@addListener
                  }
                }

              val imageCapture =
                ImageCapture.Builder()
                  .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                  .build()

              cameraProvider.unbindAll()
              cameraProvider.bindToLifecycle(lifecycleOwner, selector, imageCapture)

              val dir = File(context.filesDir, "intruders").apply { mkdirs() }
              val outFile = File(dir, "intruder_${System.currentTimeMillis()}.jpg")
              val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()

              imageCapture.takePicture(
                outputOptions,
                mainExecutor,
                object : ImageCapture.OnImageSavedCallback {
                  override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    cameraProvider.unbindAll()
                    if (continuation.isActive) {
                      continuation.resume(if (outFile.exists()) outFile.absolutePath else null)
                    }
                  }

                  override fun onError(exception: ImageCaptureException) {
                    cameraProvider.unbindAll()
                    if (continuation.isActive) continuation.resume(null)
                  }
                },
              )
            } catch (_: Exception) {
              if (continuation.isActive) continuation.resume(null)
            }
          },
          mainExecutor,
        )
      }
    }
  }
}
