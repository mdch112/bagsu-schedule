package ru.bagsurb.schedule;
import android.graphics.*;
import android.view.View;
import android.content.SharedPreferences;
import android.annotation.TargetApi;
@TargetApi(33)
final class GlassLab extends View {
 private final MainActivity host;
 private final Paint p=new Paint(3);
 private Bitmap texture;
 private GlassDrawable lens;
 private int left,top,right,bottom;
 GlassLab(MainActivity a){super(a);host=a;setContentDescription("Тест оптического преломления стекла");}
 @Override protected void onSizeChanged(int w,int h,int ow,int oh){if(w<1||h<1)return;
 SharedPreferences prefs=host.getPreferences(0);
 int quality=prefs.getInt("glassQuality",1);
 if(prefs.getBoolean("glassAuto",true)&&((android.os.PowerManager)host.getSystemService(android.content.Context.POWER_SERVICE)).isPowerSaveMode())quality=0;
 float scale=quality==2?1f:quality==1?.5f:.25f;
 texture=Bitmap.createBitmap(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),Bitmap.Config.ARGB_8888);
 Canvas c=new Canvas(texture);c.scale(texture.getWidth()/(float)w,texture.getHeight()/(float)h);
 p.setShader(new LinearGradient(0,0,w,h,new int[]{0xff173e78,0xff653e95,0xff178a91},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
 p.setColor(0xfff8a76a);c.drawCircle(w*.25f,h*.48f,h*.35f,p);
 p.setColor(0xff64d8d0);c.drawCircle(w*.76f,h*.72f,h*.38f,p);
 p.setColor(0x99ffffff);p.setStrokeWidth(host.dp(2));for(int i=0;i<w;i+=host.dp(22))c.drawLine(i,0,i,h,p);
 p.setColor(0xffffffff);p.setTextSize(host.dp(17));p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("BAGSU  •  GLASS",host.dp(12),h*.52f,p);
 left=host.dp(22);top=host.dp(22);right=w-left;bottom=h-top;
 BitmapShader bs=new BitmapShader(texture,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);Matrix m=new Matrix();m.setScale(w/(float)texture.getWidth(),h/(float)texture.getHeight());bs.setLocalMatrix(m);
 lens=new GlassDrawable(host,host.dp(prefs.getInt("radius",22)),host.bg,host.bg,host.accent,host.card,prefs);lens.setBackdrop(bs,left,top);lens.setBounds(left,top,right,bottom);
 }
 @Override protected void onDraw(Canvas c){super.onDraw(c);if(texture==null)return;p.setShader(null);p.setFilterBitmap(true);p.setAlpha(255);c.drawBitmap(texture,null,new Rect(0,0,getWidth(),getHeight()),p);if(lens!=null)lens.draw(c);p.setColor(0xffffffff);p.setTextSize(host.dp(13));p.setTypeface(Typeface.DEFAULT_BOLD);p.setShadowLayer(host.dp(2),0,1,0xff000000);c.drawText("Оптическая линза",left+host.dp(12),top+host.dp(22),p);p.clearShadowLayer();}
}
