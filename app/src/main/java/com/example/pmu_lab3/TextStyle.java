package com.example.pmu_lab3;

import android.graphics.Typeface;

public class TextStyle {
    private int style = Typeface.NORMAL;
    private String fontFamily = "sans-serif";
    private float textSize = 20f;
    private boolean isBold = false;
    private boolean isItalic = false;

    public TextStyle() {}

    public TextStyle(TextStyle other) {
        this.style = other.style;
        this.fontFamily = other.fontFamily;
        this.textSize = other.textSize;
        this.isBold = other.isBold;
        this.isItalic = other.isItalic;
    }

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

    public void setBold(boolean bold) {
        this.isBold = bold;
        updateStyle();
    }

    public boolean isItalic() {
        return isItalic;
    }

    public void setItalic(boolean italic) {
        this.isItalic = italic;
        updateStyle();
    }

    private void updateStyle() {
        int newStyle = Typeface.NORMAL;
        if (isBold) newStyle |= Typeface.BOLD;
        if (isItalic) newStyle |= Typeface.ITALIC;
        this.style = newStyle;
    }

    public void reset() {
        this.style = Typeface.NORMAL;
        this.fontFamily = "sans-serif";
        this.textSize = 20f;
        this.isBold = false;
        this.isItalic = false;
    }
}