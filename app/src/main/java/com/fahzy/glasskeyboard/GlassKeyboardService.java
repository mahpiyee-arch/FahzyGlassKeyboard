package com.fahzy.glasskeyboard;

import android.inputmethodservice.InputMethodService;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.*;
import android.app.AlertDialog;
import java.util.ArrayList;

public class GlassKeyboardService extends InputMethodService {
    LinearLayout root;
    boolean shift=false, symbols=false;
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density);}
    int fg(){return KeyboardPrefs.foreground(this);}
    GradientDrawable bg(int color,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if(KeyboardPrefs.theme(this).equals("Liquid Glass")) d.setStroke(dp(1),KeyboardPrefs.outline(this));
        return d;
    }
    @Override public View onCreateInputView(){
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(5),dp(7),dp(5),dp(7)); root.setBackground(bg(KeyboardPrefs.background(this),20));
        if(KeyboardPrefs.get(this,"emoji",true)||KeyboardPrefs.get(this,"clipboard",true)){
            LinearLayout tools=new LinearLayout(this);
            if(KeyboardPrefs.get(this,"emoji",true)) addButton(tools,"☺",KeyboardPrefs.key(this),1,()->emoji());
            if(KeyboardPrefs.get(this,"clipboard",true)) {
                addButton(tools,"▤",KeyboardPrefs.key(this),1,()->clipboard());
                addButton(tools,"COPY",KeyboardPrefs.key(this),1,()->copySelection());
            }
            addButton(tools,"⚙",KeyboardPrefs.key(this),1,()->{
                android.content.Intent i=new android.content.Intent(this,SettingsActivity.class);
                i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i);
            });
            root.addView(tools,rowHeight(40));
        }
        if(KeyboardPrefs.get(this,"number_row",true)) addRow("1234567890");
        if(!symbols){
            addRow("qwertyuiop"); addRow("asdfghjkl");
            LinearLayout third=new LinearLayout(this);
            addButton(third,"⇧",KeyboardPrefs.special(this),13,()->{shift=!shift;refresh();});
            for(char c:"zxcvbnm".toCharArray()){String x=String.valueOf(c);addButton(third,shift?x.toUpperCase():x,KeyboardPrefs.key(this),10,()->type(x));}
            addButton(third,"⌫",KeyboardPrefs.special(this),13,()->delete());
            root.addView(third,rowHeight(KeyboardPrefs.getInt(this,"height",54)));
        } else {
            addRow("1234567890"); addRow("@#$%&*-+()");
            addRow("!?:;'/\"=<>");
            LinearLayout third=new LinearLayout(this);
            addButton(third,"ABC",KeyboardPrefs.special(this),18,()->{symbols=false;refresh();});
            addButton(third,"⌫",KeyboardPrefs.special(this),18,()->delete());
            root.addView(third,rowHeight(KeyboardPrefs.getInt(this,"height",54)));
        }
        LinearLayout bottom=new LinearLayout(this);
        addButton(bottom,"?123",KeyboardPrefs.special(this),15,()->{symbols=!symbols;refresh();});
        addButton(bottom,",",KeyboardPrefs.key(this),9,()->type(","));
        addButton(bottom,"English",KeyboardPrefs.key(this),16,()->{
            try{switchToNextInputMethod(false);}catch(Exception ignored){}
        });
        addButton(bottom,"SPACE",KeyboardPrefs.key(this),38,()->type(" "));
        addButton(bottom,".",KeyboardPrefs.key(this),9,()->type("."));
        addButton(bottom,"↵",KeyboardPrefs.special(this),15,()->type("\n"));
        root.addView(bottom,rowHeight(KeyboardPrefs.getInt(this,"height",54)));
        return root;
    }
    LinearLayout.LayoutParams rowHeight(int h){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(h));p.setMargins(0,dp(2),0,dp(2));return p;
    }
    void addRow(String chars){
        LinearLayout r=new LinearLayout(this);
        for(char c:chars.toCharArray()){String x=String.valueOf(c);addButton(r,shift?x.toUpperCase():x,KeyboardPrefs.key(this),10,()->type(x));}
        root.addView(r,rowHeight(KeyboardPrefs.getInt(this,"height",54)));
    }
    void addButton(LinearLayout parent,String label,int color,int weight,Runnable action){
        TextView b=new TextView(this);b.setText(label);b.setTextColor(fg());b.setTextSize(label.length()>3?12:18);b.setGravity(Gravity.CENTER);
        b.setBackground(bg(color,KeyboardPrefs.getInt(this,"radius",13)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,weight);p.setMargins(dp(2),dp(2),dp(2),dp(2));parent.addView(b,p);
        b.setOnClickListener(v->{feedback(v);action.run();});
    }
    void feedback(View v){
        if(KeyboardPrefs.get(this,"sound",false))v.playSoundEffect(android.view.SoundEffectConstants.CLICK);
        if(KeyboardPrefs.get(this,"vibration",true)){
            try{Vibrator vib=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(vib!=null&&vib.hasVibrator()){
                if(Build.VERSION.SDK_INT>=26)vib.vibrate(VibrationEffect.createOneShot(18,VibrationEffect.DEFAULT_AMPLITUDE));else vib.vibrate(18);
            }}catch(Exception ignored){}
        }
    }
    void type(String s){
        InputConnection ic=getCurrentInputConnection();if(ic==null)return;
        String out=s;
        if(shift || (KeyboardPrefs.get(this,"auto_caps",true)&&s.length()==1&&ic.getTextBeforeCursor(1,0).length()==0))out=s.toUpperCase();
        ic.commitText(out,1); if(shift){shift=false;refresh();}
    }
    void delete(){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.deleteSurroundingText(1,0);}
    void refresh(){setInputView(onCreateInputView());}
    void emoji(){
        String[] e={"😀","😂","😎","😍","🥰","🤔","😹","😭","😡","😴","🥳","😏","❤️","🔥","✨","👍","👏","🙏","💀","💯","🎉","🚀","😊","😉","💖","🌹","⭐","🤝","🙃","🤣"};
        new AlertDialog.Builder(this).setTitle("Emoji").setItems(e,(d,w)->type(e[w])).setNegativeButton("Close",null).show();
    }
    void copySelection(){
        InputConnection ic=getCurrentInputConnection();
        if(ic==null)return;
        CharSequence selected=ic.getSelectedText(0);
        if(selected==null || selected.length()==0){
            Toast.makeText(this,"Select text first",Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Fahzy Glass",selected));
        ClipboardStore.add(this,selected.toString());
        Toast.makeText(this,"Copied to Fahzy clipboard",Toast.LENGTH_SHORT).show();
    }
    void clipboard(){
        ArrayList<String> items=ClipboardStore.get(this);
        if(items.isEmpty()){Toast.makeText(this,"Clipboard kosong",Toast.LENGTH_SHORT).show();return;}
        String[] a=items.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Clipboard").setItems(a,(d,w)->{
            InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(a[w],1);
        }).setNeutralButton("Clear",(d,w)->ClipboardStore.clear(this)).setNegativeButton("Close",null).show();
    }
    @Override public void onStartInputView(android.view.inputmethod.EditorInfo info,boolean restarting){
        super.onStartInputView(info,restarting);
        symbols=false;
    }
}
