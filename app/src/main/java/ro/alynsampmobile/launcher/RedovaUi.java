package ro.alynsampmobile.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.view.WindowManager;

import java.text.NumberFormat;
import java.util.Locale;

import ro.alynsampmobile.launcher.utils.Utils;

/**
 * Pembantu bersama untuk tampilan REDOVA: layar penuh, format ukuran, dan memulai game.
 */
public final class RedovaUi {
    public static final String PREFS = "samp_settings";
    public static final String KEY_OFFLINE = "redova_offline";
    public static final String KEY_FILES_REQUIRED = "game_files_required";
    public static final String EXTRA_CHECK = "alynsampmobile1337";

    private RedovaUi() {
    }

    @SuppressWarnings("deprecation")
    public static void immersive(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams params = activity.getWindow().getAttributes();
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            activity.getWindow().setAttributes(params);
        }
        activity.getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    /** Contoh: 3033110528 -> "2.892 MB" */
    public static String mb(long bytes) {
        long megabytes = bytes / (1024L * 1024L);
        return NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(megabytes) + " MB";
    }

    /** Menyiapkan pengaturan lalu membuka game (online ke server sendiri atau offline). */
    public static void startGame(Activity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean offline = prefs.getBoolean(KEY_OFFLINE, false);
        prefs.edit().putBoolean("offline_mode", offline).apply();

        if (!offline) {
            activity.getSharedPreferences("samp_server", Context.MODE_PRIVATE).edit()
                    .putString("host", Utils.OWN_SERVER_HOST)
                    .putString("port", Utils.OWN_SERVER_PORT)
                    .putString("password", "")
                    .apply();
        }
        Utils.saveSettings(activity);

        Intent intent = new Intent(activity, ro.alynsampmobile.game.SAMP.class);
        intent.putExtra("extra_check", EXTRA_CHECK);
        activity.startActivity(intent);
    }
}
