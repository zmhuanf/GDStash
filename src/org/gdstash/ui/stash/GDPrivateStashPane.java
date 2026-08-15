/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.stash;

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
import org.gdstash.item.GDAbstractContainer;
import org.gdstash.item.GDItem;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.GDUITransfer;
import org.gdstash.ui.stash.GDContainerMapPane;
import org.gdstash.ui.stash.GDContainerPane;
import org.gdstash.ui.stash.GDUIContainer;
import org.gdstash.ui.stash.GDUIInventory;
import org.gdstash.util.GDImagePool;

public class GDPrivateStashPane
extends GDContainerMapPane
implements GDUIInventory {
    private GDStashFrame frame;
    private JTabbedPane tabPages;
    private GDContainerMapPane[] pnlPages;
    private int filledPages;
    private GDChar gdc;
    private GDItem selItem;
    private GDContainerMapPane selPage;
    private JPanel pnlMain;
    private GDUIInventory uiInventory;
    private GDUITransfer uiTransfer;
    private boolean blockEvents;

    public GDPrivateStashPane(GDChar gdc, GDStashFrame frame, GDUIInventory uiInventory, GDUITransfer uiTransfer) {
        super(uiInventory, uiTransfer, null);
        this.gdc = gdc;
        this.frame = frame;
        this.uiInventory = uiInventory;
        this.uiTransfer = uiTransfer;
        this.pnlPages = new GDContainerMapPane[8];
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
        if (this.pnlPages[0] == null) {
            this.pnlPages[0] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.pnlPages[1] == null) {
            this.pnlPages[1] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.pnlPages[2] == null) {
            this.pnlPages[2] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.pnlPages[3] == null) {
            this.pnlPages[3] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.pnlPages[4] == null) {
            this.pnlPages[4] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.pnlPages[5] == null) {
            this.pnlPages[5] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.pnlPages[6] == null) {
            this.pnlPages[6] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.pnlPages[7] == null) {
            this.pnlPages[7] = new GDContainerMapPane(this.uiInventory, this.uiTransfer, GDImagePool.getCharStashBG());
        }
        if (this.tabPages == null) {
            this.tabPages = new JTabbedPane();
            this.tabPages.setTabPlacement(2);
            this.tabPages.add("I", this.pnlPages[0]);
            this.tabPages.add("II", this.pnlPages[1]);
            this.tabPages.add("III", this.pnlPages[2]);
            this.tabPages.add("IV", this.pnlPages[3]);
            this.tabPages.add("V", this.pnlPages[4]);
            this.tabPages.add("VI", this.pnlPages[5]);
            this.tabPages.add("VII", this.pnlPages[6]);
            this.tabPages.add("VIII", this.pnlPages[7]);
        }
        this.tabPages.setFont(fntTabbed);
        this.tabPages.setMaximumSize(new Dimension(this.pnlPages[0].getPreferredWidth() + 80, this.pnlPages[0].getPreferredHeight()));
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

    public GDContainerMapPane getCurrentPage() {
        int index = this.tabPages.getSelectedIndex();
        return this.pnlPages[index];
    }

    public void layoutStash() {
        int i = 0;
        if (this.gdc != null) {
            for (GDAbstractContainer page : this.gdc.getStashPages()) {
                if (i >= this.pnlPages.length) break;
                GDContainerPane container = new GDContainerPane(3, 10, 34, this.frame, this, this.uiTransfer);
                container.setContainer(page);
                this.pnlPages[i].clearContainers();
                this.pnlPages[i].addContainer(container);
                this.tabPages.setEnabledAt(i, true);
                this.tabPages.setTitleAt(i, page.getPageName(i));
                ++i;
            }
        }
        while (i < this.pnlPages.length) {
            GDContainerPane container = new GDContainerPane(3, 10, 34, this.frame, this, this.uiTransfer);
            this.pnlPages[i].clearContainers();
            this.pnlPages[i].addContainer(container);
            this.tabPages.setEnabledAt(i, false);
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
        GDContainerMapPane page = this.getCurrentPage();
        boolean success = page.addItem(clone = this.selItem.clone(), action, x, y);
        if (success && (success = this.selPage.deleteItem(this.selItem, action, true))) {
            this.selItem = clone;
            this.selPage = page;
        }
    }

    @Override
    public void setBGImage(BufferedImage bgImage) {
        for (int i = 0; i < this.pnlPages.length; ++i) {
            this.pnlPages[i].setBGImage(bgImage);
        }
    }

    @Override
    public void clearContainers() {
        this.gdc = null;
        for (int i = 0; i < this.pnlPages.length; ++i) {
            this.pnlPages[i].clearContainers();
        }
        this.tabPages.removeAll();
        this.filledPages = 0;
        this.selPage = null;
        this.layoutContainers();
    }

    @Override
    public void addContainer(GDUIContainer container) {
        GDContainerPane pane = (GDContainerPane)container;
        this.pnlPages[this.filledPages].clearContainers();
        this.pnlPages[this.filledPages].addContainer(container);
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
        if (this.filledPages == 5) {
            s = "VI";
        }
        if (this.filledPages == 6) {
            s = "VII";
        }
        if (this.filledPages == 7) {
            s = "VIII";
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
            GDContainerMapPane page = this.pnlPages[i];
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
            GDContainerMapPane page = this.pnlPages[i];
            if (!page.hasChanged()) continue;
            hasChanged = true;
            break;
        }
        return hasChanged;
    }

    @Override
    public List<GDItem> getItemList(int action) {
        LinkedList<GDItem> listAll = new LinkedList<GDItem>();
        GDContainerMapPane page = this.getCurrentPage();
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
            this.selPage.layoutContainers();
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
        GDContainerMapPane page = this.getCurrentPage();
        return page.addItem(item, action, x, y);
    }
}

