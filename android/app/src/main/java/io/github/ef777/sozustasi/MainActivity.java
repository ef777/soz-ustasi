package io.github.ef777.sozustasi;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.window.OnBackInvokedDispatcher;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * Söz Ustası — Android kabuğu.
 * Oyunun kendisi assets/ içindeki index.html (Three.js). Bu sınıf:
 *  - dosyaları sahte bir https adresinden sunar (ES modülleri file:// ile çalışmaz),
 *  - sunucunun sesi için cihazın Türkçe TextToSpeech motorunu JS'e açar,
 *  - titreşim, paylaşım, geri tuşu ve tam ekranı yönetir.
 */
public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
    private static final String TAG = "SozUstasi";
    private static final String HOST = "appassets.androidplatform.net";

    private WebView web;
    private TextToSpeech tts;
    private volatile boolean ttsReady = false;
    private volatile String ttsName = "";
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }

        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager vm = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
            vibrator = vm != null ? vm.getDefaultVibrator() : null;
        } else {
            vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        }

        web = new WebView(this);
        web.setBackgroundColor(0xFF03020A);
        setContentView(web);
        immersive();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setTextZoom(100);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if (!HOST.equals(u.getHost())) return null;
                String path = u.getPath();
                if (path == null || path.equals("/")) path = "/index.html";
                try {
                    InputStream in = getAssets().open(path.substring(1));
                    WebResourceResponse r = new WebResourceResponse(mime(path), "utf-8", in);
                    java.util.Map<String, String> h = new java.util.HashMap<>();
                    h.put("Cache-Control", "no-cache");
                    r.setResponseHeaders(h);
                    return r;
                } catch (IOException e) {
                    return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, null);
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage m) {
                Log.d(TAG, m.messageLevel() + " " + m.message() + " @" + m.lineNumber());
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "SozNative");

        tts = new TextToSpeech(this, this);

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> js("window.__onBack&&__onBack()"));
        }

        web.loadUrl("https://" + HOST + "/index.html");
    }

    private static String mime(String p) {
        if (p.endsWith(".html")) return "text/html";
        if (p.endsWith(".js") || p.endsWith(".mjs")) return "text/javascript";
        if (p.endsWith(".css")) return "text/css";
        if (p.endsWith(".json")) return "application/json";
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".jpg")) return "image/jpeg";
        return "application/octet-stream";
    }

    private void js(String code) {
        if (web == null) return;
        web.post(() -> { if (web != null) web.evaluateJavascript(code, null); });
    }

    /* ---------------- Metin okuma (sunucunun sesi) ---------------- */
    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) { Log.w(TAG, "TTS init failed " + status); return; }
        Locale tr = new Locale("tr", "TR");
        int r = tts.setLanguage(tr);
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "Türkçe TTS yok: " + r);
            return;
        }
        // En kaliteli, internet gerektirmeyen Türkçe sesi seç
        Voice best = null;
        try {
            for (Voice v : tts.getVoices()) {
                if (v.getLocale() == null || !"tr".equals(v.getLocale().getLanguage())) continue;
                if (v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                if (best == null
                        || (best.isNetworkConnectionRequired() && !v.isNetworkConnectionRequired())
                        || (best.isNetworkConnectionRequired() == v.isNetworkConnectionRequired() && v.getQuality() > best.getQuality()))
                    best = v;
            }
        } catch (Exception e) { Log.w(TAG, "voices", e); }
        if (best != null) tts.setVoice(best);
        tts.setSpeechRate(1.08f);
        tts.setPitch(0.95f);
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { js("window.__ttsStart&&__ttsStart(" + JSONObject.quote(id) + ")"); }
            @Override public void onDone(String id) { js("window.__ttsDone&&__ttsDone(" + JSONObject.quote(id) + ")"); }
            @Override public void onError(String id) { onDone(id); }
            @Override public void onStop(String id, boolean interrupted) { onDone(id); }
        });
        String engine = tts.getDefaultEngine();
        String label = engine == null ? "" : engine.contains("samsung") ? "Samsung TTS" : engine.contains("google") ? "Google TTS" : engine;
        ttsName = "Türkçe (" + label + ")";
        ttsReady = true;
        Log.i(TAG, "TTS hazır: " + ttsName + " voice=" + (best != null ? best.getName() : "-"));
        js("window.__ttsReady&&__ttsReady(" + JSONObject.quote(ttsName) + ")");
    }

    /** JS'e açılan köprü: window.SozNative */
    private class Bridge {
        @JavascriptInterface
        public void speak(String text, String id, int queue) {
            if (!ttsReady) { js("window.__ttsDone&&__ttsDone(" + JSONObject.quote(id) + ")"); return; }
            tts.speak(text, queue == 1 ? TextToSpeech.QUEUE_ADD : TextToSpeech.QUEUE_FLUSH, null, id);
        }

        @JavascriptInterface
        public void stopSpeak() { if (ttsReady) tts.stop(); }

        @JavascriptInterface
        public String ttsInfo() { return ttsReady ? ttsName : ""; }

        @JavascriptInterface
        public void vibrate(String pattern) {
            if (vibrator == null || !vibrator.hasVibrator()) return;
            try {
                String[] p = pattern.split(",");
                if (p.length == 1) {
                    vibrator.vibrate(VibrationEffect.createOneShot(Math.max(1, Long.parseLong(p[0].trim())), VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    long[] t = new long[p.length + 1]; // [bekle, titre, bekle, titre, ...]
                    t[0] = 0;
                    for (int i = 0; i < p.length; i++) t[i + 1] = Long.parseLong(p[i].trim());
                    vibrator.vibrate(VibrationEffect.createWaveform(t, -1));
                }
            } catch (Exception ignored) { }
        }

        @JavascriptInterface
        public void share(String text) {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(i, "Skorunu paylaş"));
            });
        }

        @JavascriptInterface
        public void exitApp() { runOnUiThread(MainActivity.this::finish); }
    }

    /* ---------------- yaşam döngüsü ---------------- */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (Build.VERSION.SDK_INT >= 33) { super.onBackPressed(); return; }
        js("window.__onBack&&__onBack()");
    }

    @Override
    protected void onPause() {
        js("window.__appPause&&__appPause()");
        if (ttsReady) tts.stop();
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        js("window.__appResume&&__appResume()");
        immersive();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }

    @SuppressWarnings("deprecation")
    private void immersive() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
    }
}
