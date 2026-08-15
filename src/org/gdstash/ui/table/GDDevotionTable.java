/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import javax.swing.JTable;
import javax.swing.table.TableCellEditor;
import org.gdstash.ui.table.GDDevotionTableModel;

public class GDDevotionTable
extends JTable {
    @Override
    public TableCellEditor getCellEditor(int row, int col) {
        TableCellEditor editor = null;
        if (col == 1) {
            GDDevotionTableModel model = (GDDevotionTableModel)this.getModel();
            editor = model.getLevelEditor(row);
        }
        if (editor != null) {
            return editor;
        }
        return super.getCellEditor(row, col);
    }
}

