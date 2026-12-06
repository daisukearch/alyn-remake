package ro.alynsampmobile.launcher;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.google.android.material.textview.MaterialTextView;
import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class UpdateActivity extends AppCompatActivity {
    private final Messenger mMessenger = new Messenger(new IncomingHandler());
    private Messenger mService;
    public UpdateMode mUpdateMode = UpdateMode.Undefined;

    private boolean mIsStartingUpdate;

    private View btnMusicToggle;
    private ImageView ivMusicToggle;
    private TextView tvMusicToggle;
    private MediaPlayer mediaPlayer;
    private final Handler musicHandler = new Handler(Looper.getMainLooper());
    private boolean musicSettingEnabled = false;
    private boolean musicPlaying = true;
    private boolean musicScheduled = false;

    public enum UpdateMode {
        Undefined,
        GameUpdate
    }

    public enum GameStatus {
        Undefined,
        GameUpdateRequired,
        GameFilesUpdateRequired,
        Updated
    }

    public enum UpdateStatus {
        Undefined,
        CheckUpdate,
        DownloadGame,
        DownloadGameFiles
    }

    private final ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(@NonNull ComponentName componentName, @NonNull IBinder service) {
            mService = new Messenger(service);
            if (mUpdateMode == UpdateMode.GameUpdate) {
                Message outMsg = Message.obtain(null, 7);
                outMsg.replyTo = mMessenger;
                try {
                    mService.send(outMsg);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mService = null;
        }
    };

    private final class IncomingHandler extends Handler {
        @SuppressLint("SetTextI18n")
        public void handleMessage(@NonNull Message msg) {
            switch (msg.what) {
                case 1:
                    if (msg.getData().getBoolean(NotificationCompat.CATEGORY_STATUS, false)) {
                        Message outMsg = Message.obtain(null, 2);
                        outMsg.replyTo = mMessenger;
                        try {
                            mService.send(outMsg);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    } else {
                        Log.e("UpdateActivity", "Error update game");
                        return;
                    }
                    break;
                case 2:
                    resetProgress(true, 100, 100);
                    ((MaterialTextView) findViewById(R.id.update_state)).setText(RedovaLang.t(UpdateActivity.this, "upd_done"));
                    stopMusic();
                    if (msg.getData().getBoolean(NotificationCompat.CATEGORY_STATUS, false)) {
                        SharedPreferences prefs = getSharedPreferences("samp_settings", Context.MODE_PRIVATE);
                        prefs.edit()
                                .putBoolean("game_files_required", false)
                                .putBoolean("game_data_ok", true).apply();

                        String serverKey = RedovaUi.KEY_CHAR_DONE + "_" + (prefs.getBoolean(RedovaUi.KEY_OFFLINE, false)
                                ? "offline" : Utils.OWN_SERVER_HOST + "_" + Utils.OWN_SERVER_PORT);

                        if (getIntent().getBooleanExtra("repair", false)) {
                            Toast.makeText(UpdateActivity.this, "Pemeriksaan file selesai. Tekan MAIN untuk bermain.", Toast.LENGTH_LONG).show();
                            finish();
                        } else if (!prefs.getBoolean(serverKey, false)) {
                            // Tampilkan KARAKTER INFO setelah update selesai (sekali per server)
                            CharacterDialog.show(UpdateActivity.this, () -> {
                                prefs.edit().putBoolean(serverKey, true).apply();
                                Intent loadingIntent = new Intent(UpdateActivity.this, LoadingActivity.class);
                                loadingIntent.putExtra("extra_check", "redovaonline1337");
                                startActivity(loadingIntent);
                                finish();
                            });
                        } else {
                            Intent loadingIntent = new Intent(UpdateActivity.this, LoadingActivity.class);
                            loadingIntent.putExtra("extra_check", "redovaonline1337");
                            startActivity(loadingIntent);
                            finish();
                        }
                    } else {
                        Log.e("UpdateActivity", "Error update game");
                        return;
                    }
                    break;
                case 4:
                    String statusName = msg.getData().getString(NotificationCompat.CATEGORY_STATUS, "");
                    if (statusName.length() >= 2) {
                        switch (UpdateStatus.valueOf(statusName)) {
                            case Undefined:
                                if (!mIsStartingUpdate) {
                                    Message outMsg = Message.obtain(null, 1);
                                    outMsg.replyTo = mMessenger;
                                    try {
                                        mService.send(outMsg);
                                    } catch (RemoteException e) {
                                        e.printStackTrace();
                                    }
                                    mIsStartingUpdate = true;
                                }
                                break;
                            case CheckUpdate:
                                ((MaterialTextView) findViewById(R.id.update_state)).setText(RedovaLang.t(UpdateActivity.this, "upd_prep"));
                                break;
                            case DownloadGame:
                                ((MaterialTextView) findViewById(R.id.update_state)).setText(RedovaLang.t(UpdateActivity.this, "upd_game"));
                                if (msg.getData().getBoolean("withProgress", false)) {
                                    if (msg.getData().getLong("total", 0) > 0) {
                                        onActualDownloadStarted();
                                    }
                                    long total = msg.getData().getLong("total", 0);
                                    long current = msg.getData().getLong("current", 0);
                                    ProgressBar progressBar = findViewById(R.id.progressBar);
                                    progressBar.setIndeterminate(false);
                                    progressBar.setMax((int) (total / 1000));
                                    progressBar.setProgress((int) (current / 1000));
                                    ((MaterialTextView) findViewById(R.id.progress)).setText((((long) 100) * current) / (total + 1) + "%");
                                    ((TextView) findViewById(R.id.tv_count)).setText(((100L * current) / (total + 1)) + "%");
                                    ((TextView) findViewById(R.id.tv_bytes)).setText(RedovaUi.mb(current) + " / " + RedovaUi.mb(total));
                                    ((MaterialTextView) findViewById(R.id.filename)).setText("");
                                    ((MaterialTextView) findViewById(R.id.size)).setText("");
                                }
                                break;
                            case DownloadGameFiles:
                                ((MaterialTextView) findViewById(R.id.update_state)).setText(RedovaLang.t(UpdateActivity.this, "upd_files"));
                                if (msg.getData().getBoolean("withProgress", false)) {
                                    if (msg.getData().getLong("total", 0) > 0) {
                                        onActualDownloadStarted();
                                    }
                                    long total = msg.getData().getLong("total", 0);
                                    long current = msg.getData().getLong("current", 0);
                                    String filename = msg.getData().getString("filename", "");
                                    filename = filename.replace("8.ro.alynsampmobile.game.", "");
                                    long totalfiles = msg.getData().getLong("totalfiles", 0);
                                    long currentfile = msg.getData().getLong("currentfile", 0);
                                    ProgressBar progressBar = findViewById(R.id.progressBar);
                                    progressBar.setIndeterminate(false);
                                    progressBar.setMax((int) (total / 1000));
                                    progressBar.setProgress((int) (current / 1000));
                                    ((MaterialTextView) findViewById(R.id.progress)).setText((((long) 100) * current) / (total + 1) + "%");
                                    ((TextView) findViewById(R.id.tv_bytes)).setText(RedovaUi.mb(current) + " / " + RedovaUi.mb(total));
                                    ((MaterialTextView) findViewById(R.id.filename)).setText(filename);
                                    ((MaterialTextView) findViewById(R.id.size)).setText(Utils.convertBytesToString(current) + " / " + Utils.convertBytesToString(total));
                                    ((TextView) findViewById(R.id.tv_count)).setText(currentfile + " / " + totalfiles + " (" + ((100L * current) / (total + 1)) + "%)");
                                }
                                break;
                        }
                    }
                    break;
                case 9:
                    stopMusic();
                    try {
                        android.app.Dialog dialog = new android.app.Dialog(UpdateActivity.this);
                        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
                        dialog.setContentView(R.layout.dialog_warning);
                        dialog.setCancelable(false);
                        if (dialog.getWindow() != null) {
                            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                            dialog.getWindow().setDimAmount(0.75f);
                        }
                        TextView tvTitle = dialog.findViewById(R.id.tv_warn_title);
                        TextView tvMsg = dialog.findViewById(R.id.tv_warn_message);
                        TextView btnOk = dialog.findViewById(R.id.btn_warn_ok);
                        TextView btnCancel = dialog.findViewById(R.id.btn_warn_cancel);
                        tvTitle.setText("PEMBARUAN");
                        tvMsg.setText("Sebagian file belum berhasil diunduh. File yang sudah selesai atau setengah jalan tetap tersimpan, jadi unduhan dilanjutkan dari sisanya. Periksa koneksi lalu coba lagi.");
                        btnOk.setText("COBA LAGI");
                        btnCancel.setText("KEMBALI");
                        btnOk.setOnClickListener(v -> {
                            dialog.dismiss();
                            Intent retry = new Intent(UpdateActivity.this, UpdateActivity.class);
                            retry.putExtra("mode", UpdateMode.GameUpdate.name());
                            retry.putExtra("repair", getIntent().getBooleanExtra("repair", false));
                            startActivity(retry);
                            finish();
                        });
                        btnCancel.setOnClickListener(v -> {
                            dialog.dismiss();
                            finish();
                        });
                        dialog.show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;
            }
        }
    }

    private boolean downloadStarted = false;

    private void onActualDownloadStarted() {
        if (!downloadStarted) {
            downloadStarted = true;
            updateMusicPillUi();
            if (musicSettingEnabled && musicPlaying) {
                startMusic();
            }
        }
    }

    private void scheduleMusicAfter3Seconds() {
        if (!musicSettingEnabled || musicScheduled) {
            return;
        }
        musicScheduled = true;
        musicHandler.postDelayed(() -> {
            if (!isFinishing() && musicSettingEnabled && musicPlaying) {
                startMusic();
            }
        }, 3000L);
    }

    private void startMusic() {
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(this, R.raw.devil);
                if (mediaPlayer != null) {
                    mediaPlayer.setLooping(true);
                }
            }
            if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pauseMusic() {
        try {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopMusic() {
        musicHandler.removeCallbacksAndMessages(null);
        try {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateMusicPillUi() {
        if (!musicSettingEnabled || !downloadStarted) {
            btnMusicToggle.setVisibility(View.GONE);
            return;
        }
        btnMusicToggle.setVisibility(View.VISIBLE);
        ivMusicToggle.setImageResource(musicPlaying ? R.drawable.rd_ic_music : R.drawable.rd_ic_sound_off);
        tvMusicToggle.setText(musicPlaying ? RedovaLang.t(this, "on") : RedovaLang.t(this, "off"));
        tvMusicToggle.setTextColor(musicPlaying ? 0xFFFFFFFF : 0xFFC3CCDA);
    }

    protected void onDestroy() {
        super.onDestroy();
        stopMusic();
        unbindService(mConnection);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(1);
        setContentView(R.layout.activity_update);
        RedovaUi.immersive(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        SharedPreferences prefs = getSharedPreferences(RedovaUi.PREFS, Context.MODE_PRIVATE);
        musicSettingEnabled = prefs.getBoolean("game_music", false);
        musicPlaying = musicSettingEnabled;

        btnMusicToggle = findViewById(R.id.btn_music_toggle);
        ivMusicToggle = findViewById(R.id.iv_music_toggle);
        tvMusicToggle = findViewById(R.id.tv_music_toggle);
        updateMusicPillUi();

        btnMusicToggle.setOnClickListener(v -> {
            musicPlaying = !musicPlaying;
            updateMusicPillUi();
            if (musicPlaying) {
                startMusic();
            } else {
                pauseMusic();
            }
        });

        resetProgress(false, 0, 0);
        ((MaterialTextView) findViewById(R.id.update_state)).setText(RedovaLang.t(this, "upd_prep"));
        ((TextView) findViewById(R.id.tv_update_wait)).setText(RedovaLang.t(this, "upd_wait"));

        ((MaterialTextView) findViewById(R.id.ahahaha)).setText(Utils.copyright);

        mUpdateMode = UpdateMode.valueOf(getIntent().getStringExtra("mode"));
        if (mService == null)
            bindService(new Intent(this, UpdateService.class), mConnection, Context.BIND_AUTO_CREATE);
        else if (mUpdateMode == UpdateMode.GameUpdate) {
            Message outMsg = Message.obtain(null, 7);
            outMsg.replyTo = mMessenger;
            try {
                mService.send(outMsg);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private void resetProgress(boolean withProgress, long total, long current) {
        ProgressBar progressBar = findViewById(R.id.progressBar);
        ((MaterialTextView) findViewById(R.id.progress)).setText("");
        ((MaterialTextView) findViewById(R.id.filename)).setText("");
        ((MaterialTextView) findViewById(R.id.size)).setText("");
        progressBar.setIndeterminate(true);
        if (withProgress) {
            progressBar.setMax((int) total);
            progressBar.setProgress((int) current);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
