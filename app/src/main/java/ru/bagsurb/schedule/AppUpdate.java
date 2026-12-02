package ru.bagsurb.schedule;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.Arrays;

final class AppUpdate {
 static final String API="https://api.github.com/repos/mdch112/bagsu-schedule/releases?per_page=30";
 static android.content.SharedPreferences prefs(MainActivity a){return a.getSharedPreferences("app_update",0);}
 static long installed(MainActivity a)throws Exception{PackageInfo p=a.getPackageManager().getPackageInfo(a.getPackageName(),0);return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}
 static boolean available(MainActivity a){try{return prefs(a).getLong("available",0)>installed(a);}catch(Exception e){return false;}}
 static String name(long v){return v>=161?"Альфа 1."+(v-161):"Сборка "+(v-100);}
 static File cached(MainActivity a,long version){return new File(new File(a.getCacheDir(),"updates"),"BAGSU-"+version+".apk");}
 static String label(MainActivity a){return available(a)?(cached(a,prefs(a).getLong("available",0)).isFile()?"Установить обновление":"Доступно обновление · скачать"):"Проверить обновления приложения";}
 static java.net.HttpURLConnection connect(String url)throws Exception{if(!url.startsWith("https://"))throw new IOException("HTTPS required");java.net.HttpURLConnection c=(java.net.HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setRequestProperty("User-Agent","BAGSU-Android");return c;}
 static void check(MainActivity a,boolean manual){if(!manual&&System.currentTimeMillis()-prefs(a).getLong("checked",0)<86400000L)return;
 new Thread(()->{try{long current=installed(a),best=0;String link=null;HttpURLConnection c=connect(API+"&_="+System.currentTimeMillis());c.setUseCaches(false);c.setRequestProperty("Cache-Control","no-cache");try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);JSONArray releases=new JSONArray(out.toString("UTF-8"));for(int i=0;i<releases.length();i++){JSONObject r=releases.getJSONObject(i);String tag=r.optString("tag_name");if(r.optBoolean("draft")||!tag.matches("test-[0-9]+"))continue;long version=100+Long.parseLong(tag.substring(5));JSONArray assets=r.optJSONArray("assets");if(assets==null)continue;for(int j=0;j<assets.length();j++){JSONObject asset=assets.getJSONObject(j);String u=asset.optString("browser_download_url");if(version>best&&asset.optString("name").equals("BAGSU-Glass.apk")&&u.startsWith("https://github.com/mdch112/bagsu-schedule/releases/download/")){best=version;link=u;}}}}finally{c.disconnect();}
 prefs(a).edit().putLong("checked",System.currentTimeMillis()).putLong("available",best).apply();if(best==0)throw new IOException("No published APK found");final String url=best>current?link:null;final long version=best;a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;if(manual){if(url==null)new AlertDialog.Builder(a).setTitle("Проверка обновлений").setMessage("Установленная сборка: "+name(current)+"\nПоследняя на GitHub: "+name(version)+"\n"+(current==version?"Установлена актуальная версия":"Установленная версия новее опубликованной")).setPositiveButton("OK",null).show();else new AlertDialog.Builder(a).setTitle("Доступно обновление").setMessage("Установленная сборка: "+name(current)+"\nДоступная сборка: "+name(version)+"\nСкачать и установить? Настройки и расписание сохранятся.").setNegativeButton("Позже",null).setPositiveButton(cached(a,version).isFile()?"Установить":"Скачать",(d,w)->download(a,url,version)).show();}else if(url!=null&&!a.editing&&!a.changesPage)a.show();});
 }catch(Exception e){if(manual)a.runOnUiThread(()->Toast.makeText(a,"Не удалось проверить обновления",Toast.LENGTH_SHORT).show());}}).start();}
 static void download(MainActivity a,String url,long version){Toast.makeText(a,"Загрузка обновления…",Toast.LENGTH_SHORT).show();new Thread(()->{try{File apk=cached(a,version);if(apk.isFile()){try{validate(a,apk,version);a.runOnUiThread(()->install(a,apk));return;}catch(Exception invalid){apk.delete();}}apk.getParentFile().mkdirs();File tmp=new File(apk.getPath()+".part.apk");HttpURLConnection c=connect(url);try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[65536];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>150L*1024*1024)throw new IOException("APK too large");out.write(b,0,n);}}finally{c.disconnect();}
 validate(a,tmp,version);if(!tmp.renameTo(apk))throw new IOException("Cannot save APK");
 a.runOnUiThread(()->install(a,apk));}catch(Exception e){a.runOnUiThread(()->Toast.makeText(a,"Не удалось скачать или проверить APK",Toast.LENGTH_LONG).show());}}).start();}
 static void validate(MainActivity a,File apk,long version)throws Exception{ PackageManager pm=a.getPackageManager();int flags=Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;PackageInfo old=pm.getPackageInfo(a.getPackageName(),flags),next=pm.getPackageArchiveInfo(apk.getAbsolutePath(),flags);if(next==null||!a.getPackageName().equals(next.packageName)||(Build.VERSION.SDK_INT>=28?next.getLongVersionCode():next.versionCode)!=version)throw new IOException("Wrong APK");Signature[] x=Build.VERSION.SDK_INT>=28?old.signingInfo.getApkContentsSigners():old.signatures,y=Build.VERSION.SDK_INT>=28?next.signingInfo.getApkContentsSigners():next.signatures;if(!Arrays.equals(x,y))throw new IOException("Signature mismatch");
}
 static void install(MainActivity a,File apk){if(!a.getPackageManager().canRequestPackageInstalls()){new AlertDialog.Builder(a).setTitle("Разрешение на установку").setMessage("Android требует разрешить установку из Багсу. После этого вернитесь и нажмите «Установить обновление». Повторная загрузка не нужна.").setNegativeButton("Позже",null).setPositiveButton("Настройки",(d,w)->a.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())))).show();return;}Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(FileProvider.getUriForFile(a,a.getPackageName()+".updates",apk),"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.startActivity(i);}
}
