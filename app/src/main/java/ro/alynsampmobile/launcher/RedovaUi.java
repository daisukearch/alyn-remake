package ro.alynsampmobile.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import java.io.File;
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
    public static final String KEY_DATA_OK = "game_data_ok";
    public static final String KEY_CHAR_DONE = "redova_char_done";
    public static final String KEY_COUNTRY = "redova_country";
    public static final String KEY_GAME_RUNNING = "game_running";
    public static final String EXTRA_CHECK = "redovaonline1337";

    private RedovaUi() {
    }

    public static void immersive(Activity activity) {
        immersive(activity.getWindow());
    }

    @SuppressWarnings("deprecation")
    public static void immersive(Window window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(params);
        }
        window.getDecorView().setSystemUiVisibility(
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

    /** True jika data game belum diunduh/diverifikasi atau texdb/samp belum lengkap. */
    public static boolean needsUpdate(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_FILES_REQUIRED, false) || !prefs.getBoolean(KEY_DATA_OK, false)) {
            return true;
        }
        File base = context.getExternalFilesDir(null);
        if (base == null) {
            return true;
        }
        File sampDir = new File(base, "texdb/samp");
        boolean hasTxt = new File(sampDir, "samp.txt").exists();
        boolean hasToc = new File(sampDir, "samp.etc.toc").exists()
                || new File(sampDir, "samp.pvr.toc").exists()
                || new File(sampDir, "samp.dxt.toc").exists()
                || new File(sampDir, "samp.unc.toc").exists();
        return !hasTxt || !hasToc;
    }

    public static boolean needsUpdate(SharedPreferences prefs) {
        return prefs.getBoolean(KEY_FILES_REQUIRED, false) || !prefs.getBoolean(KEY_DATA_OK, false);
    }

    /** Menyiapkan pengaturan lalu membuka game (online ke server sendiri atau offline). */
    public static void startGame(Activity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean offline = prefs.getBoolean(KEY_OFFLINE, false);
        prefs.edit().putBoolean("offline_mode", offline).commit();

        if (!offline) {
            activity.getSharedPreferences("samp_server", Context.MODE_PRIVATE).edit()
                    .putString("host", Utils.OWN_SERVER_HOST)
                    .putString("port", Utils.OWN_SERVER_PORT)
                    .putString("password", "")
                    .apply();
        }

        // Folder yang dibutuhkan client native (settings.json dan log). Tanpa ini client bisa langsung keluar.
        File base = activity.getExternalFilesDir(null);
        if (base != null) {
            new File(base, "SAMP").mkdirs();
            new File(base, "logcat").mkdirs();
        }
        Utils.saveSettings(activity);

        // Ditandai berjalan; dihapus saat game ditutup normal. Jika tetap menyala, berarti game berhenti mendadak.
        prefs.edit().putBoolean(KEY_GAME_RUNNING, true).commit();

        Intent intent = new Intent(activity, ro.alynsampmobile.game.SAMP.class);
        intent.putExtra("extra_check", EXTRA_CHECK);
        activity.startActivity(intent);
    }
}
