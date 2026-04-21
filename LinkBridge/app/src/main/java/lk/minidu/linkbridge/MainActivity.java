package lk.minidu.linkbridge;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    public static final String PREFS = "linkbridge_prefs";
    public static final String KEY_IP = "server_ip";
    public static final String KEY_PORT = "server_port";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextInputEditText ipInput = findViewById(R.id.ipInput);
        TextInputEditText portInput = findViewById(R.id.portInput);
        MaterialButton saveButton = findViewById(R.id.saveButton);
        TextView statusText = findViewById(R.id.statusText);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String savedIp = prefs.getString(KEY_IP, "");
        int savedPort = prefs.getInt(KEY_PORT, 8765);

        ipInput.setText(savedIp);
        portInput.setText(String.valueOf(savedPort));
        updateStatus(statusText, savedIp, savedPort);

        saveButton.setOnClickListener(v -> {
            String ip = safeText(ipInput);
            String portText = safeText(portInput);
            int port = 8765;
            try {
                port = Integer.parseInt(portText);
            } catch (Exception ignored) {}

            prefs.edit()
                    .putString(KEY_IP, ip)
                    .putInt(KEY_PORT, port)
                    .apply();

            updateStatus(statusText, ip, port);
        });
    }

    private void updateStatus(TextView statusText, String ip, int port) {
        if (ip == null || ip.trim().isEmpty()) {
            statusText.setText("Status: not configured");
        } else {
            statusText.setText("Status: sending to http://" + ip + ":" + port + "/share");
        }
    }

    private String safeText(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
