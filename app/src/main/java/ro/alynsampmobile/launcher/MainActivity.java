package ro.alynsampmobile.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ro.alynsampmobile.launcher.utils.Utils;

public class MainActivity extends AppCompatActivity {
    private static final String[] RESOLUTIONS = {
            "1920 x 1080 (16:9)",
            "1600 x 900 (16:9)",
            "1280 x 720 (16:9)",
            "Native (Layar Penuh)"
    };

    private SharedPreferences prefs;

    private View navPengaturan, navSuara, navTentang;
    private TextView tvNavBeranda, tvNavPengaturan, tvNavSuara, tvNavTentang, tvNavKeluar;
    private View panelPengaturan, panelSuara, panelTentang;

    private ImageView swWidescreen, swMusic, swMic, swGamepad, swEmulator;
    private Spinner spResolution, spLanguage;

    private boolean wideScreenEnabled = true;
    private boolean musicEnabled = false;
    private boolean micEnabled = true;
    private boolean gamepadEnabled = true;
    private boolean emulatorEnabled = true;
    private int selectedResolutionIndex = 0;
    private int selectedLangIndex = 0;
    private boolean langSpinnerReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RedovaUi.EXTRA_CHECK.equals(getIntent().getStringExtra("extra_check"))) {
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        RedovaUi.immersive(this);

        prefs = getSharedPreferences(RedovaUi.PREFS, Context.MODE_PRIVATE);

        navPengaturan = findViewById(R.id.nav_pengaturan);
        navSuara = findViewById(R.id.nav_suara);
        navTentang = findViewById(R.id.nav_tentang);
        tvNavBeranda = findViewById(R.id.tv_nav_beranda);
        tvNavPengaturan = findViewById(R.id.tv_nav_pengaturan);
        tvNavSuara = findViewById(R.id.tv_nav_suara);
        tvNavTentang = findViewById(R.id.tv_nav_tentang);
        tvNavKeluar = findViewById(R.id.tv_nav_keluar);

        panelPengaturan = findViewById(R.id.panel_pengaturan);
        panelSuara = findViewById(R.id.panel_suara);
        panelTentang = findViewById(R.id.panel_tentang);

        swWidescreen = findViewById(R.id.sw_widescreen);
        swMusic = findViewById(R.id.sw_music);
        swMic = findViewById(R.id.sw_mic);
        swGamepad = findViewById(R.id.sw_gamepad);
        swEmulator = findViewById(R.id.sw_emulator);
        spResolution = findViewById(R.id.sp_resolution);
        spLanguage = findViewById(R.id.sp_language);

        ArrayAdapter<String> resAdapter = new ArrayAdapter<>(this, R.layout.rd_res_spinner_item, RESOLUTIONS);
        resAdapter.setDropDownViewResource(R.layout.rd_res_spinner_dropdown);
        spResolution.setAdapter(resAdapter);
        spResolution.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedResolutionIndex = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        ArrayAdapter<String> langAdapter = new ArrayAdapter<>(this, R.layout.rd_res_spinner_item, RedovaLang.LANG_NAMES);
        langAdapter.setDropDownViewResource(R.layout.rd_res_spinner_dropdown);
        spLanguage.setAdapter(langAdapter);
        selectedLangIndex = RedovaLang.getLangIndex(this);
        spLanguage.setSelection(selectedLangIndex);
        spLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedLangIndex = position;
                if (langSpinnerReady) {
                    prefs.edit().putString(RedovaLang.KEY_LANG, RedovaLang.LANG_CODES[position]).apply();
                    applyLanguage();
                }
                langSpinnerReady = true;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        loadFromPrefs();
        applyLanguage();

        findViewById(R.id.btn_close).setOnClickListener(v -> finish());
        findViewById(R.id.nav_beranda).setOnClickListener(v -> finish());
        findViewById(R.id.nav_keluar).setOnClickListener(v -> finishAffinity());

        navPengaturan.setOnClickListener(v -> selectTab(0));
        navSuara.setOnClickListener(v -> selectTab(1));
        navTentang.setOnClickListener(v -> selectTab(2));

        swWidescreen.setOnClickListener(v -> {
            wideScreenEnabled = !wideScreenEnabled;
            updateSwitches();
        });
        swMusic.setOnClickListener(v -> {
            musicEnabled = !musicEnabled;
            updateSwitches();
        });
        swMic.setOnClickListener(v -> {
            micEnabled = !micEnabled;
            updateSwitches();
        });
        swGamepad.setOnClickListener(v -> {
            gamepadEnabled = !gamepadEnabled;
            updateSwitches();
        });
        swEmulator.setOnClickListener(v -> {
            emulatorEnabled = !emulatorEnabled;
            updateSwitches();
        });

        findViewById(R.id.btn_reset).setOnClickListener(v -> {
            wideScreenEnabled = true;
            musicEnabled = false;
            micEnabled = true;
            gamepadEnabled = true;
            emulatorEnabled = true;
            selectedResolutionIndex = 0;
            selectedLangIndex = 0;
            spResolution.setSelection(0);
            spLanguage.setSelection(0);
            updateSwitches();
            saveToPrefs();
            applyLanguage();
            Toast.makeText(this, RedovaLang.t(this, "toast_reset"), Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_save).setOnClickListener(v -> {
            saveToPrefs();
            Toast.makeText(this, RedovaLang.t(this, "toast_saved"), Toast.LENGTH_SHORT).show();
        });

        selectTab(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        RedovaUi.immersive(this);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            RedovaUi.immersive(this);
        }
    }

    private void selectTab(int tab) {
        panelPengaturan.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        panelSuara.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        panelTentang.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);

        navPengaturan.setBackgroundResource(tab == 0 ? R.drawable.rd_settings_nav_active : android.R.color.transparent);
        navSuara.setBackgroundResource(tab == 1 ? R.drawable.rd_settings_nav_active : android.R.color.transparent);
        navTentang.setBackgroundResource(tab == 2 ? R.drawable.rd_settings_nav_active : android.R.color.transparent);

        tvNavPengaturan.setTypeface(null, tab == 0 ? Typeface.BOLD : Typeface.NORMAL);
        tvNavSuara.setTypeface(null, tab == 1 ? Typeface.BOLD : Typeface.NORMAL);
        tvNavTentang.setTypeface(null, tab == 2 ? Typeface.BOLD : Typeface.NORMAL);

        tvNavPengaturan.setTextColor(tab == 0 ? Color.WHITE : 0xE6FFFFFF);
        tvNavSuara.setTextColor(tab == 1 ? Color.WHITE : 0xE6FFFFFF);
        tvNavTentang.setTextColor(tab == 2 ? Color.WHITE : 0xE6FFFFFF);
    }

    private void loadFromPrefs() {
        wideScreenEnabled = prefs.getBoolean("fullscreen", true);
        musicEnabled = prefs.getBoolean("game_music", false);
        micEnabled = prefs.getBoolean("voice_chat", true);
        gamepadEnabled = prefs.getBoolean("game_gamepad", true);
        emulatorEnabled = prefs.getBoolean("game_emulator", true);
        selectedResolutionIndex = Math.max(0, Math.min(RESOLUTIONS.length - 1, prefs.getInt("screen_resolution_idx", 0)));
        spResolution.setSelection(selectedResolutionIndex);
        updateSwitches();
    }

    private void saveToPrefs() {
        prefs.edit()
                .putBoolean("fullscreen", wideScreenEnabled)
                .putBoolean("game_music", musicEnabled)
                .putBoolean("voice_chat", micEnabled)
                .putBoolean("game_gamepad", gamepadEnabled)
                .putBoolean("game_emulator", emulatorEnabled)
                .putInt("screen_resolution_idx", selectedResolutionIndex)
                .putString("screen_resolution", RESOLUTIONS[selectedResolutionIndex])
                .putString(RedovaLang.KEY_LANG, RedovaLang.LANG_CODES[selectedLangIndex])
                .apply();
        Utils.saveSettings(this);
    }

    private void updateSwitches() {
        swWidescreen.setImageResource(wideScreenEnabled ? R.drawable.rd_purple_switch_on : R.drawable.rd_purple_switch_off);
        swMusic.setImageResource(musicEnabled ? R.drawable.rd_purple_switch_on : R.drawable.rd_purple_switch_off);
        swMic.setImageResource(micEnabled ? R.drawable.rd_purple_switch_on : R.drawable.rd_purple_switch_off);
        swGamepad.setImageResource(gamepadEnabled ? R.drawable.rd_purple_switch_on : R.drawable.rd_purple_switch_off);
        swEmulator.setImageResource(emulatorEnabled ? R.drawable.rd_purple_switch_on : R.drawable.rd_purple_switch_off);
    }

    private void applyLanguage() {
        String lang = RedovaLang.LANG_CODES[selectedLangIndex];
        tvNavBeranda.setText(RedovaLang.t(lang, "nav_home"));
        tvNavPengaturan.setText(RedovaLang.t(lang, "nav_settings"));
        tvNavSuara.setText(RedovaLang.t(lang, "nav_sound"));
        tvNavTentang.setText(RedovaLang.t(lang, "nav_about"));
        tvNavKeluar.setText(RedovaLang.t(lang, "nav_exit"));

        ((TextView) findViewById(R.id.tv_title_settings)).setText(RedovaLang.t(lang, "title_settings"));
        ((TextView) findViewById(R.id.tv_sec_display)).setText(RedovaLang.t(lang, "sec_display"));
        ((TextView) findViewById(R.id.tv_widescreen_title)).setText(RedovaLang.t(lang, "widescreen_title"));
        ((TextView) findViewById(R.id.tv_widescreen_sub)).setText(RedovaLang.t(lang, "widescreen_sub"));
        ((TextView) findViewById(R.id.tv_res_title)).setText(RedovaLang.t(lang, "res_title"));
        ((TextView) findViewById(R.id.tv_res_sub)).setText(RedovaLang.t(lang, "res_sub"));
        ((TextView) findViewById(R.id.tv_lang_title)).setText(RedovaLang.t(lang, "lang_title"));
        ((TextView) findViewById(R.id.tv_lang_sub)).setText(RedovaLang.t(lang, "lang_sub"));
        ((TextView) findViewById(R.id.tv_gamepad_title)).setText(RedovaLang.t(lang, "gamepad_title"));
        ((TextView) findViewById(R.id.tv_gamepad_sub)).setText(RedovaLang.t(lang, "gamepad_sub"));
        ((TextView) findViewById(R.id.tv_emulator_title)).setText(RedovaLang.t(lang, "emulator_title"));
        ((TextView) findViewById(R.id.tv_emulator_sub)).setText(RedovaLang.t(lang, "emulator_sub"));
        ((TextView) findViewById(R.id.tv_info_apply)).setText(RedovaLang.t(lang, "info_apply"));

        ((TextView) findViewById(R.id.tv_title_sound)).setText(RedovaLang.t(lang, "title_sound"));
        ((TextView) findViewById(R.id.tv_sub_sound)).setText(RedovaLang.t(lang, "sub_sound"));
        ((TextView) findViewById(R.id.tv_music_title)).setText(RedovaLang.t(lang, "music_title"));
        ((TextView) findViewById(R.id.tv_music_sub)).setText(RedovaLang.t(lang, "music_sub"));
        ((TextView) findViewById(R.id.tv_mic_title)).setText(RedovaLang.t(lang, "mic_title"));
        ((TextView) findViewById(R.id.tv_mic_sub)).setText(RedovaLang.t(lang, "mic_sub"));

        ((TextView) findViewById(R.id.tv_title_about)).setText(RedovaLang.t(lang, "title_about"));
        ((TextView) findViewById(R.id.tv_sub_about)).setText(RedovaLang.t(lang, "sub_about"));
        ((TextView) findViewById(R.id.tv_rules_title)).setText(RedovaLang.t(lang, "rules_title"));
        ((TextView) findViewById(R.id.tv_rule_1)).setText(RedovaLang.t(lang, "rule_1"));
        ((TextView) findViewById(R.id.tv_rule_2)).setText(RedovaLang.t(lang, "rule_2"));
        ((TextView) findViewById(R.id.tv_rule_3)).setText(RedovaLang.t(lang, "rule_3"));
        ((TextView) findViewById(R.id.tv_rule_4)).setText(RedovaLang.t(lang, "rule_4"));
        ((TextView) findViewById(R.id.tv_rule_5)).setText(RedovaLang.t(lang, "rule_5"));
        ((TextView) findViewById(R.id.tv_commit_title)).setText(RedovaLang.t(lang, "commit_title"));

        TextView tv = findViewById(R.id.tv_komitmen);
        String full = RedovaLang.t(lang, "commit_body");
        SpannableString ss = new SpannableString(full);
        int idx = full.indexOf("REDOVA ONLINE");
        if (idx >= 0) {
            ss.setSpan(new ForegroundColorSpan(0xFF8A3FFC), idx, idx + "REDOVA ONLINE".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new StyleSpan(Typeface.BOLD), idx, idx + "REDOVA ONLINE".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tv.setText(ss);

        ((TextView) findViewById(R.id.tv_btn_reset)).setText(RedovaLang.t(lang, "btn_reset"));
        ((TextView) findViewById(R.id.tv_btn_save)).setText(RedovaLang.t(lang, "btn_save"));
    }
}
