/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.formula;

public class GDFormulaEntry {
    private static int READ_TRUE = 1;
    private String formula;
    private int read;

    public GDFormulaEntry(String formula) {
        this(formula, READ_TRUE);
    }

    public GDFormulaEntry(String formula, int read) {
        this.formula = formula;
        this.read = read;
    }

    public String getFormulaID() {
        return this.formula;
    }

    public int getFormulaRead() {
        return this.read;
    }
}

