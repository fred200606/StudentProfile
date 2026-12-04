package com.example.profilelab;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String STATE_NAME = "name";
    private static final String STATE_EMAIL = "email";
    private static final String STATE_PROGRAM = "program";
    private static final String STATE_LEVEL = "level";
    private static final String STATE_JAVA = "java";
    private static final String STATE_KOTLIN = "kotlin";
    private static final String STATE_UI = "ui";
    private static final String STATE_NOTIFY = "notify";
    private static final String STATE_EXPERIENCE = "experience";
    private static final String STATE_SAVING = "saving";

    private ImageView imgAvatar;
    private EditText etName, etEmail;
    private Spinner spProgram;
    private RadioGroup rgLevel;
    private CheckBox cbJava, cbKotlin, cbUi;
    private SwitchCompat swNotify;
    private SeekBar sbExperience;
    private TextView tvSubtitle, tvExperienceValue, tvCompletion, tvStamp;
    private ProgressBar progressCompletion, progressSaving;
    private Button btnSave, btnClear, btnViewList;
    private boolean saving;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ProfileStore.init(this);
        UiUtils.applyInsets(findViewById(R.id.root));

        bindViews();
        setupProgramSpinner();
        setupListeners();
        tvExperienceValue.setText(getString(R.string.experience_value, 0));
        updateCompletion();

        // Fade in on first open only, not on every rotation
        if (savedInstanceState == null) {
            playAnim(imgAvatar, R.anim.fade_in);
            playAnim(findViewById(R.id.scrollForm), R.anim.fade_in);
        }
    }

    private void bindViews() {
        imgAvatar = findViewById(R.id.imgAvatar);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        spProgram = findViewById(R.id.spProgram);
        rgLevel = findViewById(R.id.rgLevel);
        cbJava = findViewById(R.id.cbJava);
        cbKotlin = findViewById(R.id.cbKotlin);
        cbUi = findViewById(R.id.cbUi);
        swNotify = findViewById(R.id.swNotify);
        sbExperience = findViewById(R.id.sbExperience);
        tvExperienceValue = findViewById(R.id.tvExperienceValue);
        tvCompletion = findViewById(R.id.tvCompletion);
        progressCompletion = findViewById(R.id.progressCompletion);
        progressSaving = findViewById(R.id.progressSaving);
        tvStamp = findViewById(R.id.tvStamp);
        btnSave = findViewById(R.id.btnSave);
        btnClear = findViewById(R.id.btnClear);
        btnViewList = findViewById(R.id.btnViewList);
    }

    /** Challenge 2: program dropdown. */
    private void setupProgramSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.programs, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProgram.setAdapter(adapter);
    }

    private void setupListeners() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                updateCompletion();
                updatePreview();
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        etName.addTextChangedListener(watcher);
        etEmail.addTextChangedListener(watcher);

        rgLevel.setOnCheckedChangeListener((group, checkedId) -> updateCompletion());

        CompoundButton.OnCheckedChangeListener interestListener =
                (button, isChecked) -> updateCompletion();
        cbJava.setOnCheckedChangeListener(interestListener);
        cbKotlin.setOnCheckedChangeListener(interestListener);
        cbUi.setOnCheckedChangeListener(interestListener);

        swNotify.setOnCheckedChangeListener((button, isChecked) ->
                swNotify.setText(isChecked
                        ? R.string.notifications_on : R.string.notifications_off));

        sbExperience.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvExperienceValue.setText(getString(R.string.experience_value, progress));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        imgAvatar.setOnClickListener(v -> spin(imgAvatar));

        btnSave.setOnClickListener(v -> saveProfile());
        btnClear.setOnClickListener(v -> clearForm());
        btnViewList.setOnClickListener(v -> openList());

        UiUtils.pressEffect(btnSave);
        UiUtils.pressEffect(btnClear);
        UiUtils.pressEffect(btnViewList);
    }

    /** Challenge 9: animate the move to the list screen. */
    @SuppressWarnings("deprecation")
    private void openList() {
        startActivity(new Intent(this, ProfileListActivity.class));
        overridePendingTransition(R.anim.fade_in, 0);
    }

    private void updatePreview() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            tvSubtitle.setText(R.string.subtitle_form);
        } else {
            tvSubtitle.setText(name);
        }
    }

    /** Each completed part of the form is worth 25%. */
    private void updateCompletion() {
        int score = 0;
        if (!etName.getText().toString().trim().isEmpty()) score += 25;
        if (Patterns.EMAIL_ADDRESS.matcher(etEmail.getText().toString().trim()).matches()) score += 25;
        if (rgLevel.getCheckedRadioButtonId() != -1) score += 25;
        if (cbJava.isChecked() || cbKotlin.isChecked() || cbUi.isChecked()) score += 25;

        progressCompletion.setProgress(score, true); // smooth, API 24+
        tvCompletion.setText(getString(R.string.completion_value, score));
    }

    private void saveProfile() {
        final String name = etName.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.error_name));
            etName.requestFocus();
            playAnim(etName, R.anim.shake);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_email));
            etEmail.requestFocus();
            playAnim(etEmail, R.anim.shake);
            return;
        }
        if (rgLevel.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, R.string.error_level, Toast.LENGTH_SHORT).show();
            playAnim(rgLevel, R.anim.shake);
            return;
        }

        List<String> chosen = new ArrayList<>();
        if (cbJava.isChecked()) chosen.add(cbJava.getText().toString());
        if (cbKotlin.isChecked()) chosen.add(cbKotlin.getText().toString());
        if (cbUi.isChecked()) chosen.add(cbUi.getText().toString());
        if (chosen.isEmpty()) {
            Toast.makeText(this, R.string.error_interest, Toast.LENGTH_SHORT).show();
            playAnim(cbJava, R.anim.shake);
            playAnim(cbKotlin, R.anim.shake);
            playAnim(cbUi, R.anim.shake);
            return;
        }

        RadioButton selected = findViewById(rgLevel.getCheckedRadioButtonId());
        final Profile profile = new Profile(name, email,
                spProgram.getSelectedItem().toString(),
                selected.getText().toString(),
                TextUtils.join(", ", chosen),
                swNotify.isChecked(),
                sbExperience.getProgress());

        setSaving(true); // simulate a slow operation
        handler.postDelayed(() -> {
            ProfileStore.add(profile);
            setSaving(false);
            clearForm();
            spin(imgAvatar);
            showStamp();
            Toast.makeText(this, R.string.toast_saved, Toast.LENGTH_SHORT).show();
        }, 1200);
    }

    private void setSaving(boolean isSaving) {
        saving = isSaving;
        if (isSaving) {
            progressSaving.setAlpha(0f);
            progressSaving.setVisibility(View.VISIBLE);
            progressSaving.animate().alpha(1f).setDuration(200).start();
        } else {
            progressSaving.setVisibility(View.GONE);
        }
        btnSave.setEnabled(!isSaving);
        btnClear.setEnabled(!isSaving);
        btnViewList.setEnabled(!isSaving);
    }

    private void showStamp() {
        tvStamp.setVisibility(View.VISIBLE);
        tvStamp.setAlpha(1f);
        tvStamp.setScaleX(2f);
        tvStamp.setScaleY(2f);
        tvStamp.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(500)
                .setInterpolator(new BounceInterpolator())
                .withEndAction(() -> handler.postDelayed(
                        () -> tvStamp.setVisibility(View.GONE), 600))
                .start();
    }

    private void clearForm() {
        etName.setText("");
        etEmail.setText("");
        etName.setError(null);
        etEmail.setError(null);
        spProgram.setSelection(0);
        rgLevel.clearCheck();
        cbJava.setChecked(false);
        cbKotlin.setChecked(false);
        cbUi.setChecked(false);
        swNotify.setChecked(false);
        sbExperience.setProgress(0);
        updateCompletion();
    }

    private void playAnim(View view, int animResId) {
        view.startAnimation(AnimationUtils.loadAnimation(this, animResId));
    }

    private void spin(View view) {
        view.animate()
                .rotationBy(360f)
                .setDuration(600)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    /** Challenge 4: keep the form through rotation. */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(STATE_NAME, etName.getText().toString());
        out.putString(STATE_EMAIL, etEmail.getText().toString());
        out.putInt(STATE_PROGRAM, spProgram.getSelectedItemPosition());
        out.putInt(STATE_LEVEL, rgLevel.getCheckedRadioButtonId());
        out.putBoolean(STATE_JAVA, cbJava.isChecked());
        out.putBoolean(STATE_KOTLIN, cbKotlin.isChecked());
        out.putBoolean(STATE_UI, cbUi.isChecked());
        out.putBoolean(STATE_NOTIFY, swNotify.isChecked());
        out.putInt(STATE_EXPERIENCE, sbExperience.getProgress());
        out.putBoolean(STATE_SAVING, saving);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle in) {
        super.onRestoreInstanceState(in);
        etName.setText(in.getString(STATE_NAME, ""));
        etEmail.setText(in.getString(STATE_EMAIL, ""));
        spProgram.setSelection(in.getInt(STATE_PROGRAM, 0));
        int level = in.getInt(STATE_LEVEL, -1);
        if (level != -1) rgLevel.check(level);
        cbJava.setChecked(in.getBoolean(STATE_JAVA));
        cbKotlin.setChecked(in.getBoolean(STATE_KOTLIN));
        cbUi.setChecked(in.getBoolean(STATE_UI));
        swNotify.setChecked(in.getBoolean(STATE_NOTIFY));
        sbExperience.setProgress(in.getInt(STATE_EXPERIENCE));
        updateCompletion();
        // A rotation during the save cancels the timer, so start it again
        if (in.getBoolean(STATE_SAVING)) saveProfile();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
