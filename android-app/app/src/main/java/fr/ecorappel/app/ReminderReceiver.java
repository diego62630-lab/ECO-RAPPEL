package fr.ecorappel.app;
import android.app.*; import android.content.*; import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i) {
  String type=i.getStringExtra("type"), date=i.getStringExtra("date");
  if(type==null)type="une collecte"; if(date==null)date="";
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel("eco_collectes","Rappels ECO-RAPPEL",NotificationManager.IMPORTANCE_HIGH));
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"eco_collectes"):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Poubelle à sortir demain").setContentText(type+" • collecte le "+date).setAutoCancel(true);
  nm.notify((date+type).hashCode(),b.build());
 }
}
