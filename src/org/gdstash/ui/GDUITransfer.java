/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.Frame;
import org.gdstash.item.GDItem;
import org.gdstash.ui.util.GDCharInfoList;
import org.gdstash.ui.util.GDStashInfoList;

public interface GDUITransfer {
    public static final int LOCATION_NONE = 0;
    public static final int LOCATION_STASH = 1;
    public static final int LOCATION_TABLE = 2;
    public static final int ACTION_STASH_MOVE_STASH = 1;
    public static final int ACTION_STASH_COPY_TABLE = 2;
    public static final int ACTION_STASH_MOVE_TABLE = 3;
    public static final int ACTION_TABLE_COPY_STASH = 4;
    public static final int ACTION_TABLE_DELETE = 5;
    public static final int ACTION_STASH_DELETE = 6;
    public static final int ACTION_PAGE_COPY_TABLE = 7;
    public static final int ACTION_PAGE_MOVE_TABLE = 8;
    public static final int ACTION_PAGE_DELETE = 9;

    public void setChar(GDCharInfoList.GDCharFileInfo var1);

    public void setStash(GDStashInfoList.GDStashFileInfo var1);

    public int getItemLocation();

    public GDItem getSelectedItem();

    public void setSelectedItem(GDItem var1, int var2);

    public void transferSelectedItem(int var1, int var2, int var3);

    public void checkSaveButton();

    public Frame getFrame();
}

