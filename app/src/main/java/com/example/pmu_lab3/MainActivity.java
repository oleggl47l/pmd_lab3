package com.example.pmu_lab3;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.Editable;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.ToggleButton;

public class MainActivity extends AppCompatActivity implements android.view.View.OnClickListener {

    private TextEditor textEditor;
    private ObservableEditText mEdit;
    private TextView tSize;
    private RadioGroup fontGroup;
    private ToggleButton buttonB;
    private ToggleButton buttonI;
    private boolean isUpdatingUI = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mEdit = findViewById(R.id.edit_text);
        tSize = findViewById(R.id.size);
        fontGroup = findViewById(R.id.font_group);
        buttonB = findViewById(R.id.button_b);
        buttonI = findViewById(R.id.button_i);
        textEditor = new TextEditor(mEdit);

        Button buttonPlus = findViewById(R.id.button_plus);
        Button buttonMinus = findViewById(R.id.button_minus);

        buttonB.setOnClickListener(this);
        buttonI.setOnClickListener(this);
        buttonPlus.setOnClickListener(this);
        buttonMinus.setOnClickListener(this);

        fontGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (isUpdatingUI) return;

            String fontFamily;
            if (checkedId == R.id.button_sans) {
                fontFamily = "sans-serif";
            } else if (checkedId == R.id.button_serif) {
                fontFamily = "serif";
            } else if (checkedId == R.id.button_mono) {
                fontFamily = "monospace";
            } else {
                return;
            }
            textEditor.applyFontFamilyToSelection(fontFamily);
            updateUIFromStyle();
        });

        mEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void afterTextChanged(Editable s) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (count > 0 && before == 0) {
                    applyCurrentStyleToNewText(start, start + count);
                }
            }
        });

        mEdit.setOnSelectionChangedListener((selStart, selEnd) -> {
            textEditor.updateCurrentStyleFromCursor();
            updateUIFromStyle();
        });

        updateUIFromStyle();
    }

    private void applyCurrentStyleToNewText(int start, int end) {
        TextStyle style = textEditor.getCurrentStyle();
        Editable text = mEdit.getText();

        if (style.isBold() || style.isItalic()) {
            int textStyle = Typeface.NORMAL;
            if (style.isBold()) textStyle |= Typeface.BOLD;
            if (style.isItalic()) textStyle |= Typeface.ITALIC;
            text.setSpan(new StyleSpan(textStyle), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        if (style.getFontFamily() != null) {
            text.setSpan(new TypefaceSpan(style.getFontFamily()), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        text.setSpan(new AbsoluteSizeSpan((int) style.getTextSize(), true), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    @SuppressLint("SetTextI18n")
    private void updateUIFromStyle() {
        isUpdatingUI = true;

        try {
            TextStyle style = textEditor.getCurrentStyle();

            buttonB.setChecked(style.isBold());
            buttonI.setChecked(style.isItalic());

            if (style.getFontFamily() != null) {
                if ("sans-serif".equals(style.getFontFamily())) {
                    if (fontGroup.getCheckedRadioButtonId() != R.id.button_sans) {
                        fontGroup.check(R.id.button_sans);
                    }
                } else if ("serif".equals(style.getFontFamily())) {
                    if (fontGroup.getCheckedRadioButtonId() != R.id.button_serif) {
                        fontGroup.check(R.id.button_serif);
                    }
                } else if ("monospace".equals(style.getFontFamily())) {
                    if (fontGroup.getCheckedRadioButtonId() != R.id.button_mono) {
                        fontGroup.check(R.id.button_mono);
                    }
                }
            }

            tSize.setText(Integer.toString((int) style.getTextSize()));
        } finally {
            isUpdatingUI = false;
        }
    }

    @Override
    public void onClick(android.view.View v) {
        int but = v.getId();
        if (but == R.id.button_b) {
            textEditor.applyStyleToSelection(Typeface.BOLD, buttonB.isChecked());
        } else if (but == R.id.button_i) {
            textEditor.applyStyleToSelection(Typeface.ITALIC, buttonI.isChecked());
        } else if (but == R.id.button_plus) {
            float currentSize = textEditor.getCurrentStyle().getTextSize();
            float newSize = currentSize + 2;
            if (newSize <= 72) {
                textEditor.applySizeToSelection(newSize);
                updateUIFromStyle();
            }
        } else if (but == R.id.button_minus) {
            float currentSize = textEditor.getCurrentStyle().getTextSize();
            float newSize = currentSize - 2;
            if (newSize >= 8) {
                textEditor.applySizeToSelection(newSize);
                updateUIFromStyle();
            }
        }
    }
}