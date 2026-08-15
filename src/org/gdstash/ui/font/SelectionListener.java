/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.font;

import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.Document;
import org.gdstash.ui.font.FieldListener;

public class SelectionListener
implements ListSelectionListener {
    private FieldListener fieldListener;
    private JList list;
    private JTextField textField;

    public void setFieldListener(FieldListener fieldListener) {
        this.fieldListener = fieldListener;
    }

    public void setList(JList list) {
        this.list = list;
    }

    public void setTextField(JTextField textField) {
        this.textField = textField;
    }

    @Override
    public void valueChanged(ListSelectionEvent event) {
        this.setFieldValue();
    }

    private void setFieldValue() {
        Document document = this.textField.getDocument();
        document.removeDocumentListener(this.fieldListener);
        Object object = this.list.getSelectedValue();
        if (object != null) {
            this.textField.setText(object.toString());
        }
        document.addDocumentListener(this.fieldListener);
    }
}

