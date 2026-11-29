package com.tvapp.lite.player

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.*
import androidx.fragment.app.FragmentActivity
import com.tvapp.lite.databinding.ActivityPlayerBinding

/**
 * Reproduz vídeos do YouTube via WebView com Invidious.
 * Sem dependências de ExoPlayer, mantendo o APK leve.
 * Para qualidade máxima, usa o embed do YouTube com autoplay.
 */
class PlayerActivity : FragmentActivity() {

    companion object {
        const val EXTRA_VIDEO_ID = "video_id"
        const val EXTRA_VIDEO_TITLE = "video_title"
        const val EXTRA_VIDEO_URL = "video_url"
    }

    private lateinit var binding: ActivityPlayerBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val videoId = intent.getStringExtra(EXTRA_VIDEO_ID) ?: return finish()
        val title = intent.getStringExtra(EXTRA_VIDEO_TITLE) ?: ""

        binding.tvTitle.text = title
        setupWebView(videoId)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView(videoId: String) {
        binding.webView.apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = false
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    if (newProgress == 100) {
                        binding.progressBar.visibility = View.GONE
                    }
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    // Suporte a fullscreen dentro do WebView
                    binding.fullscreenContainer.apply {
                        addView(view)
                        visibility = View.VISIBLE
                    }
                    binding.webView.visibility = View.GONE
                }

                override fun onHideCustomView() {
                    binding.fullscreenContainer.apply {
                        removeAllViews()
                        visibility = View.GONE
                    }
                    binding.webView.visibility = View.VISIBLE
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    return false // Permite navegação interna
                }
            }

            // Carrega o YouTube embed com parâmetros otimizados para TV
            val embedHtml = buildYouTubeEmbed(videoId)
            loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "UTF-8", null)
        }
    }

    private fun buildYouTubeEmbed(videoId: String): String = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                * { margin: 0; padding: 0; box-sizing: border-box; }
                body { background: #000; width: 100vw; height: 100vh; overflow: hidden; }
                iframe { width: 100%; height: 100%; border: none; }
            </style>
        </head>
        <body>
            <iframe
                src="https://www.youtube.com/embed/$videoId?autoplay=1&controls=1&rel=0&modestbranding=1&iv_load_policy=3"
                allow="autoplay; fullscreen; encrypted-media"
                allowfullscreen>
            </iframe>
        </body>
        </html>
    """.trimIndent()

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (binding.webView.canGoBack()) {
                binding.webView.goBack()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        binding.webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()
    }

    override fun onDestroy() {
        binding.webView.destroy()
        super.onDestroy()
    }
}
