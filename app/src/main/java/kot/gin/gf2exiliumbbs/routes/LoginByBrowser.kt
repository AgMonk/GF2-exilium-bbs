package kot.gin.gf2exiliumbbs.routes

import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.retrofit.common.jackson.utils.JacksonUtils
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.response.base.GF2Res
import kot.gin.retrofit.response.login.LoginResult
import java.util.concurrent.atomic.AtomicReference


@Composable
fun LoginByBrowserRoute(route: Route.LoginByBrowser, onBack: () -> Unit) {
    val loginPrefix = "https://gf2-bbs-api.exiliumgf.com/login"
    val mapper: ObjectMapper = JacksonUtils.defaultMapper()
        .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
    val pendingLoginForm = AtomicReference<LoginPwdForm?>()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.allowContentAccess = true

                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onLoginRequestBody(body: String) {
                                try {
                                    val form = mapper.readValue(body, LoginPwdForm::class.java)
                                    if (form.accountName.isNotEmpty() && form.passwd.isNotEmpty() && form.source.isNotEmpty()) {
                                        pendingLoginForm.set(form)
                                        Log.d("LoginByBrowser", "=== Login Form Captured ===")
                                        Log.d("LoginByBrowser", "accountName: ${form.accountName}")
                                        Log.d("LoginByBrowser", "source: ${form.source}")
                                    }
                                } catch (e: Exception) {
                                    Log.e("LoginByBrowser", "Error parsing login form", e)
                                }
                            }

                            @JavascriptInterface
                            fun onLoginResponseBody(body: String) {
                                try {
                                    val loginResponse =
                                        mapper.readValue(body, object : TypeReference<GF2Res<LoginResult.P>>() {})
                                    val loginResult = loginResponse.data?.account

                                    if (loginResult != null && loginResult.uid > 0) {
                                        val uid = loginResult.uid
                                        val token = loginResult.token

                                        val loginForm = pendingLoginForm.getAndSet(null)
                                        val dao = App.INSTANCE.database.accountDao()

                                        val enableAcc = dao.findEnable()
                                        val account = GF2Account(
                                            uid = uid,
                                            token = token,
                                            username = loginForm?.accountName ?: "",
                                            password = loginForm?.passwd ?: "",
                                            source = loginForm?.source ?: "",
                                            enable = enableAcc == null || enableAcc.uid == uid
                                        )

                                        dao.addOrUpdate(account)

                                        Log.d("LoginByBrowser", "=== Login Success, Account Saved ===")
                                        Log.d(
                                            "LoginByBrowser",
                                            "uid: $uid, username: ${account.username}, source: ${account.source}"
                                        )
                                        toast("登录成功, uid: $uid")
                                        onBack()
                                    }
                                } catch (e: Exception) {
                                    Log.e("LoginByBrowser", "Error parsing login response", e)
                                }
                            }


                            @JavascriptInterface
                            fun log(message: String) {
                                Log.d("LoginByBrowser", "JS Log: $message")
                            }
                        },
                        "AndroidBridge"
                    )

                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            Log.d("LoginByBrowser", "Page finished loading: $url")
                            injectInterceptors(view, loginPrefix)
                        }
                    }
                }
            },
            update = { webView ->
                webView.loadUrl("https://gf2-bbs.exiliumgf.com/m/login")
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun injectInterceptors(webView: WebView?, loginPrefix: String) {
    webView?.evaluateJavascript(
        """
        (function() {
            var loginPrefix = "$loginPrefix";
            console.log('Injecting interceptors for prefix:', loginPrefix);
            AndroidBridge.log('Starting interceptor injection');

            function isLoginUrl(url) {
                return typeof url === 'string' && url.startsWith(loginPrefix);
            }

            function interceptForms() {
                document.querySelectorAll('form').forEach(function(form) {
                    form.addEventListener('submit', function(e) {
                        try {
                            var formData = new FormData(form);
                            var data = {};
                            formData.forEach(function(value, key) {
                                data[key] = value;
                            });

                            var url = form.action || window.location.href;
                            var method = form.method || 'GET';

                            if (isLoginUrl(url)) {
                                var logData = {
                                    url: url,
                                    method: method,
                                    formData: data
                                };

                                console.log('Login Form data:', JSON.stringify(logData));

                                if (window.AndroidBridge && window.AndroidBridge.onFormSubmit) {
                                    window.AndroidBridge.onFormSubmit(JSON.stringify(logData));
                                }
                            }
                        } catch(err) {
                            console.error('Error intercepting form:', err);
                        }
                    }, false);
                });
            }

            function interceptXHR() {
                var originalOpen = XMLHttpRequest.prototype.open;
                var originalSend = XMLHttpRequest.prototype.send;

                XMLHttpRequest.prototype.open = function(method, url, async, user, password) {
                    this._method = method;
                    this._url = url;
                    return originalOpen.apply(this, arguments);
                };

                XMLHttpRequest.prototype.send = function(data) {
                    try {
                        var requestBody = data || '';
                        var url = this._url || '';

                        if (isLoginUrl(url) && this._method === 'POST') {
                            if (typeof requestBody === 'string') {
                                console.log('Login XHR Request Body:', requestBody.substring(0, 2000));
                            }

                            if (window.AndroidBridge && window.AndroidBridge.onLoginRequestBody) {
                                window.AndroidBridge.onLoginRequestBody(requestBody.toString());
                            }

                            if (window.AndroidBridge && window.AndroidBridge.onXHRRequest) {
                                window.AndroidBridge.onXHRRequest(
                                    this._method || 'GET',
                                    url,
                                    requestBody.toString()
                                );
                            }

                            this.addEventListener('load', function() {
                                console.log('Login XHR Response:', this.responseText.substring(0, 2000));
                                
                                 if (window.AndroidBridge && window.AndroidBridge.onLoginResponseBody) {
                                    window.AndroidBridge.onLoginResponseBody(this.responseText);
                                    }
                            });
                        }
                    } catch(err) {
                        console.error('Error in XHR send:', err);
                    }

                    return originalSend.apply(this, arguments);
                };
            }

            function interceptFetch() {
                var originalFetch = window.fetch;

                window.fetch = function() {
                    var url = arguments[0];
                    var options = arguments[1] || {};
                    var method = options.method || 'GET';
                    var requestBody = options.body || '';

                    var urlString = typeof url === 'string' ? url : (url && url.href ? url.href : '');

                    if (isLoginUrl(urlString) && method === 'POST') {
                        try {
                            if (window.AndroidBridge && window.AndroidBridge.onLoginRequestBody) {
                                window.AndroidBridge.onLoginRequestBody(requestBody.toString());
                            }

                            if (window.AndroidBridge && window.AndroidBridge.onFetchRequest) {
                                window.AndroidBridge.onFetchRequest(
                                    method,
                                    urlString,
                                    requestBody.toString()
                                );
                            }
                            console.log('Login Fetch Request Body:', requestBody.toString().substring(0, 2000));
                        } catch(err) {
                            console.error('Error in fetch interception:', err);
                        }

                        return originalFetch.apply(this, arguments).then(function(response) {
                            var clonedResponse = response.clone();

                            clonedResponse.text().then(function(body) {
                                console.log('Login Fetch Response:', body.substring(0, 2000));
                            }).catch(function(e) {
                                console.error('Error reading fetch response:', e);
                            });

                            return response;
                        }).catch(function(error) {
                            console.error('Fetch error:', error);
                            throw error;
                        });
                    }

                    return originalFetch.apply(this, arguments);
                };
            }

            function setupMutationObserver() {
                var observer = new MutationObserver(function(mutations) {
                    mutations.forEach(function(mutation) {
                        if (mutation.addedNodes && mutation.addedNodes.length > 0) {
                            interceptForms();
                        }
                    });
                });

                observer.observe(document.body, {
                    childList: true,
                    subtree: true
                });
            }

            try {
                interceptXHR();
                interceptFetch();
                interceptForms();
                setupMutationObserver();
                console.log('Interceptors injected successfully for login URLs');
            } catch (err) {
                console.error('Error injecting interceptors:', err);
            }
        })();
        """.trimIndent(),
        null
    )
}
