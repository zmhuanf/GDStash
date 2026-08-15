/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDImagePool;
import org.gdstash.util.GDMsgFormatter;

public class GDSplashScreen
extends JWindow {
    private Component owner;
    private JLabel lblImage;
    private JLabel lblText;

    public GDSplashScreen() {
        this((JFrame)null);
    }

    public GDSplashScreen(JFrame frame) {
        super(frame);
        this.owner = frame;
        JPanel panel = this.buildPanel();
        this.getContentPane().add(panel);
        this.pack();
        this.setLocationRelativeTo(this.owner);
        this.setVisible(true);
    }

    private JPanel buildPanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        Border lowered = BorderFactory.createEtchedBorder(1);
        Border raised = BorderFactory.createEtchedBorder(0);
        CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
        JPanel panel = new JPanel();
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        this.lblImage = new JLabel(GDImagePool.iconLoading);
        this.lblText = new JLabel(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_LOADING"));
        this.lblText.setFont(fntLabel);
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.lblImage).addComponent(this.lblText));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.lblImage)).addGroup(layout.createParallelGroup().addComponent(this.lblText));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.lblImage, this.lblText);
        panel.setBorder(compound);
        return panel;
    }

    public void setText(String text) {
        this.lblText.setText(text);
    }
}

