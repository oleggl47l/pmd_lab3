package com.example.pmu_lab3;

import android.text.Editable;
import android.text.Spannable;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.widget.EditText;
import android.graphics.Typeface;

public class TextEditor {
    private final EditText editText;
    private final TextStyle currentStyle;
    private boolean isApplyingChanges = false;

    public TextEditor(EditText editText) {
        this.editText = editText;
        this.currentStyle = new TextStyle();
    }

    public TextStyle getCurrentStyle() {
        return currentStyle;
    }

    public void applyStyleToSelection(int style, boolean addStyle) {
        if (isApplyingChanges) return;
        isApplyingChanges = true;

        try {
            int start = editText.getSelectionStart();
            int end = editText.getSelectionEnd();
            Editable text = editText.getText();

            if (start == end) {
                if (addStyle) currentStyle.setStyle(currentStyle.getStyle() | style);
                else currentStyle.setStyle(currentStyle.getStyle() & ~style);
            } else {
                if (addStyle) {
                    text.setSpan(new StyleSpan(style), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                } else {
                    StyleSpan[] spans = text.getSpans(start, end, StyleSpan.class);
                    for (StyleSpan span : spans) {
                        if (span.getStyle() == style) text.removeSpan(span);
                    }
                }
            }
        } finally {
            isApplyingChanges = false;
        }
    }

    public void applyFontFamilyToSelection(String fontFamily) {
        if (isApplyingChanges) return;
        isApplyingChanges = true;

        try {
            int start = editText.getSelectionStart();
            int end = editText.getSelectionEnd();
            Editable text = editText.getText();

            if (start == end) {
                currentStyle.setFontFamily(fontFamily);
            } else {
                TypefaceSpan[] spans = text.getSpans(start, end, TypefaceSpan.class);
                for (TypefaceSpan span : spans) {
                    int spanStart = text.getSpanStart(span);
                    int spanEnd = text.getSpanEnd(span);
                    text.removeSpan(span);

                    if (spanStart < start) text.setSpan(new TypefaceSpan(span.getFamily()), spanStart, start, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    if (spanEnd > end) text.setSpan(new TypefaceSpan(span.getFamily()), end, spanEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                text.setSpan(new TypefaceSpan(fontFamily), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            currentStyle.setFontFamily(fontFamily);
        } finally {
            isApplyingChanges = false;
        }
    }

    public void applySizeToSelection(float size) {
        if (isApplyingChanges) return;
        isApplyingChanges = true;

        try {
            int start = editText.getSelectionStart();
            int end = editText.getSelectionEnd();
            Editable text = editText.getText();

            if (start == end) {
                currentStyle.setTextSize(size);
            } else {
                AbsoluteSizeSpan[] spans = text.getSpans(start, end, AbsoluteSizeSpan.class);
                for (AbsoluteSizeSpan span : spans) {
                    int spanStart = text.getSpanStart(span);
                    int spanEnd = text.getSpanEnd(span);
                    text.removeSpan(span);
                    if (spanStart < start) text.setSpan(new AbsoluteSizeSpan(span.getSize(), true), spanStart, start, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    if (spanEnd > end) text.setSpan(new AbsoluteSizeSpan(span.getSize(), true), end, spanEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                text.setSpan(new AbsoluteSizeSpan((int) size, true), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                currentStyle.setTextSize(size);
            }
        } finally {
            isApplyingChanges = false;
        }
    }

    public void updateCurrentStyleFromCursor() {
        if (isApplyingChanges) return;

        int start = editText.getSelectionStart();
        int end = editText.getSelectionEnd();
        Editable text = editText.getText();
        if (start < 0 || end < 0 || text.length() == 0) {
            currentStyle.reset();
            return;
        }

        int cursorPos = start;

        StyleSpan[] styleSpans = text.getSpans(cursorPos, cursorPos, StyleSpan.class);
        TypefaceSpan[] fontSpans = text.getSpans(cursorPos, cursorPos, TypefaceSpan.class);
        AbsoluteSizeSpan[] sizeSpans = text.getSpans(cursorPos, cursorPos, AbsoluteSizeSpan.class);

        int styleFlags = Typeface.NORMAL;
        for (StyleSpan span : styleSpans) {
            if (text.getSpanStart(span) <= cursorPos && text.getSpanEnd(span) >= cursorPos) {
                styleFlags |= span.getStyle();
            }
        }

        String font = "sans-serif";
        for (TypefaceSpan span : fontSpans) {
            if (text.getSpanStart(span) <= cursorPos && text.getSpanEnd(span) >= cursorPos) {
                font = span.getFamily();
                break;
            }
        }

        float size = 20f;
        for (AbsoluteSizeSpan span : sizeSpans) {
            if (text.getSpanStart(span) <= cursorPos && text.getSpanEnd(span) >= cursorPos) {
                size = span.getSize();
                break;
            }
        }

        currentStyle.setStyle(styleFlags);
        currentStyle.setFontFamily(font);
        currentStyle.setTextSize(size);
    }
}