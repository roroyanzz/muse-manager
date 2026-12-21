package id.roroyanz.musemanager;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

public class SettingsActivity extends Activity {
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
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.text(this, "Pengaturan", 26, Ui.INK, true));
        titles.addView(Ui.text(this, "Tampilan tersimpan otomatis.", 15, Ui.MUTED, false));
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button back = Ui.button(this, "Kembali", false);
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48)));
        root.addView(header);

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

        addSection(root, "Bentuk PP", "PP akun di daftar profil dan header halaman Muse.");
        addChoice(root, "Lingkaran", "circle".equals(ThemeSettings.avatarShape(this)),
                () -> { ThemeSettings.saveAvatarShape(this, "circle"); recreate(); });
        addChoice(root, "Kotak membulat", "rounded".equals(ThemeSettings.avatarShape(this)),
                () -> { ThemeSettings.saveAvatarShape(this, "rounded"); recreate(); });

        addSection(root, "Ukuran PP", "Ukuran gambar profil di daftar akun.");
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

        addSection(root, "Contoh PP", "Begini PP tampil di daftar profil. PP asli disinkronkan dari dalam profil Muse.");
        LinearLayout sample = new LinearLayout(this);
        sample.setOrientation(LinearLayout.HORIZONTAL);
        sample.setGravity(Gravity.CENTER_VERTICAL);
        sample.setBackground(Ui.rowBackground(this));
        sample.setPadding(Ui.space(this, 14), Ui.space(this, 12), Ui.space(this, 14), Ui.space(this, 12));
        sample.addView(Ui.avatarView(this, "Joko", 0, Ui.AVATAR_DP));
        LinearLayout sampleLabels = new LinearLayout(this);
        sampleLabels.setOrientation(LinearLayout.VERTICAL);
        sampleLabels.setPadding(Ui.dp(this, 14), 0, 0, 0);
        sampleLabels.addView(Ui.text(this, "Joko", 19, Ui.INK, true));
        if (Ui.SHOW_STATUS) {
            sampleLabels.addView(Ui.text(this, "Ketuk untuk membuka. Sesi terpisah.", 13, Ui.MUTED, false));
        }
        sample.addView(sampleLabels);
        root.addView(sample);

        TextView previewTitle = Ui.text(this, "Contoh tombol", 17, Ui.INK, true);
        previewTitle.setPadding(0, Ui.space(this, 24), 0, Ui.space(this, 10));
        root.addView(previewTitle);
        Button preview = Ui.button(this, "Tambah profil", true);
        preview.setOnClickListener(v -> finish());
        root.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 52)));
        return scroll;
    }

    private void addSection(LinearLayout root, String title, String note) {
        TextView heading = Ui.text(this, title, 19, Ui.INK, true);
        heading.setPadding(0, Ui.space(this, 26), 0, Ui.space(this, 4));
        root.addView(heading);
        TextView detail = Ui.text(this, note, 14, Ui.MUTED, false);
        detail.setPadding(0, 0, 0, Ui.space(this, 10));
        root.addView(detail);
    }

    private void addChoice(LinearLayout root, String label, boolean selected, Runnable action) {
        LinearLayout row = choiceRow(selected);
        RadioButton radio = new RadioButton(this);
        radio.setChecked(selected);
        radio.setContentDescription(label + (selected ? ", dipilih" : ""));
        radio.setOnClickListener(v -> action.run());
        row.addView(radio, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        TextView text = Ui.text(this, label, 17, Ui.INK, selected);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (selected) row.addView(Ui.text(this, "Dipilih", 13, Ui.MUTED, true));
        row.setOnClickListener(v -> action.run());
        root.addView(row);
    }

    private void addAccentChoice(LinearLayout root, String label, int color,
                                 boolean selected, Runnable action) {
        LinearLayout row = choiceRow(selected);
        View swatch = new View(this);
        swatch.setBackground(Ui.box(this, color, Color.TRANSPARENT, 4));
        swatch.setContentDescription("Contoh warna " + label);
        LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48));
        swatchParams.rightMargin = Ui.dp(this, 12);
        row.addView(swatch, swatchParams);
        TextView text = Ui.text(this, label, 17, Ui.INK, selected);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        RadioButton radio = new RadioButton(this);
        radio.setChecked(selected);
        radio.setContentDescription(label + (selected ? ", dipilih" : ""));
        radio.setOnClickListener(v -> action.run());
        row.addView(radio, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        row.setOnClickListener(v -> action.run());
        root.addView(row);
    }

    private LinearLayout choiceRow(boolean selected) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.ROW_FLAT && !selected
                ? Ui.box(this, Ui.PAPER, Color.TRANSPARENT, Ui.RADIUS_ROW)
                : Ui.box(this, Ui.SURFACE, selected ? Ui.ACCENT_LINE : Ui.LINE, Ui.RADIUS_ROW));
        row.setPadding(Ui.space(this, 12), Ui.space(this, 8), Ui.space(this, 12), Ui.space(this, 8));
        row.setMinimumHeight(Ui.dp(this, 64));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = Ui.space(this, 8);
        row.setLayoutParams(params);
        return row;
    }
}
