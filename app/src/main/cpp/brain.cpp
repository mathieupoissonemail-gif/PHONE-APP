#include <jni.h>
#include "llama.h"
#include <string>
#include <vector>
#include <mutex>
#include <chrono>
#include <algorithm>
static std::mutex lock;
static llama_model *model=nullptr;
static std::string loaded;
extern "C" JNIEXPORT jbyteArray JNICALL Java_nz_phoneapp_Brain_generate(JNIEnv *e,jclass,jstring path,jbyteArray input,jobject callback){
 std::lock_guard<std::mutex> guard(lock);
 auto cls=e->GetObjectClass(callback);
 auto timing=e->GetMethodID(cls,"timing","(Ljava/lang/String;J)V");
 if(!timing)return nullptr;
 auto clock=[](){return std::chrono::steady_clock::now();};
 auto report=[&](const char* label,std::chrono::steady_clock::time_point start){auto ms=std::chrono::duration_cast<std::chrono::milliseconds>(clock()-start).count();auto s=e->NewStringUTF(label);e->CallVoidMethod(callback,timing,s,(jlong)ms);e->DeleteLocalRef(s);};
 auto loadStart=clock();
 const char *p=e->GetStringUTFChars(path,nullptr); std::string file(p); e->ReleaseStringUTFChars(path,p);
 auto fail=[&](const char *msg)->jbyteArray{e->ThrowNew(e->FindClass("java/lang/IllegalStateException"),msg);return nullptr;};
 static bool init=false;if(!init){llama_backend_init();init=true;}
 if(!model||loaded!=file){if(model)llama_model_free(model);model=llama_model_load_from_file(file.c_str(),llama_model_default_params());loaded=file;}
 report("Model/backend preparation",loadStart);
 if(!model)return fail("Cannot load GGUF model");
 auto contextStart=clock();
 std::string q(e->GetArrayLength(input),' ');e->GetByteArrayRegion(input,0,q.size(),reinterpret_cast<jbyte*>(q.data()));
 std::string prompt="<|im_start|>system\nYou are Sophie, an AI assistant. The human is a separate person. In human messages, I and my refer to the human, not Sophie. Never invent personal facts. If unknown, say you do not know. Answer briefly.<|im_end|>\n<|im_start|>user\n"+q+"<|im_end|>\n<|im_start|>assistant\n";
 auto vocab=llama_model_get_vocab(model);std::vector<llama_token> tokens(1536);
 int n=llama_tokenize(vocab,prompt.data(),prompt.size(),tokens.data(),tokens.size(),false,true);
 if(n<=0)return fail("Question too long or tokenization failed");
 auto cp=llama_context_default_params();cp.n_ctx=2048;cp.n_batch=1536;cp.n_threads=4;cp.n_threads_batch=4;
 auto ctx=llama_init_from_model(model,cp);if(!ctx)return fail("Not enough memory for context");
 report("Tokenization and context creation",contextStart);
 auto callbackClass=e->GetObjectClass(callback); auto onChunk=e->GetMethodID(callbackClass,"onChunk","([B)V"); if(!onChunk){llama_free(ctx);return nullptr;}
 auto cancelled=e->GetMethodID(callbackClass,"cancelled","()Z");if(!cancelled){llama_free(ctx);return nullptr;}
 auto isCancelled=[&](){return e->CallBooleanMethod(callback,cancelled)||e->ExceptionCheck();};
 auto sampler=llama_sampler_init_greedy();std::string out;auto prefillStart=clock();bool ok=true;for(int offset=0;offset<n&&!isCancelled();offset+=32){int count=std::min(32,n-offset);if(llama_decode(ctx,llama_batch_get_one(tokens.data()+offset,count))!=0){ok=false;break;}}report("Prompt prefill",prefillStart);
 for(int i=0;ok&&i<96&&!isCancelled();i++){auto t=llama_sampler_sample(sampler,ctx,-1);if(llama_vocab_is_eog(vocab,t))break;char piece[4096];int len=llama_token_to_piece(vocab,t,piece,sizeof(piece),0,false);if(len>0){out.append(piece,len); auto chunk=e->NewByteArray(len); if(!chunk){ok=false;break;} e->SetByteArrayRegion(chunk,0,len,reinterpret_cast<const jbyte*>(piece)); e->CallVoidMethod(callback,onChunk,chunk); e->DeleteLocalRef(chunk); if(e->ExceptionCheck()){ok=false;break;}}ok=llama_decode(ctx,llama_batch_get_one(&t,1))==0;}
 llama_sampler_free(sampler);llama_free(ctx);if(e->ExceptionCheck())return nullptr;if(!ok)return fail("Inference failed");
 auto result=e->NewByteArray(out.size());e->SetByteArrayRegion(result,0,out.size(),reinterpret_cast<const jbyte*>(out.data()));return result;
}
