/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.util;

import javax.swing.JPanel;
import org.gdstash.ui.util.AdjustableUI;

public abstract class AdjustablePanel
extends JPanel
implements AdjustableUI {
    @Override
    public abstract void adjustUI();
}

