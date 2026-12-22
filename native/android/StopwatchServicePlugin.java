package com.tasks.amoled;

import android.content.Intent;
import android.os.Build;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "StopwatchService")
public class StopwatchServicePlugin extends Plugin {
    private static StopwatchServicePlugin instance;

    @Override
    public void load() {
        super.load();
        instance = this;
    }

    public static void emitAction(String action) {
        if (instance == null) return;
        JSObject data = new JSObject();
        data.put("action", action);
        instance.notifyListeners("stopwatchAction", data);
    }

    @PluginMethod
    public void start(PluginCall call) {
        String title = call.getString("title", "Focus Timer");
        long elapsedSec = call.getLong("elapsedSec", 0L);

        Intent intent = new Intent(getContext(), StopwatchService.class);
        intent.setAction(StopwatchService.ACTION_START);
        intent.putExtra(StopwatchService.EXTRA_TITLE, title);
        intent.putExtra(StopwatchService.EXTRA_ELAPSED_SEC, elapsedSec);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getContext().startForegroundService(intent);
        } else {
            getContext().startService(intent);
        }
        call.resolve();
    }

    @PluginMethod
    public void pause(PluginCall call) {
        String title = call.getString("title", "Focus Timer");
        long elapsedSec = call.getLong("elapsedSec", 0L);

        Intent intent = new Intent(getContext(), StopwatchService.class);
        intent.setAction(StopwatchService.ACTION_PAUSE);
        intent.putExtra(StopwatchService.EXTRA_TITLE, title);
        intent.putExtra(StopwatchService.EXTRA_ELAPSED_SEC, elapsedSec);
        getContext().startService(intent);
        call.resolve();
    }

    @PluginMethod
    public void stop(PluginCall call) {
        Intent intent = new Intent(getContext(), StopwatchService.class);
        intent.setAction(StopwatchService.ACTION_STOP);
        getContext().startService(intent);
        call.resolve();
    }
}
