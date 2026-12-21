package id.roroyanz.musemanager;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private LinearLayout currentGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean dark = ThemeSettings.apply(this);
        setTheme(dark ? R.style.AppTheme_Dark : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(buildScreen());
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        recreate();
    }

    private View buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.PAPER);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.space(this, 20), Ui.space(this, 24), Ui.space(this, 20), Ui.space(this, 28));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageButton back = Ui.iconButton(this, R.drawable.ic_back,
                "Kembali ke daftar akun", Ui.INK);
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 12), 0, 0, 0);
        titles.addView(Ui.singleLine(Ui.text(this, "Pengaturan", 24, Ui.INK, true)));
        titles.addView(Ui.singleLine(Ui.text(this, "Tampilan tersimpan otomatis", 14, Ui.MUTED, false)));
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(header);
        Ui.animateIn(header);

        addSection(root, "Mode tampilan", "Ikuti sistem memakai mode terang atau gelap dari HP.");
        addChoice(root, "Ikuti sistem", ThemeSettings.MODE_SYSTEM.equals(ThemeSettings.mode(this)),
                () -> { ThemeSettings.saveMode(this, ThemeSettings.MODE_SYSTEM); recreate(); });
        addChoice(root, "Terang", ThemeSettings.MODE_LIGHT.equals(ThemeSettings.mode(this)),
                () -> { ThemeSettings.saveMode(this, ThemeSettings.MODE_LIGHT); recreate(); });
        addChoice(root, "Gelap", ThemeSettings.MODE_DARK.equals(ThemeSettings.mode(this)),
                () -> { ThemeSettings.saveMode(this, ThemeSettings.MODE_DARK); recreate(); });

        addSection(root, "Warna aksen", "Aksen dipakai untuk tombol utama dan status muat.");
        for (int i = 0; i < ThemeSettings.ACCENT_IDS.length; i++) {
            String id = ThemeSettings.ACCENT_IDS[i];
            addAccentChoice(root, ThemeSettings.ACCENT_LABELS[i], ThemeSettings.accentColor(id),
                    id.equals(ThemeSettings.accent(this)),
                    () -> { ThemeSettings.saveAccent(this, id); recreate(); });
        }

        addSection(root, "Ukuran teks", "Mengubah teks aplikasi manager, bukan isi halaman Muse.");
        addChoice(root, "Kecil", "small".equals(ThemeSettings.textSize(this)),
                () -> { ThemeSettings.saveTextSize(this, "small"); recreate(); });
        addChoice(root, "Normal", "normal".equals(ThemeSettings.textSize(this)),
                () -> { ThemeSettings.saveTextSize(this, "normal"); recreate(); });
        addChoice(root, "Besar", "large".equals(ThemeSettings.textSize(this)),
                () -> { ThemeSettings.saveTextSize(this, "large"); recreate(); });

        addSection(root, "Kepadatan tampilan", "Mengatur jarak antar elemen. Tombol tetap minimal 48dp.");
        addChoice(root, "Rapat", "compact".equals(ThemeSettings.density(this)),
                () -> { ThemeSettings.saveDensity(this, "compact"); recreate(); });
        addChoice(root, "Nyaman", "comfortable".equals(ThemeSettings.density(this)),
                () -> { ThemeSettings.saveDensity(this, "comfortable"); recreate(); });
        addChoice(root, "Lega", "roomy".equals(ThemeSettings.density(this)),
                () -> { ThemeSettings.saveDensity(this, "roomy"); recreate(); });

        addSection(root, "Tata letak profil", "Daftar baris penuh atau grid dua kolom di layar utama.");
        addChoice(root, "Daftar", "list".equals(ThemeSettings.profileLayout(this)),
                () -> { ThemeSettings.saveProfileLayout(this, "list"); recreate(); });
        addChoice(root, "Grid dua kolom", "grid".equals(ThemeSettings.profileLayout(this)),
                () -> { ThemeSettings.saveProfileLayout(this, "grid"); recreate(); });

        addSection(root, "Bentuk foto profil", "Foto akun pada daftar profil dan header halaman Muse.");
        addChoice(root, "Lingkaran", "circle".equals(ThemeSettings.avatarShape(this)),
                () -> { ThemeSettings.saveAvatarShape(this, "circle"); recreate(); });
        addChoice(root, "Kotak membulat", "rounded".equals(ThemeSettings.avatarShape(this)),
                () -> { ThemeSettings.saveAvatarShape(this, "rounded"); recreate(); });

        addSection(root, "Ukuran foto profil", "Ukuran foto pada daftar akun.");
        addChoice(root, "Kecil", "small".equals(ThemeSettings.avatarSize(this)),
                () -> { ThemeSettings.saveAvatarSize(this, "small"); recreate(); });
        addChoice(root, "Normal", "normal".equals(ThemeSettings.avatarSize(this)),
                () -> { ThemeSettings.saveAvatarSize(this, "normal"); recreate(); });
        addChoice(root, "Besar", "large".equals(ThemeSettings.avatarSize(this)),
                () -> { ThemeSettings.saveAvatarSize(this, "large"); recreate(); });

        addSection(root, "Label status sesi", "Teks kecil di bawah nama profil, misalnya sesi terpisah.");
        addChoice(root, "Tampilkan", ThemeSettings.showStatus(this),
                () -> { ThemeSettings.saveShowStatus(this, true); recreate(); });
        addChoice(root, "Sembunyikan", !ThemeSettings.showStatus(this),
                () -> { ThemeSettings.saveShowStatus(this, false); recreate(); });

        addSection(root, "Gaya baris", "Berbingkai memakai garis tepi, datar tanpa bingkai.");
        addChoice(root, "Berbingkai", "framed".equals(ThemeSettings.rowStyle(this)),
                () -> { ThemeSettings.saveRowStyle(this, "framed"); recreate(); });
        addChoice(root, "Datar", "flat".equals(ThemeSettings.rowStyle(this)),
                () -> { ThemeSettings.saveRowStyle(this, "flat"); recreate(); });

        addSection(root, "Sudut tampilan", "Radius sudut baris, panel, dan tombol.");
        addChoice(root, "Tajam", "sharp".equals(ThemeSettings.cornerRadius(this)),
                () -> { ThemeSettings.saveCornerRadius(this, "sharp"); recreate(); });
        addChoice(root, "Lembut", "soft".equals(ThemeSettings.cornerRadius(this)),
                () -> { ThemeSettings.saveCornerRadius(this, "soft"); recreate(); });
        addChoice(root, "Membulat", "round".equals(ThemeSettings.cornerRadius(this)),
                () -> { ThemeSettings.saveCornerRadius(this, "round"); recreate(); });

        addSection(root, "Gerak", "Animasi transisi daftar profil dan panel.");
        addChoice(root, "Animasi hidup", "on".equals(ThemeSettings.motion(this)),
                () -> { ThemeSettings.saveMotion(this, "on"); recreate(); });
        addChoice(root, "Kurangi gerak", "reduced".equals(ThemeSettings.motion(this)),
                () -> { ThemeSettings.saveMotion(this, "reduced"); recreate(); });

        addSection(root, "Pratinjau profil", "Tampilan akun pada daftar profil. Foto asli disinkronkan dari dalam akun Muse.");
        LinearLayout sample = new LinearLayout(this);
        sample.setOrientation(LinearLayout.HORIZONTAL);
        sample.setGravity(Gravity.CENTER_VERTICAL);
        sample.setPadding(0, Ui.space(this, 6), 0, Ui.space(this, 6));
        sample.addView(Ui.avatarView(this, "Joko", 0, Ui.AVATAR_DP));
        LinearLayout sampleLabels = new LinearLayout(this);
        sampleLabels.setOrientation(LinearLayout.VERTICAL);
        sampleLabels.setPadding(Ui.dp(this, 14), 0, 0, 0);
        sampleLabels.addView(Ui.singleLine(Ui.text(this, "Joko", 18, Ui.INK, true)));
        if (Ui.SHOW_STATUS) {
            sampleLabels.addView(Ui.singleLine(Ui.text(this, "Sesi terpisah", 13, Ui.MUTED, false)));
        }
        sample.addView(sampleLabels, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        currentGroup.addView(sample);

        TextView previewTitle = Ui.text(this, "Contoh tombol utama", 15, Ui.INK, true);
        previewTitle.setPadding(0, Ui.space(this, 18), 0, Ui.space(this, 10));
        currentGroup.addView(previewTitle);
        Button preview = Ui.button(this, "Kembali ke daftar akun", true);
        preview.setOnClickListener(v -> finish());
        currentGroup.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void addSection(LinearLayout root, String title, String note) {
        currentGroup = new LinearLayout(this);
        currentGroup.setOrientation(LinearLayout.VERTICAL);
        currentGroup.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, Math.max(Ui.RADIUS_ROW, 12)));
        currentGroup.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        LinearLayout.LayoutParams groupParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        groupParams.topMargin = Ui.space(this, 14);
        currentGroup.setLayoutParams(groupParams);
        TextView heading = Ui.text(this, title, 17, Ui.INK, true);
        currentGroup.addView(heading);
        TextView detail = Ui.text(this, note, 13, Ui.MUTED, false);
        detail.setPadding(0, Ui.dp(this, 3), 0, Ui.space(this, 10));
        currentGroup.addView(detail);
        root.addView(currentGroup);
    }

    /**
     * Pilihan tampil sebagai baris datar di dalam panel grup, dipisah garis
     * tipis. Satu lapis wadah saja, bukan kotak di dalam kotak. Pilihan
     * aktif ditandai radio berwarna aksen dan teks tebal.
     */
    private void addChoice(LinearLayout root, String label, boolean selected, Runnable action) {
        LinearLayout row = choiceRow(label, selected, action);
        row.addView(choiceRadio(selected),
                new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        row.addView(choiceText(label, selected), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        addChoiceRow(row);
    }

    private void addAccentChoice(LinearLayout root, String label, int color,
                                 boolean selected, Runnable action) {
        LinearLayout row = choiceRow(label, selected, action);
        View swatch = new View(this);
        swatch.setBackground(Ui.box(this, color, Color.TRANSPARENT, 14));
        swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams swatchParams =
                new LinearLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 28));
        swatchParams.leftMargin = Ui.dp(this, 10);
        swatchParams.rightMargin = Ui.dp(this, 14);
        row.addView(swatch, swatchParams);
        row.addView(choiceText(label, selected), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(choiceRadio(selected),
                new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        addChoiceRow(row);
    }

    private RadioButton choiceRadio(boolean selected) {
        RadioButton radio = new RadioButton(this);
        radio.setChecked(selected);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        radio.setButtonTintList(android.content.res.ColorStateList.valueOf(Ui.ACCENT_LINE));
        return radio;
    }

    private TextView choiceText(String label, boolean selected) {
        TextView text = Ui.text(this, label, 16, Ui.INK, selected);
        text.setMaxLines(2);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        text.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return text;
    }

    private LinearLayout choiceRow(String label, boolean selected, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.stateBox(this, Color.TRANSPARENT, Color.TRANSPARENT,
                Ui.RADIUS_ROW, Ui.blend(Ui.SURFACE, Ui.INK, 0.07f), Ui.ACCENT_LINE));
        row.setPadding(Ui.space(this, 4), Ui.space(this, 4), Ui.space(this, 4), Ui.space(this, 4));
        row.setMinimumHeight(Ui.dp(this, 56));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(label + (selected ? ", dipilih" : ""));
        row.setOnClickListener(v -> action.run());
        return row;
    }

    private void addChoiceRow(LinearLayout row) {
        currentGroup.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View divider = new View(this);
        divider.setBackgroundColor(Ui.LINE);
        divider.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        currentGroup.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));
    }
}
