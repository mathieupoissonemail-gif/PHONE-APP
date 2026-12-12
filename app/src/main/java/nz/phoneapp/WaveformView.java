package nz.phoneapp;
import android.widget.Button;
/** UI component extracted from MainActivity; drawing behavior preserved. */
final class WaveformView extends android.view.View {
    int style=0,accent=0xFF43DEFF,micStyle=0;
    java.util.function.IntSupplier state=()->0;
    java.util.function.DoubleSupplier audio=()->0;
    private final android.graphics.Paint paint=new android.graphics.Paint(3);
    private final android.graphics.Path wave=new android.graphics.Path();
    private final android.graphics.Path micFrame=new android.graphics.Path();
    WaveformView(android.content.Context context){
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE,null);
        setContentDescription("Animated Sophie waveform");
    }
    private void drawMicFrame(android.graphics.Canvas c,float x,float y,float r,android.graphics.Paint p){
        if(micStyle==1)c.drawRoundRect(x-r,y-r,x+r,y+r,r*.3f,r*.3f,p);
        else if(micStyle==2){
            android.graphics.Path shape=micFrame;
            shape.reset();
            for(int i=0;i<6;i++){
                double a=i*Math.PI/3;
                float px=x+r*(float)Math.cos(a),py=y+r*(float)Math.sin(a);
                if(i==0)shape.moveTo(px,py);
                else shape.lineTo(px,py);
            }
            shape.close();
            c.drawPath(shape,p);
        }
        else if(micStyle==3)c.drawOval(x-r*1.12f,y-r*.82f,x+r*1.12f,y+r*.82f,p);
        else c.drawCircle(x,y,r,p);
    }
    @Override protected void onDraw(android.graphics.Canvas canvas){
        super.onDraw(canvas);
        float w=getWidth(),h=getHeight(),mid=h/2f;
        if(w<=0||h<=0)return;
        int mode=state.getAsInt();
        float density=getResources().getDisplayMetrics().density;
        float d=density,r=Math.min(25*d,h*.29f);
        mid=h*.42f;
        float amplitude=mode==3?(float)Math.min(1,Math.max(.08,audio.getAsDouble())):mode==1?.65f:mode==2?.18f:.04f;
        double t=android.os.SystemClock.uptimeMillis()/650.0;
        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        paint.setStrokeWidth(2*d);
        if(style==1||style==4){
            for(int side=0;side<2;side++){
                wave.reset();
                float start=side==0?w*.02f:w/2+r+6*d,end=side==0?w/2-r-6*d:w*.98f;
                for(int j=0;j<=100;j++){
                    float u=j/100f,x=start+(end-start)*u;
                    float y=mid+(float)(Math.sin(u*(style==1?18:35)+t*3)*Math.sin(u*Math.PI)*h*.3*amplitude);
                    if(j==0)wave.moveTo(x,y);
                    else wave.lineTo(x,y);
                }
                paint.setColor(mode==1?0xFF30E887:accent);
                canvas.drawPath(wave,paint);
            }
        }
        else if(style==2){
            paint.setColor(mode==1?0xFF30E887:accent);
            for(int j=0;j<5;j++){
                float radius=r+6*d+j*7*d+(float)(Math.sin(t*3+j)*3*d*amplitude);
                canvas.drawOval(w/2-radius,mid-radius*.55f,w/2+radius,mid+radius*.55f,paint);
            }
        }
        else for(int i=0;i<81;i++){
            float u=i/80f,x=w*(.02f+.96f*u);
            if(Math.abs(x-w/2)<r+6*d)continue;
            float env=(float)(.3+.7*Math.abs(Math.sin(u*4*Math.PI)));
            float bar=(float)(h*.31*amplitude*env*(.25+.75*Math.abs(Math.sin(i*.63+t*3))));
            int color=mode==1?0xFF30E887:Math.abs(u-.5f)>.28f?accent:0xFFFF65ED;
            paint.setColor(color);
            paint.setShadowLayer(5*d,0,0,color);
            canvas.drawLine(x,style==3?mid+h*.22f:mid-bar, x,style==3?mid+h*.22f-2*bar:mid+bar,paint);
        }
        paint.clearShadowLayer();
        paint.setStyle(android.graphics.Paint.Style.FILL);
        paint.setColor(0xFF071525);
        drawMicFrame(canvas,w/2,mid,r,paint);
        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f*d);
        int color=mode==1?0xFF30E887:mode==3?0xFFFF65ED:0xFF9DDEFF;
        paint.setColor(color);
        paint.setShadowLayer(7*d,0,0,color);
        drawMicFrame(canvas,w/2,mid,r,paint);
        paint.clearShadowLayer();
        paint.setColor(0xFF9DDEFF);
        paint.setStrokeWidth(1.5f*d);
        canvas.drawRoundRect(w/2-4*d,mid-11*d,w/2+4*d,mid+2*d,4*d,4*d,paint);
        canvas.drawArc(w/2-8*d,mid-5*d,w/2+8*d,mid+8*d,0,180,false,paint);
        canvas.drawLine(w/2,mid+8*d,w/2,mid+13*d,paint);
        canvas.drawLine(w/2-5*d,mid+13*d,w/2+5*d,mid+13*d,paint);
        paint.setStyle(android.graphics.Paint.Style.FILL);
        paint.setTextAlign(android.graphics.Paint.Align.CENTER);
        paint.setTextSize(11*d);
        paint.setColor(color);
        canvas.drawText(mode==3?"SPEAKING":mode==2?"THINKING":mode==1?"LISTENING":"TAP TO TALK",w/2,h*.91f,paint);
        if(isShown()&&getWindowVisibility()==android.view.View.VISIBLE)postInvalidateDelayed(mode==0?250:mode==2?66:33);
    }
    @Override protected void onWindowVisibilityChanged(int visibility){
        super.onWindowVisibilityChanged(visibility);
        if(visibility==VISIBLE)invalidate();
    }
    @Override protected void onVisibilityChanged(android.view.View changed,int visibility){
        super.onVisibilityChanged(changed,visibility);
        if(visibility==VISIBLE)invalidate();
    }
}
