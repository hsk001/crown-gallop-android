package com.crowngallop.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.view.View;
import android.widget.Toast;

import androidx.core.content.FileProvider;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewClientCompat;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipEntry;

/**
 * Hosts Crown & Gallop in a WebView served from a virtual https origin, so the page
 * runs under the same rules as in a browser (workers, localStorage, Web Audio,
 * MediaRecorder, clipboard, blob downloads).
 */
public class MainActivity extends Activity {

    private static final String ORIGIN = "https://appassets.androidplatform.net";
    private static final String START_URL = ORIGIN + "/assets/index.html";
    private static final String BRIDGE_ASSET = "crown_bridge.js";

    private WebView webView;
    private String bridgeJs;
    private File lastShareFile;   // private copy of the last export, for sharing
    private String lastShareMime;

    /** Exposed to the page as window.CrownBridge. Used to save blob downloads (PNG, SVG, WebM). */
    public class CrownBridge {
        /** Called by the game's own dl() as window.AndroidBridge.saveExport(name, mime, base64). */
        @JavascriptInterface
        public void saveExport(String name, String mime, String base64) {
            saveFile(name, mime, base64);
        }

        /** Opens the share sheet for the most recent export. */
        @JavascriptInterface
        public void shareLast() {
            shareLastExport();
        }

        @JavascriptInterface
        public void saveFile(String name, String mime, String base64) {
            try {
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                String where = saveToDownloads(safeName(name), mime, bytes);
                keepForShare(safeName(name), mime, bytes);
                toast("Saved to " + where);
            } catch (Exception e) {
                toast("Could not save file: " + e.getMessage());
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null); // GPU compositing: smoother animation
        // Match the game background so there is no white flash before the first paint.
        webView.setBackgroundColor(Color.parseColor("#0A1512"));
        setContentView(webView);


        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            WebView.setWebContentsDebuggingEnabled(true); // inspect via chrome://inspect
        }

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                 // localStorage, as in a browser
        s.setMediaPlaybackRequiresUserGesture(false); // Web Audio soundtrack and MediaRecorder
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(false);
        s.setSupportMultipleWindows(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView.setWebViewClient(new WebViewClientCompat() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (ORIGIN.equals(u.getScheme() + "://" + u.getHost())) {
                    return false; // the game itself
                }
                startActivity(new Intent(Intent.ACTION_VIEW, u)); // Source link opens in the phone's browser
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Fallback for WebViews without document-start script support.
                // The bridge is guarded, so running it again is harmless.
                if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                    view.evaluateJavascript(bridgeJs, null);
                }
            }
        });

        try {
            bridgeJs = readAsset(BRIDGE_ASSET);
        } catch (IOException e) {
            throw new RuntimeException("Missing asset " + BRIDGE_ASSET, e);
        }

        CrownBridge bridge = new CrownBridge();
        webView.addJavascriptInterface(bridge, "CrownBridge");
        webView.addJavascriptInterface(bridge, "AndroidBridge"); // name the game's dl() looks for
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(webView, bridgeJs, Collections.singleton(ORIGIN));
        }

        webView.loadUrl(START_URL);
    }

    @Override
    public void onBackPressed() {
        // Like Escape in the browser: close an open dialog first, otherwise leave the app.
        webView.evaluateJavascript("(window.__cgBack && window.__cgBack()) === true", value -> {
            if (!"true".equals(value)) {
                finish();
            }
        });
    }

    @Override
    protected void onPause() {
        webView.onPause();   // pauses timers and animations, like a hidden browser tab
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }

    @Override
    protected void onDestroy() {
        webView.destroy();
        super.onDestroy();
    }

    private String readAsset(String path) throws IOException {
        try (InputStream in = getAssets().open(path);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        }
    }

    private static String safeName(String name) {
        String clean = name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        return clean.isEmpty() ? "download" : clean;
    }

    /** Adds a timestamp so a name collision can never block a save. */
    private static String uniqueName(String name) {
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        return base + "_" + System.currentTimeMillis() + ext;
    }

    private String saveToDownloads(String name, String mime, byte[] bytes) throws Exception {
        name = uniqueName(name);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, name);
            values.put(MediaStore.Downloads.MIME_TYPE, mime);
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                throw new IOException("MediaStore refused the file");
            }
            try {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null) {
                        throw new IOException("Cannot open output stream");
                    }
                    out.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, done, null, null);
            } catch (Exception e) {
                getContentResolver().delete(uri, null, null); // no half-written file left behind
                throw e;
            }
            return "Downloads/" + name;
        }

        // Android 7 to 9: writing to public Downloads needs a runtime permission,
        // so exports go to the app's Downloads folder instead.
        File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (dir == null) {
            dir = getFilesDir();
        }
        File file = new File(dir, name);
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
        }
        return file.getAbsolutePath();
    }

    private void keepForShare(String name, String mime, byte[] bytes) throws IOException {
        File dir = new File(getCacheDir(), "exports");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Cannot create share folder");
        }
        File file = new File(dir, name);
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
        }
        lastShareFile = file;
        lastShareMime = mime;
    }

    /** Packs an SVG export into a zip, because WhatsApp always attaches zip files. */
    private File zipForShare(File svgFile) throws IOException {
        String zipName = svgFile.getName().replaceAll("\\.svg$", "") + ".zip";
        File zip = new File(svgFile.getParentFile(), zipName);
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zip));
             InputStream in = new FileInputStream(svgFile)) {
            out.putNextEntry(new ZipEntry(svgFile.getName()));
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            out.closeEntry();
        }
        return zip;
    }

    private void shareLastExport() {
        final File source = lastShareFile;
        final String mime = lastShareMime;
        if (source == null) {
            toast("Nothing to share yet");
            return;
        }
        new Thread(() -> {
            try {
                File file = source;
                String shareType = mime;
                if (mime != null && mime.startsWith("image/svg")) {
                    file = zipForShare(source);   // SVG goes out as a zip
                    shareType = "application/zip";
                }
                Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType(shareType);
                send.putExtra(Intent.EXTRA_STREAM, uri);
                send.setClipData(ClipData.newRawUri("", uri));
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                runOnUiThread(() -> startActivity(Intent.createChooser(send, "Share export")));
            } catch (Exception e) {
                runOnUiThread(() -> toast("Could not share: " + e.getMessage()));
            }
        }).start();
    }

    private void toast(final String message) {
        runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
    }
}
