package com.tasks.amoled;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(StopwatchServicePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
