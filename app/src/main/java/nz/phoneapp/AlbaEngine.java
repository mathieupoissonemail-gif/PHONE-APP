package nz.phoneapp;
import android.content.Context;
import android.content.res.AssetManager;
import java.io.*;
import com.k2fsa.sherpa.onnx.*;
/** Worker-thread-only Alba synthesis engine. */
final class AlbaEngine implements AutoCloseable {
    private final OfflineTts tts;
    private final android.content.SharedPreferences guard;
    AlbaEngine(Context context) throws IOException {
        AlbaModelStore store=new AlbaModelStore(context);
        if(!store.installed())throw new IOException("Alba voice not imported");
        File data=new File(context.getFilesDir(),"espeak-ng-data-v1");
        File ready=new File(data,".complete");
        if(!ready.isFile()){
            copyAssets(context.getAssets(),"espeak-ng-data",data);
            if(!new File(data,"phontab").isFile())throw new IOException("Missing phoneme table");
            if(!ready.createNewFile()&&!ready.isFile())throw new IOException("Cannot mark phonemizer ready");
        }
        OfflineTtsVitsModelConfig vits=new OfflineTtsVitsModelConfig();
        vits.setModel(store.model().getAbsolutePath());
        vits.setTokens(store.tokens().getAbsolutePath());
        vits.setDataDir(data.getAbsolutePath());
        OfflineTtsModelConfig model=new OfflineTtsModelConfig();
        model.setVits(vits);
        model.setNumThreads(2);
        model.setProvider("cpu");
        OfflineTtsConfig config=new OfflineTtsConfig();
        config.setModel(model);
        guard=context.getSharedPreferences("alba_native_guard",0);
        if(guard.getBoolean("initializing",false)||guard.getBoolean("synthesizing",false))throw new IOException("Previous Alba native operation interrupted; reinstall compatible voice to retry");
        if(!guard.edit().putBoolean("initializing",true).commit())throw new IOException("Cannot persist Alba initialization guard");
        try{
            VoiceTrace.mark("alba_native_constructor_begin");
            tts=new OfflineTts(null,config);
            VoiceTrace.mark("alba_native_constructor_complete");
        }finally{guard.edit().putBoolean("initializing",false).commit();}
    }
    private static void copyAssets(AssetManager assets,String path,File dest)throws IOException{
        String[] children=assets.list(path);
        if(children!=null&&children.length>0){
            if(!dest.isDirectory()&&!dest.mkdirs())throw new IOException("Cannot create "+dest);
            for(String child:children)copyAssets(assets,path+"/"+child,new File(dest,child));
        }
        else{
            try(InputStream in=assets.open(path);OutputStream out=new FileOutputStream(dest)){
                byte[] buffer=new byte[65536];
                int n;
                while((n=in.read(buffer))!=-1)out.write(buffer,0,n);
            }
        }
    }
    GeneratedAudio generate(String text){
        if(!guard.edit().putBoolean("synthesizing",true).commit())throw new IllegalStateException("Cannot persist Alba synthesis guard");
        try{return tts.generate(text,0,1.0f);}
        finally{guard.edit().putBoolean("synthesizing",false).commit();}
    }
    public void close(){
        tts.release();
    }
}
