package ro.alynsampmobile.launcher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import ro.alynsampmobile.launcher.utils.ServerStatus;
import ro.alynsampmobile.launcher.utils.Utils;

public class LobbyActivity extends AppCompatActivity {
    private boolean valid = false;
    private SharedPreferences prefs;
    private TextView tvId;
    private TextView tvCount;
    private TextView mainLabel;
    private TextView btnSettings;
    private ImageView mainIcon;
    private View mainButton;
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
        mainButton = findViewById(R.id.btn_main);
        mainLabel = findViewById(R.id.tv_main_label);
        mainIcon = findViewById(R.id.iv_main_icon);
        btnSettings = findViewById(R.id.btn_settings);

        findViewById(R.id.box_server).setOnClickListener(v ->
                startActivity(new Intent(LobbyActivity.this, ServerSelectActivity.class)));
        mainButton.setOnClickListener(v -> onMain());
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(LobbyActivity.this, MainActivity.class);
            intent.putExtra("extra_check", RedovaUi.EXTRA_CHECK);
            startActivity(intent);
        });

        if (prefs.getBoolean(RedovaUi.KEY_GAME_RUNNING, false)) {
            prefs.edit().putBoolean(RedovaUi.KEY_GAME_RUNNING, false).apply();
            showCrashDialog();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!valid) {
            return;
        }
        RedovaUi.immersive(this);
        btnSettings.setText(RedovaLang.t(this, "lobby_settings"));
        refreshMainButton();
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

    private void refreshMainButton() {
        boolean update = RedovaUi.needsUpdate(this);
        mainButton.setBackgroundResource(update ? R.drawable.rd_btn_update : R.drawable.rd_btn_main);
        mainLabel.setText(update ? RedovaLang.t(this, "lobby_update") : RedovaLang.t(this, "lobby_play"));
        mainIcon.setImageResource(update ? R.drawable.rd_ic_update : R.drawable.rd_ic_main);
    }

    private void refreshBox() {
        if (prefs.getBoolean(RedovaUi.KEY_OFFLINE, false)) {
            tvId.setText(RedovaLang.t(this, "lobby_offline_title"));
            tvCount.setText(RedovaLang.t(this, "lobby_offline_sub"));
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
        // Jika masih ada update/unduhan data, jalankan UpdateActivity terlebih dahulu
        if (RedovaUi.needsUpdate(this)) {
            openUpdate(false);
            return;
        }

        // Hanya tampilkan dialog karakter setelah update selesai dan sekali per server
        String serverKey = RedovaUi.KEY_CHAR_DONE + "_" + getServerKey();
        if (!prefs.getBoolean(serverKey, false)) {
            CharacterDialog.show(this, () -> {
                prefs.edit().putBoolean(serverKey, true).apply();
                proceed();
            });
            return;
        }
        proceed();
    }

    private String getServerKey() {
        if (prefs.getBoolean(RedovaUi.KEY_OFFLINE, false)) {
            return "offline";
        }
        return Utils.OWN_SERVER_HOST + "_" + Utils.OWN_SERVER_PORT;
    }

    private void proceed() {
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

    private void openUpdate(boolean repair) {
        Intent intent = new Intent(this, UpdateActivity.class);
        intent.putExtra("mode", UpdateActivity.UpdateMode.GameUpdate.name());
        intent.putExtra("repair", repair);
        startActivity(intent);
    }

    private void showCrashDialog() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_warning);
        dialog.setCancelable(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialog.getWindow().setDimAmount(0.75f);
        }
        TextView tvTitle = dialog.findViewById(R.id.tv_warn_title);
        TextView tvMsg = dialog.findViewById(R.id.tv_warn_message);
        TextView btnOk = dialog.findViewById(R.id.btn_warn_ok);
        TextView btnCancel = dialog.findViewById(R.id.btn_warn_cancel);
        tvTitle.setText("PERINGATAN");
        tvMsg.setText("Game sebelumnya tidak ditutup dengan normal. Biasanya penyebabnya file game belum lengkap atau rusak. Periksa dan perbaiki file sekarang?");
        btnOk.setText("PERIKSA FILE");
        btnCancel.setText("NANTI");
        btnOk.setOnClickListener(v -> {
            dialog.dismiss();
            prefs.edit().putBoolean(RedovaUi.KEY_DATA_OK, false).apply();
            openUpdate(true);
        });
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
