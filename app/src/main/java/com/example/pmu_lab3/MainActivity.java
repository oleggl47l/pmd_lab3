package com.example.pmu_lab3;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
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

        // Изменение шрифта через RadioGroup
        fontGroup.setOnCheckedChangeListener((group, checkedId) -> {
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

        // Применяем текущий стиль к вновь введенному тексту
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

        mEdit.setCustomSelectionActionModeCallback(new android.view.ActionMode.Callback() {
            @Override
            public boolean onCreateActionMode(android.view.ActionMode mode, android.view.Menu menu) { return true; }

            @Override
            public boolean onPrepareActionMode(android.view.ActionMode mode, android.view.Menu menu) { return false; }

            @Override
            public boolean onActionItemClicked(android.view.ActionMode mode, android.view.MenuItem item) { return false; }

            @Override
            public void onDestroyActionMode(android.view.ActionMode mode) { }
        });

        // Отслеживаем изменения выделения
        mEdit.setOnSelectionChangedListener((selStart, selEnd) -> {
            textEditor.updateCurrentStyleFromCursor();
            updateUIFromStyle();
        });

        updateUIFromStyle();
    }

    // Применяем текущие настройки к вновь введенному тексту
    private void applyCurrentStyleToNewText(int start, int end) {
        TextStyle style = textEditor.getCurrentStyle();
        Editable text = mEdit.getText();

        // стиль
        if (style.isBold() || style.isItalic()) {
            int textStyle = Typeface.NORMAL;
            if (style.isBold()) textStyle |= Typeface.BOLD;
            if (style.isItalic()) textStyle |= Typeface.ITALIC;
            text.setSpan(new StyleSpan(textStyle), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // шрифт
        if (style.getFontFamily() != null) {
            text.setSpan(new TypefaceSpan(style.getFontFamily()), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // размер
        text.setSpan(new AbsoluteSizeSpan((int) style.getTextSize(), true), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }


    @SuppressLint("SetTextI18n")
    private void updateUIFromStyle() {
        TextStyle style = textEditor.getCurrentStyle();

        buttonB.setChecked(style.isBold());
        buttonI.setChecked(style.isItalic());

        if (style.getFontFamily() != null) {
            if ("sans-serif".equals(style.getFontFamily())) fontGroup.check(R.id.button_sans);
            else if ("serif".equals(style.getFontFamily())) fontGroup.check(R.id.button_serif);
            else if ("monospace".equals(style.getFontFamily())) fontGroup.check(R.id.button_mono);
        } else {
            fontGroup.clearCheck(); // неоднородный шрифт
        }

        if (style.getTextSize() > 0) tSize.setText(Integer.toString((int) style.getTextSize()));
        else tSize.setText("");
    }

    @Override
    public void onClick(android.view.View v) {
        int but = v.getId();
        if (but == R.id.button_b) {
            textEditor.applyStyleToSelection(Typeface.BOLD, buttonB.isChecked());
        } else if (but == R.id.button_i) {
            textEditor.applyStyleToSelection(Typeface.ITALIC, buttonI.isChecked());
        } else if (but == R.id.button_plus) {
            float newSize = textEditor.getCurrentStyle().getTextSize() + 2;
            if (newSize <= 72) {
                textEditor.applySizeToSelection(newSize);
                updateUIFromStyle();
            }
        } else if (but == R.id.button_minus) {
            float newSize = textEditor.getCurrentStyle().getTextSize() - 2;
            if (newSize >= 8) {
                textEditor.applySizeToSelection(newSize);
                updateUIFromStyle();
            }
        }
    }
}
