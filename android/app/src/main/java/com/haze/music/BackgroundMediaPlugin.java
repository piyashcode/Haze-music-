package com.haze.music;

import android.content.Intent;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "BackgroundMedia")
public class BackgroundMediaPlugin extends Plugin {
    @PluginMethod
    public void play(PluginCall call) {
        startService(call, BackgroundMediaService.ACTION_PLAY);
    }

    @PluginMethod
    public void pause(PluginCall call) {
        startService(call, BackgroundMediaService.ACTION_PAUSE);
    }

    private void startService(PluginCall call, String action) {
        Intent intent = new Intent(getContext(), BackgroundMediaService.class);
        intent.setAction(action);
        intent.putExtra(BackgroundMediaService.EXTRA_TITLE, call.getString("title", "Haze"));
        intent.putExtra(BackgroundMediaService.EXTRA_ARTIST, call.getString("artist", ""));
        try {
            ContextCompat.startForegroundService(getContext(), intent);
            call.resolve(new JSObject());
        } catch (IllegalStateException exception) {
            call.reject("Unable to start background playback service", exception);
        }
    }
}
