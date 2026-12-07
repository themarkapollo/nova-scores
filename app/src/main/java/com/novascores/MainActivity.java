package com.novascores;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(0xFF05070D);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
        hideBars();
    }

    private void hideBars() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) hideBars();
    }

    // Handheld buttons are sent straight to the page's act() function.
    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        String a = null;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP: a = "U"; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: a = "D"; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: a = "Lf"; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: a = "R"; break;
            case KeyEvent.KEYCODE_BUTTON_A: a = "A"; break;
            case KeyEvent.KEYCODE_BUTTON_B: a = "B"; break;
            case KeyEvent.KEYCODE_BUTTON_X: a = "X"; break;
            case KeyEvent.KEYCODE_BUTTON_Y: a = "Y"; break;
            case KeyEvent.KEYCODE_BUTTON_L1: a = "L1"; break;
            case KeyEvent.KEYCODE_BUTTON_R1: a = "R1"; break;
        }
        if (a == null) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN)
            web.evaluateJavascript("act('" + a + "')", null);
        return true;
    }
}
