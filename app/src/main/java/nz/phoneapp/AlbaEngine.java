package nz.phoneapp;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.*;
import com.k2fsa.sherpa.onnx.*;

/** Worker-thread-only Alba synthesis engine. */
final class AlbaEngine implements AutoCloseable {
 private final OfflineTts tts;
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
  OfflineTtsVitsModelConfig vits=OfflineTtsVitsModelConfig.builder()
   .setModel(store.model().getAbsolutePath()).setTokens(store.tokens().getAbsolutePath())
   .setDataDir(data.getAbsolutePath()).build();
  OfflineTtsModelConfig model=OfflineTtsModelConfig.builder().setVits(vits).setNumThreads(2).setProvider("cpu").build();
  tts=new OfflineTts(OfflineTtsConfig.builder().setModel(model).build());
 }
 private static void copyAssets(AssetManager assets,String path,File dest)throws IOException{
  String[] children=assets.list(path);
  if(children!=null&&children.length>0){
   if(!dest.isDirectory()&&!dest.mkdirs())throw new IOException("Cannot create "+dest);
   for(String child:children)copyAssets(assets,path+"/"+child,new File(dest,child));
  }else{
   try(InputStream in=assets.open(path);OutputStream out=new FileOutputStream(dest)){
    byte[] buffer=new byte[65536];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);
   }
  }
 }
 GeneratedAudio generate(String text){return tts.generate(text,0,1.0f);}
 public void close(){tts.release();}
}
