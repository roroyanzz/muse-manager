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
    private static final String KEY_LAYOUT = "profile_layout";
    private static final String KEY_AVATAR_SHAPE = "avatar_shape";
    private static final String KEY_AVATAR_SIZE = "avatar_size";
    private static final String KEY_SHOW_STATUS = "show_status";
    private static final String KEY_ROW_STYLE = "row_style";
    private static final String KEY_MOTION = "motion";
    private static final String KEY_RADIUS = "corner_radius";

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

    /** "list" baris penuh, "grid" dua kolom. */
    static String profileLayout(Context context) {
        return prefs(context).getString(KEY_LAYOUT, "list");
    }

    /** "circle" lingkaran, "rounded" kotak membulat. */
    static String avatarShape(Context context) {
        return prefs(context).getString(KEY_AVATAR_SHAPE, "circle");
    }

    /** "small", "normal", "large". */
    static String avatarSize(Context context) {
        return prefs(context).getString(KEY_AVATAR_SIZE, "normal");
    }

    static boolean showStatus(Context context) {
        return prefs(context).getBoolean(KEY_SHOW_STATUS, true);
    }

    /** "framed" baris berbingkai, "flat" baris datar tanpa bingkai. */
    static String rowStyle(Context context) {
        return prefs(context).getString(KEY_ROW_STYLE, "framed");
    }

    /** "on" animasi transisi, "reduced" kurangi gerak. */
    static String motion(Context context) {
        return prefs(context).getString(KEY_MOTION, "on");
    }

    /** "sharp", "soft", "round". */
    static String cornerRadius(Context context) {
        return prefs(context).getString(KEY_RADIUS, "soft");
    }

    static void save(Context context, String key, String value) {
        prefs(context).edit().putString(key, value).apply();
    }

    static void saveMode(Context context, String value) { save(context, KEY_MODE, value); }
    static void saveAccent(Context context, String value) { save(context, KEY_ACCENT, value); }
    static void saveTextSize(Context context, String value) { save(context, KEY_TEXT, value); }
    static void saveDensity(Context context, String value) { save(context, KEY_DENSITY, value); }
    static void saveProfileLayout(Context context, String value) { save(context, KEY_LAYOUT, value); }
    static void saveAvatarShape(Context context, String value) { save(context, KEY_AVATAR_SHAPE, value); }
    static void saveAvatarSize(Context context, String value) { save(context, KEY_AVATAR_SIZE, value); }
    static void saveRowStyle(Context context, String value) { save(context, KEY_ROW_STYLE, value); }
    static void saveMotion(Context context, String value) { save(context, KEY_MOTION, value); }
    static void saveCornerRadius(Context context, String value) { save(context, KEY_RADIUS, value); }

    static void saveShowStatus(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_SHOW_STATUS, value).apply();
    }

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
            Ui.PAPER = Color.rgb(13, 19, 16);
            Ui.SURFACE = Color.rgb(24, 33, 28);
            Ui.INK = Color.rgb(243, 247, 244);
            Ui.MUTED = Color.rgb(183, 197, 188);
            Ui.LINE = Color.rgb(48, 62, 54);
            Ui.HERO = Color.rgb(30, 43, 36);
            Ui.HERO_TEXT = Color.rgb(248, 250, 247);
            Ui.HERO_MUTED = Color.rgb(196, 209, 201);
        } else {
            Ui.PAPER = Color.rgb(244, 246, 243);
            Ui.SURFACE = Color.rgb(255, 255, 255);
            Ui.INK = Color.rgb(20, 32, 26);
            Ui.MUTED = Color.rgb(84, 99, 90);
            Ui.LINE = Color.rgb(222, 229, 224);
            Ui.HERO = Color.rgb(20, 32, 26);
            Ui.HERO_TEXT = Color.rgb(248, 250, 247);
            Ui.HERO_MUTED = Color.rgb(196, 209, 201);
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
        Ui.ACCENT_SOFT = Ui.blend(Ui.ACCENT, Ui.PAPER, dark ? 0.78f : 0.90f);
        Ui.SUCCESS = dark ? Color.rgb(96, 205, 140) : Color.rgb(32, 122, 68);
        Ui.DANGER = dark ? Color.rgb(255, 150, 140) : Color.rgb(176, 42, 38);
        String text = textSize(context);
        Ui.TEXT_SCALE = "small".equals(text) ? 0.92f : "large".equals(text) ? 1.12f : 1.0f;
        String density = density(context);
        Ui.DENSITY = "compact".equals(density) ? 0.85f : "roomy".equals(density) ? 1.15f : 1.0f;

        Ui.PROFILE_GRID = "grid".equals(profileLayout(context));
        Ui.AVATAR_CIRCLE = !"rounded".equals(avatarShape(context));
        String avatarSize = avatarSize(context);
        Ui.AVATAR_DP = "small".equals(avatarSize) ? 40 : "large".equals(avatarSize) ? 64 : 52;
        Ui.SHOW_STATUS = showStatus(context);
        Ui.ROW_FLAT = "flat".equals(rowStyle(context));
        Ui.MOTION_ON = !"reduced".equals(motion(context));
        String radius = cornerRadius(context);
        if ("sharp".equals(radius)) {
            Ui.RADIUS_ROW = 4;
            Ui.RADIUS_BUTTON = 4;
        } else if ("round".equals(radius)) {
            Ui.RADIUS_ROW = 22;
            Ui.RADIUS_BUTTON = 999;
        } else {
            Ui.RADIUS_ROW = 16;
            Ui.RADIUS_BUTTON = 14;
        }
        return dark;
    }

    static String signature(Context context) {
        return mode(context) + "|" + accent(context) + "|" + textSize(context) + "|" + density(context)
                + "|" + profileLayout(context) + "|" + avatarShape(context) + "|" + avatarSize(context)
                + "|" + showStatus(context) + "|" + rowStyle(context) + "|" + motion(context)
                + "|" + cornerRadius(context);
    }
}
