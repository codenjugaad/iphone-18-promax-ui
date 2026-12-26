package com.iphone18.promax.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

public class BootActivity extends Activity {
    private BootView bootView;
    private boolean launched = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setBackgroundColor(Color.BLACK);
        UiHelpers.enableEdgeToEdge(this, true);

        // Pre-warm app icons while the boot animation plays so Home Screen opens instantaneously!
        AppRepository.loadAppsAsync(this, new AppRepository.Callback() {
            @Override
            public void onAppsLoaded(java.util.List<AppInfo> apps) {}
        });

        bootView = new BootView(this);
        bootView.setListener(new BootView.Listener() {
            @Override
            public void onBootFinished() {
                openLauncher();
            }
        });
        bootView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLauncher();
            }
        });
        setContentView(bootView);
        bootView.start();
    }

    private void openLauncher() {
        if (launched) return;
        launched = true;
        AppPrefs.setUiEnabled(this, true);
        Intent i = new Intent(this, LauncherActivity.class);
        i.putExtra("from_boot", true);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (bootView != null) bootView.stop();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // Allow canceling boot cleanly back to the ON/OFF control screen
        launched = true;
        if (bootView != null) bootView.stop();
        super.onBackPressed();
    }
}
