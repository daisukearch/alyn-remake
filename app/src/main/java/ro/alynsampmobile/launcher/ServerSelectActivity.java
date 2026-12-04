package ro.alynsampmobile.launcher;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import ro.alynsampmobile.launcher.utils.ServerStatus;
import ro.alynsampmobile.launcher.utils.Utils;

/**
 * Layar pilih server: daftar di kiri, detail di kanan, dan tombol mode offline.
 */
public class ServerSelectActivity extends AppCompatActivity {
    private SharedPreferences prefs;
    private View switchView;
    private TextView tvStatus;
    private TextView tvCount;
    private TextView tvLatency;
    private TextView tvInfo;
    private int queryId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_server_select);
        RedovaUi.immersive(this);

        prefs = getSharedPreferences(RedovaUi.PREFS, MODE_PRIVATE);
        switchView = findViewById(R.id.sw_offline);
        tvStatus = findViewById(R.id.tv_item_status);
        tvCount = findViewById(R.id.tv_item_count);
        tvLatency = findViewById(R.id.tv_latency);
        tvInfo = findViewById(R.id.tv_info);
        TextView tvNick = findViewById(R.id.tv_nick);

        String nick = prefs.getString("nick_name", "");
        tvNick.setText("NAMA: " + (nick.isEmpty() || nick.equals("samp_player") ? "-" : nick));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_select).setOnClickListener(v -> finish());
        findViewById(R.id.btn_offline).setOnClickListener(v -> {
            boolean offline = !prefs.getBoolean(RedovaUi.KEY_OFFLINE, false);
            prefs.edit().putBoolean(RedovaUi.KEY_OFFLINE, offline).apply();
            refresh();
        });

        refresh();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            RedovaUi.immersive(this);
        }
    }

    private void refresh() {
        final boolean offline = prefs.getBoolean(RedovaUi.KEY_OFFLINE, false);
        switchView.setBackgroundResource(offline ? R.drawable.rd_switch_on : R.drawable.rd_switch_off);
        final int myQuery = ++queryId;

        if (offline) {
            setStatus("MODE OFFLINE", true);
            tvCount.setText("0/0");
            tvLatency.setText("LATENSI: -");
            tvInfo.setText("Bermain offline tanpa server.");
            return;
        }

        setStatus("MENGECEK...", false);
        tvCount.setText("0/0");
        tvLatency.setText("LATENSI: -");
        tvInfo.setText("Tidak ada info");

        new Thread(() -> {
            final ServerStatus result = ServerStatus.query(Utils.OWN_SERVER_HOST, Utils.OWN_SERVER_PORT);
            runOnUiThread(() -> {
                if (isFinishing() || myQuery != queryId) {
                    return;
                }
                if (result.online) {
                    setStatus("ONLINE", true);
                    tvCount.setText(result.players + "/" + result.maxPlayers);
                    tvLatency.setText("LATENSI: " + result.pingMs + "ms");
                    tvInfo.setText(result.name.isEmpty() ? "Tidak ada info" : result.name);
                } else {
                    setStatus("OFFLINE", false);
                    tvCount.setText("0/0");
                    tvLatency.setText("LATENSI: -");
                    tvInfo.setText("Server belum dapat dihubungi.");
                }
            });
        }).start();
    }

    private void setStatus(String text, boolean green) {
        tvStatus.setText(text);
        tvStatus.setBackgroundResource(green ? R.drawable.rd_badge_on : R.drawable.rd_badge_off);
    }
}
