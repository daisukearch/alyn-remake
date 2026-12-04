package ro.alynsampmobile.launcher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import ro.alynsampmobile.launcher.utils.ServerStatus;
import ro.alynsampmobile.launcher.utils.Utils;

/**
 * Lobby: kotak server + tombol MAIN.
 */
public class LobbyActivity extends AppCompatActivity {
    private boolean valid = false;
    private SharedPreferences prefs;
    private TextView tvId;
    private TextView tvCount;
    private volatile ServerStatus status = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RedovaUi.EXTRA_CHECK.equals(getIntent().getStringExtra("extra_check"))) {
            finish();
            return;
        }
        valid = true;
        setContentView(R.layout.activity_lobby);
        RedovaUi.immersive(this);

        prefs = getSharedPreferences(RedovaUi.PREFS, MODE_PRIVATE);
        tvId = findViewById(R.id.tv_server_id);
        tvCount = findViewById(R.id.tv_server_count);

        findViewById(R.id.box_server).setOnClickListener(v ->
                startActivity(new Intent(LobbyActivity.this, ServerSelectActivity.class)));
        findViewById(R.id.btn_main).setOnClickListener(v -> onMain());
        findViewById(R.id.btn_settings).setOnClickListener(v -> {
            Intent intent = new Intent(LobbyActivity.this, MainActivity.class);
            intent.putExtra("extra_check", RedovaUi.EXTRA_CHECK);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!valid) {
            return;
        }
        RedovaUi.immersive(this);
        refreshBox();
        if (!prefs.getBoolean(RedovaUi.KEY_OFFLINE, false)) {
            new Thread(() -> {
                ServerStatus result = ServerStatus.query(Utils.OWN_SERVER_HOST, Utils.OWN_SERVER_PORT);
                status = result;
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        refreshBox();
                    }
                });
            }).start();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && valid) {
            RedovaUi.immersive(this);
        }
    }

    private void refreshBox() {
        if (prefs.getBoolean(RedovaUi.KEY_OFFLINE, false)) {
            tvId.setText("Server Offline");
            tvCount.setText("Mode offline");
            return;
        }
        tvId.setText("ID Server #1");
        ServerStatus s = status;
        if (s != null && s.online) {
            tvCount.setText(s.players + "/" + s.maxPlayers);
        } else {
            tvCount.setText("0/0");
        }
    }

    private void onMain() {
        if (prefs.getBoolean(RedovaUi.KEY_OFFLINE, false)) {
            proceed();
            return;
        }
        String nick = prefs.getString("nick_name", "");
        if (nick.isEmpty() || nick.equals("samp_player")) {
            askNickname();
        } else {
            proceed();
        }
    }

    private void askNickname() {
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Nickname");
        String current = prefs.getString("nick_name", "");
        if (!current.equals("samp_player")) {
            input.setText(current);
        }
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        FrameLayout holder = new FrameLayout(this);
        holder.setPadding(pad, pad / 2, pad, 0);
        holder.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Masukkan nickname")
                .setView(holder)
                .setPositiveButton("Lanjut", (dialog, which) -> {
                    String nick = input.getText().toString().trim();
                    if (!nick.matches("[A-Za-z0-9_\\[\\]$=@.()]{1,24}")) {
                        Toast.makeText(LobbyActivity.this,
                                "Gunakan huruf, angka, atau _ (tanpa spasi), maksimal 24 karakter.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    prefs.edit().putString("nick_name", nick).apply();
                    proceed();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void proceed() {
        // Data game belum lengkap: tampilkan layar unduhan lebih dulu.
        if (prefs.getBoolean(RedovaUi.KEY_FILES_REQUIRED, false)) {
            Intent intent = new Intent(this, UpdateActivity.class);
            intent.putExtra("mode", UpdateActivity.UpdateMode.GameUpdate.name());
            startActivity(intent);
            return;
        }

        boolean offline = prefs.getBoolean(RedovaUi.KEY_OFFLINE, false);
        ServerStatus s = status;
        if (!offline && s != null && !s.online) {
            Toast.makeText(this, "Server belum dapat dihubungi.", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(this, LoadingActivity.class);
        intent.putExtra("extra_check", RedovaUi.EXTRA_CHECK);
        startActivity(intent);
    }
}
