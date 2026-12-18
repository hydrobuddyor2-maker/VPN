package com.alivpn.app;
import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.Gravity;
import com.wireguard.android.backend.GoBackend;
import com.wireguard.android.backend.Tunnel;
import com.wireguard.config.Config;
import java.io.InputStream;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
public class MainActivity extends Activity {
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 static GoBackend backend;
 static Config config;
 static volatile boolean busy=false;
 static volatile Tunnel.State state=Tunnel.State.DOWN;
 static final Tunnel tunnel=new Tunnel(){
 public String getName(){return "alivpn";}
 public void onStateChange(Tunnel.State s){state=s;}
 };
 int bg=0xff101827,accent=0xff52e0c4;
 TextView status; Button action,load;
 final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 final Runnable refresh=new Runnable(){public void run(){render();handler.postDelayed(this,500);}};
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(12),0,dp(12));return t;}
 public void onCreate(Bundle b){super.onCreate(b);
 if(backend==null)backend=new GoBackend(getApplicationContext());
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(dp(24),dp(24),dp(24),dp(24));root.setBackgroundColor(bg);
 TextView title=label("ALI VPN",32,Color.WHITE);title.setTypeface(null,Typeface.BOLD);root.addView(title);
 root.addView(label("WIREGUARD • 0.2",12,accent));status=label("",20,Color.WHITE);root.addView(status);
 action=new Button(this);action.setTextColor(bg);GradientDrawable d=new GradientDrawable();d.setColor(accent);d.setCornerRadius(dp(85));action.setBackground(d);root.addView(action,new LinearLayout.LayoutParams(dp(170),dp(170)));
 load=new Button(this);load.setText("Import WireGuard config");root.addView(load);
 root.addView(label("Authorized server required. Tunnel up does not guarantee internet access.",14,0xffaab8cc));
 load.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,10);});
 action.setOnClickListener(v->{if(busy)return;if(state==Tunnel.State.UP){change(false);return;}if(config==null)return;Intent i=VpnService.prepare(this);if(i!=null)startActivityForResult(i,11);else change(true);});
 setContentView(root);render();}
 protected void onResume(){super.onResume();handler.post(refresh);}
 protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
 void render(){if(status==null)return;status.setText(busy?"Working…":state==Tunnel.State.UP?"Tunnel active — access unverified":config==null?"Import a configuration":"Ready to connect");action.setText(state==Tunnel.State.UP?"DISCONNECT":"CONNECT");action.setEnabled(!busy&&(config!=null||state==Tunnel.State.UP));load.setEnabled(!busy&&state!=Tunnel.State.UP);}
 protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(result!=RESULT_OK)return;if(request==11){change(true);return;}if(request==10&&data!=null&&data.getData()!=null){busy=true;render();worker.execute(()->{try(InputStream in=getContentResolver().openInputStream(data.getData())){if(in==null)throw new java.io.IOException();config=Config.parse(in);}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"Invalid configuration",Toast.LENGTH_LONG).show());}finally{busy=false;runOnUiThread(this::render);}});}}
 void change(boolean up){busy=true;render();worker.execute(()->{try{state=backend.setState(tunnel,up?Tunnel.State.UP:Tunnel.State.DOWN,up?config:null);}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"Tunnel operation failed",Toast.LENGTH_LONG).show());}finally{busy=false;runOnUiThread(this::render);}});}
}
