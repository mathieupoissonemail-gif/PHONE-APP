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
        status.setText(installedLabel()+"\n"+(enabled.isChecked()?"Development channel enabled":"Stable channel selected"));
        enabled.setOnCheckedChangeListener((button,on)->{
            if(on)new AlertDialog.Builder(activity).setTitle("Enable development builds?")
                .setMessage("Test builds may be unstable and replace your installed Sophie. Returning to stable requires a newer build.")
                .setPositiveButton("Enable",(d,w)->{prefs.edit().putBoolean("development",true).apply();check.setEnabled(true);discover();})
                .setNegativeButton("Cancel",(d,w)->enabled.setChecked(false)).setOnCancelListener(d->enabled.setChecked(false)).show();
            else {prefs.edit().putBoolean("development",false).apply();candidate=null;check.setEnabled(false);install.setEnabled(false);status.setText("Stable channel selected");}
        });
        check.setOnClickListener(v->discover());
        install.setOnClickListener(v->{JSONObject selected=candidate;if(selected!=null)new AlertDialog.Builder(activity).setTitle("Install test build?").setMessage(selected.optString("versionName")+" / "+selected.optInt("versionCode")).setPositiveButton("Continue",(d,w)->download(selected,new UpdateTransfer())).setNegativeButton("Cancel",null).show();});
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
        if(a==null||b==null||!a.matches("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}(\\.[0-9]{1,6})?")||!b.matches("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}(\\.[0-9]{1,6})?"))return -1;
        String[] x=a.split("\\."),y=b.split("\\.");
        for(int i=0;i<Math.max(x.length,y.length);i++){int cmp=Integer.compare(i<x.length?Integer.parseInt(x[i]):0,i<y.length?Integer.parseInt(y[i]):0);if(cmp!=0)return cmp;}return 0;
    }
    private String installedVersion()throws Exception{return activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionName;}
    private String installedLabel(){try{return "Installed "+installedVersion()+" (build "+installed()+")";}catch(Exception e){return "Installed build unavailable";}}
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
            JSONObject best=null;boolean incomplete=false;
            JSONObject m=new JSONObject(new String(read(DOWNLOAD+"development-channel/build-manifest.json",16384),"UTF-8"));
            int code=m.optInt("versionCode",-1);long size=m.optLong("size",-1);
            String tag=m.optString("tag");
            if(m.optInt("schema")!=1||!"signed".equals(m.optString("status"))||!tag.matches("source-run-[0-9]+-[0-9]+")||!m.optString("commit").matches("[0-9a-f]{40}")||!m.optString("versionName").matches("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}(\\.[0-9]{1,6})?")||!m.optString("ref").equals("refs/heads/draft-v"+m.optString("versionName"))||!activity.getPackageName().equals(m.optString("packageId"))||!"phone-app.apk".equals(m.optString("asset"))||!certificate().equalsIgnoreCase(m.optString("signingCertificateSha256"))||!m.optString("sha256").matches("[0-9a-f]{64}")||size<=0||size>LIMIT)throw new IOException("Invalid development manifest");
            if(code>installed()&&compareVersion(m.optString("versionName"),installedVersion())>=0){
                String[] parts=tag.split("-");
                JSONObject run=new JSONObject(new String(read(API+"actions/runs/"+parts[2]+"/attempts/"+parts[3],65536),"UTF-8"));
                if(!"completed".equals(run.optString("status"))||!"success".equals(run.optString("conclusion"))||!m.optString("commit").equals(run.optString("head_sha"))||!m.optString("ref").equals("refs/heads/"+run.optString("head_branch"))||!".github/workflows/step-1-1-build.yml".equals(run.optString("path"))||code!=100000L+run.optLong("run_number",-1)*100L+run.optInt("run_attempt",-1)||run.optInt("run_attempt",-1)!=Integer.parseInt(parts[3]))throw new IOException("Development build not verified yet; retry shortly");
                best=m;
            }
            JSONObject found=best;boolean partial=incomplete;ui(()->{if(!enabled()||!status.isAttachedToWindow())return;candidate=found;status.setText(installedLabel()+"\n"+(found==null?(partial?"Check incomplete; retry later":"No newer verified development build found in recent archives"):"Development "+found.optString("versionName")+" (build "+found.optInt("versionCode")+")\nCommit: "+found.optString("commit")+"\nBuilt: "+found.optString("builtAt")+"\nSigned candidate"));install.setEnabled(found!=null);});
        }catch(Exception e){ui(()->{if(enabled()&&status.isAttachedToWindow())status.setText("Development check failed: "+e.getMessage());});}finally{BUSY.set(false);ui(()->check.setEnabled(enabled()));}}).start();
    }
    private boolean currentHead(JSONObject m)throws Exception{
        String branch=m.getString("ref").substring("refs/heads/".length());
        JSONObject head=new JSONObject(new String(read(API+"branches/"+branch,65536),"UTF-8"));
        return m.getString("commit").equals(head.getJSONObject("commit").getString("sha"));
    }
    private boolean tryDelta(JSONObject m, File output, UpdateTransfer transfer) {
        File patch = null;
        try {
            transfer.reason="No compatible patch for this build";
            JSONObject d = m.optJSONObject("delta");
            JSONArray alternatives=m.optJSONArray("deltas");
            if(alternatives!=null) for(int i=0;i<Math.min(12,alternatives.length());i++){JSONObject option=alternatives.optJSONObject(i);if(option!=null&&option.optInt("baseVersionCode")==installed()){d=option;break;}}
            if (d == null || !"SPD1".equals(d.optString("format"))) return false;
            long size = d.getLong("size"), target = m.getLong("size");
            if (size <= 0 || size >= target || target > LIMIT ||
                !d.getString("sha256").matches("[0-9a-f]{64}") ||
                !d.getString("baseSha256").matches("[0-9a-f]{64}") ||
                !d.getString("asset").matches("phone-app(?:-[0-9]{1,10})?\\.spd") ||
                d.getInt("baseVersionCode") != installed()) return false;
            ApplicationInfo info = activity.getApplicationInfo();
            if (info.splitSourceDirs != null && info.splitSourceDirs.length != 0) return false;
            transfer.reason="Installed APK does not match the patch base";
            File base = new File(info.sourceDir);
            if (!ApkDelta.sha256(base).equals(d.getString("baseSha256"))) return false;
            transfer.reason="Patch download interrupted or unavailable";
            patch = File.createTempFile("development-", ".spd", activity.getCacheDir());
            ui(() -> status.setText("Downloading incremental update…"));
            HttpURLConnection c = (HttpURLConnection)new URL(DOWNLOAD + m.getString("tag") + "/" + d.getString("asset")).openConnection();
            c.setConnectTimeout(20000); c.setReadTimeout(60000);
            c.setRequestProperty("Accept-Encoding", "identity");
            try {
                if (c.getResponseCode() != 200) throw new IOException("Patch download unavailable");
                try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(patch)) {
                    byte[] buffer = new byte[65536]; int n; long total = 0;
                    while ((n = in.read(buffer)) != -1) {
                        transfer.patchBytes += n;
                        if(!enabled()) throw new IOException("Channel disabled");
                        total += n;
                        if (total > size) throw new IOException("Patch too large");
                        out.write(buffer, 0, n);
                    }
                    if (total != size) throw new IOException("Incomplete patch");
                }
            } finally { c.disconnect(); }
            ui(() -> status.setText("Reconstructing and verifying signed APK…"));
            transfer.reason="Patch reconstruction or integrity check failed";
            ApkDelta.apply(base, patch, output, d.getString("baseSha256"), d.getString("sha256"), m.getString("sha256"), target);
            transfer.reason="none";
            return true;
        } catch (Exception e) {
            output.delete();
            return false;
        } finally { if (patch != null) patch.delete(); }
    }

    private void fallback(JSONObject m, UpdateTransfer transfer) {
        if (!enabled() || candidate != m || !status.isAttachedToWindow()) return;
        status.setText(transfer.reason);
        new AlertDialog.Builder(activity).setTitle("Incremental update unavailable")
            .setMessage(transfer.reason + ". Retry the patch or download the full APK ("
                + m.optLong("size") + " bytes).")
            .setPositiveButton("Retry patch", (d,w)->choose(m,transfer,UpdateTransfer.Choice.RETRY))
            .setNeutralButton("Download full APK", (d,w)->choose(m,transfer,UpdateTransfer.Choice.FULL))
            .setNegativeButton("Cancel", (d,w)->choose(m,transfer,UpdateTransfer.Choice.CANCEL))
            .setOnCancelListener(d->choose(m,transfer,UpdateTransfer.Choice.CANCEL)).show();
    }

    private void choose(JSONObject m, UpdateTransfer transfer, UpdateTransfer.Choice choice) {
        if (candidate != m || !enabled()) return;
        if (transfer.choose(choice)) download(m,transfer);
        else status.setText("Update cancelled");
    }
    private void download(JSONObject m, UpdateTransfer transfer){
        if(!enabled())return;
        if(!activity.getPackageManager().canRequestPackageInstalls()){activity.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,android.net.Uri.parse("package:"+activity.getPackageName())));return;}
        if(pendingInstall(activity)||!BUSY.compareAndSet(false,true)){status.setText("Another update operation is running. Try again shortly.");return;}
        check.setEnabled(false);install.setEnabled(false);status.setText("Downloading development build...");
        new Thread(()->{boolean ask=false;File file=null;int sessionId=-1;PackageInstaller installer=activity.getPackageManager().getPackageInstaller();try{
            int code=m.getInt("versionCode");if(code<=installed()||compareVersion(m.getString("versionName"),installedVersion())<0)throw new IOException("Build is not newer");
            
            file=File.createTempFile("development-",".apk",activity.getCacheDir());
            long expected=m.getLong("size");long total=0;
            transfer.base=installed();
            if (!transfer.full() && !tryDelta(m,file,transfer)) {
                ask=true;
                return;
            }
            for(int attempt=0;transfer.full()&&attempt<4&&total<expected;attempt++){
                if(!enabled()) throw new IOException("Update cancelled");
                if(attempt>0) transfer.retries++;
                HttpURLConnection c=null;
                try{
                    total=file.length();
                    c=(HttpURLConnection)new URL(DOWNLOAD+m.getString("tag")+"/phone-app.apk").openConnection();
                    c.setConnectTimeout(20000);c.setReadTimeout(60000);c.setRequestProperty("Accept-Encoding","identity");
                    if(total>0)c.setRequestProperty("Range","bytes="+total+"-");
                    int response=c.getResponseCode();
                    if(response==200)total=0;
                    else if(response!=206||!String.valueOf(c.getHeaderField("Content-Range")).startsWith("bytes "+total+"-"))throw new IOException("Unexpected download response "+response);
                    try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(file,total>0)){
                        byte[] buffer=new byte[262144];int n;long last=android.os.SystemClock.elapsedRealtime(),lastBytes=total;
                        while((n=in.read(buffer))!=-1){transfer.fullBytes+=n;if(!enabled())throw new IOException("Update cancelled");total+=n;if(total>expected||total>LIMIT)throw new IOException("APK size mismatch");out.write(buffer,0,n);
                            long now=android.os.SystemClock.elapsedRealtime();if(now-last>=750){int percent=(int)(100*total/expected);double speed=(total-lastBytes)*1000.0/Math.max(1,now-last);long eta=speed>0?(long)Math.ceil((expected-total)/speed):-1;String detail=String.format(java.util.Locale.ROOT,"Downloading: %d%% · %.1f/%.1f MiB · %.2f MiB/s",percent,total/1048576.0,expected/1048576.0,speed/1048576.0)+(eta>=0?" · ~"+eta+"s remaining":"");ui(()->status.setText(detail));last=now;lastBytes=total;}
                        }
                    }
                    if(total!=expected)throw new IOException("Incomplete download");
                }catch(IOException e){total=file.length();if(attempt==3||total>expected)throw e;int retry=attempt+1;ui(()->status.setText("Connection interrupted; retry "+retry+"/3"));Thread.sleep(1500L*retry);}
                finally{if(c!=null)c.disconnect();}
            }
            ui(()->status.setText("Download complete; verifying integrity and signing…"));
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            try(InputStream in=new FileInputStream(file)){byte[] buffer=new byte[65536];int n;while((n=in.read(buffer))!=-1)digest.update(buffer,0,n);}
            if(file.length()!=expected||!hex(digest.digest()).equals(m.getString("sha256")))throw new IOException("APK integrity mismatch");
            PackageInfo p=activity.getPackageManager().getPackageArchiveInfo(file.getPath(),PackageManager.GET_SIGNATURES);
            if(p==null||!activity.getPackageName().equals(p.packageName)||p.versionCode!=code||!m.getString("versionName").equals(p.versionName)||p.signatures==null||p.signatures.length!=1||!certificate().equals(hex(MessageDigest.getInstance("SHA-256").digest(p.signatures[0].toByteArray())))||code<=installed()||!enabled())throw new IOException("APK identity or channel mismatch");
            ui(()->status.setText("Verified; preparing Android installation…"));
            PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);params.setAppPackageName(activity.getPackageName());sessionId=installer.createSession(params);
            try(PackageInstaller.Session session=installer.openSession(sessionId)){try(InputStream in=new FileInputStream(file);OutputStream out=session.openWrite("base.apk",0,file.length())){byte[] b=new byte[262144];int n;while((n=in.read(b))!=-1)out.write(b,0,n);session.fsync(out);}
                if(!enabled()||code<=installed())throw new IOException("Update channel or installed version changed");
                Intent callback=new Intent(activity,MainActivity.InstallReceiver.class);PendingIntent pending=PendingIntent.getBroadcast(activity,sessionId,callback,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE);session.commit(pending.getIntentSender());}
            sessionId=-1;ui(()->status.setText("Confirm installation in Android."));
        }catch(Exception e){if(sessionId>=0)try{installer.abandonSession(sessionId);}catch(Exception ignored){}ui(()->status.setText("Development install failed: "+e.getMessage()));}
        finally{
            if(file!=null)file.delete();
            android.util.Log.i("SophieUpdates",transfer.summary());
            boolean offer=ask;
            BUSY.set(false);
            ui(()->{
                check.setEnabled(enabled());
                install.setEnabled(enabled()&&candidate!=null);
                if(offer) fallback(m,transfer);
            });
        }}).start();
    }
}
