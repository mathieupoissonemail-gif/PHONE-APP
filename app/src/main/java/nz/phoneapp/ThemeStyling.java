package nz.phoneapp;
import android.widget.Button;
import android.widget.TextView;
/** Applies the selected theme recursively to Android views. */
final class ThemeStyling {
    private static final int ICE_BLUE = 0xFF9DDEFF;
    private ThemeStyling() {
    }
    static void applyAccents(android.view.View view, android.graphics.Typeface themeFont, int themeAccent, int themeText){
        if(themeFont!=null&&view instanceof TextView)((TextView)view).setTypeface(themeFont);
        if(view instanceof Button){
            Button b=(Button)view;
            b.setTextColor(themeAccent);
            b.setAllCaps(false);
            android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{
                b.isSelected()?0xFF16466B:0xFF102B45,0xFF030A16}
            );
            bg.setCornerRadius(12*view.getResources().getDisplayMetrics().density);
            bg.setStroke(b.isSelected()?3:1,b.isSelected()?0xFF55DFFF:0xFF3675A6);
            b.setShadowLayer(b.isSelected()?8:3,0,0,0xFF37BFFF);
            b.setBackground(bg);
        }
        if(view instanceof TextView && !(view instanceof Button) && !(view instanceof android.widget.EditText)){
            TextView t=(TextView)view;
            if(t.getCurrentTextColor()!=ICE_BLUE)t.setTextColor(themeText);
        }
        if(view instanceof android.widget.EditText){
            android.widget.EditText e=(android.widget.EditText)view;
            e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ICE_BLUE));
            e.setHintTextColor(0xFF8CA7B5);
        }
        if(view instanceof android.widget.ProgressBar)((android.widget.ProgressBar)view).setProgressTintList(android.content.res.ColorStateList.valueOf(ICE_BLUE));
        if(view instanceof android.view.ViewGroup){
            android.view.ViewGroup group=(android.view.ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++)applyAccents(group.getChildAt(i), themeFont, themeAccent, themeText);
        }
    }
    static void refreshThemeIcons(android.content.Context context, android.widget.LinearLayout themeTabs){
        if(themeTabs==null)return;
        String[] keys={
            "home","settings","chat","diagnostics","themes"}
        ;
        for(int i=0;i<themeTabs.getChildCount()&&i<keys.length;i++){
            android.view.View child=themeTabs.getChildAt(i);
            if(child instanceof NeonTab){
                NeonTab tab=(NeonTab)child;
                tab.art=null;
                java.io.File f=new ThemeStore(context).asset("icon."+keys[tab.index]);
                if(f!=null)try{
                    android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();
                    bounds.inJustDecodeBounds=true;
                    android.graphics.BitmapFactory.decodeFile(f.getPath(),bounds);
                    if(bounds.outWidth>0&&bounds.outHeight>0&&bounds.outWidth<=1024&&bounds.outHeight<=1024)tab.art=android.graphics.BitmapFactory.decodeFile(f.getPath());
                }
                catch(Exception ignored){
                }
                tab.invalidate();
            }
        }
    }
}
