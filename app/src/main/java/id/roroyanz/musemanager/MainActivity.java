package id.roroyanz.musemanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.widget.Toast;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import java.util.UUID;

public class MainActivity extends Activity {
    private static final int REQUEST_CLEAR_PROFILE = 7001;
    private static final int REQUEST_PICK_AVATAR = 7002;
    private ProfileStore.Profile pendingAvatarProfile;
    private ProfileStore store;
    private List<ProfileStore.Profile> profiles;
    private LinearLayout list;
    private View empty;
    private TextView accountsTitle;
    private android.widget.Button addButton;
    private String pendingDeleteId;
    private Updater updater;
    private LinearLayout updatePanel;
    private TextView updateTitle;
    private TextView updateMessage;
    private ProgressBar updateProgress;
    private android.widget.Button updatePrimary;
    private android.widget.Button updateSecondary;
    private Updater.UpdateInfo pendingUpdate;
    private File downloadedUpdate;
    private String themeSignature;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean dark = ThemeSettings.apply(this);
        setTheme(dark ? R.style.AppTheme_Dark : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        store = new ProfileStore(this);
        profiles = store.load();
        setContentView(buildScreen());
        renderProfiles();
        themeSignature = ThemeSettings.signature(this);
        updater = new Updater(this, updateListener);
        updater.check();
    }

