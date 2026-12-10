package nz.phoneapp;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

// Step 1.1: Minimal screen. No AI or network activity yet.
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle savedState) {
  super.onCreate(savedState);
  LinearLayout screen = new LinearLayout(this);
  screen.setOrientation(LinearLayout.VERTICAL);
  int padding = (int)(24 * getResources().getDisplayMetrics().density);
  screen.setPadding(padding, padding, padding, padding);
  TextView title = new TextView(this);
  title.setText("Welcome to Phone App!");
  title.setTextSize(28);
  screen.addView(title);
  TextView version = new TextView(this);
  try { version.setText("Installed version: " + getPackageManager().getPackageInfo(getPackageName(), 0).versionName); }
  catch (android.content.pm.PackageManager.NameNotFoundException e) { version.setText("Version unavailable"); }
  screen.addView(version);
  TextView status = new TextView(this);
  status.setText("Update system not connected yet.");
  screen.addView(status);
  Button update = new Button(this);
  update.setText("Check for updates");
  update.setEnabled(false); // Enabled in step 1.5 when update checking exists.
  screen.addView(update);
  setContentView(screen);
 }
}
