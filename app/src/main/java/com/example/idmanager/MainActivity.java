package com.example.idmanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.UUID;

public class MainActivity extends Activity {
    private static final String PREFS = "id_manager_store";
    private static final String KEY_PROFILES = "profiles";
    private static final String KEY_SELECTED = "selected";
    private final ArrayList<Profile> profiles = new ArrayList<>();
    private LinearLayout listContainer;
    private TextView countView, selectedView, androidIdView;
    private String selectedId = "";
    private int navy = Color.rgb(20,36,58), blue = Color.rgb(22,133,207);

    static class Profile {
        String id, name;
        Profile(String id, String name) { this.id=id; this.name=name; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        load();
        if (profiles.isEmpty()) {
            profiles.add(new Profile(newId(), "ID Profile 01"));
            selectedId = profiles.get(0).id;
            save();
        }
        buildScreen();
        render();
    }

    private String newId() { return UUID.randomUUID().toString().replace("-", ""); }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout vertical() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w,int h) { return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h)); }
    private void pad(View v,int a) { v.setPadding(dp(a),dp(a),dp(a),dp(a)); }

    private void buildScreen() {
        getWindow().setStatusBarColor(navy); getWindow().setNavigationBarColor(navy);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(Color.rgb(245,247,250));
        LinearLayout root=vertical(); pad(root,18); scroll.addView(root); setContentView(scroll);
        TextView title=text("◉  ID MANAGER",24,navy,true); root.addView(title);
        TextView subtitle=text("Quản lý hồ sơ ID riêng trên thiết bị",13,Color.GRAY,false); root.addView(subtitle,lp(-1,-2));

        LinearLayout realCard=vertical(); realCard.setBackgroundColor(navy); pad(realCard,16);
        LinearLayout.LayoutParams cardParams=lp(-1,-2); cardParams.topMargin=dp(18); root.addView(realCard,cardParams);
        realCard.addView(text("ANDROID ID (SSAID) THỰC TẾ",12,Color.LTGRAY,true));
        String realId;
        try { realId=Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID); }
        catch(Exception e) { realId=null; }
        androidIdView=text(realId==null?"Không đọc được":realId,18,Color.WHITE,true); androidIdView.setPadding(0,dp(8),0,dp(6)); realCard.addView(androidIdView);
        realCard.addView(text("Chỉ xem · Ứng dụng không thể thay đổi SSAID hệ thống",11,Color.LTGRAY,false));

        LinearLayout stats=new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setPadding(0,dp(14),0,dp(14)); root.addView(stats);
        LinearLayout stat1=vertical(), stat2=vertical(); stat1.setBackgroundColor(Color.WHITE); stat2.setBackgroundColor(Color.WHITE); pad(stat1,14); pad(stat2,14);
        LinearLayout.LayoutParams half=new LinearLayout.LayoutParams(0,dp(72),1); half.rightMargin=dp(6); stats.addView(stat1,half);
        LinearLayout.LayoutParams half2=new LinearLayout.LayoutParams(0,dp(72),1); half2.leftMargin=dp(6); stats.addView(stat2,half2);
        countView=text("0",23,navy,true); stat1.addView(countView); stat1.addView(text("ID đã tạo",12,Color.GRAY,false));
        selectedView=text("Chưa chọn",18,navy,true); stat2.addView(selectedView); stat2.addView(text("ID đang chọn",12,Color.GRAY,false));

        TextView heading=text("Danh sách ID",18,navy,true); root.addView(heading);
        listContainer=vertical(); root.addView(listContainer,lp(-1,-2));
        Button add=button("+  Tạo ID mới",blue); LinearLayout.LayoutParams bp=lp(-1,50); bp.topMargin=dp(16); root.addView(add,bp);
        add.setOnClickListener(v -> createProfile());
        TextView note=text("Lưu ý: Các ID hồ sơ này chỉ được ứng dụng ID Manager quản lý. Chọn một hồ sơ không làm thay đổi ID mà ứng dụng khác nhìn thấy.",12,Color.DKGRAY,false);
        note.setPadding(0,dp(14),0,dp(20)); root.addView(note);
    }

    private Button button(String label,int color) {
        Button b=new Button(this); b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(14); b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color)); return b;
    }

    private void render() {
        if(listContainer==null) return;
        listContainer.removeAllViews(); countView.setText(String.valueOf(profiles.size()));
        Profile selected=find(selectedId); selectedView.setText(selected==null?"Chưa chọn":selected.name);
        for(Profile p:profiles) {
            LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setBackgroundColor(Color.WHITE); pad(card,12);
            LinearLayout.LayoutParams cp=lp(-1,-2); cp.topMargin=dp(8); listContainer.addView(card,cp);
            LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); card.addView(top);
            LinearLayout info=vertical(); top.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            info.addView(text(p.name,15,navy,true));
            String shortId=p.id.length()>20?p.id.substring(0,20)+"…":p.id;
            info.addView(text(shortId,11,Color.GRAY,false));
            if(p.id.equals(selectedId)) { TextView active=text("ĐANG CHỌN",10,Color.rgb(20,130,75),true); top.addView(active); }
            LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.CENTER_VERTICAL); card.addView(actions);
            Button select=smallButton(p.id.equals(selectedId)?"Đã chọn":"Chọn");
            Button copy=smallButton("Sao chép"); Button rename=smallButton("Đổi tên"); Button delete=smallButton("Xóa");
            actions.addView(select); actions.addView(copy); actions.addView(rename); actions.addView(delete);
            select.setOnClickListener(v->{selectedId=p.id;save();render();});
            copy.setOnClickListener(v->{ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("App profile ID",p.id));Toast.makeText(this,"Đã sao chép ID hồ sơ",Toast.LENGTH_SHORT).show();});
            rename.setOnClickListener(v->renameProfile(p));
            delete.setOnClickListener(v->deleteProfile(p));
        }
    }
    private Button smallButton(String s) { Button b=new Button(this); b.setText(s); b.setTextSize(10); b.setAllCaps(false); b.setMinWidth(0); b.setPadding(dp(3),0,dp(3),0); return b; }
    private Profile find(String id) { for(Profile p:profiles) if(p.id.equals(id)) return p; return null; }

    private void createProfile() {
        EditText input=new EditText(this); input.setSingleLine(true); input.setHint("Tên hồ sơ, ví dụ: Công việc");
        input.setText("ID Profile "+String.format("%02d",profiles.size()+1));
        new AlertDialog.Builder(this).setTitle("Tạo ID hồ sơ mới").setView(input)
            .setNegativeButton("Hủy",null).setPositiveButton("Tạo",(d,w)->{
                String name=input.getText().toString().trim(); if(name.isEmpty()) name="ID Profile "+(profiles.size()+1);
                Profile p=new Profile(newId(),name); profiles.add(p); selectedId=p.id; save(); render();
            }).show();
    }
    private void renameProfile(Profile p) {
        EditText input=new EditText(this); input.setSingleLine(true); input.setText(p.name);
        new AlertDialog.Builder(this).setTitle("Đổi tên hồ sơ").setView(input).setNegativeButton("Hủy",null)
            .setPositiveButton("Lưu",(d,w)->{String n=input.getText().toString().trim();if(!n.isEmpty()){p.name=n;save();render();}}).show();
    }
    private void deleteProfile(Profile p) {
        new AlertDialog.Builder(this).setTitle("Xóa hồ sơ?").setMessage("Bạn có chắc muốn xóa "+p.name+"?")
            .setNegativeButton("Hủy",null).setPositiveButton("Xóa",(d,w)->{
                profiles.remove(p); if(p.id.equals(selectedId)) selectedId=profiles.isEmpty()?"":profiles.get(0).id; save(); render();
            }).show();
    }
    private void save() {
        JSONArray a=new JSONArray(); for(Profile p:profiles){JSONObject o=new JSONObject();try{o.put("id",p.id);o.put("name",p.name);a.put(o);}catch(Exception ignored){}}
        getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(KEY_PROFILES,a.toString()).putString(KEY_SELECTED,selectedId).apply();
    }
    private void load() {
        android.content.SharedPreferences sp=getSharedPreferences(PREFS,MODE_PRIVATE); selectedId=sp.getString(KEY_SELECTED,"");
        try { JSONArray a=new JSONArray(sp.getString(KEY_PROFILES,"[]")); for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);profiles.add(new Profile(o.getString("id"),o.getString("name")));} }
        catch(Exception ignored) { profiles.clear(); }
    }
}
