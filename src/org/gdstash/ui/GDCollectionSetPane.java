/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import org.gdstash.ui.GDHelpActionListener;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.select.ItemSetSelectionPane;
import org.gdstash.ui.table.GDItemSetCollectionSorter;
import org.gdstash.ui.table.GDItemSetCollectionTableModel;
import org.gdstash.ui.table.GDItemSetInfo;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.util.GDImagePool;
import org.gdstash.util.GDMsgFormatter;

public class GDCollectionSetPane
extends AdjustablePanel {
    private GDStashFrame frame;
    private List<GDItemSetInfo> data;
    private GDItemSetCollectionTableModel model;
    private JTable table;
    private JButton btnSearch;
    private JButton btnClear;
    private JButton btnHelp;
    private ItemSetSelectionPane pnlSelect;

    public GDCollectionSetPane(GDStashFrame frame) {
        this.frame = frame;
        this.init();
    }

    @Override
    public void adjustUI() {
        Font fntTable;
        Font fntButton;
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntBorder = UIManager.getDefaults().getFont("TitledBorder.font");
        if (fntBorder == null) {
            fntBorder = fntLabel;
        }
        if ((fntButton = UIManager.getDefaults().getFont("Button.font")) == null) {
            fntButton = fntLabel;
        }
        if ((fntTable = UIManager.getDefaults().getFont("TableHeader.font")) == null) {
            fntTable = fntLabel;
        }
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntBorder = fntBorder.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntButton = fntButton.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntTable = fntTable.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        if (this.btnSearch == null) {
            this.btnSearch = new JButton();
            this.btnSearch.addActionListener(new SearchItemsListener());
        }
        this.btnSearch.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_SEARCH"));
        this.btnSearch.setIcon(GDImagePool.iconBtnSearch24);
        this.btnSearch.setFont(fntButton);
        GDStashFrame.setMnemonic(this.btnSearch, "MNC_SEARCH");
        if (this.btnClear == null) {
            this.btnClear = new JButton();
            this.btnClear.addActionListener(new ClearActionListener());
        }
        this.btnClear.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_CLEAR"));
        this.btnClear.setIcon(GDImagePool.iconItemDelete24);
        this.btnClear.setFont(fntButton);
        GDStashFrame.setMnemonic(this.btnClear, "MNC_CLEAR");
        if (this.btnHelp == null) {
            this.btnHelp = new JButton();
            this.btnHelp.addActionListener(new GDHelpActionListener("06_collection.html"));
        }
        this.btnHelp.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_HELP"));
        this.btnHelp.setIcon(GDImagePool.iconBtnQuestion24);
        this.btnHelp.setFont(fntButton);
        GDStashFrame.setMnemonic(this.btnHelp, "MNC_HELP");
        if (this.pnlSelect == null) {
            this.pnlSelect = new ItemSetSelectionPane();
        } else {
            this.pnlSelect.adjustUI();
        }
        if (this.table == null) {
            this.table = new JTable();
            GDItemSetCollectionSorter sorter = new GDItemSetCollectionSorter();
            this.table.setRowSorter(sorter);
            this.table.getTableHeader().addMouseListener(new SortListener());
            this.setItemSets(null);
        }
        this.table.getTableHeader().setFont(fntTable);
        this.table.setFont(fntLabel);
        int height = -1;
        if (this.data != null) {
            for (GDItemSetInfo info : this.data) {
                int h = info.getMaxImageHeight();
                if (h <= height) continue;
                height = h;
            }
        }
        if (height == -1) {
            height = 12;
        }
        height = height * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
        this.table.setRowHeight(height);
        GDItemSetCollectionTableModel model = (GDItemSetCollectionTableModel)this.table.getModel();
        model.adjustUI();
        this.updateTableColumns();
        Border lowered = BorderFactory.createEtchedBorder(1);
        Border raised = BorderFactory.createEtchedBorder(0);
        CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
        TitledBorder title = BorderFactory.createTitledBorder(compound, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_COLL_OVERVIEW"));
        title.setTitleFont(fntBorder);
    }

    private void init() {
        this.adjustUI();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel pnlMain = this.buildMainPanel();
        JScrollPane scroll = new JScrollPane(pnlMain);
        scroll.getVerticalScrollBar().setUnitIncrement(100);
        scroll.getVerticalScrollBar().putClientProperty("JScrollBar.fastWheelScrolling", true);
        scroll.setWheelScrollingEnabled(true);
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(scroll));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(scroll));
        layout.setVerticalGroup(vGroup);
    }

    private JPanel buildMainPanel() {
        BorderLayout layout = new BorderLayout();
        JPanel panel = new JPanel();
        JPanel pnlSearch = this.buildSearchPanel();
        JPanel pnlTable = this.buildTablePanel();
        panel.setLayout(layout);
        panel.add((Component)pnlSearch, "North");
        panel.add((Component)pnlTable, "Center");
        this.setItemSets(this.data);
        return panel;
    }

    private JPanel buildSearchPanel() {
        JPanel pnlButton = new JPanel();
        pnlButton.setLayout(new BorderLayout());
        pnlButton.add((Component)this.btnSearch, "Center");
        pnlButton.add((Component)this.btnClear, "West");
        pnlButton.add((Component)this.btnHelp, "East");
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add((Component)this.pnlSelect, "Center");
        panel.add((Component)pnlButton, "North");
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JScrollPane scrTable = new JScrollPane(this.table);
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(scrTable));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(scrTable));
        layout.setVerticalGroup(vGroup);
        return panel;
    }

    private void updateTableColumns() {
        this.table.getColumnModel().getColumn(0).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(1).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(2).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(3).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(4).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(5).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(6).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(7).setCellRenderer(new GDItemSetTableCellRenderer());
        this.table.getColumnModel().getColumn(8).setCellRenderer(new GDItemSetTableCellRenderer());
        int scale = 100;
        int size = 12;
        if (GDStashFrame.iniConfig != null) {
            scale = GDStashFrame.iniConfig.sectUI.graphicScale;
            size = GDStashFrame.iniConfig.sectUI.fontSize;
        }
        this.table.getColumnModel().getColumn(0).setPreferredWidth(42 * size);
        this.table.getColumnModel().getColumn(1).setPreferredWidth(12 * size);
        this.table.getColumnModel().getColumn(2).setPreferredWidth(12 * size);
        this.table.getColumnModel().getColumn(3).setPreferredWidth(100 * scale / 100);
        this.table.getColumnModel().getColumn(4).setPreferredWidth(100 * scale / 100);
        this.table.getColumnModel().getColumn(5).setPreferredWidth(100 * scale / 100);
        this.table.getColumnModel().getColumn(6).setPreferredWidth(100 * scale / 100);
        this.table.getColumnModel().getColumn(7).setPreferredWidth(100 * scale / 100);
        this.table.getColumnModel().getColumn(8).setPreferredWidth(100 * scale / 100);
    }

    public void setItemSets(List<GDItemSetInfo> list) {
        this.data = list;
        if (this.data != null) {
            Collections.sort(this.data);
        }
        int height = -1;
        if (this.data != null) {
            for (GDItemSetInfo info : this.data) {
                int h;
                if (info == null || (h = info.getMaxImageHeight()) <= height) continue;
                height = h;
            }
        }
        if (height == -1) {
            height = 12;
        }
        this.model = new GDItemSetCollectionTableModel(this.data);
        this.table.setModel(this.model);
        this.table.setSelectionMode(0);
        this.table.getSelectionModel().addListSelectionListener(this.table);
        GDItemSetCollectionSorter sorter = new GDItemSetCollectionSorter(this.model);
        this.table.setRowSorter(sorter);
        this.updateTableColumns();
        Rectangle rect = this.table.getVisibleRect();
        rect.setLocation(0, 0);
        this.table.scrollRectToVisible(rect);
        if (height != -1) {
            height = height * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            this.table.setRowHeight(height);
        }
    }

    private void search() {
        this.data = GDItemSetInfo.buildSetInfo();
        int minLevel = this.pnlSelect.getMinLevel();
        int maxLevel = this.pnlSelect.getMaxLevel();
        List<String> rarities = this.pnlSelect.getRarityList();
        if (minLevel != -1 || maxLevel != -1 || !rarities.isEmpty()) {
            LinkedList<GDItemSetInfo> filtered = new LinkedList<GDItemSetInfo>();
            for (GDItemSetInfo set : this.data) {
                int level = set.getItemSetLevel();
                String rarity = set.getItemSetRarity();
                boolean keep = true;
                if (minLevel != -1 && minLevel > level) {
                    keep = false;
                }
                if (maxLevel != -1 && maxLevel < level) {
                    keep = false;
                }
                boolean found = false;
                for (String selRarity : rarities) {
                    if (!rarity.equals(selRarity)) continue;
                    found = true;
                    break;
                }
                if (!found) {
                    keep = false;
                }
                if (!keep) continue;
                filtered.add(set);
            }
            this.data = filtered;
        }
        this.setItemSets(this.data);
    }

    private class SortListener
    extends MouseAdapter {
        private SortListener() {
        }

        @Override
        public void mouseClicked(MouseEvent ev) {
            int idx = GDCollectionSetPane.this.table.getColumnModel().getColumnIndexAtX(ev.getX());
            GDItemSetCollectionSorter sorter = (GDItemSetCollectionSorter)GDCollectionSetPane.this.table.getRowSorter();
            sorter.sort();
        }
    }

    private class ClearActionListener
    implements ActionListener {
        private ClearActionListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDCollectionSetPane.this.pnlSelect.clear();
        }
    }

    private class SearchItemsListener
    implements ActionListener {
        private SearchItemsListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDCollectionSetPane.this.setCursor(Cursor.getPredefinedCursor(3));
            GDCollectionSetPane.this.search();
            GDCollectionSetPane.this.setCursor(Cursor.getDefaultCursor());
        }
    }

    private static class GDItemSetTableCellRenderer
    extends DefaultTableCellRenderer {
        private GDItemSetTableCellRenderer() {
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            if (col <= 2) {
                JLabel label = (JLabel)super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                GDItemSetCollectionTableModel model = (GDItemSetCollectionTableModel)table.getModel();
                label.setForeground(model.getCellTextColor(row, col));
                label.setBackground(model.getCellBackgroundColor(row, col));
                return label;
            }
            if (col >= 3 && col <= 8) {
                JLabel label = (JLabel)super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                GDItemSetCollectionTableModel model = (GDItemSetCollectionTableModel)table.getModel();
                label.setIcon((Icon)value);
                label.setText(null);
                label.setHorizontalAlignment(0);
                label.setBackground(model.getCellBackgroundColor(row, col));
                return label;
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
        }
    }
}

