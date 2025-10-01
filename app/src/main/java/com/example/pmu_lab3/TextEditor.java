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

    public TextEditor(EditText editText) {
        this.editText = editText;
        this.currentStyle = new TextStyle();
    }

    public TextStyle getCurrentStyle() {
        return currentStyle;
    }

    public void applyStyleToSelection(int style, boolean addStyle) {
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
    }

    public void applyFontFamilyToSelection(String fontFamily) {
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
    }


    public void applySizeToSelection(float size) {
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
        }
    }

    public void updateCurrentStyleFromCursor() {
        int start = editText.getSelectionStart();
        int end = editText.getSelectionEnd();
        Editable text = editText.getText();
        if (start < 0 || end < 0 || text.length() == 0) return;

        boolean uniformStyle = true;
        boolean uniformFont = true;
        boolean uniformSize = true;

        int styleFlags = Typeface.NORMAL;
        String font = null;
        int size = -1;

        if (start != end) {
            for (int i = start; i < end; i++) {
                StyleSpan[] styleSpans = text.getSpans(i, i + 1, StyleSpan.class);
                TypefaceSpan[] fontSpans = text.getSpans(i, i + 1, TypefaceSpan.class);
                AbsoluteSizeSpan[] sizeSpans = text.getSpans(i, i + 1, AbsoluteSizeSpan.class);

                int thisStyle = styleSpans.length > 0 ? styleSpans[0].getStyle() : Typeface.NORMAL;
                String thisFont = fontSpans.length > 0 ? fontSpans[0].getFamily() : "sans-serif";
                int thisSize = sizeSpans.length > 0 ? sizeSpans[0].getSize() : 20;

                if (i == start) {
                    styleFlags = thisStyle;
                    font = thisFont;
                    size = thisSize;
                } else {
                    if (thisStyle != styleFlags) uniformStyle = false;
                    if (!thisFont.equals(font)) uniformFont = false;
                    if (thisSize != size) uniformSize = false;
                }
            }
        } else {
            StyleSpan[] styleSpans = text.getSpans(start, start, StyleSpan.class);
            TypefaceSpan[] fontSpans = text.getSpans(start, start, TypefaceSpan.class);
            AbsoluteSizeSpan[] sizeSpans = text.getSpans(start, start, AbsoluteSizeSpan.class);

            styleFlags = styleSpans.length > 0 ? styleSpans[0].getStyle() : Typeface.NORMAL;
            font = fontSpans.length > 0 ? fontSpans[0].getFamily() : "sans-serif";
            size = sizeSpans.length > 0 ? sizeSpans[0].getSize() : 20;
        }

        currentStyle.setStyle(styleFlags);
        currentStyle.setFontFamily(uniformFont ? font : null);
        currentStyle.setTextSize(uniformSize ? size : 0f);
    }
}
