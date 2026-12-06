package ro.alynsampmobile.launcher;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.StrictMode;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.applovin.sdk.AppLovinSdk;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textview.MaterialTextView;
import com.joom.paranoid.Obfuscate;

import java.util.List;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import pub.devrel.easypermissions.EasyPermissions;
import ro.alynsampmobile.launcher.utils.Logcat;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class SplashActivity extends AppCompatActivity implements GLSurfaceView.Renderer, EasyPermissions.PermissionCallbacks {
    private static final int PERMISSION_REQUEST_CODE = 1337;
    private static String[] permissions = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.RECORD_AUDIO
    };

    public IncomingHandler mInHandler;
    public Messenger mMessenger;
    public Messenger mService;
    GLSurfaceView glSurfaceView;

    Logcat logcat;

    private final ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(@NonNull ComponentName componentName, @NonNull IBinder service) {
            mService = new Messenger(service);
            checkUpdate();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        RedovaUi.immersive(this);
        initStages();

        getExternalFilesDir(null);
        getObbDir();
        getExternalMediaDirs();

        logcat = new Logcat(this);
        logcat.start();

        // Hindari network call sinkron di UI thread (penyebab ANR)

        ((MaterialTextView) findViewById(R.id.ahahaha)).setText(Utils.copyright);

        mInHandler = new IncomingHandler();
        mMessenger = new Messenger(mInHandler);

        glSurfaceView = findViewById(R.id.surface);
        glSurfaceView.setRenderer(this);

        if (EasyPermissions.hasPermissions(this, permissions)) {
            startApp();
        } else {
            EasyPermissions.requestPermissions(this, "Allow app permisions", PERMISSION_REQUEST_CODE, permissions);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ringAnim != null) {
            ringAnim.cancel();
        }
        if (mService != null) {
            unbindService(mConnection);
        }
        dismissDialog();
        //logcat.stop();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> list) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            startApp();
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> list) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            // Toast.makeText(this, "App permissions not granted! (try to give from app settings)", Toast.LENGTH_LONG).show();
            startApp();
        }
    }

    private AlertDialog filesSelectionDialog;

    private void startApp() {
        if (!Utils.isOnline(this)) {
            android.app.Dialog dialog = new android.app.Dialog(this);
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_warning);
            dialog.setCancelable(false);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                dialog.getWindow().setDimAmount(0.75f);
            }
            android.widget.TextView tvTitle = dialog.findViewById(R.id.tv_warn_title);
            android.widget.TextView tvMsg = dialog.findViewById(R.id.tv_warn_message);
            android.widget.TextView btnOk = dialog.findViewById(R.id.btn_warn_ok);
            android.widget.TextView btnCancel = dialog.findViewById(R.id.btn_warn_cancel);
            tvTitle.setText("TIDAK ADA KONEKSI INTERNET");
            tvMsg.setText("Sambungkan ke internet untuk memeriksa data game, atau lanjut tanpa pemeriksaan.");
            btnOk.setText("LANJUT");
            btnCancel.setText("COBA LAGI");
            btnCancel.setBackgroundResource(R.drawable.rd_warning_btn_ok);
            btnCancel.setTextColor(android.graphics.Color.WHITE);
            btnOk.setOnClickListener(v -> {
                dialog.dismiss();
                startMain();
            });
            btnCancel.setOnClickListener(v -> {
                dialog.dismiss();
                startApp();
            });
            dialog.show();
            return;
        }

        getSharedPreferences("samp_settings", Context.MODE_PRIVATE).edit().putString("files_type", "standard").apply();
        new Handler().postDelayed(() -> bindService(new Intent(this, UpdateService.class), mConnection, Context.BIND_AUTO_CREATE), 1000);
    }

    private void dismissDialog() {
        if (filesSelectionDialog != null && filesSelectionDialog.isShowing()) {
            filesSelectionDialog.dismiss();
            filesSelectionDialog = null;
        }
    }

    private void startMain() {
        ready = true;
        maybeFinish();
    }

    // ===== Loading 1 -> Loading 2 (tampilan REDOVA) =====
    private CircularProgressIndicator ring;
    private TextView ringPercent;
    private ValueAnimator ringAnim;
    private boolean stageTwoShown = false;
    private boolean ready = false;
    private boolean leaving = false;
    private long stageTwoAt = 0;

    private void initStages() {
        ring = findViewById(R.id.loading_ring);
        ringPercent = findViewById(R.id.loading_percent);
        startRing();
    }

    private void startRing() {
        stageTwoShown = true;
        stageTwoAt = SystemClock.elapsedRealtime();
        setRing(1);

        ringAnim = ValueAnimator.ofInt(1, 92);
        ringAnim.setDuration(9000);
        ringAnim.setInterpolator(new DecelerateInterpolator(1.4f));
        ringAnim.addUpdateListener(a -> setRing((Integer) a.getAnimatedValue()));
        ringAnim.start();
    }

    private void setRing(int value) {
        if (value < 1) {
            value = 1;
        }
        if (value > 100) {
            value = 100;
        }
        ring.setProgress(value);
        ringPercent.setText(value + "%");
    }

    private void maybeFinish() {
        if (!ready || !stageTwoShown || leaving) {
            return;
        }
        leaving = true;
        int from = 1;
        if (ringAnim != null) {
            from = (Integer) ringAnim.getAnimatedValue();
            ringAnim.cancel();
        }
        long since = SystemClock.elapsedRealtime() - stageTwoAt;
        long duration = Math.max(600L, 2200L - since);
        ValueAnimator finish = ValueAnimator.ofInt(from, 100);
        finish.setDuration(duration);
        finish.addUpdateListener(a -> setRing((Integer) a.getAnimatedValue()));
        finish.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                launchLobby();
            }
        });
        finish.start();
    }

    private void launchLobby() {
        if (!isFinishing()) {
            try {
                Intent intent = new Intent(SplashActivity.this, LobbyActivity.class);
                intent.putExtra("extra_check", "redovaonline1337");
                startActivity(intent);
                finish();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig) {
        String renderer = gl10.glGetString(gl10.GL_RENDERER);
        Log.i("SplashActivity", "Renderer: " + renderer);

        String extensions = gl10.glGetString(gl10.GL_EXTENSIONS);
        Log.i("SplashActivity", "Extensions: " + extensions);

        Utils.GPUType type = Utils.detectGpuFromGL(renderer, extensions);
        Utils.saveDetectedGpu(this, type);
        Log.i("SplashActivity", "GPU_TYPE: " + Utils.GPU_TYPE.name());

        int error = gl10.glGetError();
        if (error != gl10.GL_NO_ERROR) {
            Log.e("SplashActivity", "OpenGL error: " + error);
        }

        runOnUiThread(() -> glSurfaceView.setVisibility(View.GONE));
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i1) {

    }

    @Override
    public void onDrawFrame(GL10 gl10) {

    }

    public void checkUpdate() {
        // Log.i("SplashActivity", "checkUpdate");

        Message obtain = Message.obtain(null, 0);
        obtain.replyTo = mMessenger;

        try {
            mService.send(obtain);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private class IncomingHandler extends Handler {
        @Override
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 4) {
                UpdateActivity.UpdateStatus updateStatus = UpdateActivity.UpdateStatus.valueOf(message.getData().getString("status", ""));
                if (updateStatus == UpdateActivity.UpdateStatus.Undefined) {
                    Message obtain = Message.obtain(null, 5);
                    obtain.replyTo = mMessenger;
                    Messenger messenger = mService;
                    try {
                        messenger.send(obtain);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                } else if (updateStatus == UpdateActivity.UpdateStatus.CheckUpdate) {
                    Message obtain2 = Message.obtain(null, 4);
                    obtain2.replyTo = mMessenger;
                    Messenger messenger = mService;
                    try {
                        messenger.send(obtain2);
                    } catch (RemoteException e2) {
                        e2.printStackTrace();
                    }
                }
            } else if (i == 5) {
                UpdateActivity.GameStatus gameStatus = UpdateActivity.GameStatus.valueOf(message.getData().getString("status", ""));
                Log.i("SplashActivity", "gameStatus = " + gameStatus);

                if (!Utils.appStatus()) {
                    Utils.showAppStatusWarning(SplashActivity.this);
                }

                android.content.SharedPreferences.Editor status = getSharedPreferences("samp_settings", Context.MODE_PRIVATE).edit();
                if (gameStatus == UpdateActivity.GameStatus.GameFilesUpdateRequired) {
                    status.putBoolean("game_files_required", true).putBoolean("game_data_ok", false);
                } else if (gameStatus == UpdateActivity.GameStatus.Updated) {
                    status.putBoolean("game_files_required", false).putBoolean("game_data_ok", true);
                }
                status.apply();
                startMain();
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        quitApp();
    }

    private long quit_time = 0;

    public void quitApp() {
        if ((System.currentTimeMillis() - quit_time) > 2000) {
            Toast.makeText(this, "Tekan sekali lagi untuk keluar.", Toast.LENGTH_LONG).show();
            quit_time = System.currentTimeMillis();
        } else {
            finish();
        }
    }
}
