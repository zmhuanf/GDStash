/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.util;

import javax.swing.JTabbedPane;
import org.gdstash.ui.util.AdjustableUI;

public abstract class AdjustableTabbedPane
extends JTabbedPane
implements AdjustableUI {
    @Override
    public abstract void adjustUI();
}

