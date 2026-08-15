/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.font;

public class ComparisonResult {
    private boolean exactMatch;
    private int listIndex;

    public ComparisonResult(int listIndex, boolean exactMatch) {
        this.listIndex = listIndex;
        this.exactMatch = exactMatch;
    }

    public boolean isExactMatch() {
        return this.exactMatch;
    }

    public int getListIndex() {
        return this.listIndex;
    }
}

