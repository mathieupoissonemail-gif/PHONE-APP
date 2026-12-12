package nz.phoneapp;
import android.widget.Button;
/** UI component extracted from MainActivity; drawing behavior preserved. */
final class ChatGlyph extends android.view.View {
    final android.graphics.Paint p=new android.graphics.Paint(3);
    ChatGlyph(android.content.Context c){
        super(c);
        setLayerType(LAYER_TYPE_SOFTWARE,null);
    }
    protected void onDraw(android.graphics.Canvas c){
        float w=getWidth(),h=getHeight();
        p.setStyle(android.graphics.Paint.Style.STROKE);
        p.setStrokeWidth(2*getResources().getDisplayMetrics().density);
        p.setColor(0xFFB06CFF);
        p.setShadowLayer(8,0,0,0xFFB06CFF);
        c.drawRoundRect(4,4,w-4,h-4,14,14,p);
        p.clearShadowLayer();
        p.setColor(0xFF9DDEFF);
        android.graphics.Path bubble=new android.graphics.Path();
        bubble.moveTo(w*.24f,h*.26f);
        bubble.lineTo(w*.76f,h*.26f);
        bubble.lineTo(w*.76f,h*.64f);
        bubble.lineTo(w*.43f,h*.64f);
        bubble.lineTo(w*.28f,h*.77f);
        bubble.lineTo(w*.28f,h*.64f);
        bubble.lineTo(w*.24f,h*.64f);
        bubble.close();
        c.drawPath(bubble,p);
        p.setStyle(android.graphics.Paint.Style.FILL);
        for(int i=0;i<3;i++)c.drawCircle(w*(.37f+i*.13f),h*.45f,w*.025f,p);
    }
}
