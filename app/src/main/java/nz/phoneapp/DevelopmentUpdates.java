package nz.phoneapp;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.security.*;

final class DevelopmentUpdates {
    private static final String API="https://api.github.com/repos/mathieupoissonemail-gif/PHONE-APP/";
    private static final String DOWNLOAD="https://github.com/mathieupoissonemail-gif/PHONE-APP/releases/download/";
    private static final long LIMIT=200L*1024*1024;
    static final java.util.concurrent.atomic.AtomicBoolean BUSY=new java.util.concurrent.atomic.AtomicBoolean();
    static boolean pendingInstall(Context c){return !c.getPackageManager().getPackageInstaller().getMySessions().isEmpty();}
    private final Activity activity;
    private TextView status;
    private Button check, install;
    private JSONObject candidate;
    private static long lastAutomaticCheck;
    private android.net.ConnectivityManager.NetworkCallback networkCallback;
    DevelopmentUpdates(Activity activity){this.activity=activity;}
    void attach(LinearLayout screen){
        Switch enabled=new Switch(activity);
        enabled.setText("Development update channel");
        android.content.SharedPreferences prefs=activity.getSharedPreferences("update_channel",0);
        enabled.setChecked(prefs.getBoolean("development",false));
        screen.addView(enabled);
        status=new TextView(activity);
        screen.addView(status);
        check=new Button(activity);check.setText("Check development builds");screen.addView(check);
        install=new Button(activity);install.setText("Install development build");screen.addView(install);
        install.setEnabled(false);
        check.setEnabled(enabled.isChecked());
        status.setText(enabled.isChecked()?"Development channel enabled":"Stable channel selected");
        enabled.setOnCheckedChangeListener((button,on)->{
            if(on)new AlertDialog.Builder(activity).setTitle("Enable development builds?")
                .setMessage("Test builds may be unstable and replace your installed Sophie. Returning to stable requires a newer build.")
                .setPositiveButton("Enable",(d,w)->{prefs.edit().putBoolean("development",true).apply();check.setEnabled(true);discover();})
                .setNegativeButton("Cancel",(d,w)->enabled.setChecked(false)).setOnCancelListener(d->enabled.setChecked(false)).show();
            else {prefs.edit().putBoolean("development",false).apply();candidate=null;check.setEnabled(false);install.setEnabled(false);status.setText("Stable channel selected");}
        });
        check.setOnClickListener(v->discover());
        install.setOnClickListener(v->{JSONObject selected=candidate;if(selected!=null)new AlertDialog.Builder(activity).setTitle("Install test build?").setMessage(selected.optString("versionName")+" / "+selected.optInt("versionCode")).setPositiveButton("Continue",(d,w)->download(selected)).setNegativeButton("Cancel",null).show();});
        if(enabled.isChecked())automaticCheck();
        if(screen.isAttachedToWindow())registerNetwork();
        screen.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(android.view.View v){if(enabled()&&!BUSY.get())automaticCheck(); registerNetwork();}
            public void onViewDetachedFromWindow(android.view.View v){unregisterNetwork();}
        });
    }
    private void registerNetwork(){
        if(networkCallback!=null)return;
        android.net.ConnectivityManager cm=(android.net.ConnectivityManager)activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        if(cm==null)return;
        networkCallback=new android.net.ConnectivityManager.NetworkCallback(){
            @Override public void onAvailable(android.net.Network network){ui(()->{if(enabled()&&!BUSY.get())automaticCheck();});}
        };
        try{cm.registerDefaultNetworkCallback(networkCallback);}catch(RuntimeException e){networkCallback=null;}
    }
    private void unregisterNetwork(){
        if(networkCallback==null)return;
        android.net.ConnectivityManager cm=(android.net.ConnectivityManager)activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        try{if(cm!=null)cm.unregisterNetworkCallback(networkCallback);}catch(RuntimeException ignored){}finally{networkCallback=null;}
    }
    private boolean enabled(){return activity.getSharedPreferences("update_channel",0).getBoolean("development",false);}
    private void ui(Runnable r){activity.runOnUiThread(()->{if(!activity.isFinishing()&&!activity.isDestroyed())r.run();});}
    private static byte[] read(String url,int max)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(20000);
        try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>max)throw new IOException("Metadata too large");out.write(b,0,n);}return out.toByteArray();
        }finally{c.disconnect();}
    }
    static int compareVersion(String a,String b){
        if(a==null||b==null||!a.matches("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}")||!b.matches("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}"))return -1;
        String[] x=a.split("\\."),y=b.split("\\.");
        for(int i=0;i<3;i++){int cmp=Integer.compare(Integer.parseInt(x[i]),Integer.parseInt(y[i]));if(cmp!=0)return cmp;}return 0;
    }
    private String installedVersion()throws Exception{return activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionName;}
    private int installed()throws Exception{return activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionCode;}
    private static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(java.util.Locale.ROOT,"%02x",x&255));return s.toString();}
    private String certificate()throws Exception{
        PackageInfo p=activity.getPackageManager().getPackageInfo(activity.getPackageName(),PackageManager.GET_SIGNATURES);
        if(p.signatures==null||p.signatures.length!=1)throw new IOException("Unsupported signing identity");
        return hex(MessageDigest.getInstance("SHA-256").digest(p.signatures[0].toByteArray()));
    }
    private void automaticCheck(){long now=android.os.SystemClock.elapsedRealtime();if(lastAutomaticCheck!=0&&now-lastAutomaticCheck<60000)return;lastAutomaticCheck=now;discover();}
    private void discover(){
        if(!enabled())return;
        if(!BUSY.compareAndSet(false,true)){status.setText("Another update operation is running. Try again shortly.");return;}
        candidate=null;check.setEnabled(false);install.setEnabled(false);status.setText("Checking signed development builds...");
        new Thread(()->{try{
            JSONArray releases=new JSONArray();
            for(int page=1;page<=3;page++){JSONArray batch=new JSONArray(new String(read(API+"releases?per_page=30&page="+page,2*1024*1024),"UTF-8"));for(int j=0;j<batch.length();j++)releases.put(batch.getJSONObject(j));if(batch.length()<30)break;}
            JSONObject best=null;int current=installed();String cert=certificate();String currentVersion=installedVersion();int runChecks=0;boolean incomplete=false;
            for(int i=0;i<releases.length();i++){
                JSONObject r=releases.getJSONObject(i);String tag=r.optString("tag_name");
                if(r.optBoolean("draft")||!r.optBoolean("prerelease")||!tag.matches("source-run-[0-9]+-[0-9]+"))continue;
                JSONArray assets=r.optJSONArray("assets");if(assets==null)continue;
                JSONObject apk=null,manifest=null;
                for(int j=0;j<assets.length();j++){JSONObject a=assets.getJSONObject(j);if("phone-app.apk".equals(a.optString("name")))apk=a;if("build-manifest.json".equals(a.optString("name")))manifest=a;}
                if(apk==null||manifest==null||!"uploaded".equals(apk.optString("state"))||!"uploaded".equals(manifest.optString("state")))continue;
                String base=DOWNLOAD+tag+"/";
                if(! (base+"build-manifest.json").equals(manifest.optString("browser_download_url"))||!(base+"phone-app.apk").equals(apk.optString("browser_download_url")))continue;
                JSONObject m;
                try{m=new JSONObject(new String(read(base+"build-manifest.json",16384),"UTF-8"));}catch(Exception e){continue;}
                int code=m.optInt("versionCode",-1);long size=m.optLong("size",-1);
                if(best!=null&&code<=best.optInt("versionCode"))continue;
                if(m.optInt("schema")!=1||!"signed".equals(m.optString("status"))||!tag.equals(m.optString("tag"))||!m.optString("ref").matches("refs/heads/draft-v1\\.0\\.[0-9]+")||!m.optString("commit").matches("[0-9a-f]{40}")||!m.optString("versionName").matches("[0-9]+\\.[0-9]+\\.[0-9]+")||!activity.getPackageName().equals(m.optString("packageId"))||!"phone-app.apk".equals(m.optString("asset"))||!cert.equalsIgnoreCase(m.optString("signingCertificateSha256"))||!m.optString("sha256").matches("[0-9a-f]{64}")||size<=0||size>LIMIT||size!=apk.optLong("size")||code<=current)continue;
                if(compareVersion(m.optString("versionName"),currentVersion)<0||!m.optString("ref").equals("refs/heads/draft-v"+m.optString("versionName")))continue;
                String[] parts=tag.split("-");
                if(runChecks++>=15){incomplete=true;break;}
                JSONObject run;
                try{run=new JSONObject(new String(read(API+"actions/runs/"+parts[2]+"/attempts/"+parts[3],65536),"UTF-8"));}catch(Exception e){incomplete=true;break;}
                if(!"completed".equals(run.optString("status"))||!"success".equals(run.optString("conclusion"))||!m.optString("commit").equals(run.optString("head_sha"))||!m.optString("ref").equals("refs/heads/"+run.optString("head_branch"))||!".github/workflows/step-1-1-build.yml".equals(run.optString("path"))||code!=100000L+run.optLong("run_number",-1)*100L+run.optInt("run_attempt",-1)||run.optInt("run_attempt",-1)!=Integer.parseInt(parts[3]))continue;
                if(!("sha256:"+m.optString("sha256")).equals(apk.optString("digest")))continue;
                if(!currentHead(m))continue;
                if(best==null||code>best.optInt("versionCode"))best=m;
            }
            JSONObject found=best;boolean partial=incomplete;ui(()->{if(!enabled()||!status.isAttachedToWindow())return;candidate=found;status.setText(found==null?(partial?"Check incomplete; retry later":"No newer verified development build found in recent archives"):"Development "+found.optString("versionName")+" (build "+found.optInt("versionCode")+")\nCommit: "+found.optString("commit")+"\nBuilt: "+found.optString("builtAt")+"\nSigned candidate");install.setEnabled(found!=null);});
        }catch(Exception e){ui(()->{if(enabled()&&status.isAttachedToWindow())status.setText("Development check failed: "+e.getMessage());});}finally{BUSY.set(false);ui(()->check.setEnabled(enabled()));}}).start();
    }
    private boolean currentHead(JSONObject m)throws Exception{
        String branch=m.getString("ref").substring("refs/heads/".length());
        JSONObject head=new JSONObject(new String(read(API+"branches/"+branch,65536),"UTF-8"));
        return m.getString("commit").equals(head.getJSONObject("commit").getString("sha"));
    }
    private void download(JSONObject m){
        if(!enabled())return;
        if(!activity.getPackageManager().canRequestPackageInstalls()){activity.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,android.net.Uri.parse("package:"+activity.getPackageName())));return;}
        if(pendingInstall(activity)||!BUSY.compareAndSet(false,true)){status.setText("Another update operation is running. Try again shortly.");return;}
        check.setEnabled(false);install.setEnabled(false);status.setText("Downloading development build...");
        new Thread(()->{File file=null;int sessionId=-1;PackageInstaller installer=activity.getPackageManager().getPackageInstaller();try{
            int code=m.getInt("versionCode");if(code<=installed()||compareVersion(m.getString("versionName"),installedVersion())<0)throw new IOException("Build is not newer");
            if(!currentHead(m))throw new IOException("Development build superseded; check again");
            file=File.createTempFile("development-",".apk",activity.getCacheDir());
            HttpURLConnection c=(HttpURLConnection)new URL(DOWNLOAD+m.getString("tag")+"/phone-app.apk").openConnection();c.setConnectTimeout(15000);c.setReadTimeout(30000);
            MessageDigest digest=MessageDigest.getInstance("SHA-256");long total=0,expected=m.getLong("size");
            try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(file)){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){total+=n;if(total>expected||total>LIMIT)throw new IOException("APK size mismatch");digest.update(b,0,n);out.write(b,0,n);}}finally{c.disconnect();}
            if(total!=expected||!hex(digest.digest()).equals(m.getString("sha256")))throw new IOException("APK integrity mismatch");
            PackageInfo p=activity.getPackageManager().getPackageArchiveInfo(file.getPath(),PackageManager.GET_SIGNATURES);
            if(p==null||!activity.getPackageName().equals(p.packageName)||p.versionCode!=code||!m.getString("versionName").equals(p.versionName)||p.signatures==null||p.signatures.length!=1||!certificate().equals(hex(MessageDigest.getInstance("SHA-256").digest(p.signatures[0].toByteArray())))||code<=installed()||!enabled())throw new IOException("APK identity or channel mismatch");
            PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);params.setAppPackageName(activity.getPackageName());sessionId=installer.createSession(params);
            try(PackageInstaller.Session session=installer.openSession(sessionId)){try(InputStream in=new FileInputStream(file);OutputStream out=session.openWrite("base.apk",0,file.length())){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);session.fsync(out);}
                if(!enabled()||code<=installed()||!currentHead(m))throw new IOException("Update channel, installed version or branch changed");
                Intent callback=new Intent(activity,MainActivity.InstallReceiver.class);PendingIntent pending=PendingIntent.getBroadcast(activity,sessionId,callback,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE);session.commit(pending.getIntentSender());}
            sessionId=-1;ui(()->status.setText("Confirm installation in Android."));
        }catch(Exception e){if(sessionId>=0)try{installer.abandonSession(sessionId);}catch(Exception ignored){}ui(()->status.setText("Development install failed: "+e.getMessage()));}
        finally{if(file!=null)file.delete();BUSY.set(false);ui(()->{check.setEnabled(enabled());install.setEnabled(enabled()&&candidate!=null);});}}).start();
    }
}
