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
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

  static final String APP_URL = "https://nel-yousry.github.io/masareef/";
  private static final int REQ_FILE = 1001;
  private static final int REQ_SMS = 1002;

  private WebView web;
  private ValueCallback<Uri[]> filePathCallback;
  private boolean showingOffline = false;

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
    s.setCacheMode(WebSettings.LOAD_DEFAULT);
    s.setUserAgentString(s.getUserAgentString() + " MasareefApp/1.1");

    web.addJavascriptInterface(new SmsBridge(this), "MasareefSms");

    web.setWebViewClient(new WebViewClient() {
      @Override
      public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if (u == null) return false;
        String url = u.toString();
        if (url.startsWith("https://nel-yousry.github.io/masareef")) return false;
        try {
          startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (Exception ignored) { }
        return true;
      }

      @Override
      public void onPageFinished(WebView v, String url) {
        showingOffline = false;
      }

      @Override
      public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r != null && r.isForMainFrame() && !showingOffline) {
          showingOffline = true;
          showOfflinePage();
        }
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
    else web.loadUrl(APP_URL);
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

  private void showOfflinePage() {
    String html = "<!doctype html><html dir=\"rtl\" lang=\"ar\"><head>"
        + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
        + "<style>body{margin:0;background:#0a0f16;color:#e6eef7;font-family:system-ui,sans-serif;"
        + "display:flex;min-height:100vh;align-items:center;justify-content:center;text-align:center;padding:24px}"
        + "h2{font-size:20px;margin:0 0 10px}p{color:#93a4b8;line-height:1.8;font-size:14px;margin:0 0 20px}"
        + "button{border:0;border-radius:14px;background:#2dd4a7;color:#04120d;font-size:16px;font-weight:700;padding:14px 28px}</style>"
        + "</head><body><div><h2>مفيش نت</h2>"
        + "<p>افتح النت مرة واحدة عشان التطبيق يحمّل آخر نسخة، وبعدها بيشتغل من غير نت عادي.</p>"
        + "<button onclick=\"location.replace('" + APP_URL + "')\">حاول تاني</button></div></body></html>";
    web.loadDataWithBaseURL(APP_URL, html, "text/html", "utf-8", null);
  }
}
