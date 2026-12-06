package com.fahzy.glasskeyboard;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;

public class MainActivity extends Activity {
    int dp(float n) { return (int)(n*getResources().getDisplayMetrics().density); }
    GradientDrawable card() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(KeyboardPrefs.theme(this).equals("Light") ? 0xFFE4E8EE : 0xCC343B45);
        d.setCornerRadius(dp(22));
        d.setStroke(dp(1), KeyboardPrefs.theme(this).equals("Liquid Glass") ? 0x88FFFFFF : 0x22FFFFFF);
        return d;
    }
    TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(KeyboardPrefs.foreground(this));
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF414A56));
        b.setOnClickListener(v -> action.run());
        return b;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22),dp(32),dp(22),dp(24));
        page.setBackgroundColor(KeyboardPrefs.background(this));

        TextView title = text("FAHZY GLASS", 27, true);
        page.addView(title);
        TextView sub = text("Keyboard with a quieter, darker look.", 14, false);
        sub.setPadding(0,dp(5),0,dp(20)); page.addView(sub);

        LinearLayout preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.VERTICAL);
        preview.setPadding(dp(14),dp(14),dp(14),dp(14));
        preview.setBackground(card());
        TextView p1 = text("q  w  e  r  t  y  u  i  o  p",16,true);
        TextView p2 = text("a  s  d  f  g  h  j  k  l",16,true);
        TextView p3 = text("⇧   z  x  c  v  b  n  m   ⌫",16,true);
        preview.addView(p1); preview.addView(p2); preview.addView(p3);
        page.addView(preview);

        TextView gap = text(" ",8,false); page.addView(gap);
        page.addView(button("ENABLE KEYBOARD", () ->
            startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))));
        page.addView(button("CHOOSE KEYBOARD", () ->
            ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).showInputMethodPicker()));
        page.addView(button("APPEARANCE & SETTINGS", () ->
            startActivity(new Intent(this, SettingsActivity.class))));

        TextView note = text("Themes: Dark • OLED • Liquid Glass • Light\nFeatures: clipboard, emoji, number row, symbols, haptics and sound.",13,false);
        note.setPadding(0,dp(16),0,0); page.addView(note);
        setContentView(page);
    }
}
