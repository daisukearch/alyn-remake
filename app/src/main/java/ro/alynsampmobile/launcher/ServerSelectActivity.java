package ro.alynsampmobile.launcher;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import ro.alynsampmobile.launcher.utils.NetworkPing;
import ro.alynsampmobile.launcher.utils.ServerStatus;
import ro.alynsampmobile.launcher.utils.Utils;

/**
 * Layar pilih server: daftar di kiri (bisa digulir), detail di kanan, dan tombol mode offline.
 */
public class ServerSelectActivity extends AppCompatActivity {
    private SharedPreferences prefs;
    private View switchView;
    private TextView tvStatus;
    private TextView tvCount;
    private TextView tvLatency;
    private TextView tvInfo;
    private TextView tvNick;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;
    private boolean pinging = false;
    private int queryId = 0;
    private boolean serverOnline = false;
    private long serverPing = -1;
    private long networkPing = -1;

    private final Runnable pingTask = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }
            if (!pinging) {
                pinging = true;
                new Thread(() -> {
                    final long ms = NetworkPing.measure();
                    runOnUiThread(() -> {
                        pinging = false;
                        networkPing = ms;
                        updateLatency();
                    });
                }).start();
            }
            handler.postDelayed(this, 3000);
        }
    };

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
        tvNick = findViewById(R.id.tv_nick);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_select).setOnClickListener(v -> finish());
        findViewById(R.id.btn_offline).setOnClickListener(v -> {
            boolean offline = !prefs.getBoolean(RedovaUi.KEY_OFFLINE, false);
            prefs.edit().putBoolean(RedovaUi.KEY_OFFLINE, offline).apply();
            refresh();
        });
        tvNick.setOnClickListener(v -> CharacterDialog.show(this, this::showNick));

        showNick();
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        RedovaUi.immersive(this);
        running = true;
        handler.removeCallbacks(pingTask);
        handler.post(pingTask);
    }

    @Override
    protected void onPause() {
        super.onPause();
        running = false;
        handler.removeCallbacks(pingTask);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            RedovaUi.immersive(this);
        }
    }

    private void showNick() {
        String nick = prefs.getString("nick_name", "");
        boolean none = nick.isEmpty() || nick.equals("samp_player") || !prefs.getBoolean(RedovaUi.KEY_CHAR_DONE, false);
        tvNick.setText("NAMA: " + (none ? "-" : nick));
    }

    private void refresh() {
        final boolean offline = prefs.getBoolean(RedovaUi.KEY_OFFLINE, false);
        switchView.setBackgroundResource(offline ? R.drawable.rd_switch_on : R.drawable.rd_switch_off);
        final int myQuery = ++queryId;
        serverOnline = false;
        serverPing = -1;

        if (offline) {
            setStatus("MODE OFFLINE", true);
            tvCount.setVisibility(View.GONE);
            tvInfo.setText("Bermain offline tanpa server.");
            updateLatency();
            return;
        }

        setStatus("MENGECEK...", false);
        tvCount.setVisibility(View.VISIBLE);
        tvCount.setText("0/0");
        tvInfo.setText("Tidak ada info");
        updateLatency();

        new Thread(() -> {
            final ServerStatus result = ServerStatus.query(Utils.OWN_SERVER_HOST, Utils.OWN_SERVER_PORT);
            runOnUiThread(() -> {
                if (isFinishing() || myQuery != queryId) {
                    return;
                }
                serverOnline = result.online;
                serverPing = result.pingMs;
                if (result.online) {
                    setStatus("ONLINE", true);
                    tvCount.setText(result.players + "/" + result.maxPlayers);
                    tvInfo.setText(result.name.isEmpty() ? "Tidak ada info" : result.name);
                } else {
                    setStatus("OFFLINE", false);
                    tvCount.setText("0/0");
                    tvInfo.setText("Server belum dapat dihubungi.");
                }
                updateLatency();
            });
        }).start();
    }

    /** Server online: ping ke server. Selain itu (offline / server mati): ping jaringan HP. */
    private void updateLatency() {
        boolean offline = prefs.getBoolean(RedovaUi.KEY_OFFLINE, false);
        long ms = (!offline && serverOnline && serverPing >= 0) ? serverPing : networkPing;
        tvLatency.setText(ms >= 0 ? "LATENSI: " + ms + "ms" : "LATENSI: -");
    }

    private void setStatus(String text, boolean green) {
        tvStatus.setText(text);
        tvStatus.setBackgroundResource(green ? R.drawable.rd_badge_on : R.drawable.rd_badge_off);
    }
}
