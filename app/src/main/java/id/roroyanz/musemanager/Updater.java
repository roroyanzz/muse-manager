package id.roroyanz.musemanager;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Base64;
import android.util.Base64InputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

final class Updater {
    static final String MANIFEST_URL =
            "https://raw.githubusercontent.com/roroyanzz/muse-manager/main/update.json";
    private static final String ALLOWED_APK_PREFIX =
            "https://raw.githubusercontent.com/roroyanzz/muse-manager/";
    private static final int MAX_MANIFEST_BYTES = 64 * 1024;
    private static final long MAX_APK_BYTES = 64L * 1024L * 1024L;

    interface Listener {
        void onChecking();
        void onNoUpdate(String versionName);
        void onUpdateAvailable(UpdateInfo info);
        void onCheckError(String message);
        void onDownloadProgress(int percent);
        void onDownloadReady(UpdateInfo info, File apk);
        void onDownloadError(UpdateInfo info, String message);
    }

    static final class UpdateInfo {
        final int versionCode;
        final String versionName;
        final String apkBase64Url;
        final String sha256;
        final String notes;
        final long apkSizeBytes;

        UpdateInfo(int versionCode, String versionName, String apkBase64Url,
                   String sha256, String notes, long apkSizeBytes) {
            this.versionCode = versionCode;
            this.versionName = versionName;
            this.apkBase64Url = apkBase64Url;
            this.sha256 = sha256;
            this.notes = notes;
            this.apkSizeBytes = apkSizeBytes;
        }
    }

    private final Activity activity;
    private final Listener listener;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean busy;

    Updater(Activity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
    }

    void check() {
        if (busy) return;
        busy = true;
        listener.onChecking();
        executor.execute(() -> {
            try {
                JSONObject json = new JSONObject(readText(MANIFEST_URL, MAX_MANIFEST_BYTES));
                UpdateInfo info = parse(json);
                long currentCode = currentVersionCode();
                if (info.versionCode > currentCode) {
                    post(() -> listener.onUpdateAvailable(info));
                } else {
                    String currentName = currentVersionName();
                    post(() -> listener.onNoUpdate(currentName));
                }
            } catch (Exception e) {
                post(() -> listener.onCheckError(friendly(e)));
            } finally {
                busy = false;
            }
        });
    }

