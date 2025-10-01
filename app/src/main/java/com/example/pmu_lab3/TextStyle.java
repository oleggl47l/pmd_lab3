package com.example.pmu_lab3;

import android.graphics.Typeface;

public class TextStyle {
    private int style = Typeface.NORMAL;
    private String fontFamily = "sans-serif";
    private float textSize = 20f;
    private boolean isBold = false;
    private boolean isItalic = false;

    public TextStyle() {}

    public int getStyle() {
        return style;
    }

    public void setStyle(int style) {
        this.style = style;
        this.isBold = (style & Typeface.BOLD) != 0;
        this.isItalic = (style & Typeface.ITALIC) != 0;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }

    public float getTextSize() {
        return textSize;
    }

    public void setTextSize(float textSize) {
        this.textSize = textSize;
    }

    public boolean isBold() {
        return isBold;
    }

    public boolean isItalic() {
        return isItalic;
    }


    public void reset() {
        this.style = Typeface.NORMAL;
        this.fontFamily = "sans-serif";
        this.textSize = 20f;
        this.isBold = false;
        this.isItalic = false;
    }
}