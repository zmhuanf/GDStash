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
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import org.gdstash.file.DDSLoader;
import org.gdstash.item.GDItem;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.table.GDItemCollectionRow;
import org.gdstash.ui.table.GDItemInfo;
import org.gdstash.ui.table.GDItemSetCollectionRow;
import org.gdstash.ui.table.GDItemSetInfo;

public class GDItemSetCollectionTableModel
extends DefaultTableModel {
    private List<GDItemSetInfo> data;
    private GDItemSetCollectionRow[] rowsAll;
    private GDItemSetCollectionRow[] rows;

    public GDItemSetCollectionTableModel(List<GDItemSetInfo> data) {
        this.data = data;
        this.adjustUI();
    }

    public void adjustUI() {
        GDItemCollectionRow.updateColumnNames();
        this.setColumnIdentifiers(GDItemCollectionRow.columnNames);
        this.setData(this.data);
    }

    public void setData(List<GDItemSetInfo> data) {
        this.data = data;
        this.rowsAll = null;
        this.rows = null;
        if (data == null) {
            return;
        }
        int size = data.size();
        this.rowsAll = new GDItemSetCollectionRow[size];
        this.rows = new GDItemSetCollectionRow[size];
        GDItem.LabelInfo liEmpty = new GDItem.LabelInfo();
        liEmpty.text = "";
        int i = 0;
        Object li = null;
        for (GDItemSetInfo set : data) {
            this.rowsAll[i] = new GDItemSetCollectionRow();
            this.rows[i] = this.rowsAll[i];
            this.rowsAll[i].set = set;
            this.rows[i].setName = set.getItemSetNameLabel();
            this.rows[i].setLevel = set.getItemSetLevelLabel();
            this.rows[i].setRarity = set.getItemSetRarityLabel();
            this.rows[i].level = set.getItemSetLevel();
            this.rows[i].rarity = set.getItemSetRarityInt();
            this.rowsAll[i].iconItem1 = null;
            this.rowsAll[i].scItem1 = -1;
            this.rowsAll[i].hcItem1 = -1;
            this.rowsAll[i].blueprint1 = false;
            this.rowsAll[i].iconItem2 = null;
            this.rowsAll[i].scItem2 = -1;
            this.rowsAll[i].hcItem2 = -1;
            this.rowsAll[i].blueprint2 = false;
            this.rowsAll[i].iconItem3 = null;
            this.rowsAll[i].scItem3 = -1;
            this.rowsAll[i].hcItem3 = -1;
            this.rowsAll[i].blueprint3 = false;
            this.rowsAll[i].iconItem4 = null;
            this.rowsAll[i].scItem4 = -1;
            this.rowsAll[i].hcItem4 = -1;
            this.rowsAll[i].blueprint4 = false;
            this.rowsAll[i].iconItem5 = null;
            this.rowsAll[i].scItem5 = -1;
            this.rowsAll[i].hcItem5 = -1;
            this.rowsAll[i].blueprint5 = false;
            this.rowsAll[i].iconItem6 = null;
            this.rowsAll[i].scItem6 = -1;
            this.rowsAll[i].hcItem6 = -1;
            this.rowsAll[i].blueprint6 = false;
            int count = 0;
            for (GDItemInfo info : set.getItemInfoList()) {
                BufferedImage img = info.getFullImage();
                if (img != null) {
                    if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                        int w = img.getWidth() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
                        int h = img.getHeight() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
                        img = DDSLoader.getScaledImage(img, w, h);
                    }
                    if (count == 0) {
                        this.rowsAll[i].iconItem1 = new ImageIcon(img);
                        this.rowsAll[i].scItem1 = info.scCount;
                        this.rowsAll[i].hcItem1 = info.hcCount;
                        boolean bl = this.rowsAll[i].blueprint1 = info.scBlueprint != null || info.hcBlueprint != null;
                    }
                    if (count == 1) {
                        this.rowsAll[i].iconItem2 = new ImageIcon(img);
                        this.rowsAll[i].scItem2 = info.scCount;
                        this.rowsAll[i].hcItem2 = info.hcCount;
                        boolean bl = this.rowsAll[i].blueprint2 = info.scBlueprint != null || info.hcBlueprint != null;
                    }
                    if (count == 2) {
                        this.rowsAll[i].iconItem3 = new ImageIcon(img);
                        this.rowsAll[i].scItem3 = info.scCount;
                        this.rowsAll[i].hcItem3 = info.hcCount;
                        boolean bl = this.rowsAll[i].blueprint3 = info.scBlueprint != null || info.hcBlueprint != null;
                    }
                    if (count == 3) {
                        this.rowsAll[i].iconItem4 = new ImageIcon(img);
                        this.rowsAll[i].scItem4 = info.scCount;
                        this.rowsAll[i].hcItem4 = info.hcCount;
                        boolean bl = this.rowsAll[i].blueprint4 = info.scBlueprint != null || info.hcBlueprint != null;
                    }
                    if (count == 4) {
                        this.rowsAll[i].iconItem5 = new ImageIcon(img);
                        this.rowsAll[i].scItem5 = info.scCount;
                        this.rowsAll[i].hcItem5 = info.hcCount;
                        boolean bl = this.rowsAll[i].blueprint5 = info.scBlueprint != null || info.hcBlueprint != null;
                    }
                    if (count == 5) {
                        this.rowsAll[i].iconItem6 = new ImageIcon(img);
                        this.rowsAll[i].scItem6 = info.scCount;
                        this.rowsAll[i].hcItem6 = info.hcCount;
                        this.rowsAll[i].blueprint6 = info.scBlueprint != null || info.hcBlueprint != null;
                    }
                }
                ++count;
            }
            ++i;
        }
        this.fireTableDataChanged();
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
        return GDItemSetCollectionRow.columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return GDItemSetCollectionRow.columnNames[column];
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
            return this.rows[row].setName.text;
        }
        if (column == 1) {
            return this.rows[row].setLevel.text;
        }
        if (column == 2) {
            return this.rows[row].setRarity.text;
        }
        if (column == 3) {
            return this.rows[row].iconItem1;
        }
        if (column == 4) {
            return this.rows[row].iconItem2;
        }
        if (column == 5) {
            return this.rows[row].iconItem3;
        }
        if (column == 6) {
            return this.rows[row].iconItem4;
        }
        if (column == 7) {
            return this.rows[row].iconItem5;
        }
        if (column == 8) {
            return this.rows[row].iconItem6;
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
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
            this.rows[row].setName.text = (String)value;
        }
        if (column == 1) {
            this.rows[row].setLevel.text = (String)value;
        }
        if (column == 2) {
            this.rows[row].setRarity.text = (String)value;
        }
        if (column == 3) {
            this.rows[row].iconItem1 = (ImageIcon)value;
        }
        if (column == 4) {
            this.rows[row].iconItem2 = (ImageIcon)value;
        }
        if (column == 5) {
            this.rows[row].iconItem3 = (ImageIcon)value;
        }
        if (column == 6) {
            this.rows[row].iconItem4 = (ImageIcon)value;
        }
        if (column == 7) {
            this.rows[row].iconItem5 = (ImageIcon)value;
        }
        if (column == 8) {
            this.rows[row].iconItem6 = (ImageIcon)value;
        }
    }

    public Class getColumnClass(int column) {
        return GDItemSetCollectionRow.COLUMN_CLASSES[column];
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
        if (column == 0) {
            return this.rows[row].setName.text;
        }
        if (column == 1) {
            return this.rows[row].setLevel.text;
        }
        if (column == 2) {
            return this.rows[row].setRarity.text;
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
        if (column == 0) {
            return this.rows[row].setName.foreground;
        }
        if (column == 1) {
            return this.rows[row].setLevel.foreground;
        }
        if (column == 2) {
            return this.rows[row].setRarity.foreground;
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
        if (column == 0) {
            return this.rows[row].setName.background;
        }
        if (column == 1) {
            return this.rows[row].setLevel.background;
        }
        if (column == 2) {
            return this.rows[row].setRarity.background;
        }
        if (column == 3) {
            if (this.rows[row].scItem1 > 0 || this.rows[row].hcItem1 > 0) {
                return GDItemInfo.COLOR_GREEN;
            }
            if (this.rows[row].scItem1 == -1) {
                return UIManager.getColor("Table.background");
            }
            if (this.rows[row].blueprint1) {
                return GDItemInfo.COLOR_YELLOW;
            }
            return GDItemInfo.COLOR_RED;
        }
        if (column == 4) {
            if (this.rows[row].scItem2 > 0 || this.rows[row].hcItem2 > 0) {
                return GDItemInfo.COLOR_GREEN;
            }
            if (this.rows[row].scItem2 == -1) {
                return UIManager.getColor("Table.background");
            }
            if (this.rows[row].blueprint2) {
                return GDItemInfo.COLOR_YELLOW;
            }
            return GDItemInfo.COLOR_RED;
        }
        if (column == 5) {
            if (this.rows[row].scItem3 > 0 || this.rows[row].hcItem3 > 0) {
                return GDItemInfo.COLOR_GREEN;
            }
            if (this.rows[row].scItem3 == -1) {
                return UIManager.getColor("Table.background");
            }
            if (this.rows[row].blueprint3) {
                return GDItemInfo.COLOR_YELLOW;
            }
            return GDItemInfo.COLOR_RED;
        }
        if (column == 6) {
            if (this.rows[row].scItem4 > 0 || this.rows[row].hcItem4 > 0) {
                return GDItemInfo.COLOR_GREEN;
            }
            if (this.rows[row].scItem4 == -1) {
                return UIManager.getColor("Table.background");
            }
            if (this.rows[row].blueprint4) {
                return GDItemInfo.COLOR_YELLOW;
            }
            return GDItemInfo.COLOR_RED;
        }
        if (column == 7) {
            if (this.rows[row].scItem5 > 0 || this.rows[row].hcItem5 > 0) {
                return GDItemInfo.COLOR_GREEN;
            }
            if (this.rows[row].scItem5 == -1) {
                return UIManager.getColor("Table.background");
            }
            if (this.rows[row].blueprint5) {
                return GDItemInfo.COLOR_YELLOW;
            }
            return GDItemInfo.COLOR_RED;
        }
        if (column == 8) {
            if (this.rows[row].scItem6 > 0 || this.rows[row].hcItem6 > 0) {
                return GDItemInfo.COLOR_GREEN;
            }
            if (this.rows[row].scItem6 == -1) {
                return UIManager.getColor("Table.background");
            }
            if (this.rows[row].blueprint6) {
                return GDItemInfo.COLOR_YELLOW;
            }
            return GDItemInfo.COLOR_RED;
        }
        return Color.WHITE;
    }

    public void sort(Comparator<GDItemSetCollectionRow> comp) {
        if (comp == null) {
            return;
        }
        if (this.rows == null) {
            return;
        }
        Arrays.sort(this.rows, comp);
    }
}

