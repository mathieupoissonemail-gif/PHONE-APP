package nz.phoneapp;
import android.app.Activity;
/** Handles the two-file Alba model picker and background import. */
final class AlbaImportController {
    private final Activity activity;
    AlbaImportController(Activity activity) {
        this.activity = activity;
    }
    private android.net.Uri albaModelUri;
    volatile String importState="";
    void pickAlba(int request){
        android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(android.content.Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        activity.startActivityForResult(i,request);
    }
    void albaSelected(int request,int result,android.content.Intent data, java.util.function.Supplier<Brain> brainSupplier){
        if(result!=Activity.RESULT_OK||data==null||data.getData()==null){
            albaModelUri=null;
            return;
        }
        if(request==605){
            albaModelUri=data.getData();
            android.widget.Toast.makeText(activity,"Now select the Alba .onnx.json configuration",android.widget.Toast.LENGTH_LONG).show();
            pickAlba(606);
            return;
        }
        android.net.Uri model=albaModelUri,config=data.getData();
        albaModelUri=null;
        if(model==null)return;
        importState="Installing";
        new Thread(()->{
            String message;try{
                new AlbaModelStore(activity).importFiles(model,config);message="Alba files imported; initializing voice";}
            catch(Exception e){
                message="Alba import failed: "+e.getMessage();}
            importState=message.startsWith("Alba import failed")?"Error":"";
            final String status=message;activity.runOnUiThread(()->{
                if(!activity.isFinishing()&&!activity.isDestroyed()){
                    android.widget.Toast.makeText(activity,status,android.widget.Toast.LENGTH_LONG).show();Brain brain = brainSupplier.get();if(status.startsWith("Alba files imported")&&brain!=null&&brain.voice instanceof AlbaSophieVoice)((AlbaSophieVoice)brain.voice).reloadVoice();}
            }
            );}
        ,"alba-import").start();
    }
}
