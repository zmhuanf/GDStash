/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.item;

import java.util.List;
import org.gdstash.item.GDItem;

public interface GDItemContainer {
    public List<GDItem> getItemList();

    public List<GDItem> getRemovedItemList();

    public boolean addItem(GDItem var1);

    public boolean removeItem(GDItem var1);

    public boolean hasChanged();

    public int getContainerHeight();

    public int getContainerWidth();

    public int getContainerType();

    public void refresh();
}

