package com.nelyousry.masareef;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * التطبيق كله شغال من ملفات جواه: مفيش صلاحية إنترنت، ومفيش أي طلب شبكة.
 * الواجهة بتتقدّم من أصل ثابت https://masareef.local/ وكل حاجة بتتقرا من assets/www.
 */
public class MainActivity extends Activity {

  private static final String APP_ORIGIN = "https://masareef.local/";
  private static final String APP_HOST = "masareef.local";
  private static final int REQ_FILE = 1001;
  private static final int REQ_SMS = 1002;

  private WebView web;
  private ValueCallback<Uri[]> filePathCallback;

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);

    web = new WebView(this);
    web.setBackgroundColor(0xFF0A0F16);
    setContentView(web);

    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setAllowFileAccess(false);
    s.setAllowContentAccess(false);
    s.setGeolocationEnabled(false);
    s.setMediaPlaybackRequiresUserGesture(true);
    s.setSupportMultipleWindows(false);
    s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    s.setCacheMode(WebSettings.LOAD_NO_CACHE);
    s.setUserAgentString(s.getUserAgentString() + " MasareefApp/1.2");

    web.addJavascriptInterface(new SmsBridge(this), "MasareefSms");

    web.setWebViewClient(new WebViewClient() {
      @Override
      public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req) {
        Uri u = req.getUrl();
        if (u == null || !APP_HOST.equals(u.getHost())) return deny();
        String path = u.getPath();
        if (path == null || path.isEmpty() || "/".equals(path)) path = "/index.html";
        String asset = "www" + path;
        try {
          InputStream is = getAssets().open(asset);
          return new WebResourceResponse(mimeOf(asset), "utf-8", is);
        } catch (IOException e) {
          return deny();
        }
      }

      @Override
      public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        return u == null || !APP_HOST.equals(u.getHost());
      }
    });

    web.setWebChromeClient(new WebChromeClient() {
      @Override
      public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
        if (filePathCallback != null) filePathCallback.onReceiveValue(null);
        filePathCallback = cb;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        try {
          startActivityForResult(Intent.createChooser(i, "اختار الملف"), REQ_FILE);
        } catch (Exception e) {
          filePathCallback = null;
          return false;
        }
        return true;
      }
    });

    if (saved != null) web.restoreState(saved);
    else web.loadUrl(APP_ORIGIN);
  }

  private static WebResourceResponse deny() {
    return new WebResourceResponse("text/plain", "utf-8", 403, "Blocked", null,
        new ByteArrayInputStream("blocked".getBytes(StandardCharsets.UTF_8)));
  }

  private static String mimeOf(String path) {
    String p = path.toLowerCase();
    if (p.endsWith(".html") || p.endsWith(".htm")) return "text/html";
    if (p.endsWith(".css")) return "text/css";
    if (p.endsWith(".js")) return "application/javascript";
    if (p.endsWith(".json")) return "application/json";
    if (p.endsWith(".webmanifest")) return "application/manifest+json";
    if (p.endsWith(".png")) return "image/png";
    if (p.endsWith(".svg")) return "image/svg+xml";
    if (p.endsWith(".woff2")) return "font/woff2";
    if (p.endsWith(".woff")) return "font/woff";
    if (p.endsWith(".ico")) return "image/x-icon";
    return "application/octet-stream";
  }

  @Override
  protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
    if (web != null) web.saveState(out);
  }

  @Override
  protected void onDestroy() {
    if (web != null) web.destroy();
    super.onDestroy();
  }

  @Override
  public void onBackPressed() {
    if (web != null && web.canGoBack()) web.goBack();
    else super.onBackPressed();
  }

  @Override
  protected void onActivityResult(int req, int res, Intent data) {
    if (req == REQ_FILE) {
      if (filePathCallback == null) return;
      Uri[] result = null;
      if (res == RESULT_OK && data != null && data.getData() != null) {
        result = new Uri[]{ data.getData() };
      }
      filePathCallback.onReceiveValue(result);
      filePathCallback = null;
      return;
    }
    super.onActivityResult(req, res, data);
  }

  boolean hasSmsPermission() {
    if (Build.VERSION.SDK_INT < 23) return true;
    return checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED;
  }

  void requestSmsPermission() {
    if (hasSmsPermission()) {
      evalPerm(true);
      return;
    }
    if (Build.VERSION.SDK_INT >= 23) {
      requestPermissions(new String[]{ Manifest.permission.READ_SMS }, REQ_SMS);
    }
  }

  @Override
  public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
    if (req == REQ_SMS) {
      boolean ok = res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED;
      evalPerm(ok);
      return;
    }
    super.onRequestPermissionsResult(req, perms, res);
  }

  private void evalPerm(boolean ok) {
    if (web == null) return;
    web.evaluateJavascript(
        "window.__smsPermResult && window.__smsPermResult(" + (ok ? "true" : "false") + ")", null);
  }

  void openAppSettings() {
    try {
      Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
      i.setData(Uri.parse("package:" + getPackageName()));
      startActivity(i);
    } catch (Exception ignored) { }
  }
}
