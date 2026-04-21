package lk.minidu.linkbridge;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ShareReceiverActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (sharedText == null || sharedText.trim().isEmpty()) {
            Toast.makeText(this, "No link found", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE);
        String ip = prefs.getString(MainActivity.KEY_IP, "");
        int port = prefs.getInt(MainActivity.KEY_PORT, 8765);

        if (ip.trim().isEmpty()) {
            Toast.makeText(this, "Configure laptop IP first", Toast.LENGTH_LONG).show();
            Intent openMain = new Intent(this, MainActivity.class);
            openMain.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(openMain);
            finish();
            return;
        }

        new Thread(() -> {
            boolean ok = sendLink(ip, port, sharedText);
            runOnUiThread(() -> {
                Toast.makeText(this,
                        ok ? "Link sent to laptop" : "Send failed. Check laptop server / Wi-Fi",
                        Toast.LENGTH_LONG).show();
                finish();
            });
        }).start();
    }

    private boolean sendLink(String ip, int port, String sharedText) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL("http://" + ip + ":" + port + "/share");
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "text/plain; charset=utf-8");
            connection.setDoOutput(true);
            byte[] body = sharedText.getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(body.length);
            connection.connect();
            OutputStream os = connection.getOutputStream();
            os.write(body);
            os.flush();
            os.close();
            int code = connection.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
