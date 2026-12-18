package com.alivpn.app;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.Gravity;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
public class MainActivity extends Activity {
 int bg=0xff101827, accent=0xff52e0c4;
 LinearLayout root; TextView status; Button action;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(12),0,dp(12));return t;}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
 root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(dp(24),dp(24),dp(24),dp(24));root.setBackgroundColor(bg);
 TextView title=label("ALI VPN",32,Color.WHITE);title.setTypeface(null,Typeface.BOLD);root.addView(title);
 root.addView(label("ADAPTIVE ENGINE  •  0.1",12,accent));
 status=label("VPN not connected",20,Color.WHITE);root.addView(status);
 action=new Button(this);action.setText("TEST NETWORK");action.setTextColor(bg);GradientDrawable d=new GradientDrawable();d.setColor(accent);d.setCornerRadius(dp(80));action.setBackground(d);root.addView(action,new LinearLayout.LayoutParams(dp(170),dp(170)));
 root.addView(label("Network diagnostics preview\nTunnel engine not integrated",14,0xffaab8cc));
 action.setOnClickListener(v->probe());setContentView(root);}
 void probe(){action.setEnabled(false);status.setText("Testing HTTPS…");new Thread(()->{StringBuilder r=new StringBuilder();for(String h:new String[]{"www.youtube.com","telegram.org","www.instagram.com","web.whatsapp.com"}){HttpsURLConnection c=null;try{c=(HttpsURLConnection)new URL("https://"+h).openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);c.setRequestMethod("HEAD");r.append(h).append(": HTTP ").append(c.getResponseCode());}catch(Exception e){r.append(h).append(": unavailable");}finally{if(c!=null)c.disconnect();}r.append("\n");}runOnUiThread(()->{status.setText(r.toString());action.setEnabled(true);});}).start();}
}
