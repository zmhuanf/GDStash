/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.table.DefaultTableModel;
import org.gdstash.file.DDSLoader;
import org.gdstash.item.GDItem;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.table.GDReagentRow;

public class GDReagentTableModel
extends DefaultTableModel {
    private List<GDItem> data;
    private GDReagentRow[] rows;
    private Comparator<GDReagentRow> comparator;
    private boolean inclFaction;

    public GDReagentTableModel(List<GDItem> data, boolean inclFaction) {
        this.data = data;
        this.inclFaction = inclFaction;
        this.comparator = null;
        this.adjustUI();
    }

    public void adjustUI() {
        GDReagentRow.updateColumnNames();
        this.setColumnIdentifiers(GDReagentRow.columnNames);
        this.setData(this.data);
    }

    public boolean hasChanged() {
        boolean changed = false;
        for (int i = 0; i < this.rows.length; ++i) {
            int count = Integer.getInteger(this.rows[i].count.text);
            if (count == this.rows[i].origCount) continue;
            changed = true;
            break;
        }
        return changed;
    }

    public List<GDItem> getData() {
        return this.data;
    }

    public void setData(List<GDItem> data) {
        this.data = data;
        this.rows = null;
        if (data == null) {
            return;
        }
        int size = data.size();
        this.rows = new GDReagentRow[size];
        GDItem.LabelInfo liEmpty = new GDItem.LabelInfo();
        liEmpty.text = "";
        int i = 0;
        GDItem.LabelInfo li = null;
        for (GDItem item : data) {
            this.rows[i] = new GDReagentRow();
            BufferedImage img = item.getFullImage();
            this.rows[i].item = item;
            this.rows[i].baseName = item.getBaseName();
            this.rows[i].origCount = item.getStackCount();
            if (img != null) {
                if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                    int w = img.getWidth() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
                    int h = img.getHeight() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
                    img = DDSLoader.getScaledImage(img, w, h);
                }
                this.rows[i].icon = new ImageIcon(img);
            }
            if ((li = item.getCompleteNameInfo(this.inclFaction, true)) == null) {
                li = liEmpty;
            }
            this.rows[i].name = li;
            li = item.getRequiredLevelInfo();
            if (li == null) {
                li = liEmpty;
            }
            this.rows[i].level = li;
            li = item.getStackCountInfo();
            if (li == null) {
                li = liEmpty;
            }
            this.rows[i].count = li;
            ++i;
        }
        if (this.comparator != null) {
            Arrays.sort(this.rows, this.comparator);
        }
        this.fireTableDataChanged();
    }

    public void updateRow(int row, GDItem item) {
        if (this.data == null) {
            return;
        }
        this.data.set(row, item);
        this.setData(this.data);
    }

    @Override
    public void removeRow(int row) {
        if (row < 0) {
            return;
        }
        GDItem item = this.rows[row].item;
        this.data.remove(item);
        this.setData(this.data);
    }

    @Override
    public int getRowCount() {
        if (this.rows == null) {
            return 0;
        }
        return this.rows.length;
    }

    @Override
    public int getColumnCount() {
        return GDReagentRow.columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return GDReagentRow.columnNames[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        if (this.rows == null) {
            return null;
        }
        if (row < 0) {
            return null;
        }
        if (row >= this.rows.length) {
            return null;
        }
        if (this.rows[row] == null) {
            return null;
        }
        if (column == 0) {
            return this.rows[row].icon;
        }
        if (column == 1) {
            return this.rows[row].name.text;
        }
        if (column == 2) {
            return this.rows[row].level.text;
        }
        if (column == 3) {
            return this.rows[row].count.text;
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return column == 3;
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        if (!this.isCellEditable(row, column)) {
            return;
        }
        if (this.rows == null) {
            return;
        }
        if (row < 0) {
            return;
        }
        if (row >= this.rows.length) {
            return;
        }
        if (this.rows[row] == null) {
            return;
        }
        if (column == 0) {
            this.rows[row].icon = (ImageIcon)value;
        }
        if (column == 1) {
            this.rows[row].name.text = (String)value;
        }
        if (column == 2) {
            this.rows[row].level.text = (String)value;
        }
        if (column == 3) {
            this.rows[row].count.text = (String)value;
        }
    }

    public Class getColumnClass(int column) {
        return GDReagentRow.COLUMN_CLASSES[column];
    }

    public String getCellText(int row, int column) {
        if (this.rows == null) {
            return "";
        }
        if (row < 0) {
            return "";
        }
        if (row >= this.rows.length) {
            return "";
        }
        if (this.rows[row] == null) {
            return "";
        }
        if (column == 1) {
            return this.rows[row].name.text;
        }
        if (column == 2) {
            return this.rows[row].level.text;
        }
        if (column == 3) {
            return this.rows[row].count.text;
        }
        return "";
    }

    public Color getCellTextColor(int row, int column) {
        if (this.rows == null) {
            return Color.BLACK;
        }
        if (row < 0) {
            return Color.BLACK;
        }
        if (row >= this.rows.length) {
            return Color.BLACK;
        }
        if (this.rows[row] == null) {
            return Color.BLACK;
        }
        if (column == 1) {
            return this.rows[row].name.foreground;
        }
        if (column == 2) {
            return this.rows[row].level.foreground;
        }
        if (column == 3) {
            return this.rows[row].count.foreground;
        }
        return Color.BLACK;
    }

    public Color getCellBackgroundColor(int row, int column) {
        if (this.rows == null) {
            return Color.WHITE;
        }
        if (row < 0) {
            return Color.WHITE;
        }
        if (row >= this.rows.length) {
            return Color.WHITE;
        }
        if (this.rows[row] == null) {
            return Color.WHITE;
        }
        if (column == 1) {
            return this.rows[row].name.background;
        }
        if (column == 2) {
            return this.rows[row].name.background;
        }
        if (column == 3) {
            return this.rows[row].count.background;
        }
        return Color.WHITE;
    }

    public GDItem getItem(int row) {
        if (this.rows == null) {
            return null;
        }
        if (row < 0) {
            return null;
        }
        if (row >= this.rows.length) {
            return null;
        }
        if (this.rows[row] == null) {
            return null;
        }
        return this.rows[row].item;
    }

    public void sort(Comparator<GDReagentRow> comp) {
        if (comp == null) {
            return;
        }
        this.comparator = comp;
        if (this.rows == null) {
            return;
        }
        Arrays.sort(this.rows, this.comparator);
    }
}

