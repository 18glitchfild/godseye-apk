package com.godseye.app;

import android.content.Intent;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
import java.net.InetSocketAddress;
import java.net.Socket;

public class MainActivity extends BridgeActivity {
  @Override
  public void onCreate(Bundle savedInstanceState) {
    try {
      Intent i = new Intent();
      i.setClassName("com.termux", "com.termux.app.RunCommandService");
      i.setAction("com.termux.RUN_COMMAND");
      i.putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash");
      i.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", new String[]{"/data/data/com.termux/files/home/.godseye-start.sh"});
      i.putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home");
      i.putExtra("com.termux.RUN_COMMAND_BACKGROUND", true);
      startService(i);
    } catch (Exception e) {
    }
    super.onCreate(savedInstanceState);
    new Thread(new Runnable() {
      public void run() {
        waitForServer();
      }
    }).start();
  }

  private boolean isUp() {
    Socket s = new Socket();
    try {
      s.connect(new InetSocketAddress("127.0.0.1", 4173), 700);
      s.close();
      return true;
    } catch (Exception e) {
      try { s.close(); } catch (Exception e2) {}
      return false;
    }
  }

  private void js(final String code) {
    runOnUiThread(new Runnable() {
      public void run() {
        try {
          getBridge().getWebView().evaluateJavascript(code, null);
        } catch (Exception e) {
        }
      }
    });
  }

  private void waitForServer() {
    try {
      Thread.sleep(1500);
      boolean up = false;
      for (int n = 0; n < 180 && !up; n++) {
        up = isUp();
        if (!up) Thread.sleep(1000);
      }
      if (!up) {
        js("window.gevFail&&window.gevFail()");
        return;
      }
      for (int n = 0; n < 8; n++) {
        js("window.gevReady&&window.gevReady()");
        Thread.sleep(500);
      }
      runOnUiThread(new Runnable() {
        public void run() {
          try {
            startActivity(new Intent(MainActivity.this, GlobeActivity.class));
            finish();
          } catch (Exception e) {
          }
        }
      });
    } catch (Exception e) {
    }
  }
}
