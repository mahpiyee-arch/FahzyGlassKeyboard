package com.fahzy.glasskeyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public final class KeyboardPrefs {
    private KeyboardPrefs() {}
    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("glass_keyboard", Context.MODE_PRIVATE);
    }
    public static String theme(Context c) { return p(c).getString("theme", "Dark"); }
    public static void theme(Context c, String v) { p(c).edit().putString("theme", v).apply(); }
    public static boolean get(Context c, String k, boolean d) { return p(c).getBoolean(k,d); }
    public static void set(Context c, String k, boolean v) { p(c).edit().putBoolean(k,v).apply(); }
    public static int getInt(Context c, String k, int d) { return p(c).getInt(k,d); }
    public static void setInt(Context c, String k, int v) { p(c).edit().putInt(k,v).apply(); }

    public static int background(Context c) {
        switch (theme(c)) {
            case "OLED": return Color.BLACK;
            case "Liquid Glass": return Color.rgb(19,22,27);
            case "Light": return Color.rgb(232,235,240);
            default: return Color.rgb(17,19,23);
        }
    }
    public static int key(Context c) {
        switch (theme(c)) {
            case "OLED": return Color.rgb(27,29,33);
            case "Liquid Glass": return Color.argb(185,65,72,82);
            case "Light": return Color.rgb(211,216,224);
            default: return Color.rgb(43,47,54);
        }
    }
    public static int special(Context c) {
        switch (theme(c)) {
            case "Light": return Color.rgb(175,185,199);
            case "Liquid Glass": return Color.argb(215,91,102,116);
            case "OLED": return Color.rgb(48,51,57);
            default: return Color.rgb(59,65,74);
        }
    }
    public static int foreground(Context c) {
        return theme(c).equals("Light") ? Color.rgb(25,29,35) : Color.WHITE;
    }
    public static int outline(Context c) {
        return theme(c).equals("Liquid Glass")
            ? Color.argb(150,220,230,240) : Color.argb(35,255,255,255);
    }
}
