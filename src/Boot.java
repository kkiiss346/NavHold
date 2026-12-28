package local.plq.navhold;
import android.content.*;
import android.provider.Settings;
import android.util.Log;
public final class Boot extends BroadcastReceiver {
 static boolean enabled(Context c){return c.getSharedPreferences("nav",0).getBoolean("enabled",false);}
 static void set(Context c,boolean on){c.getSharedPreferences("nav",0).edit().putBoolean("enabled",on).commit();}
 public void onReceive(Context c,Intent i){
  String a=i.getAction();
  if(!Intent.ACTION_BOOT_COMPLETED.equals(a)&&!Intent.ACTION_MY_PACKAGE_REPLACED.equals(a))return;
  Log.i("NavHoldBoot",a+" enabled="+enabled(c));
  if(!enabled(c)||!Settings.canDrawOverlays(c))return;
  try { c.startForegroundService(new Intent(c,Hold.class)); }
  catch(RuntimeException ex){Log.w("NavHoldBoot","Startup not permitted",ex);}
 }
}
