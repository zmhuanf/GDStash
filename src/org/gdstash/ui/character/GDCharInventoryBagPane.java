/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.character;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;
import javax.swing.GroupLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharInventorySack;
import org.gdstash.item.GDAbstractContainer;
import org.gdstash.item.GDItem;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.GDUITransfer;
import org.gdstash.ui.stash.GDContainerMapPane;
import org.gdstash.ui.stash.GDContainerPane;
import org.gdstash.ui.stash.GDUIContainer;
import org.gdstash.ui.stash.GDUIInventory;

public class GDCharInventoryBagPane
extends GDContainerMapPane
implements GDUIInventory {
    private GDStashFrame frame;
    private JTabbedPane tabPages;
    private GDContainerPane[] pnlPages;
    private int filledPages;
    private GDChar gdc;
    private GDItem selItem;
    private GDContainerPane selPage;
    private JPanel pnlMain;
    private GDUIInventory uiInventory;
    private GDUITransfer uiTransfer;
    private boolean blockEvents;

    public GDCharInventoryBagPane(GDStashFrame frame, GDUIInventory uiInventory, GDUITransfer uiTransfer) {
        super(uiInventory, uiTransfer, null);
        this.frame = frame;
        this.uiInventory = uiInventory;
        this.uiTransfer = uiTransfer;
        this.pnlPages = new GDContainerPane[5];
        this.filledPages = 0;
        this.selItem = null;
        this.selPage = null;
        this.blockEvents = false;
        this.adjustUI();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        this.pnlMain = this.buildMainPanel();
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(false);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlMain));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlMain));
        layout.setVerticalGroup(vGroup);
    }

    @Override
    public void adjustUI() {
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntTabbed = UIManager.getDefaults().getFont("TabbedPane.font");
        if (fntTabbed == null) {
            fntTabbed = fntLabel;
        }
        fntTabbed = fntTabbed.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        this.tabPages.setFont(fntTabbed);
        this.tabPages.setMaximumSize(new Dimension(this.pnlPages[0].getPreferredWidth() + 80, this.pnlPages[0].getPreferredHeight()));
        this.tabPages.setPreferredSize(new Dimension(this.pnlPages[0].getPreferredWidth() + 80, this.pnlPages[0].getPreferredHeight()));
    }

    private JPanel buildMainPanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel panel = new JPanel();
        this.layoutStash();
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(false);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.tabPages));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.tabPages));
        layout.setVerticalGroup(vGroup);
        return panel;
    }

    public GDContainerPane getCurrentPage() {
        int index = this.tabPages.getSelectedIndex();
        return this.pnlPages[index];
    }

    public void layoutStash() {
        int i = 0;
        if (this.gdc != null) {
            for (GDAbstractContainer gDAbstractContainer : this.gdc.getBags()) {
                ++i;
            }
        }
        while (i < this.pnlPages.length) {
            ++i;
        }
    }

    public void deleteSelectedItem(int action) {
        if (this.selItem == null) {
            return;
        }
        boolean success = this.selPage.deleteItem(this.selItem, action, true);
        if (success) {
            this.setSelectedItem(null);
        }
    }

    public void moveSelectedItem(int action, int x, int y) {
        GDItem clone;
        if (this.selItem == null) {
            return;
        }
        GDContainerPane page = this.getCurrentPage();
        boolean success = page.addItem(clone = this.selItem.clone(), action, x, y);
        if (success && (success = this.selPage.deleteItem(this.selItem, action, true))) {
            this.selItem = clone;
            this.selPage = page;
        }
    }

    @Override
    public void setBGImage(BufferedImage bgImage) {
    }

    @Override
    public void setChar(GDChar gdc) {
        this.gdc = gdc;
        this.clearContainers();
        if (gdc != null) {
            List<GDCharInventorySack> list = gdc.getBags();
            for (GDAbstractContainer gDAbstractContainer : list) {
            }
        }
    }

    @Override
    public void clearContainers() {
        this.gdc = null;
        for (int i = 0; i < this.pnlPages.length; ++i) {
            this.pnlPages[i].refresh();
        }
        this.tabPages.removeAll();
        this.filledPages = 0;
        this.selPage = null;
        this.layoutContainers();
    }

    @Override
    public void addContainer(GDUIContainer container) {
        GDContainerPane pane;
        this.pnlPages[this.filledPages] = pane = (GDContainerPane)container;
        String s = "";
        if (this.filledPages == 0) {
            s = "I";
        }
        if (this.filledPages == 1) {
            s = "II";
        }
        if (this.filledPages == 2) {
            s = "III";
        }
        if (this.filledPages == 3) {
            s = "IV";
        }
        if (this.filledPages == 4) {
            s = "V";
        }
        this.tabPages.add(s, this.pnlPages[this.filledPages]);
        ++this.filledPages;
        this.selPage = this.getCurrentPage();
        this.layoutContainers();
    }

    @Override
    public void layoutContainers() {
        this.repaint();
    }

    @Override
    public boolean deleteItem(GDItem item, int action, boolean update) {
        if (item == null) {
            return true;
        }
        if (this.pnlPages == null) {
            return false;
        }
        boolean deleted = false;
        for (int i = 0; i < this.pnlPages.length; ++i) {
            GDContainerPane page = this.pnlPages[i];
            if (page == null || !page.deleteItem(item, action, update)) continue;
            deleted = true;
            break;
        }
        if (update) {
            this.layoutContainers();
        }
        return deleted;
    }

    @Override
    public boolean hasChanged() {
        if (this.pnlPages == null) {
            return false;
        }
        boolean hasChanged = false;
        for (int i = 0; i < this.pnlPages.length; ++i) {
            GDContainerPane page = this.pnlPages[i];
            if (!page.hasChanged()) continue;
            hasChanged = true;
            break;
        }
        return hasChanged;
    }

    @Override
    public List<GDItem> getItemList(int action) {
        LinkedList<GDItem> listAll = new LinkedList<GDItem>();
        GDContainerPane page = this.getCurrentPage();
        if (page == null) {
            return listAll;
        }
        List<GDItem> list = page.getItemList(action);
        if (list != null) {
            listAll.addAll(list);
        }
        return listAll;
    }

    @Override
    public GDItem getSelectedItem() {
        return this.selItem;
    }

    @Override
    public void setSelectedItem(GDItem item) {
        this.selItem = item;
        if (item == null) {
            this.selPage = null;
        } else {
            this.selPage = this.getCurrentPage();
            this.selPage.layoutPage();
        }
        this.uiTransfer.setSelectedItem(item, 1);
    }

    @Override
    public void refresh() {
        if (this.pnlPages != null) {
            for (int i = 0; i < this.pnlPages.length; ++i) {
                this.pnlPages[i].refresh();
            }
        }
    }

    @Override
    public boolean addItem(GDItem item, int action, int x, int y) {
        if (item == null) {
            return false;
        }
        GDContainerPane page = this.getCurrentPage();
        return page.addItem(item, action, x, y);
    }
}

