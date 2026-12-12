package nz.phoneapp;
import android.app.Activity;
/** Exports diagnostic metrics through Android's document picker. */
final class DiagnosticsController {
    private final Activity activity;
    DiagnosticsController(Activity activity) {
        this.activity = activity;
    }
    private String pendingDiagnosticExport;
    void clearPendingExport() {
        pendingDiagnosticExport = null;
    }
    void exportDiagnostics(Brain brain){
        if(brain==null)return;
        pendingDiagnosticExport="Sophie diagnostics\n"+brain.metrics.toString();
        android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(android.content.Intent.CATEGORY_OPENABLE);
        i.setType("text/plain");
        i.putExtra(android.content.Intent.EXTRA_TITLE,"sophie-diagnostics.txt");
        activity.startActivityForResult(i,604);
    }
    void saveDiagnostics(Brain brain, android.content.Intent data){
        if(data==null||data.getData()==null||pendingDiagnosticExport==null)return;
        try(java.io.OutputStream out=activity.getContentResolver().openOutputStream(data.getData(),"wt")){
            if(out==null)throw new java.io.IOException("Cannot open destination");
            out.write(pendingDiagnosticExport.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            android.widget.Toast.makeText(activity,"Diagnostics exported",android.widget.Toast.LENGTH_SHORT).show();
        }
        catch(Exception e){
            if(brain!=null)brain.metric("Export error: "+e.getClass().getSimpleName());
            android.widget.Toast.makeText(activity,"Export failed",android.widget.Toast.LENGTH_SHORT).show();
        }
        finally{
            pendingDiagnosticExport=null;
        }
    }
}
