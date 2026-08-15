/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import org.gdstash.item.GDItem;
import org.gdstash.util.GDMsgFormatter;

public class GDReagentRow {
    public static final Class[] COLUMN_CLASSES = new Class[]{Icon.class, String.class, String.class, String.class};
    public static String[] columnNames = null;
    public GDItem item;
    public String baseName;
    public int origCount;
    public ImageIcon icon;
    public GDItem.LabelInfo name;
    public GDItem.LabelInfo level;
    public GDItem.LabelInfo count;

    public static void updateColumnNames() {
        if (columnNames == null) {
            columnNames = new String[4];
        }
        GDReagentRow.columnNames[0] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_PICTURE");
        GDReagentRow.columnNames[1] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_ITEM_NAME");
        GDReagentRow.columnNames[2] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_LEVEL");
        GDReagentRow.columnNames[3] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_COMPONENT_COUNT");
    }

    static {
        GDReagentRow.updateColumnNames();
    }
}

