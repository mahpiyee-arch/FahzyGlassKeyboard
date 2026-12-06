package com.fahzy.glasskeyboard;

import android.content.Context;
import org.json.JSONArray;
import java.util.ArrayList;

public final class ClipboardStore {
    private ClipboardStore() {}
    public static ArrayList<String> get(Context c) {
        ArrayList<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(c.getSharedPreferences("clipboard",0).getString("items","[]"));
            for (int i=0;i<a.length();i++) out.add(a.getString(i));
        } catch (Exception ignored) {}
        return out;
    }
    public static void add(Context c, String value) {
        if (value == null || value.trim().isEmpty()) return;
        ArrayList<String> items = get(c);
        items.remove(value);
        items.add(0,value);
        JSONArray a = new JSONArray();
        for (int i=0;i<Math.min(30,items.size());i++) a.put(items.get(i));
        c.getSharedPreferences("clipboard",0).edit().putString("items",a.toString()).apply();
    }
    public static void clear(Context c) {
        c.getSharedPreferences("clipboard",0).edit().remove("items").apply();
    }
}