    private View buildScreen() {
        android.widget.FrameLayout frame = new android.widget.FrameLayout(this);
        frame.setBackgroundColor(Ui.PAPER);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.PAPER);
        frame.addView(scroll, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        // Padding bawah memberi ruang untuk bilah aksi tetap, jadi akun
        // terakhir tidak tertutup tombol Tambah profil.
        root.setPadding(Ui.space(this, 20), Ui.space(this, 24), Ui.space(this, 20), Ui.dp(this, 112));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Header ringan: identitas kecil di atas, judul besar di kertas.
        // Satu aksen saja, tanpa panel gelap besar yang mendominasi layar.
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView cat = new ImageView(this);
        cat.setImageResource(R.drawable.cat_mark);
        cat.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        cat.setBackground(Ui.box(this, Ui.HERO, android.graphics.Color.TRANSPARENT, 14));
        cat.setPadding(Ui.dp(this, 7), Ui.dp(this, 7), Ui.dp(this, 7), Ui.dp(this, 7));
        topRow.addView(cat, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        View topSpacer = new View(this);
        topRow.addView(topSpacer, new LinearLayout.LayoutParams(0, 1, 1));
        android.widget.ImageButton settings = Ui.iconButton(this, R.drawable.ic_settings,
                "Buka pengaturan tampilan", Ui.INK);
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        topRow.addView(settings, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        root.addView(topRow);

        TextView appTitle = Ui.text(this, "Muse Manager", 32, Ui.INK, true);
        appTitle.setPadding(0, Ui.dp(this, 18), 0, 0);
        root.addView(appTitle);
        TextView appSubtitle = Ui.text(this, "Pilih akun Muse yang akan dibuka.", 15, Ui.MUTED, false);
        appSubtitle.setPadding(0, Ui.dp(this, 6), 0, 0);
        root.addView(appSubtitle);

        LinearLayout trust = new LinearLayout(this);
        trust.setOrientation(LinearLayout.HORIZONTAL);
        trust.setGravity(Gravity.CENTER_VERTICAL);
        trust.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, 999));
        trust.setPadding(Ui.dp(this, 12), Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8));
        trust.addView(Ui.statusDot(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), Ui.dp(this, 8)));
        TextView trustText = Ui.text(this,
                "Masuk melalui halaman resmi Muse. Kata sandi tidak disimpan.",
                12, Ui.MUTED, false);
        trustText.setPadding(Ui.dp(this, 8), 0, 0, 0);
        trust.addView(trustText);
        LinearLayout.LayoutParams trustParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trustParams.topMargin = Ui.dp(this, 16);
        trustParams.bottomMargin = Ui.dp(this, 22);
        root.addView(trust, trustParams);
        Ui.animateIn(appTitle);
        root.addView(buildUpdatePanel());

        LinearLayout accountsHeader = new LinearLayout(this);
        accountsHeader.setOrientation(LinearLayout.HORIZONTAL);
        accountsHeader.setGravity(Gravity.CENTER_VERTICAL);
        accountsHeader.addView(Ui.eyebrow(this, "Akun"));
        View accountsSpacer = new View(this);
        accountsHeader.addView(accountsSpacer, new LinearLayout.LayoutParams(0, 1, 1));
        accountsTitle = Ui.text(this, profiles.size() + " dari 12", 12, Ui.MUTED, true);
        accountsTitle.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, 999));
        accountsTitle.setPadding(Ui.dp(this, 10), Ui.dp(this, 4), Ui.dp(this, 10), Ui.dp(this, 4));
        accountsHeader.addView(accountsTitle);
        LinearLayout.LayoutParams accountsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        accountsParams.bottomMargin = Ui.dp(this, 10);
        root.addView(accountsHeader, accountsParams);

        LinearLayout emptyBox = new LinearLayout(this);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setBackground(Ui.rowBackground(this));
        emptyBox.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16));
        emptyBox.addView(Ui.text(this, "Belum ada akun", 16, Ui.INK, true));
        TextView emptyDetail = Ui.text(this,
                "Ketuk Tambah profil, beri nama akun, lalu masuk melalui halaman resmi Muse.",
                14, Ui.MUTED, false);
        emptyDetail.setPadding(0, Ui.dp(this, 4), 0, 0);
        emptyBox.addView(emptyDetail);
        android.widget.Button emptyAction = Ui.button(this, "Tambah profil pertama", true);
        emptyAction.setOnClickListener(v -> showNameDialog(null));
        LinearLayout.LayoutParams emptyActionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        emptyActionParams.topMargin = Ui.dp(this, 14);
        emptyBox.addView(emptyAction, emptyActionParams);
        LinearLayout.LayoutParams emptyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        emptyParams.bottomMargin = Ui.dp(this, 10);
        emptyBox.setLayoutParams(emptyParams);
        empty = emptyBox;
        root.addView(empty);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        // Bilah aksi bawah tetap terlihat di daftar maupun grid akun.
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.VERTICAL);
        bottomBar.setBackgroundColor(android.graphics.Color.TRANSPARENT);

        LinearLayout bottomContent = new LinearLayout(this);
        bottomContent.setOrientation(LinearLayout.VERTICAL);
        bottomContent.setPadding(Ui.space(this, 20), Ui.dp(this, 12),
                Ui.space(this, 20), Ui.dp(this, 12));
        addButton = Ui.button(this, "+  Tambah profil", true);
        addButton.setElevation(Ui.dp(this, 6));
        addButton.setMinimumHeight(Ui.dp(this, 52));
        addButton.setContentDescription("Tambah profil akun Muse");
        bottomContent.addView(addButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bottomBar.addView(bottomContent, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addButton.setOnClickListener(v -> showNameDialog(null));

        android.widget.FrameLayout.LayoutParams bottomParams =
                new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bottomParams.gravity = Gravity.BOTTOM;
        frame.addView(bottomBar, bottomParams);

        // Jaga bilah tetap di atas navigation bar dan area gestur, sambil
        // menambah padding konten sebesar inset yang sama.
        frame.setOnApplyWindowInsetsListener((view, insets) -> {
            int bottomInset = insets.getSystemWindowInsetBottom();
            bottomContent.setPadding(Ui.space(this, 20), Ui.dp(this, 12),
                    Ui.space(this, 20), Ui.dp(this, 12) + bottomInset);
            root.setPadding(Ui.space(this, 20), Ui.space(this, 24),
                    Ui.space(this, 20), Ui.dp(this, 112) + bottomInset);
            return insets;
        });
        return frame;
    }


    private View buildUpdatePanel() {
        updatePanel = new LinearLayout(this);
        updatePanel.setOrientation(LinearLayout.VERTICAL);
        updatePanel.setBackground(Ui.box(this, Ui.ACCENT_SOFT, android.graphics.Color.TRANSPARENT,
                Math.max(Ui.RADIUS_ROW, 18)));
        updatePanel.setPadding(Ui.dp(this, 18), Ui.dp(this, 16), Ui.dp(this, 18), Ui.dp(this, 16));
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.bottomMargin = Ui.dp(this, 18);
        updatePanel.setLayoutParams(panelParams);
        // Panel hanya tampil saat ada aksi nyata untuk pengguna. Pemeriksaan
        // awal dan keadaan sudah terbaru tidak mengambil titik fokus akun.
        updatePanel.setVisibility(View.GONE);

        updateTitle = Ui.text(this, "Pembaruan aplikasi", 17, Ui.INK, true);
        updatePanel.addView(updateTitle);
        updateMessage = Ui.text(this, "Mengecek versi terbaru.", 14, Ui.MUTED, false);
        updateMessage.setPadding(0, Ui.dp(this, 5), 0, 0);
        updatePanel.addView(updateMessage);

        updateProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        updateProgress.setMax(100);
        updateProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.ACCENT_LINE));
        updateProgress.setVisibility(View.GONE);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 8));
        progressParams.topMargin = Ui.dp(this, 12);
        updatePanel.addView(updateProgress, progressParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = Ui.dp(this, 12);
        updatePanel.addView(actions, actionsParams);

        updateSecondary = Ui.button(this, "Nanti", false);
        updateSecondary.setVisibility(View.GONE);
        actions.addView(updateSecondary, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        updatePrimary = Ui.button(this, "Coba lagi", true);
        updatePrimary.setVisibility(View.GONE);
        LinearLayout.LayoutParams primaryParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        primaryParams.leftMargin = Ui.dp(this, 10);
        actions.addView(updatePrimary, primaryParams);
        return updatePanel;
    }

    private void showUpdatePanel() {
        if (updatePanel.getVisibility() != View.VISIBLE) {
            updatePanel.setVisibility(View.VISIBLE);
            Ui.animateIn(updatePanel);
        }
    }

    private final Updater.Listener updateListener = new Updater.Listener() {
        @Override public void onChecking() {
            // Pemeriksaan awal berjalan diam di latar. Panel hanya berubah
            // bila sudah tampil karena pengguna menekan Coba lagi.
            if (updatePanel.getVisibility() != View.VISIBLE) return;
            updateTitle.setText("Memeriksa pembaruan");
            updateMessage.setText("Memeriksa versi terbaru. Profil tetap bisa dibuka.");
            updateProgress.setVisibility(View.VISIBLE);
            updateProgress.setIndeterminate(true);
            updatePrimary.setVisibility(View.GONE);
            updateSecondary.setVisibility(View.GONE);
        }

        @Override public void onNoUpdate(String versionName) {
            updateProgress.setVisibility(View.GONE);
            updatePanel.setVisibility(View.GONE);
        }

        @Override public void onUpdateAvailable(Updater.UpdateInfo info) {
            pendingUpdate = info;
            downloadedUpdate = null;
            updateProgress.setVisibility(View.GONE);
            showUpdatePanel();
            updateTitle.setText("Pembaruan " + info.versionName + " tersedia");
            String size = info.apkSizeBytes > 0
                    ? " Ukuran APK " + formatBytes(info.apkSizeBytes) + "." : "";
            String notes = info.notes.isEmpty() ? "" : " " + info.notes;
            updateMessage.setText("Unduh dulu, lalu Android akan meminta izin instal." + size + notes);
            updatePrimary.setText("Unduh pembaruan");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.download(info));
            updateSecondary.setText("Nanti");
            updateSecondary.setVisibility(View.VISIBLE);
            updateSecondary.setOnClickListener(v -> updatePanel.setVisibility(View.GONE));
        }

        @Override public void onCheckError(String message) {
            updateProgress.setVisibility(View.GONE);
            showUpdatePanel();
            updateTitle.setText("Pemeriksaan pembaruan gagal");
            updateMessage.setText(message + " Profil tetap bisa dibuka.");
            updatePrimary.setText("Coba lagi");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.check());
            updateSecondary.setVisibility(View.GONE);
        }

        @Override public void onDownloadProgress(int percent) {
            showUpdatePanel();
            updateTitle.setText("Mengunduh pembaruan");
            updateMessage.setText("Mengunduh dan menyiapkan berkas. " + percent + "%");
            updateProgress.setVisibility(View.VISIBLE);
            updateProgress.setIndeterminate(false);
            updateProgress.setProgress(percent);
            updatePrimary.setVisibility(View.GONE);
            updateSecondary.setVisibility(View.GONE);
        }

        @Override public void onDownloadReady(Updater.UpdateInfo info, File apk) {
            pendingUpdate = info;
            downloadedUpdate = apk;
            updateProgress.setVisibility(View.GONE);
            showUpdatePanel();
            updateTitle.setText("Pembaruan siap dipasang");
            updateMessage.setText(updater.canInstall()
                    ? "SHA-256 cocok. Ketuk Pasang pembaruan, lalu konfirmasi di installer Android."
                    : "SHA-256 cocok. Android perlu izin instal dari Muse Manager dulu.");
            updatePrimary.setText(updater.canInstall() ? "Pasang pembaruan" : "Izinkan instal");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.openInstaller(apk));
            updateSecondary.setText("Nanti");
            updateSecondary.setVisibility(View.VISIBLE);
            updateSecondary.setOnClickListener(v -> updatePanel.setVisibility(View.GONE));
        }

        @Override public void onDownloadError(Updater.UpdateInfo info, String message) {
            updateProgress.setVisibility(View.GONE);
            showUpdatePanel();
            updateTitle.setText("Unduhan pembaruan gagal");
            updateMessage.setText(message + " Profil tetap bisa dibuka.");
            updatePrimary.setText("Unduh lagi");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.download(info));
            updateSecondary.setText("Nanti");
            updateSecondary.setVisibility(View.VISIBLE);
            updateSecondary.setOnClickListener(v -> updatePanel.setVisibility(View.GONE));
        }
    };

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.US, "%.0f KB", kb);
        return String.format(Locale.US, "%.1f MB", kb / 1024.0);
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        recreate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (themeSignature != null && !themeSignature.equals(ThemeSettings.signature(this))) {
            recreate();
            return;
        }
        // Foto profil bisa baru disinkronkan dari dalam akun, jadi daftar digambar ulang.
        if (list != null && profiles != null) renderProfiles();
        if (downloadedUpdate != null && pendingUpdate != null && updater != null) {
            updateListener.onDownloadReady(pendingUpdate, downloadedUpdate);
        }
    }

    @Override
    protected void onDestroy() {
        if (updater != null) updater.shutdown();
        super.onDestroy();
    }

    private void renderProfiles() {
        if (accountsTitle != null) {
            accountsTitle.setText(profiles.size() + " dari 12");
        }
        if (addButton != null) {
            boolean full = profiles.size() >= 12;
            addButton.setEnabled(!full);
            addButton.setText(full ? "Batas 12 profil tercapai" : "+  Tambah profil");
        }
        list.removeAllViews();
        empty.setVisibility(profiles.isEmpty() ? View.VISIBLE : View.GONE);
        if (Ui.PROFILE_GRID) {
            for (int i = 0; i < profiles.size(); i += 2) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rowParams.bottomMargin = Ui.dp(this, 10);
                row.setLayoutParams(rowParams);
                View first = profileCell(profiles.get(i));
                row.addView(first, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                if (i + 1 < profiles.size()) {
                    View second = profileCell(profiles.get(i + 1));
                    LinearLayout.LayoutParams secondParams = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                    secondParams.leftMargin = Ui.dp(this, 10);
                    row.addView(second, secondParams);
                } else {
                    View spacer = new View(this);
                    LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                    spacerParams.leftMargin = Ui.dp(this, 10);
                    row.addView(spacer, spacerParams);
                }
                list.addView(row);
            }
            return;
        }
        // Daftar berkelompok: satu permukaan, baris dipisah garis inset.
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.VERTICAL);
        if (!Ui.ROW_FLAT) {
            group.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, Math.max(Ui.RADIUS_ROW, 18)));
            group.setElevation(Ui.dp(this, 1));
        }
        for (int i = 0; i < profiles.size(); i++) {
            if (i > 0) group.addView(Ui.insetDivider(this, 84));
            group.addView(profileRow(profiles.get(i)));
        }
        list.addView(group);
    }

    private View profileCell(ProfileStore.Profile profile) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        cell.setBackground(Ui.rowBackground(this));
        cell.setPadding(Ui.space(this, 12), Ui.space(this, 16), Ui.space(this, 12), Ui.space(this, 12));
        cell.setMinimumHeight(Ui.dp(this, 132));
        cell.setClickable(true);
        cell.setFocusable(true);
        cell.setContentDescription("Buka profil " + profile.name);
        cell.setOnClickListener(v -> openProfile(profile));
        cell.addView(Ui.avatarView(this, profile.name, profile.slot, Ui.AVATAR_DP));
        TextView name = Ui.singleLine(Ui.text(this, profile.name, 17, Ui.INK, true));
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, Ui.dp(this, 10), 0, 0);
        cell.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (Ui.SHOW_STATUS) {
            TextView status = Ui.singleLine(Ui.text(this, AvatarStore.exists(this, profile.slot)
                    ? "Foto profil terpasang" : "Sesi terpisah", 12, Ui.MUTED, false));
            status.setGravity(Gravity.CENTER);
            cell.addView(status, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        android.widget.Button manage = Ui.button(this, "Atur profil", false);
        manage.setTextColor(Ui.ACCENT_LINE);
        manage.setBackground(Ui.stateBox(this, android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT, 999,
                Ui.blend(Ui.SURFACE, Ui.INK, 0.07f), Ui.ACCENT_LINE));
        manage.setElevation(0);
        manage.setContentDescription("Atur profil " + profile.name);
        manage.setOnClickListener(v -> showManageDialog(profile));
        LinearLayout.LayoutParams manageParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        manageParams.topMargin = Ui.dp(this, 12);
        cell.addView(manage, manageParams);
        return cell;
    }

    private View profileRow(ProfileStore.Profile profile) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.stateBox(this, android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT, Math.max(Ui.RADIUS_ROW, 18),
                Ui.blend(Ui.SURFACE, Ui.INK, 0.06f), Ui.ACCENT_LINE));
        row.setPadding(Ui.space(this, 16), Ui.space(this, 14), Ui.space(this, 8), Ui.space(this, 14));
        row.setMinimumHeight(Math.max(Ui.dp(this, 64), Ui.space(this, 72)));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription("Buka profil " + profile.name);
        row.setOnClickListener(v -> openProfile(profile));

        row.addView(Ui.avatarView(this, profile.name, profile.slot, Ui.AVATAR_DP));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 8), 0);
        labels.addView(Ui.singleLine(Ui.text(this, profile.name, 18, Ui.INK, true)));
        if (Ui.SHOW_STATUS) {
            LinearLayout statusRow = new LinearLayout(this);
            statusRow.setOrientation(LinearLayout.HORIZONTAL);
            statusRow.setGravity(Gravity.CENTER_VERTICAL);
            statusRow.setPadding(0, Ui.dp(this, 3), 0, 0);
            statusRow.addView(Ui.statusDot(this),
                    new LinearLayout.LayoutParams(Ui.dp(this, 7), Ui.dp(this, 7)));
            TextView statusText = Ui.singleLine(Ui.text(this, AvatarStore.exists(this, profile.slot)
                    ? "Sesi terpisah · Foto profil terpasang"
                    : "Sesi terpisah", 13, Ui.MUTED, false));
            statusText.setPadding(Ui.dp(this, 7), 0, 0, 0);
            statusRow.addView(statusText);
            labels.addView(statusRow);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView chevron = Ui.text(this, "›", 22, Ui.MUTED, false);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chevron.setPadding(Ui.dp(this, 2), 0, Ui.dp(this, 2), Ui.dp(this, 2));
        row.addView(chevron);

        android.widget.ImageButton manage = Ui.iconButton(this, R.drawable.ic_more,
                "Atur profil " + profile.name, Ui.MUTED);
        LinearLayout.LayoutParams manageParams = new LinearLayout.LayoutParams(
                Ui.dp(this, 48), Ui.dp(this, 48));
        manageParams.leftMargin = Ui.dp(this, 4);
        manage.setOnClickListener(v -> showManageDialog(profile));
        row.addView(manage, manageParams);
        return row;
    }

    private void openProfile(ProfileStore.Profile profile) {
        Intent intent = new Intent(this, SlotActivities.classForSlot(profile.slot));
        intent.putExtra(SlotActivity.EXTRA_PROFILE_NAME, profile.name);
        intent.putExtra(SlotActivity.EXTRA_PROFILE_ID, profile.id);
        intent.putExtra(SlotActivity.EXTRA_SLOT, profile.slot);
        startActivity(intent);
    }

    private void showNameDialog(ProfileStore.Profile existing) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), Ui.dp(this, 8));
        TextView detail = Ui.text(this, existing == null
                ? "Beri nama profil. Akun dapat dimasuki nanti melalui halaman Muse."
                : "Nama baru hanya mengubah label profil.", 15, Ui.MUTED, false);
        content.addView(detail);
        TextView label = Ui.text(this, "Nama profil", 14, Ui.INK, true);
        label.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 6));
        content.addView(label);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setHint("Misalnya, Akun kerja");
        input.setText(existing == null ? "" : existing.name);
        input.setSelectAllOnFocus(true);
        input.setTextColor(Ui.INK);
        input.setHintTextColor(Ui.MUTED);
        input.setTextSize(16 * Ui.TEXT_SCALE);
        input.setBackground(Ui.stateBox(this, Ui.SURFACE, Ui.LINE, Ui.RADIUS_BUTTON,
                Ui.SURFACE, Ui.ACCENT_LINE));
        input.setMinHeight(Ui.dp(this, 52));
        input.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        content.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Tambah profil" : "Ganti nama profil")
                .setView(content)
                .create();
        android.widget.Button save = Ui.button(this,
                existing == null ? "Tambah profil" : "Simpan nama", true);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveParams.topMargin = Ui.dp(this, 16);
        saveParams.bottomMargin = Ui.dp(this, 10);
        content.addView(save, saveParams);
        save.setOnClickListener(v -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Nama profil belum diisi.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (existing == null) {
                int slot = ProfileStore.firstFreeSlot(profiles);
                if (slot < 0) {
                    Toast.makeText(this, "Batas 12 profil tercapai. Hapus satu profil untuk menambah lagi.",
                            Toast.LENGTH_LONG).show();
                    return;
                }
                profiles.add(new ProfileStore.Profile(UUID.randomUUID().toString(), name, slot));
            } else {
                existing.name = name;
            }
            if (!store.save(profiles)) {
                Toast.makeText(this, "Profil gagal disimpan.", Toast.LENGTH_LONG).show();
            }
            dialog.dismiss();
            renderProfiles();
        });
        android.widget.Button cancel = Ui.button(this, "Batal", false);
        cancel.setOnClickListener(v -> dialog.dismiss());
        content.addView(cancel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
        input.requestFocus();
    }

    private void showManageDialog(ProfileStore.Profile profile) {
        List<String> items = new ArrayList<>();
        items.add("Ganti nama");
        items.add("Pilih foto dari galeri");
        if (AvatarStore.exists(this, profile.slot)) items.add("Hapus foto profil");
        items.add("Hapus profil");
        Ui.showActionDialog(this, profile.name,
                "Foto profil dapat disinkronkan dari dalam akun Muse atau dipilih dari galeri.",
                items, null, choice -> {
                    if ("Ganti nama".equals(choice)) showNameDialog(profile);
                    else if ("Pilih foto dari galeri".equals(choice)) pickAvatar(profile);
                    else if ("Hapus foto profil".equals(choice)) {
                        AvatarStore.delete(this, profile.slot);
                        renderProfiles();
                        Toast.makeText(this, "Foto profil " + profile.name + " dihapus.",
                                Toast.LENGTH_SHORT).show();
                    } else confirmDelete(profile);
                });
    }

    private void pickAvatar(ProfileStore.Profile profile) {
        pendingAvatarProfile = profile;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "Pilih foto profil"), REQUEST_PICK_AVATAR);
        } catch (Exception e) {
            pendingAvatarProfile = null;
            Toast.makeText(this, "Aplikasi pemilih gambar tidak ditemukan.", Toast.LENGTH_LONG).show();
        }
    }

    private void savePickedAvatar(Uri uri) {
        if (pendingAvatarProfile == null || uri == null) return;
        ProfileStore.Profile profile = pendingAvatarProfile;
        pendingAvatarProfile = null;
        new Thread(() -> {
            boolean ok = false;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    Bitmap bitmap = BitmapFactory.decodeStream(in);
                    ok = bitmap != null && AvatarStore.save(this, profile.slot, bitmap);
                }
            } catch (Exception ignored) {
            }
            boolean saved = ok;
            runOnUiThread(() -> {
                if (saved) {
                    renderProfiles();
                    Toast.makeText(this, "Foto profil " + profile.name + " disimpan.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Foto profil gagal dibaca. Coba gambar lain.", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private void confirmDelete(ProfileStore.Profile profile) {
        List<String> items = new ArrayList<>();
        items.add("Hapus profil");
        Ui.showActionDialog(this, "Hapus " + profile.name + "?",
                "Profil, foto profil, dan sesi masuk pada slot ini akan dihapus dari aplikasi.",
                items, null, choice -> {
                    pendingDeleteId = profile.id;
                    Intent intent = new Intent(this, SlotActivities.classForSlot(profile.slot));
                    intent.putExtra(SlotActivity.EXTRA_PROFILE_NAME, profile.name);
                    intent.putExtra(SlotActivity.EXTRA_PROFILE_ID, profile.id);
                    intent.putExtra(SlotActivity.EXTRA_SLOT, profile.slot);
                    intent.putExtra(SlotActivity.EXTRA_CLEAR_ONLY, true);
                    startActivityForResult(intent, REQUEST_CLEAR_PROFILE);
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_AVATAR) {
            if (resultCode == RESULT_OK && data != null) savePickedAvatar(data.getData());
            else pendingAvatarProfile = null;
            return;
        }
        if (requestCode != REQUEST_CLEAR_PROFILE) return;
        if (resultCode == RESULT_OK && pendingDeleteId != null) {
            for (ProfileStore.Profile p : profiles) {
                if (p.id.equals(pendingDeleteId)) AvatarStore.delete(this, p.slot);
            }
            profiles.removeIf(p -> p.id.equals(pendingDeleteId));
            store.save(profiles);
            renderProfiles();
            Toast.makeText(this, "Profil sudah dihapus.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Profil belum dihapus.", Toast.LENGTH_SHORT).show();
        }
        pendingDeleteId = null;
    }
}
