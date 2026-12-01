package ru.bagsurb.schedule;
import android.content.*;import androidx.work.*;import java.util.concurrent.TimeUnit;
public class Worker extends androidx.work.Worker{
public Worker(Context c,WorkerParameters p){super(c,p);}public Result doWork(){try{Sync.run(getApplicationContext());Widget.refresh(getApplicationContext());return Result.success();}catch(Exception e){Data.prefs(getApplicationContext()).edit().putString("status","Ошибка обновления: "+e.getMessage()).apply();return Result.failure();}}
static void setup(Context c){Constraints k=new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();WorkManager.getInstance(c).enqueueUniquePeriodicWork("sync",ExistingPeriodicWorkPolicy.KEEP,new PeriodicWorkRequest.Builder(Worker.class,30,TimeUnit.MINUTES).setConstraints(k).build());}
}
