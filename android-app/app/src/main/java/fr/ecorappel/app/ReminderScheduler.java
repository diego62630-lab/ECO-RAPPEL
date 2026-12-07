package fr.ecorappel.app;
import android.app.*; import android.content.*; import android.os.Build; import java.time.*; import java.util.*;
public class ReminderScheduler {
 static final int BASE=5000;
 public static void scheduleAll(Context c) {
  String raw=c.getSharedPreferences(MainActivity.PREF,0).getString(MainActivity.KEY,"");
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  if(raw==null||raw.isEmpty())return;
  int id=BASE;
  for(String e:raw.split(";")) {
   String[] p=e.split("\\|",2); if(p.length!=2)continue;
   try {
    LocalDate d=LocalDate.parse(p[0]); LocalDateTime t=d.minusDays(1).atTime(19,0);
    long when=t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    if(when<=System.currentTimeMillis()){id++;continue;}
    Intent i=new Intent(c,ReminderReceiver.class); i.putExtra("type",p[1]); i.putExtra("date",p[0]);
    PendingIntent pi=PendingIntent.getBroadcast(c,id++,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);
    else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);
   } catch(Exception ignored) {}
  }
 }
}
