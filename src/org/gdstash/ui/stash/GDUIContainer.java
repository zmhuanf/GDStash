/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.stash;

import java.awt.AWTEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import org.gdstash.item.GDItem;
import org.gdstash.item.GDItemContainer;

public interface GDUIContainer {
    public void setContainer(GDItemContainer var1);

    public BufferedImage getBackgroundImage();

    public BufferedImage drawGraphics();

    public int getXOffset();

    public int getYOffset();

    public int getHeight();

    public int getWidth();

    public void dispatchEvent(AWTEvent var1);

    public boolean addItem(GDItem var1, int var2, int var3, int var4);

    public boolean deleteItem(GDItem var1, int var2, boolean var3);

    public boolean hasChanged();

    public List<GDItem> getItemList(int var1);

    public void refresh();

    public void updateConfig();
}

