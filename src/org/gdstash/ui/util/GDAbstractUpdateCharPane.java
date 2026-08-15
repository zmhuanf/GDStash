/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.util;

import org.gdstash.character.GDChar;
import org.gdstash.ui.util.AdjustablePanel;

public abstract class GDAbstractUpdateCharPane
extends AdjustablePanel {
    @Override
    public abstract void adjustUI();

    public abstract void setChar(GDChar var1);

    public abstract void updateChar(GDChar var1);
}

