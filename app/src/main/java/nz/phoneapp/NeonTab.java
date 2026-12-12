package nz.phoneapp;
import android.widget.Button;
/** UI component extracted from MainActivity; drawing behavior preserved. */
final class NeonTab extends Button {
    android.graphics.Bitmap art;
    final int index;
    final android.graphics.Paint p=new android.graphics.Paint(3);
    NeonTab(android.content.Context c,int i){
        super(c);
        index=i;
        setLayerType(LAYER_TYPE_SOFTWARE,null);
    }
    @Override protected void onDraw(android.graphics.Canvas c){
        super.onDraw(c);
        if(art!=null){
            float side=Math.min(getWidth(),getHeight())*.65f;
            float scale=side/Math.max(art.getWidth(),art.getHeight());
            float w=art.getWidth()*scale,h=art.getHeight()*scale;
            p.setShadowLayer(0,0,0,0);
            p.setFilterBitmap(true);
            c.drawBitmap(art,null,new android.graphics.RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2),p);
            return;
        }
        c.save();
        float s=Math.min(getWidth(),getHeight())/48f;
        c.translate(getWidth()/2f-12*s,getHeight()/2f-12*s);
        c.scale(s,s);
        p.setColor(0xFF9DEAFF);
        p.setStyle(android.graphics.Paint.Style.STROKE);
        p.setStrokeWidth(1.7f);
        p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        p.setShadowLayer(isSelected()?4:2,0,0,0xFF36CFFF);
        android.graphics.Path a=new android.graphics.Path();
        switch(index){
            case 0:a.moveTo(2,11);
            a.lineTo(12,2);
            a.lineTo(22,11);
            a.moveTo(5,10);
            a.lineTo(5,22);
            a.lineTo(10,22);
            a.lineTo(10,15);
            a.lineTo(15,15);
            a.lineTo(15,22);
            a.lineTo(19,22);
            a.lineTo(19,10);
            c.drawPath(a,p);
            break;
            case 1:c.drawCircle(12,12,7,p);
            c.drawCircle(12,12,3,p);
            for(int i=0;i<8;i++){
                double t=i*Math.PI/4;
                c.drawLine(12+7*(float)Math.cos(t),12+7*(float)Math.sin(t),12+10*(float)Math.cos(t),12+10*(float)Math.sin(t),p);
            }
            break;
            case 2:for(int i=0;i<3;i++){
                c.drawCircle(4,6+i*6,1,p);
                c.drawLine(8,6+i*6,21,6+i*6,p);
            }
            break;
            case 3:c.drawCircle(12,12,9,p);
            c.drawLine(12,6,12,12,p);
            c.drawLine(12,12,17,15,p);
            break;
            case 5:c.drawOval(2,3,22,21,p);
            c.drawCircle(7,9,1.4f,p);
            c.drawCircle(12,6.5f,1.4f,p);
            c.drawCircle(17,9,1.4f,p);
            c.drawCircle(7,15,1.4f,p);
            break;
            default:a.moveTo(1,13);
            a.lineTo(6,13);
            a.lineTo(9,5);
            a.lineTo(13,20);
            a.lineTo(17,10);
            a.lineTo(20,13);
            a.lineTo(23,13);
            c.drawPath(a,p);
        }
        p.clearShadowLayer();
        c.restore();
    }
}