    void download(UpdateInfo info) {
        if (busy) return;
        busy = true;
        listener.onDownloadProgress(0);
        executor.execute(() -> {
            File output = null;
            try {
                File dir = new File(activity.getCacheDir(), "updates");
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new IOException("Folder update tidak bisa dibuat.");
                }
                output = new File(dir, "muse-multi-manager-" + safe(info.versionName) + ".apk");
                File partial = new File(dir, output.getName() + ".part");
                String digest = downloadBase64(info, partial);
                if (!digest.equalsIgnoreCase(info.sha256)) {
                    partial.delete();
                    throw new IOException("SHA-256 tidak cocok. File update dibuang.");
                }
                verifyPackage(info, partial);
                if (output.exists() && !output.delete()) {
                    throw new IOException("File update lama tidak bisa diganti.");
                }
                if (!partial.renameTo(output)) {
                    throw new IOException("File update tidak bisa disiapkan.");
                }
                File ready = output;
                post(() -> listener.onDownloadReady(info, ready));
            } catch (Exception e) {
                post(() -> listener.onDownloadError(info, friendly(e)));
            } finally {
                busy = false;
            }
        });
    }

    void openInstaller(File apk) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(settings);
            return;
        }
        Uri uri = new Uri.Builder()
                .scheme("content")
                .authority(activity.getPackageName() + ".updatefiles")
                .appendPath(apk.getName())
                .build();
        Intent install = new Intent(Intent.ACTION_VIEW);
        install.setDataAndType(uri, "application/vnd.android.package-archive");
        install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        activity.startActivity(install);
    }

    boolean canInstall() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                || activity.getPackageManager().canRequestPackageInstalls();
    }

    void shutdown() {
        executor.shutdownNow();
    }

    private UpdateInfo parse(JSONObject json) throws Exception {
        int versionCode = json.getInt("versionCode");
        String versionName = json.getString("versionName").trim();
        String apkUrl = json.getString("apkBase64Url").trim();
        String sha256 = json.getString("sha256").trim().toLowerCase(Locale.US);
        String notes = json.optString("notes", "").trim();
        long size = json.optLong("apkSizeBytes", 0);
        if (versionCode <= 0 || versionName.isEmpty()) {
            throw new IOException("Manifest update tidak valid.");
        }
        if (!apkUrl.startsWith(ALLOWED_APK_PREFIX) || !apkUrl.endsWith(".apk.b64")) {
            throw new IOException("Alamat file update tidak diizinkan.");
        }
        if (!sha256.matches("[0-9a-f]{64}")) {
            throw new IOException("SHA-256 di manifest tidak valid.");
        }
        if (size < 0 || size > MAX_APK_BYTES) {
            throw new IOException("Ukuran update di manifest tidak valid.");
        }
        return new UpdateInfo(versionCode, versionName, apkUrl, sha256, notes, size);
    }

    private String downloadBase64(UpdateInfo info, File partial) throws Exception {
        HttpURLConnection connection = open(info.apkBase64Url);
        try {
            long encodedLength = connection.getContentLengthLong();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            long decoded = 0;
            long encodedRead = 0;
            int lastPercent = -1;
            try (InputStream raw = connection.getInputStream();
                 CountingInputStream counting = new CountingInputStream(raw);
                 Base64InputStream decodedStream = new Base64InputStream(counting, Base64.DEFAULT);
                 FileOutputStream out = new FileOutputStream(partial)) {
                byte[] buffer = new byte[16 * 1024];
                int read;
                while ((read = decodedStream.read(buffer)) != -1) {
                    decoded += read;
                    if (decoded > MAX_APK_BYTES) {
                        throw new IOException("File update terlalu besar.");
                    }
                    out.write(buffer, 0, read);
                    digest.update(buffer, 0, read);
                    encodedRead = counting.count;
                    if (encodedLength > 0) {
                        int percent = (int) Math.min(99, encodedRead * 100 / encodedLength);
                        if (percent != lastPercent) {
                            lastPercent = percent;
                            int shown = percent;
                            post(() -> listener.onDownloadProgress(shown));
                        }
                    }
                }
            }
            if (info.apkSizeBytes > 0 && decoded != info.apkSizeBytes) {
                throw new IOException("Ukuran file update tidak cocok.");
            }
            post(() -> listener.onDownloadProgress(100));
            return hex(digest.digest());
        } finally {
            connection.disconnect();
        }
    }

    private void verifyPackage(UpdateInfo info, File apk) throws Exception {
        PackageInfo archive = activity.getPackageManager()
                .getPackageArchiveInfo(apk.getAbsolutePath(), 0);
        if (archive == null || !activity.getPackageName().equals(archive.packageName)) {
            throw new IOException("File update bukan Muse Manager.");
        }
        long archiveCode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                ? archive.getLongVersionCode() : archive.versionCode;
        if (archiveCode != info.versionCode || archiveCode <= currentVersionCode()) {
            throw new IOException("Versi file update tidak cocok dengan manifest.");
        }
    }

    private String readText(String address, int maxBytes) throws Exception {
        HttpURLConnection connection = open(address);
        try (InputStream input = connection.getInputStream();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
            StringBuilder text = new StringBuilder();
            char[] buffer = new char[4096];
            int read;
            int total = 0;
            while ((read = reader.read(buffer)) != -1) {
                total += read;
                if (total > maxBytes) throw new IOException("Manifest update terlalu besar.");
                text.append(buffer, 0, read);
            }
            return text.toString();
        } finally {
            connection.disconnect();
        }
    }

    private HttpURLConnection open(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(cacheBusted(address)).openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(30000);
        connection.setUseCaches(false);
        connection.setRequestProperty("Cache-Control", "no-cache, no-store, max-age=0");
        connection.setRequestProperty("Pragma", "no-cache");
        connection.setRequestProperty("User-Agent", "MuseManager/" + currentVersionName());
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            connection.disconnect();
            throw new IOException("Server update menjawab HTTP " + status + ".");
        }
        return connection;
    }

    private static String cacheBusted(String address) {
        String separator = address.contains("?") ? "&" : "?";
        return address + separator + "cacheBust=" + System.currentTimeMillis()
                + "-" + System.nanoTime();
    }

    private long currentVersionCode() throws PackageManager.NameNotFoundException {
        PackageInfo info = activity.getPackageManager()
                .getPackageInfo(activity.getPackageName(), 0);
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                ? info.getLongVersionCode() : info.versionCode;
    }

    private String currentVersionName() {
        try {
            String name = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0).versionName;
            return name == null ? "" : name;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    private void post(Runnable runnable) {
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) runnable.run();
        });
    }

    private static String friendly(Exception e) {
        String message = e.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return "Koneksi update gagal. Cek internet lalu coba lagi.";
        }
        return message;
    }

    private static String safe(String value) {
        return value.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) out.append(String.format(Locale.US, "%02x", b));
        return out.toString();
    }

    private static final class CountingInputStream extends InputStream {
        private final InputStream delegate;
        long count;

        CountingInputStream(InputStream delegate) {
            this.delegate = delegate;
        }

        @Override public int read() throws IOException {
            int value = delegate.read();
            if (value != -1) count++;
            return value;
        }

        @Override public int read(byte[] buffer, int offset, int length) throws IOException {
            int read = delegate.read(buffer, offset, length);
            if (read > 0) count += read;
            return read;
        }

        @Override public void close() throws IOException {
            delegate.close();
        }
    }
}
