/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.character;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JCheckBox;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharShrineList;
import org.gdstash.character.GDCharUID;
import org.gdstash.db.DBShrine;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.util.GDAbstractShrinePane;
import org.gdstash.util.GDMsgFormatter;

public class GDCharShrineAct7Pane
extends GDAbstractShrinePane {
    private JCheckBox cbFrostveilHighlands;
    private JCheckBox cbFreyollValley;
    private JCheckBox cbUrakKunar;
    private JCheckBox cbDreadWastes;
    private JCheckBox cbScarstoneDepths;
    private JCheckBox cbAuroraPeaks;
    private JCheckBox cbTempleOfNerf;
    private int difficulty;
    private boolean changed;

    public GDCharShrineAct7Pane(int difficulty, int direction) {
        this.difficulty = difficulty;
        this.changed = false;
        this.adjustUI();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.cbFrostveilHighlands).addComponent(this.cbFreyollValley).addComponent(this.cbUrakKunar).addComponent(this.cbDreadWastes).addComponent(this.cbScarstoneDepths).addComponent(this.cbAuroraPeaks).addComponent(this.cbTempleOfNerf));
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.cbFrostveilHighlands)).addGroup(layout.createParallelGroup().addComponent(this.cbFreyollValley)).addGroup(layout.createParallelGroup().addComponent(this.cbUrakKunar)).addGroup(layout.createParallelGroup().addComponent(this.cbDreadWastes)).addGroup(layout.createParallelGroup().addComponent(this.cbScarstoneDepths)).addGroup(layout.createParallelGroup().addComponent(this.cbAuroraPeaks)).addGroup(layout.createParallelGroup().addComponent(this.cbTempleOfNerf));
        if (direction == 0) {
            layout.setHorizontalGroup(vGroup);
            layout.setVerticalGroup(hGroup);
        } else {
            layout.setHorizontalGroup(hGroup);
            layout.setVerticalGroup(vGroup);
        }
        layout.linkSize(0, this.cbFrostveilHighlands, this.cbFreyollValley);
        layout.linkSize(0, this.cbFrostveilHighlands, this.cbUrakKunar);
        layout.linkSize(0, this.cbFrostveilHighlands, this.cbDreadWastes);
        layout.linkSize(0, this.cbFrostveilHighlands, this.cbScarstoneDepths);
        layout.linkSize(0, this.cbFrostveilHighlands, this.cbAuroraPeaks);
        layout.linkSize(0, this.cbFrostveilHighlands, this.cbTempleOfNerf);
        layout.linkSize(1, this.cbFrostveilHighlands, this.cbFreyollValley);
        layout.linkSize(1, this.cbFrostveilHighlands, this.cbUrakKunar);
        layout.linkSize(1, this.cbFrostveilHighlands, this.cbDreadWastes);
        layout.linkSize(1, this.cbFrostveilHighlands, this.cbScarstoneDepths);
        layout.linkSize(1, this.cbFrostveilHighlands, this.cbAuroraPeaks);
        layout.linkSize(1, this.cbFrostveilHighlands, this.cbTempleOfNerf);
    }

    @Override
    public void adjustUI() {
        Font fntBorder;
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntCheck = UIManager.getDefaults().getFont("CheckBox.font");
        if (fntCheck == null) {
            fntCheck = fntLabel;
        }
        if ((fntBorder = UIManager.getDefaults().getFont("TitledBorder.font")) == null) {
            fntBorder = fntLabel;
        }
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntCheck = fntCheck.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntBorder = fntBorder.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        Border lowered = BorderFactory.createEtchedBorder(1);
        Border raised = BorderFactory.createEtchedBorder(0);
        CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
        TitledBorder text = BorderFactory.createTitledBorder(compound, GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_ACT7"));
        text.setTitleFont(fntBorder);
        this.setBorder(text);
        if (this.cbFrostveilHighlands == null) {
            this.cbFrostveilHighlands = new JCheckBox();
            this.cbFrostveilHighlands.setEnabled(false);
            this.cbFrostveilHighlands.addActionListener(new ChangeActionListener());
        }
        this.cbFrostveilHighlands.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_07_FROSTVEIL_HIGHLANDS"));
        this.cbFrostveilHighlands.setFont(fntCheck);
        if (this.cbFreyollValley == null) {
            this.cbFreyollValley = new JCheckBox();
            this.cbFreyollValley.addActionListener(new ChangeActionListener());
        }
        this.cbFreyollValley.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_07_FREYOLL_VALLEY"));
        this.cbFreyollValley.setFont(fntCheck);
        if (this.cbUrakKunar == null) {
            this.cbUrakKunar = new JCheckBox();
            this.cbUrakKunar.setEnabled(false);
            this.cbUrakKunar.addActionListener(new ChangeActionListener());
        }
        this.cbUrakKunar.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_07_RUINS_URAK_KUNAR"));
        this.cbUrakKunar.setFont(fntCheck);
        if (this.cbDreadWastes == null) {
            this.cbDreadWastes = new JCheckBox();
            this.cbDreadWastes.addActionListener(new ChangeActionListener());
        }
        this.cbDreadWastes.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_07_DREAD_WASTES"));
        this.cbDreadWastes.setFont(fntCheck);
        if (this.cbScarstoneDepths == null) {
            this.cbScarstoneDepths = new JCheckBox();
            this.cbScarstoneDepths.setEnabled(false);
            this.cbScarstoneDepths.addActionListener(new ChangeActionListener());
        }
        this.cbScarstoneDepths.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_07_SCARSTONE_DEPTHS"));
        this.cbScarstoneDepths.setFont(fntCheck);
        if (this.cbAuroraPeaks == null) {
            this.cbAuroraPeaks = new JCheckBox();
            this.cbAuroraPeaks.addActionListener(new ChangeActionListener());
        }
        this.cbAuroraPeaks.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_07_AURORA_PEAKS"));
        this.cbAuroraPeaks.setFont(fntCheck);
        if (this.cbTempleOfNerf == null) {
            this.cbTempleOfNerf = new JCheckBox();
            this.cbTempleOfNerf.addActionListener(new ChangeActionListener());
        }
        this.cbTempleOfNerf.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SHRINE_07_TEMPLE_NERF"));
        this.cbTempleOfNerf.setFont(fntCheck);
    }

    @Override
    public boolean hasChanged() {
        return this.changed;
    }

    @Override
    public void setChanged(boolean changed) {
        this.changed = changed;
    }

    public void setSelected(boolean selected) {
        this.cbFrostveilHighlands.setSelected(selected);
        this.cbFreyollValley.setSelected(selected);
        this.cbUrakKunar.setSelected(selected);
        this.cbDreadWastes.setSelected(selected);
        this.cbScarstoneDepths.setSelected(selected);
        this.cbAuroraPeaks.setSelected(selected);
        this.cbTempleOfNerf.setSelected(selected);
    }

    @Override
    public List<GDCharUID> getShrineList(boolean found) {
        LinkedList<GDCharUID> list = new LinkedList<GDCharUID>();
        if (this.cbFrostveilHighlands.isSelected() == found) {
            list.add(GDCharShrineList.UID_SHRINE_07_FROSTVEIL_HIGHLANDS);
        }
        if (this.cbFreyollValley.isSelected() == found) {
            list.add(GDCharShrineList.UID_SHRINE_07_FREYOLL_VALLEY);
        }
        if (this.cbUrakKunar.isSelected() == found) {
            list.add(GDCharShrineList.UID_SHRINE_07_RUINS_URAK_KUNAR);
        }
        if (this.cbDreadWastes.isSelected() == found) {
            list.add(GDCharShrineList.UID_SHRINE_07_DREAD_WASTES);
        }
        if (this.cbScarstoneDepths.isSelected() == found) {
            list.add(GDCharShrineList.UID_SHRINE_07_SCARSTONE_DEPTHS);
        }
        if (this.cbAuroraPeaks.isSelected() == found) {
            list.add(GDCharShrineList.UID_SHRINE_07_AURORA_PEAKS);
        }
        if (this.cbTempleOfNerf.isSelected() == found) {
            list.add(GDCharShrineList.UID_SHRINE_07_TEMPLE_NERF);
        }
        return list;
    }

    @Override
    public void setChar(GDChar gdc) {
        this.setSelected(false);
        this.changed = false;
        DBShrine.Info info = null;
        info = DBShrine.getShrineInfo("devotionshrineh01.dbr", this.difficulty);
        this.cbFrostveilHighlands.setEnabled(info.active);
        info = DBShrine.getShrineInfo("devotionshrineh02.dbr", this.difficulty);
        this.cbFreyollValley.setEnabled(info.active);
        info = DBShrine.getShrineInfo("devotionshrineh03.dbr", this.difficulty);
        this.cbUrakKunar.setEnabled(info.active);
        info = DBShrine.getShrineInfo("devotionshrineh04.dbr", this.difficulty);
        this.cbDreadWastes.setEnabled(info.active);
        info = DBShrine.getShrineInfo("devotionshrineh05.dbr", this.difficulty);
        this.cbScarstoneDepths.setEnabled(info.active);
        info = DBShrine.getShrineInfo("devotionshrineh06.dbr", this.difficulty);
        this.cbAuroraPeaks.setEnabled(info.active);
        info = DBShrine.getShrineInfo("devotionshrines05.dbr", this.difficulty);
        this.cbTempleOfNerf.setEnabled(info.active);
        if (gdc == null) {
            return;
        }
        List<GDCharUID> list = gdc.getRestoredShrinesList(this.difficulty);
        for (GDCharUID uid : list) {
            if (uid.equals(GDCharShrineList.UID_SHRINE_07_FROSTVEIL_HIGHLANDS)) {
                this.cbFrostveilHighlands.setSelected(true);
            }
            if (uid.equals(GDCharShrineList.UID_SHRINE_07_FREYOLL_VALLEY)) {
                this.cbFreyollValley.setSelected(true);
            }
            if (uid.equals(GDCharShrineList.UID_SHRINE_07_RUINS_URAK_KUNAR)) {
                this.cbUrakKunar.setSelected(true);
            }
            if (uid.equals(GDCharShrineList.UID_SHRINE_07_DREAD_WASTES)) {
                this.cbDreadWastes.setSelected(true);
            }
            if (uid.equals(GDCharShrineList.UID_SHRINE_07_SCARSTONE_DEPTHS)) {
                this.cbScarstoneDepths.setSelected(true);
            }
            if (uid.equals(GDCharShrineList.UID_SHRINE_07_AURORA_PEAKS)) {
                this.cbAuroraPeaks.setSelected(true);
            }
            if (!uid.equals(GDCharShrineList.UID_SHRINE_07_TEMPLE_NERF)) continue;
            this.cbTempleOfNerf.setSelected(true);
        }
    }

    private class ChangeActionListener
    implements ActionListener {
        private ChangeActionListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDCharShrineAct7Pane.this.changed = true;
        }
    }
}

