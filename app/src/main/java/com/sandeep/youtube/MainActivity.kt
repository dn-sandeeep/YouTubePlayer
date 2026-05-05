package com.sandeep.youtube

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.sandeep.youtube.ui.theme.YouTubeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YouTubeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).background(Color.Black)) {
                        MobileSiteVideoPlayer()
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MobileSiteVideoPlayer() {
    var inputUrl by remember { mutableStateOf("https://www.youtube.com/watch?v=PJ3ZQk_lr9E") }
    var currentVideoId by remember { mutableStateOf("PJ3ZQk_lr9E") }
    var isPageLoaded by remember { mutableStateOf(false) }

    fun extractVideoId(url: String): String {
        return when {
            url.contains("v=") -> url.substringAfter("v=").substringBefore("&")
            url.contains("youtu.be/") -> url.substringAfter("youtu.be/").substringBefore("?")
            else -> url.trim()
        }.take(11)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Controls (Top)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.DarkGray)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputUrl,
                onValueChange = { inputUrl = it },
                label = { Text("Paste YouTube Link", color = Color.White) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White)
            )
            Button(
                onClick = { 
                    isPageLoaded = false
                    currentVideoId = extractVideoId(inputUrl) 
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Load")
            }
        }

        // WebView Player Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        // Mobile user agent
                        settings.userAgentString = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Mobile Safari/537.36"
                        
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                view?.evaluateJavascript("""
                                    (function() {
                                        setInterval(function() {
                                            // Directly modify styles to bypass CSP blocks
                                            // Hide the top bar, open app banners, suggestions, comments, footers
                                            var hideSelectors = [
                                                'ytm-mobile-topbar-renderer',
                                                'ytm-header-bar', 
                                                'ytm-single-column-watch-next-results-renderer', 
                                                '.m-open-app-banner', 
                                                'ytm-item-section-renderer', 
                                                '.spinner', 
                                                'ytm-promoted-sparkles-web-renderer', 
                                                '.snackbar',
                                                'lazy-list',
                                                'ytm-comment-section-renderer',
                                                'ytm-slim-video-metadata-section-renderer',
                                                '.slim-video-action-bar-renderer',
                                                'footer'
                                            ];
                                            
                                            hideSelectors.forEach(function(sel) {
                                                var els = document.querySelectorAll(sel);
                                                for(var i = 0; i < els.length; i++) {
                                                    els[i].style.display = 'none';
                                                    els[i].style.visibility = 'hidden';
                                                    els[i].style.opacity = '0';
                                                    els[i].style.height = '0px';
                                                }
                                            });
                                            
                                            // Fix background to be black everywhere
                                            document.body.style.backgroundColor = 'black';
                                            document.documentElement.style.backgroundColor = 'black';
                                            var app = document.querySelector('ytm-app');
                                            if (app) app.style.backgroundColor = 'black';
                                            var watch = document.querySelector('ytm-watch');
                                            if (watch) watch.style.backgroundColor = 'black';
                                            
                                        }, 100);
                                    })();
                                """.trimIndent(), null)
                                
                                isPageLoaded = true
                            }
                        }
                        setBackgroundColor(android.graphics.Color.BLACK)
                    }
                },
                update = { webView ->
                    if (webView.url?.contains(currentVideoId) != true) {
                        webView.loadUrl("https://m.youtube.com/watch?v=$currentVideoId")
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // Loading Mask
            if (!isPageLoaded) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black), 
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
    }
}
