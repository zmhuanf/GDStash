/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.stash;

import java.util.List;
import org.gdstash.character.GDChar;
import org.gdstash.item.GDItem;
import org.gdstash.ui.stash.GDUIContainer;

public interface GDUIMultiContainer {
    public void clearContainers();

    public void addContainer(GDUIContainer var1);

    public void layoutContainers();

    public boolean addItem(GDItem var1, int var2, int var3, int var4);

    public boolean deleteItem(GDItem var1, int var2, boolean var3);

    public boolean hasChanged();

    public List<GDItem> getItemList(int var1);

    public void refresh();

    public void setChar(GDChar var1);
}

