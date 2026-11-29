package com.tvapp.lite.screensaver

import android.annotation.SuppressLint
import android.service.dreams.DreamService
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextClock
import coil.load
import coil.transform.BlurTransformation
import com.tvapp.lite.R
import com.tvapp.lite.util.InvidiousApi
import com.tvapp.lite.util.ScreensaverPrefs
import kotlinx.coroutines.*

/**
 * Screensaver/Daydream para Android TV.
 * Exibe thumbnails de vídeos em trending com hora e data.
 * Configurável nas definições da app.
 */
class TVScreensaverService : DreamService() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var imageView: ImageView? = null
    private var thumbnails: List<String> = emptyList()
    private var currentIndex = 0
    private var job: Job? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isFullscreen = true
        isInteractive = false

        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContentView(R.layout.screensaver_layout)
        imageView = findViewById(R.id.screensaver_image)
        val clock = findViewById<TextClock>(R.id.screensaver_clock)
        val dateClock = findViewById<TextClock>(R.id.screensaver_date)

        clock?.format24Hour = "HH:mm"
        dateClock?.format24Hour = "EEE, dd MMM"

        loadAndStart()
    }

    private fun loadAndStart() {
        scope.launch {
            // Busca thumbnails do trending
            try {
                val videos = InvidiousApi.getTrending()
                thumbnails = videos.map { it.thumbnail }.filter { it.isNotEmpty() }
            } catch (_: Exception) {
                // Usa imagens padrão se falhar
                thumbnails = listOf(
                    "https://picsum.photos/1920/1080?random=1",
                    "https://picsum.photos/1920/1080?random=2",
                    "https://picsum.photos/1920/1080?random=3"
                )
            }

            if (thumbnails.isNotEmpty()) startSlideshow()
        }
    }

    private fun startSlideshow() {
        val intervalMs = ScreensaverPrefs.getInterval(this) * 1000L

        job = scope.launch {
            while (isActive) {
                showImage(thumbnails[currentIndex % thumbnails.size])
                currentIndex++
                delay(intervalMs)
            }
        }
    }

    @SuppressLint("NewApi")
    private fun showImage(url: String) {
        imageView?.load(url) {
            crossfade(1500)
            transformations(BlurTransformation(this@TVScreensaverService, radius = 1f, sampling = 1f))
            error(R.drawable.ic_launcher)
        }
    }

    override fun onDetachedFromWindow() {
        scope.cancel()
        super.onDetachedFromWindow()
    }
}
