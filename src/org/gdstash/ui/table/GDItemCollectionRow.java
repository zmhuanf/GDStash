/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import org.gdstash.item.GDItem;
import org.gdstash.ui.table.GDItemInfo;
import org.gdstash.util.GDMsgFormatter;

public class GDItemCollectionRow {
    public static final Class[] COLUMN_CLASSES = new Class[]{Icon.class, String.class, String.class, Icon.class, Icon.class};
    public static String[] columnNames = null;
    public GDItemInfo item;
    public String baseName;
    public boolean softcore;
    public boolean hardcore;
    public ImageIcon icon;
    public GDItem.LabelInfo name;
    public GDItem.LabelInfo level;
    public ImageIcon scIcon;
    public ImageIcon hcIcon;

    public static void updateColumnNames() {
        if (columnNames == null) {
            columnNames = new String[5];
        }
        GDItemCollectionRow.columnNames[0] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_PICTURE");
        GDItemCollectionRow.columnNames[1] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_ITEM_NAME");
        GDItemCollectionRow.columnNames[2] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_LEVEL");
        GDItemCollectionRow.columnNames[3] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_SOFTCORE");
        GDItemCollectionRow.columnNames[4] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_HARDCORE");
    }

    static {
        GDItemCollectionRow.updateColumnNames();
    }
}

