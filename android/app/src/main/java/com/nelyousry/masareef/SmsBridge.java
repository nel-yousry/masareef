package com.nelyousry.masareef;

import android.content.ContentValues;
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
import java.util.List;

/**
 * الجسر بين الواجهة وأندرويد.
 * قراءة الرسائل مقصورة على مرسلين البنوك اللي المستخدم محدّدهم:
 * الاستعلام نفسه بيتبني عليهم بس، فمفيش رسالة من أي مرسل تاني بتتقرا.
 */
public class SmsBridge {

  private static final int MAX_ROWS = 400;
  private final MainActivity activity;

  SmsBridge(MainActivity a) {
    this.activity = a;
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

  /** رسائل الوارد من المرسلين المحددين بس. */
  @JavascriptInterface
  public String fetchMessages(String sendersJson, long since) {
    if (!activity.hasSmsPermission()) return "[]";
    try {
      JSONArray senders = new JSONArray(sendersJson == null ? "[]" : sendersJson);
      List<String> tokens = new ArrayList<>();
      for (int i = 0; i < senders.length(); i++) {
        String t = senders.optString(i, "").trim();
        if (!t.isEmpty() && !tokens.contains(t)) tokens.add(t);
      }
      if (tokens.isEmpty()) return "[]";

      StringBuilder sel = new StringBuilder("(");
      List<String> args = new ArrayList<>();
      for (int i = 0; i < tokens.size(); i++) {
        if (i > 0) sel.append(" OR ");
        sel.append("address LIKE ?");
        args.add("%" + tokens.get(i) + "%");
      }
      sel.append(")");
      if (since > 0) {
        sel.append(" AND date >= ?");
        args.add(String.valueOf(since));
      }

      JSONArray out = new JSONArray();
      Cursor c = activity.getContentResolver().query(
          Uri.parse("content://sms/inbox"),
          new String[]{ "_id", "address", "body", "date" },
          sel.toString(),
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
