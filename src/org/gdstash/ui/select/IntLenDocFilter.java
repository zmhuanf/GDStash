/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.select;

import java.awt.Toolkit;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class IntLenDocFilter
extends DocumentFilter {
    private int maxLen;

    public IntLenDocFilter(int len) {
        this.maxLen = len;
    }

    @Override
    public void insertString(DocumentFilter.FilterBypass fb, int offset, String string, AttributeSet attr) {
        if (this.accept(fb, offset, 0, string)) {
            try {
                super.insertString(fb, offset, string, attr);
            }
            catch (BadLocationException badLocationException) {
                // empty catch block
            }
        }
    }

    @Override
    public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs) {
        if (this.accept(fb, offset, length, text)) {
            try {
                super.replace(fb, offset, length, text, attrs);
            }
            catch (BadLocationException badLocationException) {
                // empty catch block
            }
        }
    }

    protected boolean accept(DocumentFilter.FilterBypass fb, int offset, int length, String str) {
        if (str == null) {
            return true;
        }
        int strLen = str.length();
        int textLen = fb.getDocument().getLength();
        boolean valid = false;
        if (strLen + textLen - length <= this.maxLen && strLen + offset <= this.maxLen && this.isNumeric(str)) {
            valid = true;
        }
        if (!valid) {
            Toolkit.getDefaultToolkit().beep();
        }
        return valid;
    }

    public boolean isNumeric(String str) {
        try {
            int x = Integer.parseInt(str);
            return true;
        }
        catch (NumberFormatException ex) {
            return false;
        }
    }
}

