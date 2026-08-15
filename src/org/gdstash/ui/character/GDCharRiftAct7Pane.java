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
import org.gdstash.character.GDCharTeleportList;
import org.gdstash.character.GDCharUID;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.util.GDAbstractRiftPane;
import org.gdstash.util.GDMsgFormatter;

public class GDCharRiftAct7Pane
extends GDAbstractRiftPane {
    private JCheckBox cbKurnBonfire;
    private JCheckBox cbFrostveilHighlands;
    private JCheckBox cbIceboundPassage;
    private JCheckBox cbFreyollValley;
    private JCheckBox cbKurnhold;
    private JCheckBox cbVuldurRiver;
    private JCheckBox cbGuardiansSorrow;
    private JCheckBox cbGKruuSulCrags;
    private JCheckBox cbUlosSprings;
    private JCheckBox cbUrakKunar;
    private JCheckBox cbDreadWastes;
    private JCheckBox cbBlackCitadel;
    private JCheckBox cbGlacialGrotto;
    private JCheckBox cbGlaciersEdge;
    private JCheckBox cbPilgrimsRest;
    private JCheckBox cbAuroraPeaks;
    private JCheckBox cbBitterWindPass;
    private JCheckBox cbAuroraPinnacle;
    private JCheckBox cbRoofOfTheWorld;
    private int difficulty;
    private boolean changed;

    public GDCharRiftAct7Pane(int difficulty, int direction) {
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
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.cbKurnBonfire).addComponent(this.cbFrostveilHighlands).addComponent(this.cbIceboundPassage).addComponent(this.cbFreyollValley).addComponent(this.cbKurnhold).addComponent(this.cbVuldurRiver).addComponent(this.cbGuardiansSorrow).addComponent(this.cbGKruuSulCrags).addComponent(this.cbUlosSprings).addComponent(this.cbUrakKunar).addComponent(this.cbDreadWastes).addComponent(this.cbBlackCitadel).addComponent(this.cbGlacialGrotto).addComponent(this.cbGlaciersEdge).addComponent(this.cbPilgrimsRest).addComponent(this.cbAuroraPeaks).addComponent(this.cbBitterWindPass).addComponent(this.cbAuroraPinnacle).addComponent(this.cbRoofOfTheWorld));
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.cbKurnBonfire)).addGroup(layout.createParallelGroup().addComponent(this.cbFrostveilHighlands)).addGroup(layout.createParallelGroup().addComponent(this.cbIceboundPassage)).addGroup(layout.createParallelGroup().addComponent(this.cbFreyollValley)).addGroup(layout.createParallelGroup().addComponent(this.cbKurnhold)).addGroup(layout.createParallelGroup().addComponent(this.cbVuldurRiver)).addGroup(layout.createParallelGroup().addComponent(this.cbGuardiansSorrow)).addGroup(layout.createParallelGroup().addComponent(this.cbGKruuSulCrags)).addGroup(layout.createParallelGroup().addComponent(this.cbUlosSprings)).addGroup(layout.createParallelGroup().addComponent(this.cbUrakKunar)).addGroup(layout.createParallelGroup().addComponent(this.cbDreadWastes)).addGroup(layout.createParallelGroup().addComponent(this.cbBlackCitadel)).addGroup(layout.createParallelGroup().addComponent(this.cbGlacialGrotto)).addGroup(layout.createParallelGroup().addComponent(this.cbGlaciersEdge)).addGroup(layout.createParallelGroup().addComponent(this.cbPilgrimsRest)).addGroup(layout.createParallelGroup().addComponent(this.cbAuroraPeaks)).addGroup(layout.createParallelGroup().addComponent(this.cbBitterWindPass)).addGroup(layout.createParallelGroup().addComponent(this.cbAuroraPinnacle)).addGroup(layout.createParallelGroup().addComponent(this.cbRoofOfTheWorld));
        if (direction == 0) {
            layout.setHorizontalGroup(vGroup);
            layout.setVerticalGroup(hGroup);
        } else {
            layout.setHorizontalGroup(hGroup);
            layout.setVerticalGroup(vGroup);
        }
        layout.linkSize(0, this.cbKurnBonfire, this.cbFrostveilHighlands);
        layout.linkSize(0, this.cbKurnBonfire, this.cbIceboundPassage);
        layout.linkSize(0, this.cbKurnBonfire, this.cbFreyollValley);
        layout.linkSize(0, this.cbKurnBonfire, this.cbKurnhold);
        layout.linkSize(0, this.cbKurnBonfire, this.cbVuldurRiver);
        layout.linkSize(0, this.cbKurnBonfire, this.cbGuardiansSorrow);
        layout.linkSize(0, this.cbKurnBonfire, this.cbGKruuSulCrags);
        layout.linkSize(0, this.cbKurnBonfire, this.cbUlosSprings);
        layout.linkSize(0, this.cbKurnBonfire, this.cbUrakKunar);
        layout.linkSize(0, this.cbKurnBonfire, this.cbDreadWastes);
        layout.linkSize(0, this.cbKurnBonfire, this.cbBlackCitadel);
        layout.linkSize(0, this.cbKurnBonfire, this.cbGlacialGrotto);
        layout.linkSize(0, this.cbKurnBonfire, this.cbGlaciersEdge);
        layout.linkSize(0, this.cbKurnBonfire, this.cbPilgrimsRest);
        layout.linkSize(0, this.cbKurnBonfire, this.cbAuroraPeaks);
        layout.linkSize(0, this.cbKurnBonfire, this.cbBitterWindPass);
        layout.linkSize(0, this.cbKurnBonfire, this.cbAuroraPinnacle);
        layout.linkSize(0, this.cbKurnBonfire, this.cbRoofOfTheWorld);
        layout.linkSize(1, this.cbKurnBonfire, this.cbFrostveilHighlands);
        layout.linkSize(1, this.cbKurnBonfire, this.cbIceboundPassage);
        layout.linkSize(1, this.cbKurnBonfire, this.cbFreyollValley);
        layout.linkSize(1, this.cbKurnBonfire, this.cbKurnhold);
        layout.linkSize(1, this.cbKurnBonfire, this.cbVuldurRiver);
        layout.linkSize(1, this.cbKurnBonfire, this.cbGuardiansSorrow);
        layout.linkSize(1, this.cbKurnBonfire, this.cbGKruuSulCrags);
        layout.linkSize(1, this.cbKurnBonfire, this.cbUlosSprings);
        layout.linkSize(1, this.cbKurnBonfire, this.cbUrakKunar);
        layout.linkSize(1, this.cbKurnBonfire, this.cbDreadWastes);
        layout.linkSize(1, this.cbKurnBonfire, this.cbBlackCitadel);
        layout.linkSize(1, this.cbKurnBonfire, this.cbGlacialGrotto);
        layout.linkSize(1, this.cbKurnBonfire, this.cbGlaciersEdge);
        layout.linkSize(1, this.cbKurnBonfire, this.cbPilgrimsRest);
        layout.linkSize(1, this.cbKurnBonfire, this.cbAuroraPeaks);
        layout.linkSize(1, this.cbKurnBonfire, this.cbBitterWindPass);
        layout.linkSize(1, this.cbKurnBonfire, this.cbAuroraPinnacle);
        layout.linkSize(1, this.cbKurnBonfire, this.cbRoofOfTheWorld);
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
        TitledBorder text = BorderFactory.createTitledBorder(compound, GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_ACT7"));
        text.setTitleFont(fntBorder);
        this.setBorder(text);
        if (this.cbKurnBonfire == null) {
            this.cbKurnBonfire = new JCheckBox();
            this.cbKurnBonfire.addActionListener(new ChangeActionListener());
        }
        this.cbKurnBonfire.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_KURN_BONFIRE"));
        this.cbKurnBonfire.setFont(fntCheck);
        if (this.cbFrostveilHighlands == null) {
            this.cbFrostveilHighlands = new JCheckBox();
            this.cbFrostveilHighlands.addActionListener(new ChangeActionListener());
        }
        this.cbFrostveilHighlands.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_FROSTRVEIL_HIGHLANDS"));
        this.cbFrostveilHighlands.setFont(fntCheck);
        if (this.cbIceboundPassage == null) {
            this.cbIceboundPassage = new JCheckBox();
            this.cbIceboundPassage.addActionListener(new ChangeActionListener());
        }
        this.cbIceboundPassage.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_ICEBOUND_PASSAGE"));
        this.cbIceboundPassage.setFont(fntCheck);
        if (this.cbFreyollValley == null) {
            this.cbFreyollValley = new JCheckBox();
            this.cbFreyollValley.addActionListener(new ChangeActionListener());
        }
        this.cbFreyollValley.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_FREY0LL_VALLEY"));
        this.cbFreyollValley.setFont(fntCheck);
        if (this.cbKurnhold == null) {
            this.cbKurnhold = new JCheckBox();
            this.cbKurnhold.addActionListener(new ChangeActionListener());
        }
        this.cbKurnhold.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_KURNHOLD"));
        this.cbKurnhold.setFont(fntCheck);
        if (this.cbVuldurRiver == null) {
            this.cbVuldurRiver = new JCheckBox();
            this.cbVuldurRiver.addActionListener(new ChangeActionListener());
        }
        this.cbVuldurRiver.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_VULDUR_RIVER"));
        this.cbVuldurRiver.setFont(fntCheck);
        if (this.cbGuardiansSorrow == null) {
            this.cbGuardiansSorrow = new JCheckBox();
            this.cbGuardiansSorrow.addActionListener(new ChangeActionListener());
        }
        this.cbGuardiansSorrow.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_GUARDIANS_SORROW"));
        this.cbGuardiansSorrow.setFont(fntCheck);
        if (this.cbGKruuSulCrags == null) {
            this.cbGKruuSulCrags = new JCheckBox();
            this.cbGKruuSulCrags.addActionListener(new ChangeActionListener());
        }
        this.cbGKruuSulCrags.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_KRUU_SUL_CRAGS"));
        this.cbGKruuSulCrags.setFont(fntCheck);
        if (this.cbUlosSprings == null) {
            this.cbUlosSprings = new JCheckBox();
            this.cbUlosSprings.addActionListener(new ChangeActionListener());
        }
        this.cbUlosSprings.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_ULOS_SPRINGS"));
        this.cbUlosSprings.setFont(fntCheck);
        if (this.cbUrakKunar == null) {
            this.cbUrakKunar = new JCheckBox();
            this.cbUrakKunar.addActionListener(new ChangeActionListener());
        }
        this.cbUrakKunar.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_URAK_KUNAR"));
        this.cbUrakKunar.setFont(fntCheck);
        if (this.cbDreadWastes == null) {
            this.cbDreadWastes = new JCheckBox();
            this.cbDreadWastes.addActionListener(new ChangeActionListener());
        }
        this.cbDreadWastes.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_DREAD_WASTES"));
        this.cbDreadWastes.setFont(fntCheck);
        if (this.cbBlackCitadel == null) {
            this.cbBlackCitadel = new JCheckBox();
            this.cbBlackCitadel.addActionListener(new ChangeActionListener());
        }
        this.cbBlackCitadel.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_BLACK_CITADEL"));
        this.cbBlackCitadel.setFont(fntCheck);
        if (this.cbGlacialGrotto == null) {
            this.cbGlacialGrotto = new JCheckBox();
            this.cbGlacialGrotto.addActionListener(new ChangeActionListener());
        }
        this.cbGlacialGrotto.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_GLACIAL_GROTTO"));
        this.cbGlacialGrotto.setFont(fntCheck);
        if (this.cbGlaciersEdge == null) {
            this.cbGlaciersEdge = new JCheckBox();
            this.cbGlaciersEdge.addActionListener(new ChangeActionListener());
        }
        this.cbGlaciersEdge.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_GLACIERS_EDGE"));
        this.cbGlaciersEdge.setFont(fntCheck);
        if (this.cbPilgrimsRest == null) {
            this.cbPilgrimsRest = new JCheckBox();
            this.cbPilgrimsRest.addActionListener(new ChangeActionListener());
        }
        this.cbPilgrimsRest.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_PILGRIMS_REST"));
        this.cbPilgrimsRest.setFont(fntCheck);
        if (this.cbAuroraPeaks == null) {
            this.cbAuroraPeaks = new JCheckBox();
            this.cbAuroraPeaks.addActionListener(new ChangeActionListener());
        }
        this.cbAuroraPeaks.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_AURORA_PEAKS"));
        this.cbAuroraPeaks.setFont(fntCheck);
        if (this.cbBitterWindPass == null) {
            this.cbBitterWindPass = new JCheckBox();
            this.cbBitterWindPass.addActionListener(new ChangeActionListener());
        }
        this.cbBitterWindPass.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_BITTER_WIND_PASS"));
        this.cbBitterWindPass.setFont(fntCheck);
        if (this.cbAuroraPinnacle == null) {
            this.cbAuroraPinnacle = new JCheckBox();
            this.cbAuroraPinnacle.addActionListener(new ChangeActionListener());
        }
        this.cbAuroraPinnacle.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_AURORA_PINNCALE"));
        this.cbAuroraPinnacle.setFont(fntCheck);
        if (this.cbRoofOfTheWorld == null) {
            this.cbRoofOfTheWorld = new JCheckBox();
            this.cbRoofOfTheWorld.addActionListener(new ChangeActionListener());
        }
        this.cbRoofOfTheWorld.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_RIFT_07_ROOF_WORLD"));
        this.cbRoofOfTheWorld.setFont(fntCheck);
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
        this.cbIceboundPassage.setSelected(selected);
        this.cbFreyollValley.setSelected(selected);
        this.cbKurnhold.setSelected(selected);
        this.cbVuldurRiver.setSelected(selected);
        this.cbGuardiansSorrow.setSelected(selected);
        this.cbGKruuSulCrags.setSelected(selected);
        this.cbUlosSprings.setSelected(selected);
        this.cbDreadWastes.setSelected(selected);
        this.cbGlacialGrotto.setSelected(selected);
        this.cbGlaciersEdge.setSelected(selected);
        this.cbPilgrimsRest.setSelected(selected);
        this.cbAuroraPeaks.setSelected(selected);
        this.cbBitterWindPass.setSelected(selected);
        this.cbAuroraPinnacle.setSelected(selected);
        this.cbRoofOfTheWorld.setSelected(selected);
    }

    @Override
    public List<GDCharUID> getRiftList(boolean found) {
        LinkedList<GDCharUID> list = new LinkedList<GDCharUID>();
        if (this.cbKurnBonfire.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_KURN_BONFIRE);
        }
        if (this.cbFrostveilHighlands.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_FROSTRVEIL_HIGHLANDS);
        }
        if (this.cbIceboundPassage.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_ICEBOUND_PASSAGE);
        }
        if (this.cbFreyollValley.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_FREYOLL_VALLEY);
        }
        if (this.cbKurnhold.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_KURNHOLD);
        }
        if (this.cbVuldurRiver.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_VULDUR_RIVER);
        }
        if (this.cbGuardiansSorrow.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_GUARDIANS_SORROW);
        }
        if (this.cbGKruuSulCrags.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_KRUU_SUL_CRAGS);
        }
        if (this.cbUlosSprings.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_ULOS_SPRINGS);
        }
        if (this.cbUrakKunar.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_URAK_KUNAR);
        }
        if (this.cbDreadWastes.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_DREAD_WASTES);
        }
        if (this.cbBlackCitadel.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_BLACK_CITADEL);
        }
        if (this.cbGlacialGrotto.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_GLACIAL_GROTTO);
        }
        if (this.cbGlaciersEdge.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_GLACIERS_EDGE);
        }
        if (this.cbPilgrimsRest.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_PILGRIMS_REST);
        }
        if (this.cbAuroraPeaks.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_AURORA_PEAKS);
        }
        if (this.cbBitterWindPass.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_BITTER_WIND_PASS);
        }
        if (this.cbAuroraPinnacle.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_AURORA_PINNACLE);
        }
        if (this.cbRoofOfTheWorld.isSelected() == found) {
            list.add(GDCharTeleportList.UID_RIFT_07_ROOF_OF_THE_WORLD);
        }
        return list;
    }

    @Override
    public void setChar(GDChar gdc) {
        this.setSelected(false);
        this.changed = false;
        boolean expFoA = GDStashFrame.expansionFangsOfAsterkarn;
        if (gdc != null) {
            boolean bl = expFoA = expFoA || gdc.isFangsOfAsterkarnChar();
        }
        if (expFoA) {
            this.cbKurnBonfire.setEnabled(true);
            this.cbFrostveilHighlands.setEnabled(true);
            this.cbIceboundPassage.setEnabled(true);
            this.cbFreyollValley.setEnabled(true);
            this.cbKurnhold.setEnabled(true);
            this.cbVuldurRiver.setEnabled(true);
            this.cbGuardiansSorrow.setEnabled(true);
            this.cbGKruuSulCrags.setEnabled(true);
            this.cbUlosSprings.setEnabled(true);
            this.cbUrakKunar.setEnabled(true);
            this.cbDreadWastes.setEnabled(true);
            this.cbBlackCitadel.setEnabled(true);
            this.cbGlacialGrotto.setEnabled(true);
            this.cbGlaciersEdge.setEnabled(true);
            this.cbPilgrimsRest.setEnabled(true);
            this.cbAuroraPeaks.setEnabled(true);
            this.cbBitterWindPass.setEnabled(true);
            this.cbAuroraPinnacle.setEnabled(true);
            this.cbRoofOfTheWorld.setEnabled(true);
        } else {
            this.cbKurnBonfire.setEnabled(false);
            this.cbFrostveilHighlands.setEnabled(false);
            this.cbIceboundPassage.setEnabled(false);
            this.cbFreyollValley.setEnabled(false);
            this.cbKurnhold.setEnabled(false);
            this.cbVuldurRiver.setEnabled(false);
            this.cbGuardiansSorrow.setEnabled(false);
            this.cbGKruuSulCrags.setEnabled(false);
            this.cbUlosSprings.setEnabled(false);
            this.cbUrakKunar.setEnabled(false);
            this.cbDreadWastes.setEnabled(false);
            this.cbBlackCitadel.setEnabled(false);
            this.cbGlacialGrotto.setEnabled(false);
            this.cbGlaciersEdge.setEnabled(false);
            this.cbPilgrimsRest.setEnabled(false);
            this.cbAuroraPeaks.setEnabled(false);
            this.cbBitterWindPass.setEnabled(false);
            this.cbAuroraPinnacle.setEnabled(false);
            this.cbRoofOfTheWorld.setEnabled(false);
        }
        if (gdc == null) {
            return;
        }
        List<GDCharUID> list = gdc.getRiftList(this.difficulty);
        for (GDCharUID uid : list) {
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_KURN_BONFIRE)) {
                this.cbKurnBonfire.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_FROSTRVEIL_HIGHLANDS)) {
                this.cbFrostveilHighlands.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_ICEBOUND_PASSAGE)) {
                this.cbIceboundPassage.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_FREYOLL_VALLEY)) {
                this.cbFreyollValley.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_KURNHOLD)) {
                this.cbKurnhold.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_VULDUR_RIVER)) {
                this.cbVuldurRiver.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_GUARDIANS_SORROW)) {
                this.cbGuardiansSorrow.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_KRUU_SUL_CRAGS)) {
                this.cbGKruuSulCrags.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_ULOS_SPRINGS)) {
                this.cbUlosSprings.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_URAK_KUNAR)) {
                this.cbUrakKunar.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_DREAD_WASTES)) {
                this.cbDreadWastes.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_BLACK_CITADEL)) {
                this.cbBlackCitadel.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_GLACIAL_GROTTO)) {
                this.cbGlacialGrotto.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_GLACIERS_EDGE)) {
                this.cbGlaciersEdge.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_PILGRIMS_REST)) {
                this.cbPilgrimsRest.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_AURORA_PEAKS)) {
                this.cbAuroraPeaks.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_BITTER_WIND_PASS)) {
                this.cbBitterWindPass.setSelected(true);
            }
            if (uid.equals(GDCharTeleportList.UID_RIFT_07_AURORA_PINNACLE)) {
                this.cbAuroraPinnacle.setSelected(true);
            }
            if (!uid.equals(GDCharTeleportList.UID_RIFT_07_ROOF_OF_THE_WORLD)) continue;
            this.cbRoofOfTheWorld.setSelected(true);
        }
    }

    private class ChangeActionListener
    implements ActionListener {
        private ChangeActionListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDCharRiftAct7Pane.this.changed = true;
        }
    }
}

