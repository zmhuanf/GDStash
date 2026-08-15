/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.util;

import java.util.List;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharUID;
import org.gdstash.ui.util.AdjustablePanel;

public abstract class GDAbstractShrinePane
extends AdjustablePanel {
    @Override
    public abstract void adjustUI();

    public abstract List<GDCharUID> getShrineList(boolean var1);

    public abstract void setChar(GDChar var1);

    public abstract boolean hasChanged();

    public abstract void setChanged(boolean var1);
}

