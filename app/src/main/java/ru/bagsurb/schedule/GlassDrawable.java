package ru.bagsurb.schedule;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.PowerManager;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

@RequiresApi(33)
final class LegacyGlassDrawable extends Drawable {
 // Optical bevel model adapted from Glisse, Copyright (c) 2026 Kelvin Zhang, MIT.
 private static final String SOURCE =
 "uniform shader under; uniform float2 size; uniform float2 origin; uniform float radius; uniform float density; uniform float bend; uniform float dispersion; uniform float frost; uniform float shine; uniform float opacity; uniform float quality; uniform float3 tint;"+
 "half3 sampleAt(float2 p){return under.eval(p+origin).rgb;}"+
 "half4 main(float2 p){float2 q=p-size*0.5;float r=min(radius,min(size.x,size.y)*0.5);float2 d=abs(q)-size*0.5+r;float sd=length(max(d,0.0))+min(max(d.x,d.y),0.0)-r;float2 n=(d.x>0.0&&d.y>0.0)?sign(q)*normalize(d):(d.x>d.y?float2(sign(q.x),0.0):float2(0.0,sign(q.y)));float depth=min(min(size.x,size.y)*0.3,36.0*density);float x=clamp(-sd/max(depth,0.001),0.0,1.0);float pull=depth*bend*0.65*(1.0-sqrt((2.0-x)*x));float2 base=p-n*pull;float2 spread=n*pull*dispersion*0.035;half3 c=sampleAt(base);if(quality>0.5&&length(spread)>0.2){half3 a=sampleAt(base+spread);half3 b=sampleAt(base-spread);c=half3(a.r,c.g,b.b);if(quality>1.5){half3 e=sampleAt(base+spread*0.6667);half3 f=sampleAt(base-spread*0.6667);half3 g=sampleAt(base+spread*0.3333);half3 h=sampleAt(base-spread*0.3333);c=half3((a.r+e.r*0.6667+g.r*0.3333)*0.5,(e.g*0.3333+g.g*0.6667+c.g+h.g*0.6667+f.g*0.3333)/3.0,(b.b+f.b*0.6667+h.b*0.3333)*0.5);}}float blur=frost*density*5.0;if(quality>0.5&&blur>0.5){c=mix(c,(sampleAt(base+float2(blur,0))+sampleAt(base-float2(blur,0))+sampleAt(base+float2(0,blur))+sampleAt(base-float2(0,blur)))*0.25,half(frost*0.7));}c=mix(c,half3(tint),half(opacity*0.20+frost*0.12));float rim=exp(-abs(sd+1.0*density)/max(0.5,0.8*density));float facing=clamp(0.5-0.35*(n.x+n.y),0.0,1.0);c=mix(c,half3(1),half(rim*facing*shine*0.8));c*=half(1.0-0.28*rim*(1.0-facing));float mask=clamp(0.5-sd,0.0,1.0);return half4(c*half(mask),half(mask));}";
 private Shader backdrop; private int lastX=Integer.MIN_VALUE,lastY=Integer.MIN_VALUE,lastW,lastH; private final int[] loc=new int[2]; private final int[] rootLoc=new int[2]; private float ox,oy;
 void setBackdrop(Shader s,float x,float y){backdrop=s;ox=x;oy=y;if(shader!=null){shader.setInputShader("under",s);shader.setFloatUniform("origin",x,y);}}
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint fallback=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final float radius;
 private RuntimeShader shader; private final Context context;
 private final int base,end,tint;
 private final SharedPreferences prefs;
 LegacyGlassDrawable(Context context,float radius,int base,int end,int accent,int tint,SharedPreferences prefs){this.context=context;this.radius=radius;this.base=base;this.end=end;this.tint=tint;this.prefs=prefs;this.fallback.setColor(tint);}
 private void color(String name,int c){shader.setFloatUniform(name,Color.red(c)/255f,Color.green(c)/255f,Color.blue(c)/255f);}
 private float setting(String key,int def){return Math.max(0,Math.min(100,prefs.getInt(key,def)))/100f;}
 @Override protected void onBoundsChange(@NonNull Rect bounds){super.onBoundsChange(bounds);if(bounds.isEmpty())return;try{if(shader==null){shader=new RuntimeShader(SOURCE);color("tint",tint);shader.setFloatUniform("radius",radius);shader.setFloatUniform("density",context.getResources().getDisplayMetrics().density);shader.setFloatUniform("bend",setting("bend",55));shader.setFloatUniform("dispersion",setting("dispersion",60));shader.setFloatUniform("frost",setting("matte",25));shader.setFloatUniform("shine",setting("shine",65));shader.setFloatUniform("opacity",setting("opacity",70));int q=prefs.getInt("glassQuality",1);PowerManager pm=(PowerManager)context.getSystemService(Context.POWER_SERVICE);if(prefs.getBoolean("glassAuto",true)&&pm!=null&&pm.isPowerSaveMode())q=0;shader.setFloatUniform("quality",q);}shader.setFloatUniform("size",bounds.width(),bounds.height());shader.setInputShader("under",backdrop!=null?backdrop:new LinearGradient(0,0,Math.max(1,bounds.width()),Math.max(1,bounds.height()),new int[]{base,end},null,Shader.TileMode.CLAMP));shader.setFloatUniform("origin",ox,oy);paint.setShader(shader);}catch(RuntimeException e){shader=null;paint.setShader(null);paint.setColor(tint);}}
 @Override public void draw(@NonNull Canvas c){Rect b=getBounds();if(b.isEmpty())return;if(getCallback() instanceof android.view.View && backdrop==null && shader!=null){android.view.View v=(android.view.View)getCallback();android.view.View root=v.getRootView();v.getLocationInWindow(loc);root.getLocationInWindow(rootLoc);int x=loc[0]-rootLoc[0]+b.left,y=loc[1]-rootLoc[1]+b.top,w=root.getWidth(),h=root.getHeight();if(w>0&&h>0&&(x!=lastX||y!=lastY||w!=lastW||h!=lastH)){if(w!=lastW||h!=lastH)shader.setInputShader("under",new LinearGradient(0,0,w,h,new int[]{base,end},null,Shader.TileMode.CLAMP));shader.setFloatUniform("origin",(float)x,(float)y);lastX=x;lastY=y;lastW=w;lastH=h;}}c.save();c.translate(b.left,b.top);if(shader!=null&&c.isHardwareAccelerated())c.drawRect(0,0,b.width(),b.height(),paint);else{fallback.setColor(tint);c.drawRoundRect(0,0,b.width(),b.height(),radius,radius,fallback);}c.restore();}
 @Override public void setAlpha(int a){paint.setAlpha(a);fallback.setAlpha(a);}
 @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);fallback.setColorFilter(f);}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
