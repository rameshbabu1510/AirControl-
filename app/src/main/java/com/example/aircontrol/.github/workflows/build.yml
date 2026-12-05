package com.example.aircontrol

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private var isYouTubeMode = true
    private var lastX: Float? = null
    private var lastActionTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 80, 50, 50)
        }

        val title = TextView(this).apply {
            text = "AirControl - கை அசைவு கட்டுப்பாடு"
            textSize = 22f
        }

        val btnCamera = Button(this).apply {
            text = "1. கேமரா அனுமதி வழங்கு (Camera Permission)"
            setOnClickListener {
                ActivityCompat.requestPermissions(this@MainActivity, arrayOf(Manifest.permission.CAMERA), 101)
            }
        }

        val btnAccessibility = Button(this).apply {
            text = "2. Accessibility ஆன் செய்"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val modeSwitch = Switch(this).apply {
            text = "Mode: YouTube (ON) / PDF & Offline Video (OFF)"
            isChecked = true
            setOnCheckedChangeListener { _, isChecked ->
                isYouTubeMode = isChecked
                val msg = if (isChecked) "YouTube Mode (Double Tap)" else "PDF / Video Mode (Swipe)"
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
            }
        }

        val btnStart = Button(this).apply {
            text = "3. கை அசைவு கண்காணிப்பைத் தொடங்கு (Start)"
            setOnClickListener {
                if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    startCameraTracking()
                    Toast.makeText(this@MainActivity, "இயங்குகிறது! இப்போது YouTube அல்லது PDF திறக்கவும்.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@MainActivity, "முதலில் கேமரா அனுமதி வழங்கவும்!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        layout.addView(title)
        layout.addView(btnCamera)
        layout.addView(btnAccessibility)
        layout.addView(modeSwitch)
        layout.addView(btnStart)
        setContentView(layout)
    }

    private fun startCameraTracking() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                        val buffer = imageProxy.planes[0].buffer
                        val width = imageProxy.width
                        val height = imageProxy.height
                        var weightedX = 0L
                        var totalWeight = 0L

                        for (y in 0 until height step 8) {
                            for (x in 0 until width step 8) {
                                val pixel = buffer.get(y * width + x).toInt() and 0xFF
                                if (pixel > 140) {
                                    weightedX += x * pixel
                                    totalWeight += pixel
                                }
                            }
                        }

                        if (totalWeight > 5000) {
                            val currentX = (weightedX.toFloat() / totalWeight) / width
                            processHandMovement(currentX)
                        }
                        imageProxy.close()
                    }
                }

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(this, cameraSelector, imageAnalyzer)
        }, ContextCompat.getMainExecutor(this))
    }

    private fun processHandMovement(currentX: Float) {
        val now = System.currentTimeMillis()
        if (now - lastActionTime < 1200) {
            lastX = currentX
            return
        }

        lastX?.let { prevX ->
            val diff = currentX - prevX
            if (diff > 0.22f) {
                triggerAction(isForward = false)
                lastActionTime = now
            } else if (diff < -0.22f) {
                triggerAction(isForward = true)
                lastActionTime = now
            }
        }
        lastX = currentX
    }

    private fun triggerAction(isForward: Boolean) {
        val service = GestureAccessibilityService.instance ?: return
        if (isYouTubeMode) {
            service.performDoubleTap(isForward)
        } else {
            service.performSwipe(isForward)
        }
    }
}
