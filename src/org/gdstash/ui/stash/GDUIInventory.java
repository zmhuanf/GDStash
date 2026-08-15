/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.stash;

import org.gdstash.item.GDItem;

public interface GDUIInventory {
    public GDItem getSelectedItem();

    public void setSelectedItem(GDItem var1);

    public void refresh();
}

