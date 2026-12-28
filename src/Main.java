package local.plq.navhold;
import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
import android.net.Uri;
public class Main extends Activity {
 TextView status;
 protected void onCreate(Bundle b){
  super.onCreate(b);
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setGravity(Gravity.CENTER);box.setPadding(72,96,72,96);
  TextView title=new TextView(this);title.setText("横条圈搜");title.setTextSize(30);box.addView(title);
  status=new TextView(this);status.setTextSize(17);status.setPadding(0,48,0,64);box.addView(status);
  Button start=new Button(this);start.setText("开启快捷手势");box.addView(start,-1,-2);
  Button stop=new Button(this);stop.setText("关闭快捷手势");box.addView(stop,-1,-2);
  start.setOnClickListener(v->{
   if(!Settings.canDrawOverlays(this)){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));return;}
   Boot.set(this,true);startForegroundService(new Intent(this,Hold.class));finish();
  });
  stop.setOnClickListener(v->{Boot.set(this,false);stopService(new Intent(this,Hold.class));status.postDelayed(this::refresh,350);});
  setContentView(box);
 }
 protected void onResume(){super.onResume();refresh();}
 void refresh(){status.setText((Hold.active?"已开启 · 首次解锁后自动启动":Boot.enabled(this)?"服务未运行 · 点击开启重试":Settings.canDrawOverlays(this)?"已关闭":"需要允许显示在其他应用上层")+"\n\n竖屏解锁时，双击底部横条中央打开 Gemini，长按 0.65 秒唤起圈定即搜。滑动会取消识别。\n\n仅在 Google 仍是默认助理时修复空的交互服务。点击通知可管理，关闭手势也会关闭自启动。");}
}



