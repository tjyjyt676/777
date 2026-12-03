package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.BookingInsertDto
import com.example.model.ClientSegment
import org.json.JSONObject

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LandingPreviewScreen(
    crmSnapshotJson: String,
    toastMessage: String?,
    onClearToast: () -> Unit,
    onSubmitWebsiteBooking: (BookingInsertDto) -> Unit,
    onUpdateBookingStatus: (String, String, String?) -> Unit,
    onToggleCourseActive: (String) -> Unit,
    onToggleVkProductStock: (String) -> Unit,
    onExportExcel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }

    val latestSnapshotJson by rememberUpdatedState(crmSnapshotJson)
    val latestOnSubmitBooking by rememberUpdatedState(onSubmitWebsiteBooking)
    val latestOnUpdateStatus by rememberUpdatedState(onUpdateBookingStatus)
    val latestOnToggleCourse by rememberUpdatedState(onToggleCourseActive)
    val latestOnToggleProduct by rememberUpdatedState(onToggleVkProductStock)
    val latestOnExportExcel by rememberUpdatedState(onExportExcel)

    val latestSnapshotJson by rememberUpdatedState(crmSnapshotJson)
    val latestOnSubmitBooking by rememberUpdatedState(onSubmitWebsiteBooking)
    val latestOnUpdateStatus by rememberUpdatedState(onUpdateBookingStatus)
    val latestOnToggleCourse by rememberUpdatedState(onToggleCourseActive)
    val latestOnToggleProduct by rememberUpdatedState(onToggleVkProductStock)
    val latestOnExportExcel by rememberUpdatedState(onExportExcel)

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onClearToast()
        }
    }

    // Push fresh Room database state into the Web CRM whenever data changes
    LaunchedEffect(crmSnapshotJson, pageLoaded) {
        if (pageLoaded) {
            val quoted = JSONObject.quote(crmSnapshotJson)
            webViewRef?.evaluateJavascript(
                "if(window.__kzSyncFromCrm){window.__kzSyncFromCrm($quoted);}",
                null
            )
        }
    }

    BackHandler(enabled = pageLoaded) {
        webViewRef?.evaluateJavascript(
            "(function(){ if(window.__kzHandleBack){ return window.__kzHandleBack(); } return false; })();",
            null
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E2032)),
        containerColor = Color(0xFF1E2032),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1E2032))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("krinzh_website_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewRef = this
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.userAgentString =
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun getCrmSnapshotJson(): String = latestSnapshotJson

                                @JavascriptInterface
                                fun submitBooking(payloadJson: String): Boolean {
                                    return try {
                                        val obj = JSONObject(payloadJson)
                                        val name = obj.optString("clientName", "").trim()
                                        val phone = obj.optString("clientPhone", "").filter { it.isDigit() }
                                        if (name.isEmpty() || phone.length != 11) {
                                            return false
                                        }
                                        val dto = BookingInsertDto(
                                            clientName = name,
                                            clientPhone = phone,
                                            programName = obj.optString("programName", "Онлайн-курс «Здоровый сон»"),
                                            programPrice = obj.optInt("programPrice", 14000),
                                            paymentType = obj.optString("paymentType", "рассрочка 0%"),
                                            paymentStatus = "ожидает",
                                            locationCamp = obj.optString("locationCamp", "Онлайн"),
                                            specialistName = obj.optString("specialistName", "Елена Морозова"),
                                            bookingDate = obj.optString("bookingDate", ""),
                                            bookingTime = obj.optString("bookingTime", "12:00"),
                                            status = "новая",
                                            segment = obj.optString("segment", ClientSegment.WOMEN_40_59.code),
                                            pdnConsentSigned = obj.optBoolean("pdnConsentSigned", true),
                                            testScore = obj.optInt("testScore", 0),
                                            source = obj.optString("source", "Сайт Кринж & Co")
                                        )
                                        post { latestOnSubmitBooking(dto) }
                                        true
                                    } catch (_: Exception) {
                                        false
                                    }
                                }

                                @JavascriptInterface
                                fun updateBookingStatus(
                                    bookingId: String,
                                    newStatus: String,
                                    newPaymentStatus: String
                                ) {
                                    post {
                                        latestOnUpdateStatus(
                                            bookingId,
                                            newStatus,
                                            newPaymentStatus.ifBlank { null }
                                        )
                                    }
                                }

                                @JavascriptInterface
                                fun toggleCourseActive(courseId: String) {
                                    post { latestOnToggleCourse(courseId) }
                                }

                                @JavascriptInterface
                                fun toggleVkProductStock(productId: String) {
                                    post { latestOnToggleProduct(productId) }
                                }

                                @JavascriptInterface
                                fun exportExcel() {
                                    post { latestOnExportExcel() }
                                }
                            },
                            "AndroidBridge"
                        )

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                view?.evaluateJavascript(
                                    "(function(){var m=document.querySelector('meta[name=viewport]');if(m){m.setAttribute('content','width=1280');}})();",
                                    null
                                )
                                pageLoaded = true
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val url = request?.url?.toString().orEmpty()
                                if (url.startsWith("http://") || url.startsWith("https://")) {
                                    runCatching {
                                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                    return true
                                }
                                return false
                            }
                        }

                        loadUrl("file:///android_asset/tilda_landing_t123.html")
                    }
                }
            )
        }
    }
}
