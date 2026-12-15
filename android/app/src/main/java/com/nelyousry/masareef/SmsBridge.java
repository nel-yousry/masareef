package com.nelyousry.masareef;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * الجسر بين الواجهة (ملفات جوه التطبيق) وأندرويد.
 *
 * الفلترة على مرسلين البنوك بتتحصل هنا في جافا:
 *  - قائمة المرسلين محفوظة في التطبيق نفسه (SharedPreferences)، مش في الصفحة.
 *  - الاستعلام بيتبني على القائمة دي بس، فأي رسالة من أي مرسل تاني مش بتتقرا أصلاً.
 *  - الرموز الخاصة في LIKE بتتشال، فمستحيل حد يوسّع الفلترة برمز % أو _.
 */
public class SmsBridge {

  static final String[] DEFAULT_SENDERS = {
      "CIB", "CIBANK", "BANQUE MISR", "BANK MISR", "BMISR", "BANKMISR",
      "NBE", "BANK AHLI", "BANKAHLI", "AHLI", "AAIB", "QNB", "QNBA",
      "HSBC", "ALEXBANK", "ADIB", "FAB", "MASHREQ", "EGBANK", "SAIB",
      "MIDBANK", "ALBARAKA", "KUVEYT", "ATTIJARI", "NBK", "BDC",
      "VALU", "INSTAPAY", "FAWRY", "EASY CASH", "VODAFONE CASH", "MEEZA",
      "BANK", "BANQUE", "بنك", "مصرف", "فاليو", "انستاباي"
  };

  private static final String PREF = "masareef_sms";
  private static final String KEY_SENDERS = "senders";
  private static final int MAX_ROWS = 400;
  private static final int MAX_SENDERS = 40;

  private final MainActivity activity;

  SmsBridge(MainActivity a) {
    this.activity = a;
  }

  private SharedPreferences prefs() {
    return activity.getSharedPreferences(PREF, Context.MODE_PRIVATE);
  }

  @JavascriptInterface
  public int apiVersion() {
    return 2;
  }

  @JavascriptInterface
  public String platformInfo() {
    return "android " + Build.VERSION.RELEASE + " api " + Build.VERSION.SDK_INT;
  }

  @JavascriptInterface
  public boolean hasSmsPermission() {
    return activity.hasSmsPermission();
  }

  @JavascriptInterface
  public void requestSmsPermission() {
    activity.runOnUiThread(new Runnable() {
      public void run() { activity.requestSmsPermission(); }
    });
  }

  @JavascriptInterface
  public void openAppSettings() {
    activity.runOnUiThread(new Runnable() {
      public void run() { activity.openAppSettings(); }
    });
  }

  /** قائمة المرسلين المحفوظة في التطبيق. */
  @JavascriptInterface
  public String getSenders() {
    return new JSONArray(listSenders()).toString();
  }

  /** تعديل القائمة — بتنضّف وبتتحفظ هنا. */
  @JavascriptInterface
  public void setSenders(String json) {
    try {
      JSONArray arr = new JSONArray(json == null ? "[]" : json);
      List<String> out = new ArrayList<>();
      for (int i = 0; i < arr.length() && out.size() < MAX_SENDERS; i++) {
        String t = sanitizeSender(arr.optString(i, ""));
        if (t.length() >= 2 && !out.contains(t)) out.add(t);
      }
      prefs().edit().putString(KEY_SENDERS, new JSONArray(out).toString()).apply();
    } catch (Exception ignored) { }
  }

  @JavascriptInterface
  public void resetSenders() {
    prefs().edit().remove(KEY_SENDERS).apply();
  }

  static String sanitizeSender(String raw) {
    if (raw == null) return "";
    String t = raw.replace("%", "").replace("_", "").trim().toUpperCase();
    if (t.length() > 40) t = t.substring(0, 40);
    return t;
  }

  private List<String> listSenders() {
    List<String> out = new ArrayList<>();
    String raw = prefs().getString(KEY_SENDERS, null);
    if (raw != null) {
      try {
        JSONArray a = new JSONArray(raw);
        for (int i = 0; i < a.length() && out.size() < MAX_SENDERS; i++) {
          String t = sanitizeSender(a.optString(i, ""));
          if (t.length() >= 2 && !out.contains(t)) out.add(t);
        }
      } catch (Exception ignored) { }
    }
    if (out.isEmpty()) out.addAll(Arrays.asList(DEFAULT_SENDERS));
    return out;
  }

  /** بناء شرط الاستعلام — مفصول عشان يتختبر لوحده. */
  static String buildSelection(List<String> tokens, boolean withSince, List<String> argsOut) {
    StringBuilder sel = new StringBuilder("(");
    for (int i = 0; i < tokens.size(); i++) {
      if (i > 0) sel.append(" OR ");
      sel.append("address LIKE ?");
      argsOut.add("%" + tokens.get(i) + "%");
    }
    sel.append(")");
    if (withSince) {
      sel.append(" AND date >= ?");
      argsOut.add("0");
    }
    return sel.toString();
  }

  /** رسائل الوارد من المرسلين المحفوظين بس. */
  @JavascriptInterface
  public String fetchMessages(long since) {
    if (!activity.hasSmsPermission()) return "[]";
    try {
      List<String> tokens = listSenders();
      if (tokens.isEmpty()) return "[]";

      List<String> args = new ArrayList<>();
      String selection = buildSelection(tokens, since > 0, args);
      if (since > 0) args.set(args.size() - 1, String.valueOf(since));

      JSONArray out = new JSONArray();
      Cursor c = activity.getContentResolver().query(
          Uri.parse("content://sms/inbox"),
          new String[]{ "_id", "address", "body", "date" },
          selection,
          args.toArray(new String[0]),
          "date DESC");
      if (c != null) {
        while (c.moveToNext() && out.length() < MAX_ROWS) {
          JSONObject o = new JSONObject();
          o.put("id", c.getString(0));
          o.put("address", c.getString(1) == null ? "" : c.getString(1));
          o.put("body", c.getString(2) == null ? "" : c.getString(2));
          o.put("date", c.getLong(3));
          out.put(o);
        }
        c.close();
      }
      return out.toString();
    } catch (Exception e) {
      return "[]";
    }
  }

  /** حفظ النسخة الاحتياطية في مجلد التنزيلات. */
  @JavascriptInterface
  public String saveBackup(String json, String name) {
    try {
      String safe = (name == null || name.trim().isEmpty()) ? "masareef-backup.json" : name.trim();
      safe = safe.replaceAll("[^A-Za-z0-9._-]", "-");
      byte[] data = json.getBytes(StandardCharsets.UTF_8);

      if (Build.VERSION.SDK_INT >= 29) {
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.MediaColumns.DISPLAY_NAME, safe);
        cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
        cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        Uri uri = activity.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
        if (uri == null) return "مقدرتش أحفظ النسخة";
        OutputStream os = activity.getContentResolver().openOutputStream(uri);
        if (os == null) return "مقدرتش أحفظ النسخة";
        os.write(data);
        os.close();
        return "النسخة اتحفظت في مجلد التنزيلات";
      }

      File dir = activity.getExternalFilesDir(null);
      File f = new File(dir, safe);
      FileOutputStream fo = new FileOutputStream(f);
      fo.write(data);
      fo.close();
      return "النسخة اتحفظت في " + f.getAbsolutePath();
    } catch (Exception e) {
      return "مقدرتش أحفظ النسخة";
    }
  }
}
