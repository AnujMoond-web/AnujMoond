package app.cascade.media;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.webkit.URLUtil;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.util.Locale;

@CapacitorPlugin(name = "Downloader")
public class DownloaderPlugin extends Plugin {

    @PluginMethod
    public void download(PluginCall call) {
        String url = call.getString("url");
        String fileName = call.getString("fileName");
        String folder = call.getString("folder", "cascade");
        if (url == null || url.isEmpty()) {
            call.reject("Missing download URL.");
            return;
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = URLUtil.guessFileName(url, null, "video/*");
        }
        fileName = sanitizeFileName(fileName);

        String lower = fileName.toLowerCase(Locale.US);
        String mimeType = lower.endsWith(".webm") ? "video/webm" : "video/mp4";

        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setMimeType(mimeType);
            request.setTitle(fileName);
            request.setDescription("Downloading from Cascade");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);

            Context context = getContext();
            if ("app".equals(folder)) {
                File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                request.setDestinationInExternalFilesDir(
                    context,
                    Environment.DIRECTORY_DOWNLOADS,
                    uniqueName(dir, fileName)
                );
            } else if ("downloads".equals(folder)) {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                request.setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    uniqueName(dir, fileName)
                );
            } else {
                File dir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "Cascade"
                );
                request.setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "Cascade/" + uniqueName(dir, fileName)
                );
            }

            DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            if (manager == null) {
                call.reject("Android DownloadManager is unavailable.");
                return;
            }
            long id = manager.enqueue(request);
            JSObject result = new JSObject();
            result.put("id", id);
            call.resolve(result);
        } catch (Exception error) {
            call.reject("Could not start the download: " + error.getMessage(), error);
        }
    }

    /** Keep user-supplied names from escaping the chosen folder. */
    private String sanitizeFileName(String raw) {
        String cleaned = raw.replaceAll("[\\\\/:*?\"<>|\\u0000-\\u001f]", "-").trim();
        if (cleaned.isEmpty()) return "video.mp4";
        return cleaned.length() > 120 ? cleaned.substring(0, 120) : cleaned;
    }

    /** DownloadManager fails on existing files, so pick the next free name. */
    private String uniqueName(File dir, String fileName) {
        if (dir == null || !new File(dir, fileName).exists()) return fileName;
        int dot = fileName.lastIndexOf('.');
        String stem = dot > 0 ? fileName.substring(0, dot) : fileName;
        String extension = dot > 0 ? fileName.substring(dot) : "";
        for (int index = 2; index < 1000; index += 1) {
            String candidate = stem + " (" + index + ")" + extension;
            if (!new File(dir, candidate).exists()) return candidate;
        }
        return stem + "-" + System.currentTimeMillis() + extension;
    }
}
