/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.table.TableCellEditor;
import org.gdstash.character.GDChar;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.ui.util.SearchableComboBox;

public class GDDevotionRow {
    public static final Class[] COLUMN_CLASSES = new Class[]{String.class, String.class};
    public static String[] columnNames = null;
    public GDChar.SkillInfo devotion;
    public int maxLevel;
    public TableCellEditor editor;

    public GDDevotionRow(GDChar.SkillInfo devotion, int maxLevel) {
        this.devotion = devotion;
        this.maxLevel = maxLevel;
        if (maxLevel > 0) {
            JComboBox<String> cbLevels = new SearchableComboBox<String>();
            for (int i = 1; i <= maxLevel; ++i) {
                cbLevels.addItem(Integer.toString(i));
            }
            this.editor = new DefaultCellEditor(cbLevels);
        }
    }

    public static void updateColumnNames() {
        if (columnNames == null) {
            columnNames = new String[2];
        }
        GDDevotionRow.columnNames[0] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_COL_DEVOTION");
        GDDevotionRow.columnNames[1] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_COL_LEVEL");
    }

    static {
        GDDevotionRow.updateColumnNames();
    }
}

