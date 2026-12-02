package dev.utaa.cutlog.extension.editor;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import dev.utaa.cutlog.extension.pref.Feature;
import dev.utaa.cutlog.extension.pref.Prefs;
import dev.utaa.cutlog.extension.record.RecordDuration;

/**
 * 撮影画面のフラッシュの左に置く、撮影する長さのボタン。タップで選択肢を切り替え、長押しで秒数を入力する。
 * 公式と違う長さを選んでいる間は、ピンクの縁取りで目立たせる。
 */
@SuppressLint({"ViewConstructor", "AppCompatCustomView"})
public final class DurationButton extends TextView {
    private static final String TAG = "cutlog-duration-button";

    private DurationButton(Context context) {
        super(context);
        setGravity(Gravity.CENTER);
        setTextColor(Color.WHITE);
        setTypeface(Typeface.DEFAULT_BOLD);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        setIncludeFontPadding(false);
        setClickable(true);
        setOnClickListener(v -> next());
        setOnLongClickListener(v -> {
            if (!RecordDuration.isRecording()) {
                showDurationDialog();
            }
            return true;
        });
        refresh();
    }

    public static void attach(View cameraRoot) {
        Context context = cameraRoot.getContext();
        CameraChrome.place(cameraRoot, new DurationButton(context), TAG, -2f,
                () -> Prefs.isEnabled(context, Feature.RECORD_DURATION));
    }

    private void next() {
        if (RecordDuration.isRecording()) {
            return;
        }
        Prefs.setRecordSeconds(getContext(), Prefs.nextRecordSeconds(Prefs.recordSeconds(getContext())));
        refresh();
    }

    private void showDurationDialog() {
        EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setSelectAllOnFocus(true);
        input.setText(Integer.toString(Prefs.recordSeconds(getContext())));

        AlertDialog dialog = new AlertDialog.Builder(getContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("撮影する秒数")
                .setMessage("1秒以上の整数を入力してください")
                .setView(input)
                .setNegativeButton("キャンセル", null)
                .setPositiveButton("設定", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            final int seconds;
            try {
                seconds = Integer.parseInt(input.getText().toString().trim());
            } catch (NumberFormatException e) {
                input.setError("1以上の整数を入力してください");
                return;
            }
            if (!Prefs.isValidRecordSeconds(seconds)) {
                input.setError("1以上の整数を入力してください");
                return;
            }
            Prefs.setRecordSeconds(getContext(), seconds);
            refresh();
            dialog.dismiss();
        }));
        dialog.show();
        input.requestFocus();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    private void refresh() {
        int seconds = Prefs.recordSeconds(getContext());
        setText(seconds + "秒");
        setContentDescription("撮影する長さ " + seconds + "秒。タップで選択、長押しで入力");
        // 公式の長さではフラッシュと同じく背景なし。変えている間だけピンクの縁取りを付ける。
        if (seconds == Prefs.RECORD_SECONDS_CHOICES[0]) {
            setBackground(null);
        } else {
            android.graphics.drawable.GradientDrawable background = Ui.circle(Ui.SCRIM);
            background.setStroke(Ui.dp(getContext(), 2), Ui.ACCENT);
            setBackground(background);
        }
    }
}
