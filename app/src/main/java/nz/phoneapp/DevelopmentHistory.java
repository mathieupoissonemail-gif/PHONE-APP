package nz.phoneapp;
import android.app.Activity;
import android.widget.*;
import android.view.View;
final class DevelopmentHistory {
    static void populate(Activity a,LinearLayout parent){
        TextView title=new TextView(a);
        title.setText("Development history");
        title.setTextSize(24);
        parent.addView(title);
        try(java.io.InputStream in=a.getAssets().open("development-history.md");java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8))){
            LinearLayout section=null;
            String line;
            while((line=reader.readLine())!=null){
                if(line.startsWith("## ")){
                    Button heading=new Button(a);
                    heading.setAllCaps(false);
                    heading.setText(line.substring(3));
                    parent.addView(heading);
                    LinearLayout body=new LinearLayout(a);
                    body.setOrientation(1);
                    body.setVisibility(View.GONE);
                    parent.addView(body);
                    heading.setOnClickListener(v->body.setVisibility(body.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
                    section=body;
                }
                else if(!line.trim().isEmpty()){
                    TextView row=new TextView(a);
                    row.setText(line.replace("- [ ]","○").replace("- [x]","✓"));
                    row.setPadding(12,6,12,6);
                    (section==null?parent:section).addView(row);
                }
            }
        }
        catch(java.io.IOException e){
            TextView error=new TextView(a);
            error.setText("History unavailable: "+e.getMessage());
            parent.addView(error);
        }
    }
}
