package com.fahzy.glasskeyboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public class SettingsActivity extends Activity {
    LinearLayout page;
    int dp(float n) { return (int)(n*getResources().getDisplayMetrics().density); }
    GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(18));
        d.setStroke(dp(1), KeyboardPrefs.theme(this).equals("Liquid Glass") ? 0x88FFFFFF : 0x22FFFFFF);
        return d;
    }
    TextView label(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,Typeface.BOLD); return t;
    }
    void section(String s) {
        TextView t=label(s,12,0xFF9AA5B2,true);
        t.setPadding(dp(4),dp(20),0,dp(8)); page.addView(t);
    }
    void row(String title,String desc,Runnable click) {
        LinearLayout box=new LinearLayout(this); box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(15),dp(12),dp(15),dp(12)); box.setBackground(shape(KeyboardPrefs.theme(this).equals("Light")?0xFFE4E8EE:0xCC343B45));
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(label(title,15,KeyboardPrefs.foreground(this),true));
        box.addView(label(desc,12,KeyboardPrefs.theme(this).equals("Light")?0xFF606873:0xFFB0BAC5,false));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8);
        page.addView(box,lp); box.setOnClickListener(v->click.run());
    }
    void toggle(String title,String desc,String key,boolean def) {
        LinearLayout box=new LinearLayout(this); box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(15),dp(7),dp(10),dp(7)); box.setBackground(shape(KeyboardPrefs.theme(this).equals("Light")?0xFFE4E8EE:0xCC343B45));
        LinearLayout texts=new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(label(title,15,KeyboardPrefs.foreground(this),true));
        texts.addView(label(desc,12,0xFFB0BAC5,false));
        Switch sw=new Switch(this); sw.setChecked(KeyboardPrefs.get(this,key,def));
        sw.setOnCheckedChangeListener((v,on)->KeyboardPrefs.set(this,key,on));
        box.addView(texts,new LinearLayout.LayoutParams(0,-2,1)); box.addView(sw);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8); page.addView(box,lp);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);
        page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18),dp(25),dp(18),dp(30)); page.setBackgroundColor(KeyboardPrefs.background(this));
        scroll.addView(page);
        page.addView(label("Appearance",27,KeyboardPrefs.foreground(this),true));
        page.addView(label("Make the keyboard yours.",14,0xFF9AA5B2,false));

        section("THEMES");
        row("Keyboard theme",KeyboardPrefs.theme(this),()->chooseTheme());

        section("LAYOUT");
        toggle("Number row","Show numbers above letters","number_row",true);
        toggle("Emoji shortcut","Show emoji button","emoji",true);
        toggle("Clipboard shortcut","Show clipboard button","clipboard",true);
        toggle("Symbol shortcut","Show symbol layout button","symbols",true);
        row("Keyboard height",KeyboardPrefs.getInt(this,"height",54)+" dp",()->number("height","Keyboard height",44,76,54));
        row("Key corner radius",KeyboardPrefs.getInt(this,"radius",13)+" dp",()->number("radius","Key radius",3,24,13));

        section("TYPING");
        toggle("Auto capitalization","Capitalize sentence starts","auto_caps",true);
        toggle("Key sound","Play sound on keypress","sound",false);
        toggle("Vibration","Vibrate on keypress","vibration",true);

        section("CLIPBOARD");
        row("Clear clipboard history","Remove saved local clipboard entries",()->new AlertDialog.Builder(this)
            .setMessage("Clear clipboard history?")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Clear",(d,w)->{ClipboardStore.clear(this);Toast.makeText(this,"Clipboard cleared",Toast.LENGTH_SHORT).show();})
            .show());

        section("ABOUT");
        row("Fahzy Glass Keyboard","Version 1.0 • Dark-first keyboard",()->new AlertDialog.Builder(this)
            .setMessage("Fahzy Glass Keyboard\nA local Android keyboard project.").setPositiveButton("OK",null).show());
        setContentView(scroll);
    }
    void chooseTheme() {
        String[] themes={"Dark","OLED","Liquid Glass","Light"};
        new AlertDialog.Builder(this).setTitle("Choose theme")
            .setSingleChoiceItems(themes,java.util.Arrays.asList(themes).indexOf(KeyboardPrefs.theme(this)),(d,w)->{
                KeyboardPrefs.theme(this,themes[w]); d.dismiss(); recreate();
            }).setNegativeButton("Cancel",null).show();
    }
    void number(String key,String title,int min,int max,int def) {
        SeekBar seek=new SeekBar(this); seek.setMax(max-min);
        seek.setProgress(KeyboardPrefs.getInt(this,key,def)-min);
        TextView val=label((seek.getProgress()+min)+" dp",20,KeyboardPrefs.foreground(this),true);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){val.setText((p+min)+" dp");}
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
        });
        LinearLayout box=new LinearLayout(this); box.setPadding(dp(20),dp(10),dp(20),dp(10)); box.setOrientation(LinearLayout.VERTICAL);
        box.addView(val); box.addView(seek);
        new AlertDialog.Builder(this).setTitle(title).setView(box).setNegativeButton("Cancel",null)
            .setPositiveButton("Save",(d,w)->{KeyboardPrefs.setInt(this,key,seek.getProgress()+min);recreate();}).show();
    }
}
