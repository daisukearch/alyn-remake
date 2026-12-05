package ro.alynsampmobile.launcher;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public final class CharacterDialog {
    public interface Callback {
        void onSaved();
    }

    private static final String[] COUNTRIES = {
            "Indonesia", "Malaysia", "Singapore", "Brunei", "Philippines", "Thailand", "Vietnam",
            "Cambodia", "Laos", "Myanmar", "Timor-Leste", "India", "Pakistan", "Bangladesh",
            "Japan", "South Korea", "China", "Hong Kong", "Taiwan", "Australia", "New Zealand",
            "United States", "Canada", "Mexico", "Brazil", "Argentina", "Chile", "Colombia",
            "United Kingdom", "Ireland", "France", "Germany", "Netherlands", "Spain", "Portugal",
            "Italy", "Poland", "Romania", "Turkey", "Russia", "Ukraine", "Saudi Arabia",
            "United Arab Emirates", "Egypt", "South Africa", "Nigeria", "Other"
    };

    private CharacterDialog() {
    }

    public static void show(final Activity activity, final Callback callback) {
        final SharedPreferences prefs = activity.getSharedPreferences(RedovaUi.PREFS, Context.MODE_PRIVATE);

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_character);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.55f);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        final TextView title = dialog.findViewById(R.id.char_title);
        final TextView labelName = dialog.findViewById(R.id.char_label_name);
        final TextView labelCountry = dialog.findViewById(R.id.char_label_country);
        final EditText name = dialog.findViewById(R.id.char_name);
        final TextView counter = dialog.findViewById(R.id.char_counter);
        final Spinner country = dialog.findViewById(R.id.char_country);
        final TextView btnSelect = dialog.findViewById(R.id.char_select);
        final TextView btnCancel = dialog.findViewById(R.id.char_cancel);

        title.setText(RedovaLang.t(activity, "char_title"));
        labelName.setText(RedovaLang.t(activity, "char_name"));
        name.setHint(RedovaLang.t(activity, "char_hint"));
        labelCountry.setText(RedovaLang.t(activity, "char_country"));
        btnSelect.setText(RedovaLang.t(activity, "char_confirm"));
        btnCancel.setText(RedovaLang.t(activity, "char_back"));

        name.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(20),
                (source, start, end, dest, dstart, dend) -> {
                    StringBuilder out = new StringBuilder();
                    for (int i = start; i < end; i++) {
                        char c = source.charAt(i);
                        if (Character.isLetterOrDigit(c) && c < 128 || "_[]$=@.()".indexOf(c) >= 0) {
                            out.append(c);
                        }
                    }
                    return out.length() == end - start ? null : out;
                }
        });
        name.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                counter.setText(s.length() + " / 20");
            }
        });

        String current = prefs.getString("nick_name", "");
        if (!current.isEmpty() && !current.equals("samp_player")) {
            name.setText(current);
            name.setSelection(name.getText().length());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, R.layout.rd_spinner_item, COUNTRIES);
        adapter.setDropDownViewResource(R.layout.rd_spinner_dropdown);
        country.setAdapter(adapter);
        country.setPopupBackgroundDrawable(new ColorDrawable(0xFF222325));
        String savedCountry = prefs.getString(RedovaUi.KEY_COUNTRY, "Indonesia");
        for (int i = 0; i < COUNTRIES.length; i++) {
            if (COUNTRIES[i].equals(savedCountry)) {
                country.setSelection(i);
                break;
            }
        }

        btnSelect.setOnClickListener(v -> {
            String value = name.getText().toString().trim();
            if (value.isEmpty()) {
                Toast.makeText(activity, RedovaLang.t(activity, "char_empty"), Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit()
                    .putString("nick_name", value)
                    .putString(RedovaUi.KEY_COUNTRY, String.valueOf(country.getSelectedItem()))
                    .putBoolean(RedovaUi.KEY_CHAR_DONE, true)
                    .apply();
            dialog.dismiss();
            if (callback != null) {
                callback.onSaved();
            }
        });
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        if (dialog.getWindow() != null) {
            RedovaUi.immersive(dialog.getWindow());
        }
    }
}
