package local.plq.navhold;
import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.widget.Toast;
public class Hold extends Service {
 static boolean active;
 WindowManager wm;View hit; KeyguardManager lock; float x,y;
 boolean down;long last;
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){
  super.onCreate();
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("hold","横条快捷手势",NotificationManager.IMPORTANCE_LOW));
  PendingIntent pi=PendingIntent.getActivity(this,1,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
  startForeground(1,new Notification.Builder(this,"hold").setSmallIcon(android.R.drawable.ic_menu_search)
    .setContentTitle("横条圈搜已开启").setContentText("双击打开 Gemini，长按圈定即搜 · 点此管理").setContentIntent(pi).setOngoing(true).build());
  lock=getSystemService(KeyguardManager.class);wm=getSystemService(WindowManager.class);
  hit=new View(this);hit.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  hit.setOnTouchListener((v,e)->{
   switch(e.getActionMasked()){
    case MotionEvent.ACTION_DOWN:
     long gap=e.getEventTime()-firstUp;
     boolean pair=firstUp>0 && gap>=30 && gap<=330 && Math.abs(e.getRawX()-firstX)<=150;
     cancel();if(!ready())return false;
     second=pair;x=e.getRawX();y=e.getRawY();down=true;
     hit.postDelayed(trigger,650);break;
    case MotionEvent.ACTION_MOVE:
     if(moved(e))cancel();break;
    case MotionEvent.ACTION_UP:
     boolean tap=down && e.getEventTime()-e.getDownTime()<=230 && !moved(e) && ready();
     boolean launchGemini=tap && second;
     cancel();
     if(launchGemini){
      try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        .setClassName("com.google.android.apps.bard","com.google.android.apps.bard.shellapp.BardEntryPointActivity")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));}
      catch(RuntimeException ex){Toast.makeText(this,"无法打开 Gemini",Toast.LENGTH_SHORT).show();}
     }else if(tap){firstUp=e.getEventTime();firstX=x;}
     break;
    default:cancel();
   }
   return true;
  });
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(346,44,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
   WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
  p.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;p.setFitInsetsTypes(0);p.setTitle("NavHold-PLQ110");
  try{wm.addView(hit,p);active=true;orient();Repair.check(this);hit.postDelayed(()->Repair.check(this),6000);hit.postDelayed(()->Repair.check(this),30000);android.util.Log.i("NavHoldBoot","Overlay ready");}catch(RuntimeException e){stopSelf();}
 }
 final Runnable trigger=()->{
  if(!down||lock.isKeyguardLocked()||!hit.isShown()||hit.getDisplay()==null||hit.getDisplay().getRotation()!=0)return;
  down=false;long now=SystemClock.elapsedRealtime();if(now-last<1600)return;last=now;
  if(Repair.check(this)){hit.postDelayed(this::launch,950);return;}launch();
 };
 void launch(){
  if(!active||lock.isKeyguardLocked()||!hit.isShown()||hit.getDisplay()==null||hit.getDisplay().getRotation()!=0)return;
  try{startActivity(new Intent().setClassName("com.parallelc.micts","com.parallelc.micts.ui.activity.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
  catch(RuntimeException e){Toast.makeText(this,"无法启动 MiCTS",Toast.LENGTH_SHORT).show();}
 };
 long firstUp;float firstX;boolean second;
 boolean ready(){return active&&!lock.isKeyguardLocked()&&hit.isShown()&&hit.getDisplay()!=null&&hit.getDisplay().getRotation()==0;}
 boolean moved(MotionEvent e){
  if(e.getPointerCount()!=1||Math.abs(e.getRawX()-x)>25||Math.abs(e.getRawY()-y)>25)return true;
  for(int i=0;i<e.getHistorySize();i++)
   if(Math.abs(e.getHistoricalX(i)+e.getRawX()-e.getX()-x)>25||
      Math.abs(e.getHistoricalY(i)+e.getRawY()-e.getY()-y)>25)return true;
  return false;
 }
 void cancel(){firstUp=0;second=false;down=false;hit.removeCallbacks(trigger);}
 void orient(){cancel();hit.setVisibility(getResources().getConfiguration().orientation==Configuration.ORIENTATION_PORTRAIT?View.VISIBLE:View.GONE);}
 public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);orient();}
 public int onStartCommand(Intent i,int f,int id){if(!active||!Boot.enabled(this)){stopSelf();return START_NOT_STICKY;}android.util.Log.i("NavHoldBoot",i==null?"Sticky restart":"Service started");return START_STICKY;}
 public void onDestroy(){cancel();if(active)wm.removeViewImmediate(hit);active=false;super.onDestroy();}
}



