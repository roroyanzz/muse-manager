package id.roroyanz.musemanager;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

abstract class SlotActivity extends Activity {
    static final String EXTRA_PROFILE_NAME = "profile_name";
    static final String EXTRA_PROFILE_ID = "profile_id";
    static final String EXTRA_SLOT = "slot";
    static final String EXTRA_CLEAR_ONLY = "clear_only";
    private static final String START_URL = "https://muse.ai";
    private static final int REQUEST_FILE = 8001;
    private static final int REQUEST_MEDIA_PERMISSION = 8002;
    private static final int REQUEST_PICK_AVATAR = 8003;

    protected abstract int slotNumber();

    private WebView webView;
    private ProgressBar progress;
    private TextView loadingText;
    private LinearLayout errorBox;
    private ValueCallback<Uri[]> fileCallback;
    private PermissionRequest pendingPermission;
    private boolean clearOnly;
    private int slot;
    private String profileName;
    private LinearLayout avatarBox;
    private TextView avatarStatus;
    private String pendingSyncToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean dark = ThemeSettings.apply(this);
        setTheme(dark ? R.style.AppTheme_Dark : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        slot = getIntent().getIntExtra(EXTRA_SLOT, slotNumber());
        profileName = getIntent().getStringExtra(EXTRA_PROFILE_NAME);
        clearOnly = getIntent().getBooleanExtra(EXTRA_CLEAR_ONLY, false);

        // Harus sebelum WebView pertama dibuat di proses slot ini.
        WebView.setDataDirectorySuffix("slot_" + slot);

        webView = new WebView(this);
        configureWebView();

        if (clearOnly) {
            setContentView(clearingScreen());
            clearSlotData();
            return;
        }

        setContentView(browserScreen(getIntent().getStringExtra(EXTRA_PROFILE_NAME)));
        if (savedInstanceState != null && webView.restoreState(savedInstanceState) != null) {
            return;
        }
        webView.loadUrl(START_URL);
    }

