package id.roroyanz.musemanager;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;

final class ThemeSettings {
    static final String MODE_SYSTEM = "system";
    static final String MODE_LIGHT = "light";
    static final String MODE_DARK = "dark";

    private static final String PREFS = "appearance";
    private static final String KEY_MODE = "mode";
    private static final String KEY_ACCENT = "accent";
    private static final String KEY_TEXT = "text_size";
    private static final String KEY_DENSITY = "density";

    static final String[] ACCENT_IDS = {"orange", "green", "blue", "brick"};
    static final String[] ACCENT_LABELS = {"Oranye bakar", "Hijau daun", "Biru tinta", "Merah bata"};
    private static final int[] ACCENTS = {
            Color.rgb(176, 62, 24),
            Color.rgb(38, 101, 52),
            Color.rgb(31, 78, 120),
            Color.rgb(154, 45, 42)
    };
    private static final int[] ACCENT_LINES_DARK = {
            Color.rgb(232, 120, 72),
            Color.rgb(110, 190, 130),
            Color.rgb(120, 180, 230),
            Color.rgb(235, 130, 120)
    };
    private static final int[] ACCENT_DARKS = {
            Color.rgb(138, 45, 16),
            Color.rgb(27, 77, 39),
            Color.rgb(22, 58, 92),
            Color.rgb(118, 33, 31)
    };

    private ThemeSettings() {}

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String mode(Context context) {
        return prefs(context).getString(KEY_MODE, MODE_SYSTEM);
    }

    static String accent(Context context) {
        return prefs(context).getString(KEY_ACCENT, ACCENT_IDS[0]);
    }

    static String textSize(Context context) {
        return prefs(context).getString(KEY_TEXT, "normal");
    }

    static String density(Context context) {
        return prefs(context).getString(KEY_DENSITY, "comfortable");
    }

    static void save(Context context, String key, String value) {
        prefs(context).edit().putString(key, value).apply();
    }

    static void saveMode(Context context, String value) { save(context, KEY_MODE, value); }
    static void saveAccent(Context context, String value) { save(context, KEY_ACCENT, value); }
    static void saveTextSize(Context context, String value) { save(context, KEY_TEXT, value); }
    static void saveDensity(Context context, String value) { save(context, KEY_DENSITY, value); }

    static boolean isDark(Context context) {
        String mode = mode(context);
        if (MODE_DARK.equals(mode)) return true;
        if (MODE_LIGHT.equals(mode)) return false;
        int night = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    static int accentColor(String id) {
        for (int i = 0; i < ACCENT_IDS.length; i++) {
            if (ACCENT_IDS[i].equals(id)) return ACCENTS[i];
        }
        return ACCENTS[0];
    }

    static boolean apply(Context context) {
        boolean dark = isDark(context);
        if (dark) {
            Ui.PAPER = Color.rgb(24, 23, 20);
            Ui.SURFACE = Color.rgb(34, 32, 28);
            Ui.INK = Color.rgb(244, 238, 226);
            Ui.MUTED = Color.rgb(198, 188, 170);
            Ui.LINE = Color.rgb(82, 75, 64);
        } else {
            Ui.PAPER = Color.rgb(246, 241, 231);
            Ui.SURFACE = Color.rgb(255, 252, 245);
            Ui.INK = Color.rgb(29, 27, 22);
            Ui.MUTED = Color.rgb(82, 76, 66);
            Ui.LINE = Color.rgb(216, 207, 190);
        }
        String accent = accent(context);
        Ui.ACCENT = accentColor(accent);
        Ui.ACCENT_DARK = ACCENT_DARKS[0];
        Ui.ACCENT_LINE = dark ? ACCENT_LINES_DARK[0] : Ui.ACCENT;
        for (int i = 0; i < ACCENT_IDS.length; i++) {
            if (ACCENT_IDS[i].equals(accent)) {
                Ui.ACCENT_DARK = ACCENT_DARKS[i];
                Ui.ACCENT_LINE = dark ? ACCENT_LINES_DARK[i] : Ui.ACCENT;
            }
        }
        String text = textSize(context);
        Ui.TEXT_SCALE = "small".equals(text) ? 0.92f : "large".equals(text) ? 1.12f : 1.0f;
        String density = density(context);
        Ui.DENSITY = "compact".equals(density) ? 0.85f : "roomy".equals(density) ? 1.15f : 1.0f;
        return dark;
    }

    static String signature(Context context) {
        return mode(context) + "|" + accent(context) + "|" + textSize(context) + "|" + density(context);
    }
}
