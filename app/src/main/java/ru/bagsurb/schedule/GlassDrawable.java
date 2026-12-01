package ru.bagsurb.schedule;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.annotation.TargetApi;

@TargetApi(33)
final class GlassDrawable extends Drawable {
 private static final String SOURCE =
 "uniform float2 size; uniform float radius; uniform float bend; uniform float dispersion; uniform float frost; uniform float shine; uniform float opacity; uniform float edge; uniform float3 base; uniform float3 end; uniform float3 accent; uniform float3 tint;"+
 "float3 scene(float2 p){float2 uv=clamp(p/size,0.0,1.0); float3 c=mix(base,end,(uv.x+uv.y)*0.5); float a=exp(-dot(uv-float2(0.12,0.12),uv-float2(0.12,0.12))*5.0); float b=exp(-dot(uv-float2(0.9,0.85),uv-float2(0.9,0.85))*7.0); return mix(c,accent,0.28*a+0.16*b);}"+
 "half4 main(float2 p){float2 q=p-size*0.5; float r=min(radius,min(size.x,size.y)*0.5); float2 d=abs(q)-(size*0.5-r); float sd=length(max(d,0.0))+min(max(d.x,d.y),0.0)-r; float mask=1.0-smoothstep(-1.0,0.5,sd); float rim=exp(min(sd,0.0)/max(3.0,r*0.36)); float2 n=q/max(length(q),1.0); float2 shift=n*rim*bend*r*0.7; float2 split=n*rim*dispersion*3.0; float2 z=p-shift; float3 c=float3(scene(z+split).r,scene(z).g,scene(z-split).b); c=mix(c,scene(p),frost*0.65); c=mix(c,tint,opacity*0.48+frost*0.18); float light=clamp(0.5-0.5*(n.x+n.y),0.0,1.0); c+=rim*light*shine*0.38; c-=rim*(1.0-light)*0.10; c+=exp(-abs(sd+1.5)*0.8)*edge*light*0.28; return half4(half3(clamp(c,0.0,1.0))*half(mask),half(mask));}";
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final float radius;
 private RuntimeShader shader;
 private final int base,end,accent,tint;
 private final SharedPreferences prefs;
 GlassDrawable(Context context,float radius,int base,int end,int accent,int tint,SharedPreferences prefs){this.radius=radius;this.base=base;this.end=end;this.accent=accent;this.tint=tint;this.prefs=prefs;}
 private void color(String name,int c){shader.setFloatUniform(name,Color.red(c)/255f,Color.green(c)/255f,Color.blue(c)/255f);}
 private float setting(String key,int def){return Math.max(0,Math.min(100,prefs.getInt(key,def)))/100f;}
 @Override protected void onBoundsChange(Rect bounds){super.onBoundsChange(bounds);if(bounds.isEmpty())return;try{if(shader==null){shader=new RuntimeShader(SOURCE);color("base",base);color("end",end);color("accent",accent);color("tint",tint);shader.setFloatUniform("radius",radius);shader.setFloatUniform("bend",setting("bend",55));shader.setFloatUniform("dispersion",setting("dispersion",35));shader.setFloatUniform("frost",setting("matte",25));shader.setFloatUniform("shine",setting("shine",65));shader.setFloatUniform("opacity",setting("opacity",70));shader.setFloatUniform("edge",setting("stroke",65));}shader.setFloatUniform("size",bounds.width(),bounds.height());paint.setShader(shader);}catch(RuntimeException e){shader=null;paint.setShader(null);paint.setColor(tint);}}
 @Override public void draw(Canvas c){Rect b=getBounds();if(b.isEmpty())return;c.save();c.translate(b.left,b.top);if(shader!=null&&c.isHardwareAccelerated())c.drawRect(0,0,b.width(),b.height(),paint);else{Paint fallback=new Paint(Paint.ANTI_ALIAS_FLAG);fallback.setColor(tint);c.drawRoundRect(0,0,b.width(),b.height(),radius,radius,fallback);}c.restore();}
 @Override public void setAlpha(int a){paint.setAlpha(a);}
 @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
