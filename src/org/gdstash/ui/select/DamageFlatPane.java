/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.select;

import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JCheckBox;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import org.gdstash.db.SelectionCriteria;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.util.GDMsgFormatter;

public class DamageFlatPane
extends AdjustablePanel {
    private JCheckBox cbPoison;
    private JCheckBox cbAether;
    private JCheckBox cbChaos;
    private JCheckBox cbCold;
    private JCheckBox cbElemental;
    private JCheckBox cbFire;
    private JCheckBox cbLightning;
    private JCheckBox cbPhysical;
    private JCheckBox cbPierce;
    private JCheckBox cbLife;

    public DamageFlatPane() {
        this(1);
    }

    public DamageFlatPane(int direction) {
        this.adjustUI();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.cbPoison).addComponent(this.cbAether).addComponent(this.cbChaos).addComponent(this.cbCold).addComponent(this.cbElemental).addComponent(this.cbFire).addComponent(this.cbLightning).addComponent(this.cbPhysical).addComponent(this.cbPierce).addComponent(this.cbLife));
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.cbPoison)).addGroup(layout.createParallelGroup().addComponent(this.cbAether)).addGroup(layout.createParallelGroup().addComponent(this.cbChaos)).addGroup(layout.createParallelGroup().addComponent(this.cbCold)).addGroup(layout.createParallelGroup().addComponent(this.cbElemental)).addGroup(layout.createParallelGroup().addComponent(this.cbFire)).addGroup(layout.createParallelGroup().addComponent(this.cbLightning)).addGroup(layout.createParallelGroup().addComponent(this.cbPhysical)).addGroup(layout.createParallelGroup().addComponent(this.cbPierce)).addGroup(layout.createParallelGroup().addComponent(this.cbLife));
        if (direction == 0) {
            layout.setHorizontalGroup(vGroup);
            layout.setVerticalGroup(hGroup);
        } else {
            layout.setHorizontalGroup(hGroup);
            layout.setVerticalGroup(vGroup);
        }
        layout.linkSize(0, this.cbPoison, this.cbAether);
        layout.linkSize(0, this.cbPoison, this.cbChaos);
        layout.linkSize(0, this.cbPoison, this.cbCold);
        layout.linkSize(0, this.cbPoison, this.cbElemental);
        layout.linkSize(0, this.cbPoison, this.cbFire);
        layout.linkSize(0, this.cbPoison, this.cbLightning);
        layout.linkSize(0, this.cbPoison, this.cbPhysical);
        layout.linkSize(0, this.cbPoison, this.cbPierce);
        layout.linkSize(0, this.cbPoison, this.cbLife);
        layout.linkSize(1, this.cbPoison, this.cbAether);
        layout.linkSize(1, this.cbPoison, this.cbChaos);
        layout.linkSize(1, this.cbPoison, this.cbCold);
        layout.linkSize(1, this.cbPoison, this.cbElemental);
        layout.linkSize(1, this.cbPoison, this.cbFire);
        layout.linkSize(1, this.cbPoison, this.cbLightning);
        layout.linkSize(1, this.cbPoison, this.cbPhysical);
        layout.linkSize(1, this.cbPoison, this.cbPierce);
        layout.linkSize(1, this.cbPoison, this.cbLife);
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
        TitledBorder text = BorderFactory.createTitledBorder(compound, GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_DMG_FLAT"));
        text.setTitleFont(fntBorder);
        this.setBorder(text);
        if (this.cbPoison == null) {
            this.cbPoison = new JCheckBox();
        }
        this.cbPoison.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_ACID"));
        this.cbPoison.setFont(fntCheck);
        if (this.cbAether == null) {
            this.cbAether = new JCheckBox();
        }
        this.cbAether.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_AETHER"));
        this.cbAether.setFont(fntCheck);
        if (this.cbChaos == null) {
            this.cbChaos = new JCheckBox();
        }
        this.cbChaos.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_CHAOS"));
        this.cbChaos.setFont(fntCheck);
        if (this.cbCold == null) {
            this.cbCold = new JCheckBox();
        }
        this.cbCold.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_COLD"));
        this.cbCold.setFont(fntCheck);
        if (this.cbElemental == null) {
            this.cbElemental = new JCheckBox();
        }
        this.cbElemental.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_ELEMENTAL"));
        this.cbElemental.setFont(fntCheck);
        if (this.cbFire == null) {
            this.cbFire = new JCheckBox();
        }
        this.cbFire.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_FIRE"));
        this.cbFire.setFont(fntCheck);
        if (this.cbLightning == null) {
            this.cbLightning = new JCheckBox();
        }
        this.cbLightning.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_LIGHTNING"));
        this.cbLightning.setFont(fntCheck);
        if (this.cbPhysical == null) {
            this.cbPhysical = new JCheckBox();
        }
        this.cbPhysical.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_PHYSICAL"));
        this.cbPhysical.setFont(fntCheck);
        if (this.cbPierce == null) {
            this.cbPierce = new JCheckBox();
        }
        this.cbPierce.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_PIERCE"));
        this.cbPierce.setFont(fntCheck);
        if (this.cbLife == null) {
            this.cbLife = new JCheckBox();
        }
        this.cbLife.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "DMGTYPE_VITALITY"));
        this.cbLife.setFont(fntCheck);
    }

    public void clear() {
        this.cbPoison.setSelected(false);
        this.cbAether.setSelected(false);
        this.cbChaos.setSelected(false);
        this.cbCold.setSelected(false);
        this.cbElemental.setSelected(false);
        this.cbFire.setSelected(false);
        this.cbLightning.setSelected(false);
        this.cbPhysical.setSelected(false);
        this.cbPierce.setSelected(false);
        this.cbLife.setSelected(false);
    }

    public void addCriteria(SelectionCriteria criteria) {
        if (this.cbPoison.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 301);
        }
        if (this.cbAether.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 302);
        }
        if (this.cbChaos.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 303);
        }
        if (this.cbCold.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 304);
        }
        if (this.cbElemental.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 305);
        }
        if (this.cbFire.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 306);
        }
        if (this.cbLightning.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 308);
        }
        if (this.cbPhysical.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 309);
        }
        if (this.cbPierce.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 310);
        }
        if (this.cbLife.isSelected()) {
            SelectionCriteria.addStatInfos(criteria, 307);
        }
    }
}

