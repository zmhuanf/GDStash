/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.select;

import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import org.gdstash.db.SelectionCriteria;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.GDTabbedSearchDialog;
import org.gdstash.ui.select.ArmorClassPane;
import org.gdstash.ui.select.ArtifactRarityPane;
import org.gdstash.ui.select.ItemNamePane;
import org.gdstash.ui.select.ItemRarityPane;
import org.gdstash.ui.select.ItemSetPane;
import org.gdstash.ui.select.ItemTypePane;
import org.gdstash.ui.select.SlotSelectionPane;
import org.gdstash.ui.select.SoulboundPane;
import org.gdstash.ui.select.StatReqPane;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.util.GDMsgFormatter;

public class ItemFullSelectionPane
extends AdjustablePanel {
    private ItemTypePane pnlItemTypes;
    private SlotSelectionPane pnlSlot;
    private ItemSetPane pnlItemSet;
    private ItemNamePane pnlItemName;
    private ArmorClassPane pnlArmorClasses;
    private ItemRarityPane pnlItemRarity;
    private ArtifactRarityPane pnlArtifactRarity;
    private StatReqPane pnlStats;
    private SoulboundPane pnlSoulbound;
    private SelectionCriteria.SoulboundMode soulboundDefault;
    private boolean soulboundEnabled;
    private GDTabbedSearchDialog.Mode mode;

    public ItemFullSelectionPane(GDTabbedSearchDialog.Mode mode) {
        this(mode, SelectionCriteria.SoulboundMode.ALL, true);
    }

    public ItemFullSelectionPane(GDTabbedSearchDialog.Mode mode, SelectionCriteria.SoulboundMode soulboundDefault, boolean soulboundEnabled) {
        this.soulboundDefault = soulboundDefault;
        this.soulboundEnabled = soulboundEnabled;
        this.mode = mode;
        this.adjustUI();
        JPanel pnlLeft = this.buildLeftPanel();
        JPanel pnlCenter = this.buildCenterPanel();
        JPanel pnlRight = this.buildRightPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(false);
        layout.setAutoCreateContainerGaps(false);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(pnlLeft)).addGroup(layout.createParallelGroup().addComponent(pnlCenter)).addGroup(layout.createParallelGroup().addComponent(pnlRight));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(pnlLeft).addComponent(pnlCenter).addComponent(pnlRight));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, pnlLeft, pnlRight);
        layout.linkSize(1, pnlLeft, pnlCenter);
        layout.linkSize(1, pnlLeft, pnlRight);
    }

    @Override
    public void adjustUI() {
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntBorder = UIManager.getDefaults().getFont("TitledBorder.font");
        if (fntBorder == null) {
            fntBorder = fntLabel;
        }
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntBorder = fntBorder.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        Border lowered = BorderFactory.createEtchedBorder(1);
        Border raised = BorderFactory.createEtchedBorder(0);
        CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
        TitledBorder text = BorderFactory.createTitledBorder(compound, GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_ITEM_INFO"));
        text.setTitleFont(fntBorder);
        this.setBorder(text);
        if (this.pnlItemTypes == null) {
            this.pnlItemTypes = new ItemTypePane(this.mode);
        } else {
            this.pnlItemTypes.adjustUI();
        }
        if (this.pnlSlot == null) {
            this.pnlSlot = new SlotSelectionPane();
        } else {
            this.pnlSlot.adjustUI();
        }
        if (this.pnlItemSet == null) {
            this.pnlItemSet = new ItemSetPane();
        } else {
            this.pnlItemSet.adjustUI();
        }
        if (this.pnlItemName == null) {
            this.pnlItemName = new ItemNamePane();
        } else {
            this.pnlItemName.adjustUI();
        }
        if (this.pnlItemRarity == null) {
            this.pnlItemRarity = new ItemRarityPane(0);
        } else {
            this.pnlItemRarity.adjustUI();
        }
        if (this.pnlArtifactRarity == null) {
            this.pnlArtifactRarity = new ArtifactRarityPane(0);
        } else {
            this.pnlArtifactRarity.adjustUI();
        }
        if (this.pnlArmorClasses == null) {
            this.pnlArmorClasses = new ArmorClassPane(0);
        } else {
            this.pnlArmorClasses.adjustUI();
        }
        if (this.pnlStats == null) {
            this.pnlStats = new StatReqPane();
        } else {
            this.pnlStats.adjustUI();
        }
        if (this.pnlSoulbound == null) {
            this.pnlSoulbound = new SoulboundPane(0, this.soulboundDefault, this.soulboundEnabled);
        } else {
            this.pnlSoulbound.adjustUI();
        }
    }

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(false);
        layout.setAutoCreateContainerGaps(false);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlItemTypes));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlItemTypes));
        layout.setVerticalGroup(vGroup);
        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(false);
        layout.setAutoCreateContainerGaps(false);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlSlot));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlSlot));
        layout.setVerticalGroup(vGroup);
        return panel;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(false);
        layout.setAutoCreateContainerGaps(false);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlItemSet).addComponent(this.pnlItemName).addComponent(this.pnlItemRarity).addComponent(this.pnlArtifactRarity).addComponent(this.pnlArmorClasses).addComponent(this.pnlStats).addComponent(this.pnlSoulbound));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.pnlItemSet)).addGroup(layout.createParallelGroup().addComponent(this.pnlItemName)).addGroup(layout.createParallelGroup().addComponent(this.pnlItemRarity)).addGroup(layout.createParallelGroup().addComponent(this.pnlArtifactRarity)).addGroup(layout.createParallelGroup().addComponent(this.pnlArmorClasses)).addGroup(layout.createParallelGroup().addComponent(this.pnlStats)).addGroup(layout.createParallelGroup().addComponent(this.pnlSoulbound));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.pnlItemSet, this.pnlItemName);
        layout.linkSize(0, this.pnlItemSet, this.pnlItemRarity);
        layout.linkSize(0, this.pnlItemSet, this.pnlArtifactRarity);
        layout.linkSize(0, this.pnlItemSet, this.pnlArmorClasses);
        layout.linkSize(0, this.pnlItemSet, this.pnlStats);
        layout.linkSize(0, this.pnlItemSet, this.pnlSoulbound);
        layout.linkSize(1, this.pnlItemSet, this.pnlItemName);
        layout.linkSize(1, this.pnlItemSet, this.pnlItemRarity);
        layout.linkSize(1, this.pnlItemSet, this.pnlArtifactRarity);
        layout.linkSize(1, this.pnlItemSet, this.pnlArmorClasses);
        return panel;
    }

    public void updateConfig() {
        if (this.pnlItemSet != null) {
            this.pnlItemSet.updateItemSets();
        }
    }

    public void clear() {
        this.pnlItemTypes.clear();
        this.pnlSlot.clear();
        this.pnlItemSet.clear();
        this.pnlItemName.clear();
        this.pnlItemRarity.clear();
        this.pnlArtifactRarity.clear();
        this.pnlArmorClasses.clear();
        this.pnlStats.clear();
        this.pnlSoulbound.clear();
    }

    public void addCriteria(SelectionCriteria criteria) {
        this.pnlItemTypes.addCriteria(criteria);
        this.pnlSlot.addCriteria(criteria);
        this.pnlItemSet.addCriteria(criteria);
        this.pnlItemName.addCriteria(criteria);
        this.pnlItemRarity.addCriteria(criteria);
        this.pnlArtifactRarity.addCriteria(criteria);
        this.pnlArmorClasses.addCriteria(criteria);
        this.pnlStats.addCriteria(criteria);
        this.pnlSoulbound.addCriteria(criteria);
        criteria.selMode = SelectionCriteria.SelectionMode.ITEM;
    }
}

