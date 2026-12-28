package local.plq.navhold;
import android.content.*;
import android.provider.Settings;
import android.util.Log;
import android.text.TextUtils;
final class Repair {
 static final String G="com.google.android.googlequicksearchbox/com.google.android.voiceinteraction.GsaVoiceInteractionService";
 static final String K="voice_interaction_service";
 static boolean check(Context c){
  if(!Hold.active||!Boot.enabled(c)||!Settings.canDrawOverlays(c))return false;
  try{
   ContentResolver r=c.getContentResolver();
   String a=Settings.Secure.getString(r,"assistant");
   if(!G.equals(a)){Log.i("NavHoldBoot","Assistant mismatch or unavailable; skipped");return false;}
   if(!TextUtils.isEmpty(Settings.Secure.getString(r,K))){Log.i("NavHoldBoot","Google selected; service nonempty, unchanged");return false;}
   c.getPackageManager().getServiceInfo(ComponentName.unflattenFromString(G),0);
   if(c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")!=0){Log.w("NavHoldBoot","Repair permission absent");return false;}
   if(!G.equals(Settings.Secure.getString(r,"assistant"))||!TextUtils.isEmpty(Settings.Secure.getString(r,K)))return false;
   boolean ok=Settings.Secure.putString(r,K,G);
   Log.i("NavHoldBoot","Restored empty Google service="+ok);return ok;
  }catch(Exception e){Log.w("NavHoldBoot","Repair skipped",e);return false;}
 }
}
