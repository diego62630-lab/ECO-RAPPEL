package fr.ecorappel.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

public class MainActivity extends Activity {
    static final String PREF="eco_rappel", KEY="collectes";
    static final String[] TYPES={"Bac gris","Bac jaune","Bac bleu","Verre","Déchets verts","Sapins de Noël"};
    static final int BG=Color.rgb(5,18,12), GREEN=Color.rgb(48,190,105), WHITE=Color.WHITE;
    LinearLayout root, list;
    SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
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
    TextView text(String s,int size,int color) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setPadding(18,12,18,12); return t; }
    void buildScreen() {
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(18,26,18,18); root.setBackgroundColor(BG);
        TextView title=text("♻ ECO-RAPPEL",30,GREEN); title.setTypeface(null,1); root.addView(title);
        root.addView(text("Hesdin-l’Abbé • Collectes et rappels",17,WHITE));
        TextView sub=text("Rappel automatique la veille à 19h00",18,WHITE); sub.setTypeface(null,1); root.addView(sub);
        Button add=new Button(this); add.setText("+ AJOUTER UNE COLLECTE"); add.setTextColor(WHITE); add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN)); root.addView(add);
        add.setOnClickListener(v->chooseDate());
        root.addView(text("PROCHAINES COLLECTES",18,GREEN));
        ScrollView scroll=new ScrollView(this); list=new LinearLayout(this); list.setOrientation(1); scroll.addView(list); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root); renderList();
    }
    void renderList() {
        if(list==null)return; list.removeAllViews();
        LocalDate today=LocalDate.now(); int count=0;
        for(String e:entries()) {
            String[] p=e.split("\\|",2); LocalDate d;
            try { d=LocalDate.parse(p[0]); } catch(Exception ex){continue;}
            if(d.isBefore(today)) continue;
            LinearLayout row=new LinearLayout(this); row.setOrientation(0); row.setGravity(Gravity.CENTER_VERTICAL); row.setBackgroundColor(Color.rgb(20,43,30)); row.setPadding(5,4,5,4);
            TextView label=text(d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))+"  •  "+p[1],17,WHITE); row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            Button del=new Button(this); del.setText("✕"); del.setTextColor(WHITE); del.setOnClickListener(v->{new AlertDialog.Builder(this).setMessage("Supprimer cette collecte ?").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(a,b)->{ArrayList<String>x=entries();x.remove(e);save(x);}).show();}); row.addView(del);
            list.addView(row); count++;
        }
        if(count==0) list.addView(text("Aucune collecte à venir.",16,WHITE));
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