    private View clearingScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Ui.PAPER);
        root.setPadding(Ui.dp(this, 24), Ui.dp(this, 24), Ui.dp(this, 24), Ui.dp(this, 24));
        ProgressBar bar = new ProgressBar(this);
        root.addView(bar);
        TextView text = Ui.text(this, "Menghapus sesi profil...", 16, Ui.INK, false);
        text.setGravity(Gravity.CENTER);
        text.setPadding(0, Ui.dp(this, 14), 0, 0);
        root.addView(text);
        return root;
    }

    private void clearSlotData() {
        AvatarStore.delete(this, slot);
        webView.clearCache(true);
        webView.clearHistory();
        webView.clearFormData();
        WebStorage.getInstance().deleteAllData();
        CookieManager cookies = CookieManager.getInstance();
        cookies.removeAllCookies(value -> {
            cookies.flush();
            setResult(RESULT_OK);
            finish();
        });
    }

    private View browserScreen(String profileName) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.PAPER);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        bar.setBackgroundColor(Ui.PAPER);

        android.widget.ImageButton profiles = Ui.iconButton(this, R.drawable.ic_back,
                "Kembali ke daftar profil", Ui.INK);
        profiles.setOnClickListener(v -> finish());
        bar.addView(profiles, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));

        avatarBox = new LinearLayout(this);
        avatarBox.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                Ui.dp(this, 44), Ui.dp(this, 48));
        avatarParams.leftMargin = Ui.dp(this, 4);
        bar.addView(avatarBox, avatarParams);
        refreshAvatarThumb();

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 8), 0, Ui.dp(this, 8), 0);
        TextView title = Ui.singleLine(Ui.text(this,
                profileName == null ? "Muse" : profileName, 17, Ui.INK, true));
        titles.addView(title);
        avatarStatus = Ui.singleLine(Ui.text(this, "", 12, Ui.MUTED, false));
        avatarStatus.setVisibility(Ui.SHOW_STATUS ? View.VISIBLE : View.GONE);
        titles.addView(avatarStatus);
        refreshAvatarStatus();
        bar.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        android.widget.ImageButton avatarButton = Ui.iconButton(this, R.drawable.ic_photo,
                "Atur foto profil akun ini", Ui.INK);
        avatarButton.setOnClickListener(v -> showAvatarDialog());
        LinearLayout.LayoutParams avatarButtonParams = new LinearLayout.LayoutParams(
                Ui.dp(this, 48), Ui.dp(this, 48));
        avatarButtonParams.rightMargin = Ui.dp(this, 8);
        bar.addView(avatarButton, avatarButtonParams);

        android.widget.ImageButton reload = Ui.iconButton(this, R.drawable.ic_reload,
                "Muat ulang halaman Muse", Ui.INK);
        reload.setOnClickListener(v -> {
            errorBox.setVisibility(View.GONE);
            webView.reload();
        });
        bar.addView(reload, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        root.addView(bar);
        View divider = new View(this);
        divider.setBackgroundColor(Ui.LINE);
        root.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.ACCENT_LINE));
        root.addView(progress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 3)));

        FrameLayout frame = new FrameLayout(this);
        frame.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        loadingText = Ui.text(this, "Memuat halaman Muse", 14, Ui.INK, false);
        loadingText.setGravity(Gravity.CENTER);
        loadingText.setBackground(Ui.box(this, Ui.HERO, android.graphics.Color.TRANSPARENT, 999));
        loadingText.setTextColor(Ui.HERO_TEXT);
        loadingText.setElevation(Ui.dp(this, 4));
        loadingText.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 10));
        FrameLayout.LayoutParams loadingParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        loadingParams.bottomMargin = Ui.dp(this, 18);
        frame.addView(loadingText, loadingParams);

        errorBox = new LinearLayout(this);
        errorBox.setOrientation(LinearLayout.VERTICAL);
        errorBox.setGravity(Gravity.CENTER);
        errorBox.setBackgroundColor(Ui.PAPER);
        errorBox.setPadding(Ui.dp(this, 24), Ui.dp(this, 24), Ui.dp(this, 24), Ui.dp(this, 24));
        errorBox.setVisibility(View.GONE);
        TextView errorTitle = Ui.text(this, "Halaman belum bisa dimuat", 20, Ui.INK, true);
        errorTitle.setGravity(Gravity.CENTER);
        errorBox.addView(errorTitle);
        TextView errorText = Ui.text(this,
                "Cek koneksi internet, lalu coba lagi. Sesi profil ini tidak diubah.",
                15, Ui.MUTED, false);
        errorText.setGravity(Gravity.CENTER);
        errorText.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 18));
        errorBox.addView(errorText);
        Button retry = Ui.button(this, "Coba lagi", true);
        retry.setOnClickListener(v -> {
            errorBox.setVisibility(View.GONE);
            if (webView.getUrl() == null) webView.loadUrl(START_URL);
            else webView.reload();
        });
        errorBox.addView(retry, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.addView(errorBox, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        root.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return root;
    }

    private void refreshAvatarThumb() {
        if (avatarBox == null) return;
        avatarBox.removeAllViews();
        avatarBox.addView(Ui.avatarView(this, profileName == null ? "Muse" : profileName, slot, 40));
        refreshAvatarStatus();
    }

    private void refreshAvatarStatus() {
        if (avatarStatus == null) return;
        avatarStatus.setText(AvatarStore.exists(this, slot)
                ? "Foto profil terpasang" : "Foto profil belum terpasang");
    }

    private void showAvatarDialog() {
        List<String> items = new ArrayList<>();
        items.add("Sinkronkan dari Muse");
        items.add("Pilih dari galeri");
        if (AvatarStore.exists(this, slot)) items.add("Hapus foto profil");
        Ui.showActionDialog(this,
                "Foto profil " + (profileName == null ? "akun ini" : profileName),
                "Sinkronkan foto dari akun Muse yang sedang login, atau pilih gambar dari galeri.",
                items, "Sinkronkan dari Muse", choice -> {
                    if ("Sinkronkan dari Muse".equals(choice)) syncAvatarFromPage();
                    else if ("Pilih dari galeri".equals(choice)) pickAvatarFromGallery();
                    else {
                        AvatarStore.delete(this, slot);
                        refreshAvatarThumb();
                        Toast.makeText(this, "Foto profil dihapus.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void pickAvatarFromGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "Pilih foto profil"), REQUEST_PICK_AVATAR);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Aplikasi pemilih gambar tidak ditemukan.", Toast.LENGTH_LONG).show();
        }
    }

    private boolean isMuseHost(String url) {
        if (url == null) return false;
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            return "https".equalsIgnoreCase(uri.getScheme()) && host != null
                    && (host.equals("muse.ai") || host.endsWith(".muse.ai"));
        } catch (Exception e) {
            return false;
        }
    }

    private void syncAvatarFromPage() {
        if (webView == null || !isMuseHost(webView.getUrl())) {
            Toast.makeText(this, "Buka halaman muse.ai dan masuk dulu, lalu sinkronkan foto profil.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        pendingSyncToken = UUID.randomUUID().toString();
        Toast.makeText(this, "Mencari foto profil akun di halaman Muse...", Toast.LENGTH_SHORT).show();
        webView.evaluateJavascript(avatarExtractionScript(pendingSyncToken), null);
    }

    /**
     * Skrip terbatas yang hanya jalan atas ketukan user. Mencari gambar
     * avatar akun yang sedang tampil: label avatar/profile/account,
     * ukuran kecil mendekati kotak, posisi header/sidebar. Logo dan
     * gambar besar di isi chat dihindari. Hasil dikirim ke bridge
     * Android bersama token sekali pakai.
     */
    private String avatarExtractionScript(String token) {
        return "(function(){"
                + "var TOKEN='" + token + "';"
                + "function send(kind,value){try{MuseManagerAvatar.onAvatar(TOKEN,kind,value||'');}catch(e){}}"
                + "function label(el){return ((el.alt||'')+' '+(el.getAttribute&&el.getAttribute('aria-label')||'')+' '"
                + "+(el.title||'')+' '+(el.className&&el.className.baseVal!==undefined?el.className.baseVal:el.className||'')+' '+(el.id||'')).toLowerCase();}"
                + "function inChrome(el){var n=el;for(var i=0;i<6&&n;i++){var t=(n.tagName||'').toLowerCase();"
                + "var r=n.getBoundingClientRect?n.getBoundingClientRect():null;"
                + "if(t==='header'||t==='nav'||t==='aside')return true;"
                + "if(r&&(r.top<90||r.left<90))return true;n=n.parentElement;}return false;}"
                + "var cands=[];"
                + "var imgs=document.querySelectorAll('img');"
                + "for(var i=0;i<imgs.length;i++){var img=imgs[i];var r=img.getBoundingClientRect();"
                + "var w=r.width,h=r.height;if(w<18||h<18||w>220||h>220)continue;"
                + "var ratio=w/h;if(ratio<0.6||ratio>1.7)continue;"
                + "var src=img.currentSrc||img.src||'';if(!src)continue;"
                + "var lab=label(img);var score=0;"
                + "if(/avatar|profile|account|user|photo|picture/.test(lab))score+=60;"
                + "if(/avatar|profile|account|user/.test(src.toLowerCase()))score+=35;"
                + "if(inChrome(img))score+=30;"
                + "if(w>=24&&w<=96&&h>=24&&h<=96)score+=20;"
                + "if(Math.abs(ratio-1)<0.15)score+=10;"
                + "if(/logo|wordmark|icon|sprite|emoji|sticker/.test(lab))score-=80;"
                + "if(/logo|wordmark|favicon/.test(src.toLowerCase()))score-=80;"
                + "cands.push({el:img,src:src,score:score});}"
                + "var els=document.querySelectorAll('header *,nav *,aside *');"
                + "for(var j=0;j<els.length;j++){var el=els[j];var st=getComputedStyle(el);"
                + "var bg=st.backgroundImage||'';var m=bg.match(/url\\([\"']?(https:[^\"')]+)[\"']?\\)/);"
                + "if(!m)continue;var rr=el.getBoundingClientRect();"
                + "if(rr.width<18||rr.height<18||rr.width>160||rr.height>160)continue;"
                + "var lab2=label(el);var sc=25;"
                + "if(/avatar|profile|account|user|photo/.test(lab2))sc+=60;"
                + "if(/logo|wordmark/.test(lab2)||/logo|wordmark/.test(m[1].toLowerCase()))sc-=80;"
                + "cands.push({el:null,src:m[1],score:sc});}"
                + "cands.sort(function(a,b){return b.score-a.score;});"
                + "if(!cands.length||cands[0].score<35){send('none','');return;}"
                + "var best=cands[0];"
                + "if(best.el){try{var c=document.createElement('canvas');"
                + "var nw=best.el.naturalWidth||0,nh=best.el.naturalHeight||0;"
                + "if(nw>=16&&nh>=16){var edge=Math.min(nw,nh,256);c.width=edge;c.height=edge;"
                + "var ctx=c.getContext('2d');var sx=(nw-Math.min(nw,nh))/2,sy=(nh-Math.min(nw,nh))/2;"
                + "ctx.drawImage(best.el,sx,sy,Math.min(nw,nh),Math.min(nw,nh),0,0,edge,edge);"
                + "send('data',c.toDataURL('image/png'));return;}}catch(e){}}"
                + "send('url',best.src);"
                + "})();";
    }

    /** Bridge hanya menerima hasil sinkron bertoken dari halaman muse.ai. */
    final class AvatarBridge {
        @JavascriptInterface
        public void onAvatar(String token, String kind, String value) {
            runOnUiThread(() -> handleAvatarResult(token, kind, value));
        }
    }

    private void handleAvatarResult(String token, String kind, String value) {
        if (pendingSyncToken == null || !pendingSyncToken.equals(token)) return;
        pendingSyncToken = null;
        if (webView == null || !isMuseHost(webView.getUrl())) {
            Toast.makeText(this, "Sinkronisasi dibatalkan karena halaman bukan muse.ai.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if ("none".equals(kind) || value == null || value.isEmpty()) {
            Toast.makeText(this, "Foto profil akun tidak ditemukan di halaman ini. "
                    + "Pastikan sudah masuk, buka halaman utama Muse, lalu coba lagi. "
                    + "Atau pilih foto dari galeri.", Toast.LENGTH_LONG).show();
            return;
        }
        new Thread(() -> {
            boolean ok = false;
            String error = "Foto profil gagal disimpan. Coba lagi atau pilih foto dari galeri.";
            try {
                if ("data".equals(kind)) {
                    ok = saveAvatarDataUrl(value);
                } else if ("url".equals(kind)) {
                    ok = downloadAndSaveAvatar(value);
                    if (!ok) error = "Foto profil gagal diunduh. Coba lagi atau pilih foto dari galeri.";
                }
            } catch (Exception ignored) {
            }
            boolean saved = ok;
            String message = saved
                    ? "Foto profil " + (profileName == null ? "akun ini" : profileName) + " tersinkron."
                    : error;
            runOnUiThread(() -> {
                if (saved) refreshAvatarThumb();
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    private boolean saveAvatarDataUrl(String dataUrl) {
        int comma = dataUrl.indexOf(',');
        if (comma < 0 || !dataUrl.startsWith("data:image/")) return false;
        String base64 = dataUrl.substring(comma + 1);
        if (base64.length() > 2_000_000) return false;
        byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
        return AvatarStore.saveBytes(this, slot, bytes);
    }

    private boolean downloadAndSaveAvatar(String urlValue) throws Exception {
        URL url = new URL(urlValue);
        if (!"https".equalsIgnoreCase(url.getProtocol())) return false;
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(15000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("Accept", "image/*");
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return false;
            String type = connection.getContentType();
            if (type != null && !type.toLowerCase().startsWith("image/")) return false;
            try (InputStream in = connection.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                    if (out.size() > 3_000_000) return false;
                }
                return AvatarStore.saveBytes(this, slot, out.toByteArray());
            }
        } finally {
            connection.disconnect();
        }
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }

        webView.addJavascriptInterface(new AvatarBridge(), "MuseManagerAvatar");

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) {
                    return false;
                }
                openExternal(uri);
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progress != null) progress.setVisibility(View.VISIBLE);
                if (loadingText != null) loadingText.setVisibility(View.VISIBLE);
                if (errorBox != null) errorBox.setVisibility(View.GONE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (progress != null) progress.setVisibility(View.GONE);
                if (loadingText != null) loadingText.setVisibility(View.GONE);
                CookieManager.getInstance().flush();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) showError();
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, android.net.http.SslError error) {
                handler.cancel();
                showError();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (progress != null) {
                    progress.setProgress(newProgress);
                    progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = params.createIntent();
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                try {
                    startActivityForResult(intent, REQUEST_FILE);
                } catch (ActivityNotFoundException e) {
                    fileCallback = null;
                    Toast.makeText(SlotActivity.this, "Aplikasi pemilih file tidak ditemukan.", Toast.LENGTH_LONG).show();
                    return false;
                }
                return true;
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                List<String> androidPermissions = new ArrayList<>();
                for (String resource : request.getResources()) {
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)
                            && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        androidPermissions.add(Manifest.permission.RECORD_AUDIO);
                    }
                    if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)
                            && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        androidPermissions.add(Manifest.permission.CAMERA);
                    }
                }
                if (androidPermissions.isEmpty()) {
                    request.grant(request.getResources());
                } else {
                    pendingPermission = request;
                    requestPermissions(androidPermissions.toArray(new String[0]), REQUEST_MEDIA_PERMISSION);
                }
            }
        });

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            try {
                openExternal(Uri.parse(url));
            } catch (Exception e) {
                Toast.makeText(this, "Unduhan belum bisa dibuka.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showError() {
        if (progress != null) progress.setVisibility(View.GONE);
        if (loadingText != null) loadingText.setVisibility(View.GONE);
        if (errorBox != null) errorBox.setVisibility(View.VISIBLE);
    }

    private void openExternal(Uri uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Tautan ini belum bisa dibuka di HP.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_AVATAR) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                Uri uri = data.getData();
                new Thread(() -> {
                    boolean ok = false;
                    try (InputStream in = getContentResolver().openInputStream(uri)) {
                        if (in != null) {
                            Bitmap bitmap = BitmapFactory.decodeStream(in);
                            ok = bitmap != null && AvatarStore.save(this, slot, bitmap);
                        }
                    } catch (Exception ignored) {
                    }
                    boolean saved = ok;
                    runOnUiThread(() -> {
                        if (saved) refreshAvatarThumb();
                        Toast.makeText(this, saved ? "Foto profil disimpan." : "Foto profil gagal dibaca. Coba gambar lain.",
                                Toast.LENGTH_LONG).show();
                    });
                }).start();
            }
            return;
        }
        if (requestCode != REQUEST_FILE || fileCallback == null) return;
        Uri[] result = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
        fileCallback.onReceiveValue(result);
        fileCallback = null;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_MEDIA_PERMISSION || pendingPermission == null) return;
        boolean granted = grantResults.length > 0;
        for (int result : grantResults) granted = granted && result == PackageManager.PERMISSION_GRANTED;
        if (granted) pendingPermission.grant(pendingPermission.getResources());
        else pendingPermission.deny();
        pendingPermission = null;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (!clearOnly && webView != null) webView.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (!clearOnly && webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        CookieManager.getInstance().flush();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onDestroy() {
        if (fileCallback != null) {
            fileCallback.onReceiveValue(null);
            fileCallback = null;
        }
        if (webView != null) {
            ViewGroup parent = (ViewGroup) webView.getParent();
            if (parent != null) parent.removeView(webView);
            webView.destroy();
        }
        super.onDestroy();
    }
}
