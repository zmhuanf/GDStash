/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.select;

import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.AbstractDocument;
import org.gdstash.db.SelectionCriteria;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.select.IntLenDocFilter;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.util.GDMsgFormatter;

public class StatReqPane
extends AdjustablePanel {
    private JLabel lblLevelMin;
    private JLabel lblLevelMax;
    private JLabel lblCunningMax;
    private JLabel lblPhysiqueMax;
    private JLabel lblSpiritMax;
    private JFormattedTextField ftLevelMin;
    private JFormattedTextField ftLevelMax;
    private JFormattedTextField ftCunningMax;
    private JFormattedTextField ftPhysiqueMax;
    private JFormattedTextField ftSpiritMax;

    public StatReqPane() {
        this.adjustUI();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.lblLevelMin).addComponent(this.lblCunningMax)).addGroup(layout.createParallelGroup().addComponent(this.ftLevelMin).addComponent(this.ftCunningMax)).addGroup(layout.createParallelGroup().addComponent(this.lblLevelMax).addComponent(this.lblPhysiqueMax)).addGroup(layout.createParallelGroup().addComponent(this.ftLevelMax).addComponent(this.ftPhysiqueMax)).addGroup(layout.createParallelGroup().addComponent(this.lblSpiritMax)).addGroup(layout.createParallelGroup().addComponent(this.ftSpiritMax));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.lblLevelMin).addComponent(this.ftLevelMin).addComponent(this.lblLevelMax).addComponent(this.ftLevelMax)).addGroup(layout.createParallelGroup().addComponent(this.lblCunningMax).addComponent(this.ftCunningMax).addComponent(this.lblPhysiqueMax).addComponent(this.ftPhysiqueMax).addComponent(this.lblSpiritMax).addComponent(this.ftSpiritMax));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.lblLevelMin, this.ftLevelMin);
        layout.linkSize(0, this.lblLevelMin, this.lblLevelMax);
        layout.linkSize(0, this.lblLevelMin, this.ftLevelMax);
        layout.linkSize(0, this.lblLevelMin, this.lblCunningMax);
        layout.linkSize(0, this.lblLevelMin, this.ftCunningMax);
        layout.linkSize(0, this.lblLevelMin, this.lblPhysiqueMax);
        layout.linkSize(0, this.lblLevelMin, this.ftPhysiqueMax);
        layout.linkSize(0, this.lblLevelMin, this.lblSpiritMax);
        layout.linkSize(0, this.lblLevelMin, this.ftSpiritMax);
        layout.linkSize(1, this.lblLevelMin, this.ftLevelMin);
        layout.linkSize(1, this.lblLevelMin, this.lblLevelMax);
        layout.linkSize(1, this.lblLevelMin, this.ftLevelMax);
        layout.linkSize(1, this.lblLevelMin, this.lblCunningMax);
        layout.linkSize(1, this.lblLevelMin, this.ftCunningMax);
        layout.linkSize(1, this.lblLevelMin, this.lblPhysiqueMax);
        layout.linkSize(1, this.lblLevelMin, this.ftPhysiqueMax);
        layout.linkSize(1, this.lblLevelMin, this.lblSpiritMax);
        layout.linkSize(1, this.lblLevelMin, this.ftSpiritMax);
    }

    @Override
    public void adjustUI() {
        AbstractDocument doc;
        IntLenDocFilter filter;
        Font fntFText;
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntBorder = UIManager.getDefaults().getFont("TitledBorder.font");
        if (fntBorder == null) {
            fntBorder = fntLabel;
        }
        if ((fntFText = UIManager.getDefaults().getFont("FormattedTextField.font")) == null) {
            fntFText = fntLabel;
        }
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntBorder = fntBorder.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntFText = fntFText.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        Border lowered = BorderFactory.createEtchedBorder(1);
        Border raised = BorderFactory.createEtchedBorder(0);
        CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
        TitledBorder text = BorderFactory.createTitledBorder(compound, GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_REQUIREMENTS"));
        text.setTitleFont(fntBorder);
        this.setBorder(text);
        if (this.lblLevelMin == null) {
            this.lblLevelMin = new JLabel();
        }
        this.lblLevelMin.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_LEVEL_MIN"));
        this.lblLevelMin.setFont(fntLabel);
        if (this.ftLevelMin == null) {
            this.ftLevelMin = new JFormattedTextField();
            filter = new IntLenDocFilter(3);
            doc = (AbstractDocument)this.ftLevelMin.getDocument();
            doc.setDocumentFilter(filter);
        }
        this.ftLevelMin.setFont(fntFText);
        if (this.lblLevelMax == null) {
            this.lblLevelMax = new JLabel();
        }
        this.lblLevelMax.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_LEVEL_MAX"));
        this.lblLevelMax.setFont(fntLabel);
        if (this.ftLevelMax == null) {
            this.ftLevelMax = new JFormattedTextField();
            filter = new IntLenDocFilter(3);
            doc = (AbstractDocument)this.ftLevelMax.getDocument();
            doc.setDocumentFilter(filter);
        }
        this.ftLevelMax.setFont(fntFText);
        if (this.lblCunningMax == null) {
            this.lblCunningMax = new JLabel();
        }
        this.lblCunningMax.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_CUNNING_MAX"));
        this.lblCunningMax.setFont(fntLabel);
        if (this.ftCunningMax == null) {
            this.ftCunningMax = new JFormattedTextField();
            filter = new IntLenDocFilter(3);
            doc = (AbstractDocument)this.ftCunningMax.getDocument();
            doc.setDocumentFilter(filter);
        }
        this.ftCunningMax.setFont(fntFText);
        if (this.lblPhysiqueMax == null) {
            this.lblPhysiqueMax = new JLabel();
        }
        this.lblPhysiqueMax.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_PHYSIQUE_MAX"));
        this.lblPhysiqueMax.setFont(fntLabel);
        if (this.ftPhysiqueMax == null) {
            this.ftPhysiqueMax = new JFormattedTextField();
            filter = new IntLenDocFilter(3);
            doc = (AbstractDocument)this.ftPhysiqueMax.getDocument();
            doc.setDocumentFilter(filter);
        }
        this.ftPhysiqueMax.setFont(fntFText);
        if (this.lblSpiritMax == null) {
            this.lblSpiritMax = new JLabel();
        }
        this.lblSpiritMax.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SPIRIT_MAX"));
        this.lblSpiritMax.setFont(fntLabel);
        if (this.ftSpiritMax == null) {
            this.ftSpiritMax = new JFormattedTextField();
            filter = new IntLenDocFilter(3);
            doc = (AbstractDocument)this.ftSpiritMax.getDocument();
            doc.setDocumentFilter(filter);
        }
        this.ftSpiritMax.setFont(fntFText);
    }

    public void clear() {
        this.ftLevelMin.setText(null);
        this.ftLevelMax.setText(null);
        this.ftCunningMax.setText(null);
        this.ftPhysiqueMax.setText(null);
        this.ftSpiritMax.setText(null);
    }

    public void addCriteria(SelectionCriteria criteria) {
        String s = null;
        int i = 0;
        s = this.ftLevelMin.getText();
        try {
            criteria.levelMin = i = Integer.parseInt(s);
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        s = this.ftLevelMax.getText();
        try {
            criteria.levelMax = i = Integer.parseInt(s);
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        s = this.ftCunningMax.getText();
        try {
            criteria.cunningMax = i = Integer.parseInt(s);
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        s = this.ftPhysiqueMax.getText();
        try {
            criteria.physiqueMax = i = Integer.parseInt(s);
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        s = this.ftSpiritMax.getText();
        try {
            criteria.spiritMax = i = Integer.parseInt(s);
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
    }
}

