package ru.bagsurb.schedule;
import android.app.*;import android.os.*;import android.content.*;import android.net.Uri;import android.widget.*;import android.view.*;import android.graphics.drawable.GradientDrawable;import java.time.*;import org.json.*;
public class MainActivity extends Activity{
LocalDate day=Data.today();LinearLayout root;boolean week=false,busy=false;float x,y;boolean pullTop=false,changesPage=false;ScrollView scheduleScroll;int ink=0xffffffff,muted=0xffaeb4c3;int bg=0xff15171e,card=0xff252833,accent=0xffb9c5ff;
int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
int style(){return 0;}
android.graphics.drawable.Drawable backdrop(){return new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{bg,getPreferences(0).getInt("background2",bg)});}
android.graphics.drawable.Drawable shape(int color,int r){if(color!=card||style()==0){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(r));return d;}if(style()==1&&Build.VERSION.SDK_INT>=33)return new GlassDrawable(this,dp(r),bg,getPreferences(0).getInt("background2",bg),accent,color,getPreferences(0));if(style()==1){GradientDrawable d=new GradientDrawable();d.setColor((color&0xffffff)|0x55000000);d.setCornerRadius(dp(r));d.setStroke(dp(1),contrast(bg)==-1?0x55ffffff:0x33000000);return d;}final int mode=style();final SharedPreferences p=getPreferences(0);return new android.graphics.drawable.Drawable(){android.graphics.Paint paint=new android.graphics.Paint(3);public void draw(android.graphics.Canvas c){android.graphics.RectF b=new android.graphics.RectF(getBounds());b.inset(dp(1),dp(1));float rad=dp(r);int matte=p.getInt("matte",25),shine=p.getInt("shine",65),opacity=p.getInt("opacity",70),edge=p.getInt("stroke",65);boolean light=contrast(bg)!=-1;int tint=color&0xffffff;int alpha=Math.max(0,Math.min(255,(int)((mode==1?25+matte*.65:65+matte*1.6)*opacity/100)));paint.setColor((alpha<<24)|tint);c.drawRoundRect(b,rad,rad,paint);float w=b.width(),h=b.height();if(w<=0||h<=0)return;int highlight=(Math.min(255,shine*2)<<24)|0xffffff;int shade=(Math.min(100,edge)<<24)|(light?0x555577:0x000000);paint.setShader(new android.graphics.LinearGradient(b.left,b.top,b.right,b.bottom,new int[]{highlight,0x00ffffff,0x00ffffff,shade},new float[]{0,.22f,.72f,1},android.graphics.Shader.TileMode.CLAMP));c.drawRoundRect(b,rad,rad,paint);paint.setShader(null);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(dp(mode==1?2:1));paint.setShader(new android.graphics.LinearGradient(b.left,b.top,b.right,b.bottom,new int[]{(Math.min(255,edge*2)<<24)|(light?0x777799:0xffffff),(edge/3<<24)|0x777799,(edge<<24)|(light?0x777799:0xffffff)},null,android.graphics.Shader.TileMode.CLAMP));c.drawRoundRect(b,rad,rad,paint);paint.setShader(null);if(mode==1){b.inset(dp(3),dp(3));if(b.width()>0&&b.height()>0){paint.setStrokeWidth(dp(1));paint.setColor(light?0xccffffff:0x55ffffff);c.drawRoundRect(b,Math.max(0,rad-dp(3)),Math.max(0,rad-dp(3)),paint);}}paint.setStyle(android.graphics.Paint.Style.FILL);}public void setAlpha(int a){}public void setColorFilter(android.graphics.ColorFilter f){}public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}};}
TextView txt(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size*getPreferences(0).getInt("font",100)/100f);v.setTextColor(color==-1?ink:(color==0xffaeb4c3||color==0xffc7c9d4?muted:color));if(size>=18)v.setTypeface(android.graphics.Typeface.create(getPreferences(0).getBoolean("fontClear",false)?"sans-serif-medium":"sans-serif",android.graphics.Typeface.NORMAL));return v;}
View glassSource;
boolean animateModeChange=false;
void applyPressFeedback(View view){
 if(view.isClickable() && view.getForeground()==null){
  int ripple=(contrast(bg)==-1?0x33ffffff:0x33000000);
  view.setForeground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(ripple),null,null));
 }
 if(view instanceof android.view.ViewGroup){
  android.view.ViewGroup group=(android.view.ViewGroup)view;
  for(int i=0;i<group.getChildCount();i++)applyPressFeedback(group.getChildAt(i));
 }
}
@Override public void setContentView(View content){
 applyPressFeedback(content);
 if(style()!=1){glassSource=null;super.setContentView(content);}
 else{
  FrameLayout frame=new FrameLayout(this);glassSource=new View(this);glassSource.setBackground(backdrop());
  frame.addView(glassSource,new FrameLayout.LayoutParams(-1,-1));content.setBackgroundColor(android.graphics.Color.TRANSPARENT);
  frame.addView(content,new FrameLayout.LayoutParams(-1,-1));super.setContentView(frame);bindGlass(frame);
 }
 if(animateModeChange){
  animateModeChange=false;
  content.setAlpha(0f);content.setTranslationY(dp(8));
  content.animate().alpha(1f).translationY(0f).setDuration(180).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
 }
}
void bindGlass(View v){if(v instanceof com.example.liquidglass.LiquidGlassView){((com.example.liquidglass.LiquidGlassView)v).setBackdropSource(glassSource);}if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)bindGlass(g.getChildAt(i));}}
void add(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);if(style()==1&&v.getBackground() instanceof GlassDrawable){com.example.liquidglass.LiquidGlassView glass=new com.example.liquidglass.LiquidGlassView(this);SharedPreferences prefs=getPreferences(0);int q=prefs.getInt("glassQuality",1);if(prefs.getBoolean("glassAuto",true)&&((PowerManager)getSystemService(POWER_SERVICE)).isPowerSaveMode())q=0;glass.setCornerRadius(dp(prefs.getInt("radius",22)));glass.setEnableSensorHighlight(false);glass.setEnableDynamicBackground(q>0);glass.setEnablePressEffect(q>0);glass.setRefractionHeight(dp(8)*prefs.getInt("bend",55)/50f);glass.setBevelWidth(dp(14));glass.setDispersionStrength(q==0?0f:prefs.getInt("dispersion",35)/500f);glass.setGlassTint(card,prefs.getInt("opacity",70)/350f);v.setBackgroundColor(android.graphics.Color.TRANSPARENT);glass.addView(v,new FrameLayout.LayoutParams(-1,-2));if(glassSource!=null)glass.setBackdropSource(glassSource);l.addView(glass,p);}else l.addView(v,p);}
public void onCreate(Bundle b){super.onCreate(b);getPreferences(0).edit().putInt("style",0).putBoolean("glass",false).remove("font").remove("spacing").remove("radius").apply();if(getPreferences(0).contains("backgroundChoice")){SharedPreferences p=getPreferences(0);boolean d=p.getBoolean("themeDark",false);int i=Math.max(0,Math.min(4,p.getInt("backgroundChoice",0)));int k=Math.max(0,Math.min(6,p.getInt("paletteChoice",0)));int c=backgroundOptions(d,(d?PALETTE_DARK:PALETTE_LIGHT)[k][0])[k==6?0:i];p.edit().putInt("background",c).putInt("background2",c).apply();}changesPage=getIntent().getBooleanExtra("changes",false);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);Worker.setup(this);if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},101);else Worker.flushPendingNotifications(this);show();sync();AppUpdate.check(this,false);}
@Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){super.onRequestPermissionsResult(requestCode,permissions,grantResults);if(requestCode==101&&grantResults.length>0&&grantResults[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)Worker.flushPendingNotifications(this);}
@Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(intent.getBooleanExtra("changes",false)){changesPage=true;editing=false;show();}}
void sync(){if(busy)return;busy=true;show();new Thread(()->{try{Sync.run(this);Widget.refresh(this);}catch(Exception e){Data.prefs(this).edit().putString("status","Ошибка обновления: "+e.getMessage()).apply();}runOnUiThread(()->{busy=false;show();});}).start();}
@Override public boolean dispatchTouchEvent(MotionEvent e){if(editing)return super.dispatchTouchEvent(e);if(changesPage)return super.dispatchTouchEvent(e);if(e.getAction()==0){x=e.getX();y=e.getY();pullTop=scheduleScroll==null||!scheduleScroll.canScrollVertically(-1);}if(e.getAction()==1){float dx=e.getX()-x,dy=e.getY()-y;if(Math.abs(dx)>dp(70)&&Math.abs(dx)>Math.abs(dy)*1.5){day=week?day.plusWeeks(dx<0?1:-1):day.plusDays(dx<0?1:-1);show();return true;}if(dy>dp(75)&&Math.abs(dy)>Math.abs(dx)*2&&pullTop){sync();return true;}}return super.dispatchTouchEvent(e);}
View headerIcon(boolean gear,Runnable click){View v=new View(this){android.graphics.Paint p=new android.graphics.Paint(3);protected void onDraw(android.graphics.Canvas c){c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(dp(24)/24f,dp(24)/24f);p.setColor(accent);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);if(gear){android.graphics.Path path=new android.graphics.Path();for(int i=0;i<8;i++){for(int j=0;j<4;j++){double a=(i*45+j*11.25-90)*Math.PI/180;float r=(j==1||j==2)?10:7.8f;float x=(float)Math.cos(a)*r,y=(float)Math.sin(a)*r;if(i==0&&j==0)path.moveTo(x,y);else path.lineTo(x,y);}}path.close();c.drawPath(path,p);c.drawCircle(0,0,3.2f,p);}else{android.graphics.Path arrows=new android.graphics.Path();arrows.moveTo(-8,-3);arrows.cubicTo(-6,-9,2,-11,8,-4);arrows.moveTo(8,-10);arrows.lineTo(8,-4);arrows.lineTo(2,-4);arrows.moveTo(8,3);arrows.cubicTo(6,9,-2,11,-8,4);arrows.moveTo(-8,10);arrows.lineTo(-8,4);arrows.lineTo(-2,4);c.drawPath(arrows,p);}if(gear&&AppUpdate.available(MainActivity.this)){p.setStyle(android.graphics.Paint.Style.FILL);c.drawCircle(10,-10,2.4f,p);}c.restore();}};v.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));v.setContentDescription(gear?"Настройки":"Обновить расписание");v.setOnClickListener(x->click.run());return v;}
void show(){if(editing){refreshPreview();return;}if(changesPage){showChanges();return;}loadTheme();root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(16),dp(20),dp(16));root.setBackground(style()==1?null:backdrop());LinearLayout refreshRow=new LinearLayout(this);refreshRow.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
if(busy){
 LinearLayout state=new LinearLayout(this);state.setGravity(Gravity.CENTER_VERTICAL);state.setPadding(dp(12),dp(8),dp(12),dp(8));
 ProgressBar spinner=new ProgressBar(this,null,android.R.attr.progressBarStyleSmall);spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(accent));state.addView(spinner,new LinearLayout.LayoutParams(dp(20),dp(20)));
 TextView caption=txt("  Обновление",14,muted);state.addView(caption);refreshRow.addView(state);
}else{

}
if(busy)add(root,refreshRow);TextView group=txt("ОГБ-21-3",22,accent);group.setGravity(Gravity.CENTER);group.setTypeface(null,android.graphics.Typeface.BOLD);add(root,group);LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);TextView heading=txt("Расписание",30,-1);head.addView(heading,new LinearLayout.LayoutParams(0,-2,1));head.addView(navIcon("history","Изменения",()->{changesPage=true;showChanges();},Data.prefs(this).getInt("unread",0)));head.addView(headerIcon(false,()->sync()));head.addView(headerIcon(true,()->appearance()));add(root,head);add(root,modeSwitch());LocalDate start=day.minusDays(day.getDayOfWeek().getValue()-1);if(week){LinearLayout range=new LinearLayout(this);range.setGravity(Gravity.CENTER_VERTICAL);TextView prev=txt("‹",28,accent),next=txt("›",28,accent);prev.setPadding(dp(12),0,dp(12),0);next.setPadding(dp(12),0,dp(12),0);prev.setOnClickListener(v->{day=day.minusWeeks(1);show();});next.setOnClickListener(v->{day=day.plusWeeks(1);show();});range.addView(prev);java.time.format.DateTimeFormatter fmt=java.time.format.DateTimeFormatter.ofPattern("d MMMM",new java.util.Locale("ru"));TextView dates=txt(start.format(fmt)+" — "+start.plusDays(6).format(fmt),14,ink);dates.setGravity(Gravity.CENTER);range.addView(dates,new LinearLayout.LayoutParams(0,-2,1));range.addView(next);add(root,range);LinearLayout nav=new LinearLayout(this);for(int i=0;i<7;i++){LocalDate d=start.plusDays(i);TextView t=txt(new String[]{"Пн","Вт","Ср","Чт","Пт","Сб","Вс"}[i]+"\n"+d.getDayOfMonth(),15,d.equals(day)?contrast(accent):ink);t.setTextColor(d.equals(day)?contrast(accent):ink);t.setGravity(17);t.setPadding(0,dp(9),0,dp(9));t.setBackground(shape(d.equals(day)?accent:card,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(2,0,2,0);nav.addView(t,p);t.setOnClickListener(v->{day=d;show();});}add(root,nav);for(int i=0;i<7;i++)render(start.plusDays(i));}else render(day);add(root,txt(busy?"Обновление…":Data.prefs(this).getString("status","Нет загруженного расписания"),12,0xffaeb4c3));ScrollView sc=new ScrollView(this);sc.setFillViewport(true);scheduleScroll=sc;sc.addView(root);setContentView(sc);}
View modeSwitch(){
 LinearLayout bar=new LinearLayout(this);
 bar.setGravity(Gravity.CENTER);
 bar.setPadding(dp(4),dp(4),dp(4),dp(4));
 GradientDrawable track=new GradientDrawable();
 track.setColor(tone(card,accent,contrast(card)==-1?.12f:.08f));
 track.setCornerRadius(dp(28));
 bar.setBackground(track);
 for(int i=0;i<2;i++){
  final boolean weekly=i==1;
  boolean selected=week==weekly;
  TextView tab=txt(weekly?"Неделя":"Сегодня",15,selected?contrast(accent):ink);tab.setTextColor(selected?contrast(accent):ink);
  tab.setGravity(Gravity.CENTER);
  tab.setMinHeight(dp(48));
  tab.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));
  if(selected){GradientDrawable selectedBackground=new GradientDrawable();selectedBackground.setColor(accent);selectedBackground.setCornerRadius(dp(24));tab.setBackground(selectedBackground);}
  tab.setSelected(selected);
  tab.setContentDescription((weekly?"Неделя":"Сегодня")+(selected?", выбрано":""));
  bar.addView(tab,new LinearLayout.LayoutParams(0,-2,1));
  tab.setOnClickListener(v->{if(week==weekly)return;week=weekly;if(!weekly)day=Data.today();animateModeChange=true;show();});
 }
 return bar;
}
void showChanges(){loadTheme();SharedPreferences p=Data.prefs(this);p.edit().putInt("unread",0).apply();LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(20),dp(16),dp(20),dp(16));page.setBackground(style()==1?null:backdrop());add(page,action("‹ Расписание",()->{changesPage=false;show();}));add(page,txt("Изменения",30,-1));add(page,txt(busy?"Проверяем расписание…":p.getString("status","Проверок пока нет"),14,muted));if(!busy&&p.getLong("lastCheck",0)>0&&!p.getString("status","").startsWith("Ошибка"))add(page,txt(p.getInt("lastChanges",0)==0?"При последней проверке изменений не найдено":"Последняя проверка: изменений "+p.getInt("lastChanges",0),15,accent));add(page,action("Проверить сейчас",()->sync()));try{JSONArray a=new JSONArray(p.getString("history","[]"));if(a.length()==0)add(page,txt("История пока пуста. Здесь появятся изменения после следующих успешных проверок.",16,muted));for(int i=a.length()-1;i>=0;i--){JSONObject o=a.getJSONObject(i);LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setPadding(dp(14),dp(14),dp(14),dp(14));tile.setBackground(shape(card,20));String old=o.optString("before"),now=o.optString("after");add(tile,txt(Data.date(LocalDate.parse(o.getString("date")))+" · "+o.optInt("pair")+" пара",17,accent));add(tile,txt(old.isEmpty()?"Добавлено":now.isEmpty()?"Отменено":"Изменено",16,-1));if(!old.isEmpty())add(tile,txt("Было: "+old,14,muted));if(!now.isEmpty())add(tile,txt("Стало: "+now,15,-1));add(tile,txt(o.optString("time"),12,muted));add(page,tile);}}catch(Exception ignored){}ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackground(backdrop());sc.addView(page);setContentView(sc);}
View navIcon(String kind,String label,Runnable click,int count){LinearLayout item=new LinearLayout(this);item.setOrientation(1);item.setGravity(Gravity.CENTER);item.setPadding(dp(6),dp(5),dp(6),dp(5));item.setContentDescription(label+(count>0?" "+count:""));View glyph=new View(this){android.graphics.Paint p=new android.graphics.Paint(3);protected void onDraw(android.graphics.Canvas c){super.onDraw(c);c.save();c.translate((getWidth()-dp(24))/2f,(getHeight()-dp(24))/2f);c.scale(dp(24)/24f,dp(24)/24f);p.setColor(accent);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);if(kind.equals("today")||kind.equals("week")){c.drawRoundRect(3,5,21,21,3,3,p);c.drawLine(3,10,21,10,p);c.drawLine(7,3,7,7,p);c.drawLine(17,3,17,7,p);if(kind.equals("week")){for(int j=7;j<=17;j+=5)c.drawLine(j,14,j,17,p);}else{p.setStyle(android.graphics.Paint.Style.FILL);c.drawCircle(12,15,2,p);}}else if(kind.equals("pdf")){c.drawRoundRect(5,2,19,22,2,2,p);c.drawLine(8,9,16,9,p);c.drawLine(8,13,16,13,p);c.drawLine(8,17,14,17,p);}else{p.setStyle(android.graphics.Paint.Style.FILL);android.graphics.Path path=new android.graphics.Path();if(kind.equals("history")){path.moveTo(13,3);path.cubicTo(8.03f,3,4,7.03f,4,12);path.lineTo(1,12);path.lineTo(4.89f,15.89f);path.lineTo(5,16);path.lineTo(9,12);path.lineTo(6,12);path.cubicTo(6,8.13f,9.13f,5,13,5);path.cubicTo(16.87f,5,20,8.13f,20,12);path.cubicTo(20,15.87f,16.87f,19,13,19);path.cubicTo(11.07f,19,9.32f,18.21f,8.06f,16.94f);path.lineTo(6.64f,18.36f);path.cubicTo(8.27f,20,10.51f,21,13,21);path.cubicTo(17.97f,21,22,16.97f,22,12);path.cubicTo(22,7.03f,17.97f,3,13,3);path.close();path.moveTo(12,7);path.lineTo(12,13);path.lineTo(17,16);path.lineTo(18,14.5f);path.lineTo(14,12);path.lineTo(14,7);path.close();}else{path.moveTo(17.65f,6.35f);path.cubicTo(16.2f,4.9f,14.21f,4,12,4);path.cubicTo(7.58f,4,4,7.58f,4,12);path.cubicTo(4,16.42f,7.58f,20,12,20);path.cubicTo(15.73f,20,18.84f,17.45f,19.73f,14);path.lineTo(17.65f,14);path.cubicTo(16.83f,16.33f,14.61f,18,12,18);path.cubicTo(8.69f,18,6,15.31f,6,12);path.cubicTo(6,8.69f,8.69f,6,12,6);path.cubicTo(13.66f,6,15.14f,6.69f,16.22f,7.78f);path.lineTo(13,11);path.lineTo(20,11);path.lineTo(20,4);path.close();}c.drawPath(path,p);} if(count>0){p.setStyle(android.graphics.Paint.Style.FILL);p.setColor(accent);c.drawCircle(21,3,6,p);p.setColor(contrast(accent));p.setTextSize(8);p.setTextAlign(android.graphics.Paint.Align.CENTER);c.drawText(count>9?"9+":String.valueOf(count),21,6,p);}c.restore();}};item.addView(glyph,new LinearLayout.LayoutParams(dp(40),dp(32)));if(!kind.equals("history")){TextView caption=txt(label,11,muted);caption.setGravity(Gravity.CENTER);caption.setSingleLine(true);item.addView(caption,new LinearLayout.LayoutParams(-1,-2));}item.setOnClickListener(v->click.run());return item;}
int contrast(int c){return (android.graphics.Color.red(c)*299+android.graphics.Color.green(c)*587+android.graphics.Color.blue(c)*114)/1000>145?0xff171717:0xffffffff;}
int systemColor(String name,int fallback){if(Build.VERSION.SDK_INT>=31){int id=getResources().getIdentifier(name,"color","android");if(id!=0)try{return getResources().getColor(id,getTheme());}catch(Exception ignored){}}return fallback;}
void applyMonet(){boolean dark=(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;int background=systemColor(dark?"system_neutral1_900":"system_neutral1_10",dark?0xff15171e:0xfff5f5f5),surface=systemColor(dark?"system_neutral1_800":"system_neutral1_50",dark?0xff252833:0xffffffff),accentColor=systemColor(dark?"system_accent1_200":"system_accent1_600",dark?0xffb9c5ff:0xff5036aa),text=systemColor(dark?"system_neutral1_50":"system_neutral1_900",dark?0xffffffff:0xff171717),secondary=systemColor(dark?"system_neutral2_200":"system_neutral2_700",dark?0xffaeb4c3:0xff555555);getPreferences(0).edit().putInt("background",background).putInt("background2",background).putInt("surface",surface).putInt("accent",accentColor).putInt("ink",text).putInt("muted",secondary).apply();}
void loadTheme(){SharedPreferences p=getPreferences(0);boolean dark=(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;bg=p.getInt("background",systemColor(dark?"system_neutral1_900":"system_neutral1_10",dark?0xff15171e:0xfff5f5f5));card=p.getInt("surface",systemColor(dark?"system_neutral1_800":"system_neutral1_50",dark?0xff252833:0xffffffff));accent=p.getInt("accent",systemColor(dark?"system_accent1_200":"system_accent1_600",dark?0xffb9c5ff:0xff5036aa));ink=p.getInt("ink",contrast(card));muted=p.getInt("muted",contrast(card)==-1?0xffc7c9d4:0xff555555);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);if(Build.VERSION.SDK_INT>=29)getWindow().setNavigationBarContrastEnforced(false);if(Build.VERSION.SDK_INT>=28)getWindow().setNavigationBarDividerColor(bg);getWindow().getDecorView().setSystemUiVisibility(contrast(bg)==-1?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}
void preset(int i){int[][] colors={{0xffffffff,0xfff5f5f5,0xff5036aa,0xff171717},{0xff15171e,0xff252833,0xffb9c5ff,0xffffffff},{0xff000000,0xff121212,0xffb9c5ff,0xffffffff},{0xff231044,0xff382363,0xffc5a5ff,0xffffffff},{0xff163d55,0xff26495c,0xffb3f5e8,0xffffffff},{0xfff0d9fa,0xfff5e6ff,0xff563b91,0xff21172e}};int[] c=colors[i];getPreferences(0).edit().putInt("background",c[0]).putInt("background2",i==4?0xff654b9c:i==5?0xffa8d8ff:c[0]).putInt("surface",c[1]).putInt("accent",c[2]).putInt("ink",c[3]).remove("muted").apply();show();}
boolean editing=false;
LinearLayout preview;
TextView action(String label,Runnable run){TextView t=txt(label,15,accent);t.setGravity(17);t.setPadding(dp(12),dp(14),dp(12),dp(14));t.setBackground(shape(card,18));t.setOnClickListener(v->run.run());return t;}
void refreshPreview(){loadTheme();if(preview==null)return;preview.removeAllViews();preview.setBackgroundColor(android.graphics.Color.TRANSPARENT);add(preview,txt("Предпросмотр · "+new String[]{"Material 3","Liquid Glass","Glassmorphism"}[style()],13,accent));LinearLayout sample=new LinearLayout(this);sample.setOrientation(1);int pad=6+getPreferences(0).getInt("spacing",50)/5;sample.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));sample.setBackground(shape(card,getPreferences(0).getInt("radius",22)));add(sample,txt("2 пара  •  10:10–11:40",13,accent));add(sample,txt("История государственного и муниципального управления",18,-1));add(sample,txt("Севастьянов С. А.  ·  401Ц",14,getPreferences(0).getInt("secondaryAccent",accent)));add(preview,sample);if(bagsu()){LinearLayout practical=new LinearLayout(this);practical.setOrientation(1);practical.setPadding(dp(16),dp(16),dp(16),dp(16));practical.setBackground(practicalShape());add(practical,txt("3 пара · Практическое занятие",13,practiceAccent()));add(practical,txt("Самоменеджмент",18,-1));add(preview,practical);}}
int[][] PALETTE_LIGHT={{0xff3659a7,0xff816000},{0xff6750a4,0xffa43f60},{0xff006b5f,0xff984c16},{0xff9a4059,0xff425da7},{0xff805500,0xff006b61},{0xff00658a,0xff944b50},{0xff5321b5,0xff426d0c}};
int[][] PALETTE_DARK={{0xffb5c5ff,0xffffd477},{0xffd0bcff,0xffffb1c8},{0xff70d9c4,0xffffb77b},{0xffffb1c2,0xffb4c5ff},{0xffffd18a,0xff70d8c6},{0xff91d0f4,0xffffb2ad},{0xffc9b4ff,0xffb4f455}};
String[] paletteNames={"Индиго и золото","Сирень и роза","Мята и терракота","Роза и синий","Янтарь и бирюза","Небо и коралл","БАГСУ"};
int tone(int base,int tint,float amount){
 return (Integer) new android.animation.ArgbEvaluator().evaluate(amount,base,tint);
}
int paletteSurface(boolean dark,int primary){
 if(primary==0xff5321b5)return 0xffede5ff;if(primary==0xffc9b4ff)return 0xff271c40;return tone(dark?0xff202024:0xffffffff, primary,dark?.09f:.06f);
}
int[] backgroundOptions(boolean dark,int primary){
 int tonal=tone(dark?0xff101014:0xffffffff,primary,dark?.18f:.34f);
 return dark?new int[]{0xff000000,0xff382720,0xff202d44,0xff19362c,tonal}
            :new int[]{0xffffffff,0xffffdfcc,0xffdce7ff,0xffd5eee0,tonal};
}
View paletteCircle(int primary,int secondary,int surface,boolean selected){
 return new View(this){
   final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   protected void onDraw(android.graphics.Canvas canvas){
     float x=getWidth()/2f,y=getHeight()/2f,r=dp(18);
     paint.setStyle(android.graphics.Paint.Style.FILL);
     paint.setColor(primary);
     canvas.drawCircle(x,y,r,paint);
     paint.setColor(secondary);
     canvas.drawArc(x-r,y-r,x+r,y+r,0,90,true,paint);
     paint.setColor(surface);
     canvas.drawArc(x-r,y-r,x+r,y+r,90,90,true,paint);
     if(selected){
       paint.setStyle(android.graphics.Paint.Style.STROKE);
       paint.setStrokeWidth(dp(2));
       paint.setColor(primary);
       canvas.drawCircle(x,y,r+dp(4),paint);
     }
   }
 };
}
void selectAppearance(boolean dark,int backgroundIndex,int paletteIndex){
 int[] pair=(dark?PALETTE_DARK:PALETTE_LIGHT)[paletteIndex];
 int primary=pair[0], secondary=pair[1];
 if(paletteIndex==6)backgroundIndex=0;
 int background=backgroundOptions(dark,primary)[backgroundIndex];
 getPreferences(0).edit().putInt("style",0).putBoolean("glass",false).putBoolean("themeDark",dark).putInt("backgroundChoice",backgroundIndex).putInt("paletteChoice",paletteIndex).putInt("background",background).putInt("background2",background).putInt("surface",paletteSurface(dark,primary)).putInt("ink",tone(dark?0xfffafafa:0xff151515,primary,.12f)).putInt("muted",dark?0xffc7c9d4:0xff555555).putInt("accent",primary).putInt("secondaryAccent",secondary).remove("font").remove("spacing").remove("radius").apply();Widget.refresh(this);
}
void appearance(){
 editing=true;loadTheme();SharedPreferences p=getPreferences(0);boolean dark=p.getBoolean("themeDark",contrast(bg)==-1);int backgroundIndex=Math.max(0,Math.min(4,p.getInt("backgroundChoice",4)));int chosen=Math.max(0,Math.min(6,p.getInt("paletteChoice",0)));
 LinearLayout screen=new LinearLayout(this);screen.setOrientation(1);screen.setPadding(dp(20),dp(16),dp(20),dp(12));screen.setBackground(backdrop());
 LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);TextView back=txt("‹",32,accent);back.setPadding(dp(8),0,dp(16),0);back.setContentDescription("Назад");back.setOnClickListener(v->{editing=false;show();});header.addView(back);TextView title=txt("Персонализация",24,-1);title.setTypeface(null,android.graphics.Typeface.BOLD);header.addView(title);add(screen,header);
 ScrollView scroll=new ScrollView(this);LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);scroll.addView(panel);screen.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 preview=new LinearLayout(this);preview.setOrientation(1);preview.setPadding(dp(12),dp(8),dp(12),dp(8));add(panel,preview);refreshPreview();
 add(panel,txt("Тема",18,-1));LinearLayout themes=new LinearLayout(this);for(int i=0;i<2;i++){final boolean d=i==1;TextView v=txt((d?"Чёрная":"Белая"),15,dark==d?contrast(accent):ink);v.setTextColor(dark==d?contrast(accent):ink);v.setGravity(Gravity.CENTER);v.setPadding(dp(8),dp(12),dp(8),dp(12));v.setBackground(shape(dark==d?accent:card,16));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(4),0,dp(4),0);themes.addView(v,lp);v.setOnClickListener(x->{selectAppearance(d,backgroundIndex,chosen);appearance();});}add(panel,themes);
 add(panel,action((chosen==6?"✓  ":"")+"Фирменная тема БАГСУ",()->{selectAppearance(dark,0,6);appearance();}));
 add(panel,txt("Сочетание цветов",18,-1));add(panel,txt("Первый цвет — кнопки и время, второй — аудитории.",13,muted));
 HorizontalScrollView strip=new HorizontalScrollView(this);
 strip.setHorizontalScrollBarEnabled(false);
 LinearLayout choices=new LinearLayout(this);
 strip.addView(choices);
 for(int i=0;i<paletteNames.length;i++){
   final int index=i;
   int[] pair=(dark?PALETTE_DARK:PALETTE_LIGHT)[index];
   View sample=paletteCircle(pair[0],pair[1],paletteSurface(dark,pair[0]),index==chosen);
   sample.setContentDescription(paletteNames[index]+(index==chosen?", выбран":""));
   sample.setSelected(index==chosen);
   sample.setFocusable(true);
   sample.setOnClickListener(v->{selectAppearance(dark,backgroundIndex,index);appearance();});
   choices.addView(sample,new LinearLayout.LayoutParams(dp(54),dp(54)));
   if(index==chosen)strip.post(()->strip.smoothScrollTo(sample.getLeft()-strip.getWidth()/2+sample.getWidth()/2,0));
 }
 add(panel,strip);
 add(panel,txt("Начертание текста",18,-1));
 LinearLayout fontOptions=new LinearLayout(this);
 boolean clear=p.getBoolean("fontClear",false);
 for(int i=0;i<2;i++){
   final boolean choice=i==1;
   TextView option=txt(choice?"Чёткое":"Мягкое",15,clear==choice?contrast(accent):ink);option.setTextColor(clear==choice?contrast(accent):ink);
   option.setGravity(Gravity.CENTER);
   option.setPadding(dp(8),dp(14),dp(8),dp(14));
   option.setTypeface(android.graphics.Typeface.create(choice?"sans-serif-medium":"sans-serif",android.graphics.Typeface.NORMAL));
   option.setBackground(shape(clear==choice?accent:card,16));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(4),0,dp(4),0);
   fontOptions.addView(option,lp);
   option.setContentDescription((choice?"Чёткое":"Мягкое")+(clear==choice?", выбрано":""));
   option.setOnClickListener(v->{p.edit().putBoolean("fontClear",choice).apply();appearance();});
 }
 add(panel,fontOptions);add(panel,txt("Приложение",18,-1));add(panel,action(AppUpdate.label(this),()->AppUpdate.action(this)));add(panel,txt(AppUpdate.info(this),13,muted));
 setContentView(screen);
}
@Override public void onBackPressed(){if(editing){editing=false;Widget.refresh(this);show();}else if(changesPage){changesPage=false;show();}else super.onBackPressed();}
void colorPicker(String key,int initial){SharedPreferences p=getPreferences(0);float[] hsv=new float[3];android.graphics.Color.colorToHSV(initial,hsv);LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(20),dp(12),dp(20),dp(12));View swatch=new View(this);panel.addView(swatch,new LinearLayout.LayoutParams(-1,dp(44)));EditText hex=new EditText(this);hex.setSingleLine(true);panel.addView(hex);final boolean[] updating={false};Runnable apply=()->{int c=android.graphics.Color.HSVToColor(hsv);SharedPreferences.Editor ed=p.edit().putInt(key,c);ed.apply();swatch.setBackgroundColor(c);updating[0]=true;hex.setText(String.format("#%06X",c&0xffffff));updating[0]=false;refreshPreview();};View palette=new View(this){android.graphics.Paint paint=new android.graphics.Paint(3);protected void onDraw(android.graphics.Canvas canvas){float w=getWidth(),h=getHeight();paint.setShader(new android.graphics.LinearGradient(0,0,w,0,0xffffffff,android.graphics.Color.HSVToColor(new float[]{hsv[0],1,1}),android.graphics.Shader.TileMode.CLAMP));canvas.drawRect(0,0,w,h,paint);paint.setShader(new android.graphics.LinearGradient(0,0,0,h,0x00000000,0xff000000,android.graphics.Shader.TileMode.CLAMP));canvas.drawRect(0,0,w,h,paint);paint.setShader(null);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xffffffff);canvas.drawCircle(hsv[1]*w,(1-hsv[2])*h,dp(7),paint);paint.setColor(0xff000000);canvas.drawCircle(hsv[1]*w,(1-hsv[2])*h,dp(9),paint);paint.setStyle(android.graphics.Paint.Style.FILL);}public boolean onTouchEvent(MotionEvent e){hsv[1]=Math.max(0,Math.min(1,e.getX()/getWidth()));hsv[2]=1-Math.max(0,Math.min(1,e.getY()/getHeight()));apply.run();invalidate();return true;}};panel.addView(palette,new LinearLayout.LayoutParams(-1,dp(180)));View hue=new View(this){android.graphics.Paint paint=new android.graphics.Paint(3);protected void onDraw(android.graphics.Canvas c){paint.setShader(new android.graphics.LinearGradient(0,0,getWidth(),0,new int[]{0xffff0000,0xffffff00,0xff00ff00,0xff00ffff,0xff0000ff,0xffff00ff,0xffff0000},null,android.graphics.Shader.TileMode.CLAMP));c.drawRect(0,0,getWidth(),getHeight(),paint);paint.setShader(null);paint.setColor(0xffffffff);paint.setStrokeWidth(dp(3));float x=hsv[0]/360*getWidth();c.drawLine(x,0,x,getHeight(),paint);}public boolean onTouchEvent(MotionEvent e){hsv[0]=Math.max(0,Math.min(359.99f,e.getX()/getWidth()*360));apply.run();palette.invalidate();invalidate();return true;}};LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,dp(32));hp.topMargin=dp(12);panel.addView(hue,hp);hex.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void onTextChanged(CharSequence s,int a,int b,int c){if(!updating[0]&&s.toString().matches("#[0-9a-fA-F]{6}")){int color=android.graphics.Color.parseColor(s.toString());android.graphics.Color.colorToHSV(color,hsv);SharedPreferences.Editor ed=p.edit().putInt(key,color);ed.apply();swatch.setBackgroundColor(color);palette.invalidate();hue.invalidate();refreshPreview();}}public void afterTextChanged(android.text.Editable e){}});apply.run();new AlertDialog.Builder(this).setTitle("Палитра цвета").setView(panel).setPositiveButton("Готово",(d,w)->appearance()).setOnCancelListener(d->appearance()).show();}
boolean bagsu(){return getPreferences(0).getInt("paletteChoice",0)==6;}
int practiceAccent(){return bagsu()?(contrast(bg)==-1?0xffffc247:0xff895600):accent;}
GradientDrawable practicalShape(){GradientDrawable d=new GradientDrawable();d.setColor(bagsu()?(contrast(bg)==-1?0xff39290f:0xfffff2d5):tone(card,accent,contrast(card)==-1?.20f:.12f));d.setCornerRadius(dp(getPreferences(0).getInt("radius",22)));d.setStroke(dp(2),bagsu()?(contrast(bg)==-1?0xffffc247:0xffc18416):practiceAccent());return d;}
void render(LocalDate d){add(root,txt(Data.date(d),22,-1));JSONArray a=Data.rows(this,d);if(a==null||a.length()==0){add(root,txt(a==null?"Нет подтверждённых данных":"Нет занятий",16,0xffaeb4c3));return;}for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);int pair=o.optInt("pair");LinearLayout l=new LinearLayout(this);l.setOrientation(1);int pad=6+getPreferences(0).getInt("spacing",50)/5;l.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));String lessonType=Data.lessonType(o.optString("type"),o.optString("title"));if("Практическое занятие".equals(lessonType)){l.setBackground(practicalShape());}else l.setBackground(shape(card,getPreferences(0).getInt("radius",22)));add(l,txt(pair+" пара  •  "+Data.TIMES[pair-1]+"  "+lessonType,13,"Практическое занятие".equals(lessonType)?practiceAccent():accent));add(l,txt(o.optString("title"),19,-1));String teacher=Data.teacherLabel(o.optString("teacher"));if(!teacher.isEmpty())add(l,txt(teacher,14,0xffc7c9d4));if(!o.optString("room").isEmpty())add(l,txt("Аудитория "+o.optString("room"),14,getPreferences(0).getInt("secondaryAccent",accent)));add(root,l);}}
}
