/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.font;

import java.awt.Dialog;
import java.awt.Frame;
import java.awt.GraphicsConfiguration;
import java.awt.Window;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;

public class EscapeDialog
extends JDialog {
    protected JButton okButton;

    public EscapeDialog() {
    }

    public EscapeDialog(Dialog owner, boolean modal) {
        super(owner, modal);
    }

    public EscapeDialog(Dialog owner, String title, boolean modal, GraphicsConfiguration gc) {
        super(owner, title, modal, gc);
    }

    public EscapeDialog(Dialog owner, String title, boolean modal) {
        super(owner, title, modal);
    }

    public EscapeDialog(Dialog owner, String title) {
        super(owner, title);
    }

    public EscapeDialog(Dialog owner) {
        super(owner);
    }

    public EscapeDialog(Frame owner, boolean modal) {
        super(owner, modal);
    }

    public EscapeDialog(Frame owner, String title, boolean modal, GraphicsConfiguration gc) {
        super(owner, title, modal, gc);
    }

    public EscapeDialog(Frame owner, String title, boolean modal) {
        super(owner, title, modal);
    }

    public EscapeDialog(Frame owner, String title) {
        super(owner, title);
    }

    public EscapeDialog(Frame owner) {
        super(owner);
    }

    public EscapeDialog(Window owner, Dialog.ModalityType modalityType) {
        super(owner, modalityType);
    }

    public EscapeDialog(Window owner, String title, Dialog.ModalityType modalityType, GraphicsConfiguration gc) {
        super(owner, title, modalityType, gc);
    }

    public EscapeDialog(Window owner, String title, Dialog.ModalityType modalityType) {
        super(owner, title, modalityType);
    }

    public EscapeDialog(Window owner, String title) {
        super(owner, title);
    }

    public EscapeDialog(Window owner) {
        super(owner);
    }

    @Override
    protected JRootPane createRootPane() {
        JRootPane rootPane = new JRootPane();
        KeyStroke escapeStroke = KeyStroke.getKeyStroke("ESCAPE");
        AbstractAction escapeActionListener = new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent event) {
                EscapeDialog.this.setVisible(false);
            }
        };
        KeyStroke enterStroke = KeyStroke.getKeyStroke("ENTER");
        AbstractAction enterActionListener = new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent event) {
                EscapeDialog.this.okButton.doClick();
            }
        };
        InputMap inputMap = rootPane.getInputMap(2);
        inputMap.put(escapeStroke, "ESCAPE");
        inputMap.put(enterStroke, "ENTER");
        rootPane.getActionMap().put("ESCAPE", escapeActionListener);
        rootPane.getActionMap().put("ENTER", enterActionListener);
        return rootPane;
    }

    public JButton getOkButton() {
        return this.okButton;
    }

    public void setOkButton(JButton okButton) {
        this.okButton = okButton;
    }
}

