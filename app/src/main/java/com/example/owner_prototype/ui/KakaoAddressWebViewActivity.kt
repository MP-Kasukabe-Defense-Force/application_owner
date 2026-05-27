package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.BuildConfig
import com.example.owner_prototype.R
import com.example.owner_prototype.data.KakaoGeocoder
import kotlinx.coroutines.launch

class KakaoAddressWebViewActivity : BaseActivity() {

    companion object {
        const val EXTRA_ADDRESS = "address"
        const val EXTRA_LATITUDE = "latitude"
        const val EXTRA_LONGITUDE = "longitude"
    }

    private val postcodeHtml = """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="UTF-8">
          <meta name="viewport" content="width=device-width,initial-scale=1.0,minimum-scale=1.0,maximum-scale=1.0,user-scalable=no">
          <style>html,body{margin:0;padding:0;height:100%;}</style>
        </head>
        <body>
        <script src="https://t1.daumcdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js"></script>
        <script>
          new daum.Postcode({
            oncomplete: function(data) {
              var addr = data.roadAddress || data.autoRoadAddress || data.jibunAddress;
              Android.onAddressSelected(addr);
            },
            width: '100%',
            height: '100%'
          }).embed(document.body, { autoClose: false });
        </script>
        </body>
        </html>
    """.trimIndent()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kakao_address_webview)
        setupTopBar("주소 검색", showBack = true)

        val webView = findViewById<WebView>(R.id.addressWebView)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
        }
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(AddressInterface(), "Android")
        webView.loadDataWithBaseURL(
            "https://postcode.map.daum.net",
            postcodeHtml,
            "text/html",
            "UTF-8",
            null
        )
    }

    inner class AddressInterface {
        @JavascriptInterface
        fun onAddressSelected(address: String) {
            lifecycleScope.launch {
                try {
                    val geo = KakaoGeocoder.geocode(address, BuildConfig.KAKAO_REST_API_KEY)
                    val intent = Intent().apply {
                        putExtra(EXTRA_ADDRESS, address)
                        putExtra(EXTRA_LATITUDE, geo.latitude)
                        putExtra(EXTRA_LONGITUDE, geo.longitude)
                    }
                    setResult(RESULT_OK, intent)
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(
                        this@KakaoAddressWebViewActivity,
                        "좌표 변환 실패: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
