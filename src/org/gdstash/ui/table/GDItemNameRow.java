/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import org.gdstash.item.GDItem;
import org.gdstash.util.GDMsgFormatter;

public class GDItemNameRow {
    public static final Class[] COLUMN_CLASSES = new Class[]{Icon.class, String.class, String.class};
    public static String[] columnNames = null;
    public GDItem item;
    public String baseName;
    public ImageIcon icon;
    public GDItem.LabelInfo name;
    public GDItem.LabelInfo level;

    public static void updateColumnNames() {
        if (columnNames == null) {
            columnNames = new String[3];
        }
        GDItemNameRow.columnNames[0] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_PICTURE");
        GDItemNameRow.columnNames[1] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_ITEM_NAME");
        GDItemNameRow.columnNames[2] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_LEVEL");
    }

    static {
        GDItemNameRow.updateColumnNames();
    }
}

