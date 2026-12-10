package nz.phoneapp;
import android.app.Activity;
import android.net.Uri;
import java.io.*;
import java.util.zip.*;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.SpeechService;
import org.vosk.android.RecognitionListener;

final class VoskInput {
 final Activity a;
 Model model;
 Recognizer rec;
 SpeechService service;
 boolean closed;
 VoskInput(Activity a){this.a=a;}
 File root(){return new File(a.getFilesDir(),"vosk-en");}
 boolean ready(){return new File(root(),"am/final.mdl").isFile() && new File(root(),"conf/model.conf").isFile();}
 static void erase(File f){File[] children=f.listFiles();if(children!=null)for(File c:children)erase(c);f.delete();}
 void install(Uri uri) throws Exception {
  File tmp=new File(a.getFilesDir(),"vosk-stage");erase(tmp);if(!tmp.mkdirs())throw new IOException("Cannot create model folder");
  long total=0;int entries=0;
  try{
   try(InputStream raw=a.getContentResolver().openInputStream(uri)){
    if(raw==null)throw new IOException("Cannot open ZIP");
    try(ZipInputStream zip=new ZipInputStream(raw)){
     ZipEntry e;byte[] buf=new byte[8192];
     while((e=zip.getNextEntry())!=null){
      if(++entries>10000)throw new IOException("Too many ZIP entries");
      String name=e.getName();
      if(name.startsWith("vosk-model-small-en-us-0.15/"))name=name.substring("vosk-model-small-en-us-0.15/".length());
      if(name.isEmpty())continue;
      File out=new File(tmp,name);
      if(!out.getCanonicalPath().startsWith(tmp.getCanonicalPath()+File.separator))throw new IOException("Unsafe ZIP path");
      if(e.isDirectory()){out.mkdirs();continue;}
      out.getParentFile().mkdirs();
      try(OutputStream dest=new FileOutputStream(out)){int n;while((n=zip.read(buf))!=-1){total+=n;if(total>250L*1024*1024)throw new IOException("Model too large");dest.write(buf,0,n);}}
     }
    }
   }
   if(!new File(tmp,"am/final.mdl").isFile()||!new File(tmp,"conf/model.conf").isFile())throw new IOException("Select the Vosk small English model ZIP");
   try(Model check=new Model(tmp.getAbsolutePath())){}
   File old=new File(a.getFilesDir(),"vosk-old");erase(old);
   if(root().exists()&&!root().renameTo(old))throw new IOException("Cannot replace model");
   if(!tmp.renameTo(root())){old.renameTo(root());throw new IOException("Cannot save model");}
   erase(old);
  }finally{erase(tmp);}
 }
 interface Callback {void result(String text,String error);}
 void start(Callback cb) throws Exception {
  if(closed)throw new IOException("Recognition closed");
  stop();
  if(model==null)model=new Model(root().getAbsolutePath());
  rec=new Recognizer(model,16000f);
  service=new SpeechService(rec,16000f);
  java.util.concurrent.atomic.AtomicBoolean done=new java.util.concurrent.atomic.AtomicBoolean();
  boolean started=service.startListening(new RecognitionListener(){
   void finish(String text,String error){if(done.compareAndSet(false,true))a.runOnUiThread(()->{if(!closed){stop();cb.result(text,error);}});}
   public void onPartialResult(String s){}
   public void onResult(String s){try{String t=new org.json.JSONObject(s).optString("text").trim();if(!t.isEmpty())finish(t,null);}catch(Exception e){finish(null,e.getMessage());}}
   public void onFinalResult(String s){onResult(s);finish(null,"No speech recognized");}
   public void onError(Exception e){finish(null,e.getMessage());}
   public void onTimeout(){finish(null,"No speech recognized");}
  },20000);
  if(!started){stop();throw new IOException("Microphone could not start");}
 }
 void stop(){if(service!=null){service.stop();service.shutdown();service=null;}if(rec!=null){rec.close();rec=null;}}
 void reset(){stop();if(model!=null){model.close();model=null;}}
 void close(){closed=true;reset();}
}
