package nz.phoneapp;

import android.app.Activity;
import android.widget.Button;
import android.widget.TextView;

/** Handles HTTPS theme ZIP download, validation, installation and UI callbacks. */
final class ThemeDownloadController {
    private final Activity activity;
    ThemeDownloadController(Activity activity) { this.activity = activity; }
 void downloadTheme(Button onlineThemeButton, Button importThemeButton, TextView themeStatusView, Runnable refreshThemeName, Runnable onInstalled){
  android.widget.EditText url=new android.widget.EditText(activity);url.setHint("https://.../theme.zip");url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);url.setText(activity.getSharedPreferences("theme_visuals",Activity.MODE_PRIVATE).getString("themeUrl",""));
  new android.app.AlertDialog.Builder(activity).setTitle("Download theme ZIP").setView(url).setNegativeButton("Cancel",null).setPositiveButton("Download",(dialog,which)->{
   String address=url.getText().toString().trim();if(!address.startsWith("https://")){themeStatusView.setText("An HTTPS ZIP link is required.");return;}
   onlineThemeButton.setEnabled(false);importThemeButton.setEnabled(false);themeStatusView.setText("Downloading and validating theme...");
   new Thread(()->{String message;boolean success=false;java.net.HttpURLConnection connection=null;try{
    java.net.URL target=new java.net.URL(address);for(int redirects=0;;redirects++){if(!"https".equalsIgnoreCase(target.getProtocol())||redirects>5)throw new java.io.IOException("Unsafe redirect");connection=(java.net.HttpURLConnection)target.openConnection();connection.setInstanceFollowRedirects(false);connection.setConnectTimeout(15000);connection.setReadTimeout(30000);int code=connection.getResponseCode();if(code>=300&&code<400){String location=connection.getHeaderField("Location");connection.disconnect();if(location==null)throw new java.io.IOException("Missing redirect");target=new java.net.URL(target,location);continue;}if(code!=200)throw new java.io.IOException("HTTP "+code);break;}
    if(connection.getContentLengthLong()>110L*1024*1024)throw new java.io.IOException("ZIP too large");
    try(java.io.InputStream raw=connection.getInputStream();java.io.InputStream in=new java.io.FilterInputStream(raw){long count;private void check(int n)throws java.io.IOException{if(n>0&&(count+=n)>110L*1024*1024)throw new java.io.IOException("Download too large");}public int read()throws java.io.IOException{int n=super.read();check(n<0?0:1);return n;}public int read(byte[] b,int o,int l)throws java.io.IOException{int n=super.read(b,o,l);check(n);return n;}}){new ThemeStore(activity).install(in);}
    activity.getSharedPreferences("theme_visuals",Activity.MODE_PRIVATE).edit().putString("themeUrl",address).apply();success=true;message="Theme installed. Available offline.";
   }catch(Exception e){message="Download failed: "+e.getMessage();}finally{if(connection!=null)connection.disconnect();}
   final String status=message;final boolean installed=success;activity.runOnUiThread(()->{if(activity.isFinishing()||activity.isDestroyed())return;onlineThemeButton.setEnabled(true);importThemeButton.setEnabled(true);onlineThemeButton.setEnabled(true);themeStatusView.setText(status);refreshThemeName.run();if(installed){onInstalled.run();}});},"theme-download").start();
  }).show();
 }

 void importTheme(android.content.Intent data, Button importThemeButton, Button onlineThemeButton, TextView themeStatusView, Runnable refreshThemeName, Runnable onInstalled){
  if(data==null||data.getData()==null)return;
  android.net.Uri uri=data.getData();importThemeButton.setEnabled(false);onlineThemeButton.setEnabled(false);themeStatusView.setText("Validating theme...");
  new Thread(()->{String message;boolean success=false;try(java.io.InputStream in=activity.getContentResolver().openInputStream(uri)){if(in==null)throw new java.io.IOException("Cannot open ZIP");new ThemeStore(activity).install(in);message="Theme installed. Available offline.";success=true;}catch(Exception e){message="Theme installation failed: "+e.getMessage();}final String status=message;final boolean installed=success;activity.runOnUiThread(()->{if(activity.isFinishing()||activity.isDestroyed())return;importThemeButton.setEnabled(true);onlineThemeButton.setEnabled(true);themeStatusView.setText(status);refreshThemeName.run();if(installed){onInstalled.run();}});},"theme-install").start();
 }
}
