package com.novascores;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private WebView web;
    private boolean l2, r2, hatL, hatR, hatU, hatD;

    // Lets the page load ESPN data natively (no browser CORS limits).
    class Bridge {
        @JavascriptInterface
        public void get(final int id, final String url) {
            new Thread(() -> {
                String out;
                boolean ok = false;
                try {
                    if (!url.startsWith("https://site.api.espn.com/")) throw new Exception("blocked");
                    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                    c.setConnectTimeout(8000);
                    c.setReadTimeout(12000);
                    BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line);
                    r.close();
                    out = sb.toString();
                    ok = true;
                } catch (Exception e) {
                    out = String.valueOf(e);
                }
                final String js = "window.__r(" + id + "," + ok + "," + JSONObject.quote(out) + ")";
                runOnUiThread(() -> web.evaluateJavascript(js, null));
            }).start();
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(0xFF05070D);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Bridge(), "Android");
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

    private void send(String a) {
        web.evaluateJavascript("act('" + a + "')", null);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        String a = null;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP: a = "U"; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: a = "D"; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: a = "Lf"; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: a = "R"; break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_BUTTON_A: a = "A"; break;
            case KeyEvent.KEYCODE_BUTTON_B: a = "B"; break;
            case KeyEvent.KEYCODE_BUTTON_X: a = "X"; break;
            case KeyEvent.KEYCODE_BUTTON_Y: a = "Y"; break;
            case KeyEvent.KEYCODE_BUTTON_L1: a = "L1"; break;
            case KeyEvent.KEYCODE_BUTTON_R1: a = "R1"; break;
            case KeyEvent.KEYCODE_BUTTON_L2: a = "L2"; break;
            case KeyEvent.KEYCODE_BUTTON_R2: a = "R2"; break;
            case KeyEvent.KEYCODE_BUTTON_THUMBL: a = "L3"; break;
            case KeyEvent.KEYCODE_BUTTON_THUMBR: a = "R3"; break;
            case KeyEvent.KEYCODE_BUTTON_START: a = "ST"; break;
            case KeyEvent.KEYCODE_BUTTON_SELECT: a = "SEL"; break;
        }
        if (a == null) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN) send(a);
        return true;
    }

    // Analog triggers (L2/R2) and D-pad hat axes, for devices that send those instead of keys.
    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent m) {
        if ((m.getSource() & android.view.InputDevice.SOURCE_JOYSTICK) != 0 && m.getAction() == MotionEvent.ACTION_MOVE) {
            boolean nl2 = Math.max(m.getAxisValue(MotionEvent.AXIS_LTRIGGER), m.getAxisValue(MotionEvent.AXIS_BRAKE)) > 0.6f;
            boolean nr2 = Math.max(m.getAxisValue(MotionEvent.AXIS_RTRIGGER), m.getAxisValue(MotionEvent.AXIS_GAS)) > 0.6f;
            float hx = m.getAxisValue(MotionEvent.AXIS_HAT_X), hy = m.getAxisValue(MotionEvent.AXIS_HAT_Y);
            boolean nL = hx < -0.5f, nR = hx > 0.5f, nU = hy < -0.5f, nD = hy > 0.5f;
            if (nl2 && !l2) send("L2");
            if (nr2 && !r2) send("R2");
            if (nL && !hatL) send("Lf");
            if (nR && !hatR) send("R");
            if (nU && !hatU) send("U");
            if (nD && !hatD) send("D");
            l2 = nl2; r2 = nr2; hatL = nL; hatR = nR; hatU = nU; hatD = nD;
            return true;
        }
        return super.dispatchGenericMotionEvent(m);
    }
}
