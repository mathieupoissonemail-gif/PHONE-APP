package nz.phoneapp;
import android.widget.Button;
/** UI component extracted from MainActivity; drawing behavior preserved. */
final class ChatBubble extends android.view.View {
    private final android.graphics.Paint p=new android.graphics.Paint(3);
    ChatBubble(android.content.Context c){
        super(c);
        setLayerType(LAYER_TYPE_SOFTWARE,null);
    }
    protected void onDraw(android.graphics.Canvas c){
        float w=getWidth(),h=getHeight(),d=getResources().getDisplayMetrics().density;
        p.setColor(0xFF101820);
        p.setStyle(android.graphics.Paint.Style.FILL);
        c.drawRoundRect(5*d,5*d,w-5*d,h-5*d,12*d,12*d,p);
        p.setStyle(android.graphics.Paint.Style.STROKE);
        p.setStrokeWidth(2*d);
        p.setColor(0xFFB06CFF);
        p.setShadowLayer(5*d,0,0,0xFFB06CFF);
        c.drawRoundRect(5*d,5*d,w-5*d,h-5*d,12*d,12*d,p);
        p.clearShadowLayer();
        p.setColor(0xFF9DDEFF);
        c.drawRoundRect(w*.23f,h*.25f,w*.77f,h*.65f,5*d,5*d,p);
        c.drawLine(w*.35f,h*.65f,w*.35f,h*.77f,p);
        c.drawLine(w*.35f,h*.77f,w*.48f,h*.65f,p);
        p.setStyle(android.graphics.Paint.Style.FILL);
        for(int i=0;i<3;i++)c.drawCircle(w*(.35f+i*.15f),h*.45f,1.6f*d,p);
    }
}
