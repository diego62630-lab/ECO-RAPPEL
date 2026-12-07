package fr.ecorappel.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

public class MainActivity extends Activity {
    static final String PREF="eco_rappel", KEY="collectes";
    static final String[] TYPES={"Bac gris","Bac jaune","Bac bleu","Verre","Déchets verts","Sapins de Noël"};
    static final int BG=Color.rgb(246,239,226), PANEL=Color.rgb(255,252,245), PANEL2=Color.rgb(232,216,190);
    static final int GREEN=Color.rgb(58,112,72), LIGHT=Color.rgb(47,91,58), WHITE=Color.WHITE, MUTED=Color.rgb(126,108,83), INK=Color.rgb(66,53,39);
    LinearLayout root, list;
    TextView nextTitle, nextDate, countText;
    SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs=getSharedPreferences(PREF,MODE_PRIVATE);
        seedIfEmpty();
        buildScreen();
        ReminderScheduler.scheduleAll(this);
        if (Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},41);
    }
    void seedIfEmpty() {
        if (prefs.contains(KEY)) return;
        String[] data={
            "2026-08-03|Verre","2026-08-05|Bac bleu","2026-08-10|Verre","2026-08-11|Bac gris","2026-08-12|Bac jaune","2026-08-17|Verre","2026-08-19|Bac bleu","2026-08-24|Verre","2026-08-25|Bac gris","2026-08-26|Bac jaune","2026-08-28|Déchets verts","2026-08-31|Verre",
            "2026-09-02|Bac bleu","2026-09-07|Verre","2026-09-08|Bac gris","2026-09-09|Bac jaune","2026-09-14|Verre","2026-09-16|Bac bleu","2026-09-21|Verre","2026-09-22|Bac gris","2026-09-23|Bac jaune","2026-09-25|Déchets verts","2026-09-28|Verre","2026-09-30|Bac bleu",
            "2026-10-05|Verre","2026-10-06|Bac gris","2026-10-07|Bac jaune","2026-10-12|Verre","2026-10-14|Bac bleu","2026-10-19|Verre","2026-10-20|Bac gris","2026-10-21|Bac jaune","2026-10-23|Déchets verts","2026-10-26|Verre","2026-10-28|Bac bleu",
            "2026-11-02|Verre","2026-11-03|Bac gris","2026-11-04|Bac jaune","2026-11-09|Verre","2026-11-11|Bac bleu","2026-11-16|Verre","2026-11-17|Bac gris","2026-11-18|Bac jaune","2026-11-23|Verre","2026-11-25|Bac bleu","2026-11-30|Verre",
            "2026-12-01|Bac gris","2026-12-02|Bac jaune","2026-12-07|Verre","2026-12-09|Bac bleu","2026-12-14|Verre","2026-12-15|Bac gris","2026-12-16|Bac jaune","2026-12-21|Verre","2026-12-23|Bac bleu","2026-12-28|Verre","2026-12-29|Bac gris","2026-12-30|Bac jaune",
            "2027-01-04|Verre","2027-01-06|Bac bleu","2027-01-11|Verre","2027-01-12|Bac gris","2027-01-13|Bac jaune","2027-01-18|Verre","2027-01-19|Sapins de Noël","2027-01-20|Bac bleu","2027-01-25|Verre","2027-01-26|Bac gris","2027-01-27|Bac jaune"
        };
        prefs.edit().putString(KEY,String.join(";",data)).apply();
    }
    ArrayList<String> entries() {
        String raw=prefs.getString(KEY,""); ArrayList<String> a=new ArrayList<>();
        if(!raw.isEmpty()) for(String s:raw.split(";")) if(s.contains("|")) a.add(s);
        Collections.sort(a); return a;
    }
    void save(ArrayList<String> a) { prefs.edit().putString(KEY,String.join(";",a)).apply(); ReminderScheduler.scheduleAll(this); renderList(); }
    GradientDrawable shape(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius*getResources().getDisplayMetrics().density); return d;
    }
    TextView label(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }
    TextView padded(String s,int size,int color,boolean bold,int l,int t,int r,int b) {
        TextView v=label(s,size,color,bold); v.setPadding(l,t,r,b); return v;
    }
    LinearLayout vertical() { LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    void buildScreen() {
        ScrollView outer=new ScrollView(this); outer.setFillViewport(true); outer.setBackgroundColor(BG);
        root=vertical(); root.setPadding(20,18,20,24); outer.addView(root); setContentView(outer);

        LinearLayout brand=new LinearLayout(this); brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark=label("♻",34,GREEN,true); mark.setPadding(0,0,10,0); brand.addView(mark);
        LinearLayout brandWords=vertical(); brandWords.addView(label("ECO-RAPPEL",25,GREEN,true)); brandWords.addView(label("HESDIN-L’ABBÉ  •  COLLECTES",10,MUTED,true)); brand.addView(brandWords);
        root.addView(brand);
        root.addView(padded("Bonjour ! Voici vos prochaines collectes.",14,MUTED,false,0,16,0,14));

        LinearLayout reminder=vertical(); reminder.setPadding(17,15,17,15); reminder.setBackground(shape(PANEL,18));
        LinearLayout reminderTop=new LinearLayout(this); reminderTop.setGravity(Gravity.CENTER_VERTICAL);
        reminderTop.addView(label("🔔",19,LIGHT,true)); TextView rt=label("  VOS RAPPELS SONT ACTIVÉS",12,LIGHT,true); reminderTop.addView(rt); reminder.addView(reminderTop);
        reminder.addView(padded("La veille de chaque collecte à 19h00",15,INK,true,0,9,0,0));
        root.addView(reminder);

        LinearLayout next=vertical(); next.setPadding(18,17,18,18); next.setBackground(shape(Color.rgb(54,105,66),20));
        TextView small=label("PROCHAINE COLLECTE",11,LIGHT,true); next.addView(small);
        nextTitle=label("Chargement…",21,WHITE,true); nextTitle.setPadding(0,9,0,2); next.addView(nextTitle);
        nextDate=label("",14,Color.rgb(232,242,222),false); next.addView(nextDate);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=16; root.addView(next,np);

        LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.CENTER_VERTICAL); actions.setPadding(0,18,0,13);
        TextView heading=label("Toutes les collectes",20,INK,true); actions.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        countText=label("",12,LIGHT,true); actions.addView(countText); root.addView(actions);

        Button add=new Button(this); add.setText("＋   AJOUTER UNE COLLECTE"); add.setTextSize(14); add.setTextColor(WHITE); add.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        add.setAllCaps(false); add.setBackground(shape(GREEN,14)); add.setPadding(12,5,12,5);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,54); ap.bottomMargin=14; root.addView(add,ap);
        add.setOnClickListener(v->chooseDate());

        list=vertical(); root.addView(list);
        TextView foot=padded("ECO-RAPPEL  •  Un geste simple pour la planète 🌱",11,MUTED,false,0,18,0,0);
        foot.setGravity(Gravity.CENTER); root.addView(foot);
        renderList();
    }
    int colorFor(String type) {
        if(type.contains("jaune")) return Color.rgb(245,190,45);
        if(type.contains("bleu")) return Color.rgb(60,160,235);
        if(type.contains("gris")) return Color.rgb(155,164,168);
        if(type.contains("vert") || type.contains("Sapin")) return GREEN;
        return Color.rgb(87,196,129);
    }
    class BinIcon extends View {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int binColor;
        BinIcon(int color) { super(MainActivity.this); binColor=color; }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w=getWidth(), h=getHeight(), cx=w/2f;
            paint.setColor(binColor); paint.setStyle(Paint.Style.FILL);
            float bw=w*0.48f, left=cx-bw/2f, top=h*0.30f, right=cx+bw/2f, bottom=h*0.88f;
            canvas.drawRoundRect(left,top,right,bottom,w*0.07f,w*0.07f,paint);
            canvas.drawRoundRect(cx-bw*0.62f,h*0.20f,cx+bw*0.62f,h*0.29f,w*0.04f,w*0.04f,paint);
            canvas.drawRoundRect(cx-w*0.12f,h*0.12f,cx+w*0.12f,h*0.19f,w*0.03f,w*0.03f,paint);
            paint.setColor(Color.WHITE); paint.setStrokeWidth(w*0.035f); paint.setStrokeCap(Paint.Cap.ROUND);
            for(int i=0;i<3;i++){float x=left+bw*(0.28f+i*0.22f); canvas.drawLine(x,top+h*0.12f,x,bottom-h*0.10f,paint);}
        }
    }
    void renderList() {
        if(list==null)return; list.removeAllViews();
        LocalDate today=LocalDate.now(), first=null; String firstType=""; int count=0;
        ArrayList<String> all=entries();
        for(String e:all) {
            String[] p=e.split("\\|",2); LocalDate d;
            try { d=LocalDate.parse(p[0]); } catch(Exception ex){continue;}
            if(d.isBefore(today)) continue;
            if(first==null){first=d;firstType=p[1];}
            count++;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(14,12,8,12); row.setBackground(shape(PANEL,15));
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.bottomMargin=8; list.addView(row,rp);
            BinIcon bin=new BinIcon(colorFor(p[1])); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(42,46); bp.rightMargin=13; row.addView(bin,bp);
            LinearLayout dateBox=vertical(); row.addView(dateBox,new LinearLayout.LayoutParams(0,-2,1));
            String day=d.format(DateTimeFormatter.ofPattern("dd")); String month=d.format(DateTimeFormatter.ofPattern("MMM",Locale.FRENCH)).toUpperCase(Locale.FRENCH);
            String weekday=d.format(DateTimeFormatter.ofPattern("EEEE",Locale.FRENCH)).toUpperCase(Locale.FRENCH);\n            dateBox.addView(label(weekday+"  "+day+" "+month,16,INK,true));
            dateBox.addView(padded(p[1],13,MUTED,false,0,3,0,0));
            TextView del=label("×",25,MUTED,false); del.setGravity(Gravity.CENTER); del.setBackground(shape(PANEL2,12)); row.addView(del,new LinearLayout.LayoutParams(42,42));
            del.setOnClickListener(v->{new AlertDialog.Builder(this).setTitle("Supprimer la collecte ?").setMessage(p[1]+" • "+d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setNegativeButton("Garder",null).setPositiveButton("Supprimer",(a,b)->{ArrayList<String>x=entries();x.remove(e);save(x);}).show();});
        }
        countText.setText(count+" à venir");
        if(first!=null) {
            nextTitle.setText(firstType);
            nextDate.setText(first.format(DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy",Locale.FRENCH)));
        } else {
            nextTitle.setText("Aucune collecte prévue");
            nextDate.setText("Ajoutez une date pour programmer un rappel.");
        }
        if(count==0) list.addView(padded("Aucune collecte à venir pour le moment.",14,MUTED,false,12,18,12,18));
    }
    void chooseDate() {
        Calendar c=Calendar.getInstance();
        new DatePickerDialog(this,(view,y,m,d)->{
            String date=LocalDate.of(y,m+1,d).toString();
            new AlertDialog.Builder(this).setTitle("Type de collecte").setItems(TYPES,(dialog,which)->{
                ArrayList<String>a=entries(); String value=date+"|"+TYPES[which]; if(!a.contains(value))a.add(value); save(a);
            }).show();
        },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
    }
}
