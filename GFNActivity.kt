package com.tvapp.lite.gfn

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.*
import androidx.fragment.app.FragmentActivity
import com.tvapp.lite.databinding.ActivityGfnBinding

/**
 * WebView para aceder à biblioteca GeForce Now e ao launcher web.
 * O utilizador faz login uma vez e a sessão fica guardada.
 */
class GFNActivity : FragmentActivity() {

    companion object {
        const val EXTRA_URL = "url"
        private const val GFN_URL = "https://play.geforcenow.com"
    }

    private lateinit var binding: ActivityGfnBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGfnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra(EXTRA_URL) ?: GFN_URL
        setupWebView(url)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView(url: String) {
        // Cookies persistentes para manter sessão
        CookieManager.getInstance().setAcceptThirdPartyCookies(binding.webView, true)

        binding.webView.apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                mediaPlaybackRequiresUserGesture = false
                // User agent de desktop para compatibilidade com GFN
                userAgentString = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    binding.progressBar.progress = newProgress
                    binding.progressBar.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.grant(request.resources) // Permite WebRTC para streaming
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    binding.fullscreenContainer.apply {
                        addView(view)
                        visibility = View.VISIBLE
                    }
                    binding.webView.visibility = View.GONE
                    binding.tvUrl.visibility = View.GONE
                }

                override fun onHideCustomView() {
                    binding.fullscreenContainer.apply {
                        removeAllViews()
                        visibility = View.GONE
                    }
                    binding.webView.visibility = View.VISIBLE
                    binding.tvUrl.visibility = View.VISIBLE
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    binding.tvUrl.text = url ?: ""
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    return false
                }
            }

            loadUrl(url)
        }
    }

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
        CookieManager.getInstance().flush() // Guarda cookies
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
