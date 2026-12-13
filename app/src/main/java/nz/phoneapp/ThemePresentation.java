package nz.phoneapp;
import android.app.Activity;
/** Owns optional theme sounds and startup animation. */
final class ThemePresentation {
    private final Activity activity;
    ThemePresentation(Activity activity) {
        this.activity = activity;
    }
    private android.media.MediaPlayer themeSound;
    void playThemeSound(){
        if(!activity.getSharedPreferences("theme_visuals",Activity.MODE_PRIVATE).getBoolean("sounds",false))return;
        java.io.File f=new ThemeStore(activity).asset("sound.notification");
        if(f==null)return;
        try{
            if(themeSound!=null)themeSound.release();
            themeSound=new android.media.MediaPlayer();
            themeSound.setDataSource(f.getPath());
            themeSound.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build());
            themeSound.setOnPreparedListener(p->{if(themeSound==p&&!activity.isDestroyed()&&!activity.isFinishing())p.start();});
            themeSound.setOnErrorListener((p,what,extra)->{if(themeSound==p){themeSound=null;p.release();}return true;});
            themeSound.setOnCompletionListener(p->{
                if(themeSound==p){
                    themeSound=null;p.release();}
            }
            );
            themeSound.prepareAsync();
        }
        catch(Exception ignored){
            if(themeSound!=null){
                themeSound.release();
                themeSound=null;
            }
        }
    }
    void showThemeStartup(){
        java.io.File f=new ThemeStore(activity).asset("startup");
        if(f==null)return;
        android.graphics.Bitmap b=android.graphics.BitmapFactory.decodeFile(f.getPath());
        if(b==null)return;
        android.widget.FrameLayout content=activity.findViewById(android.R.id.content);
        android.widget.ImageView splash=new android.widget.ImageView(activity);
        splash.setImageBitmap(b);
        splash.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        splash.setBackgroundColor(0xFF071225);
        content.addView(splash,new android.widget.FrameLayout.LayoutParams(-1,-1));
        int style=0;
        try{
            org.json.JSONObject v=new ThemeStore(activity).manifest().optJSONObject("visuals");
            if(v!=null)style=v.optInt("loading",0);
        }
        catch(Exception ignored){
        }
        if(style==1){
            splash.setScaleX(.85f);
            splash.setScaleY(.85f);
            splash.animate().scaleX(1).scaleY(1).setDuration(450).start();
        }
        else if(style==2){
            splash.setTranslationY(40);
            splash.animate().translationY(0).setDuration(450).start();
        }
        else{
            splash.setAlpha(0);
            splash.animate().alpha(1).setDuration(350).start();
        }
        splash.postDelayed(()->{
            if(!activity.isDestroyed())splash.animate().alpha(0).setDuration(250).withEndAction(()->content.removeView(splash)).start();}
        ,1000);
    }
    void close() {
        if (themeSound != null) {
            themeSound.release();
            themeSound = null;
        }
    }
}
