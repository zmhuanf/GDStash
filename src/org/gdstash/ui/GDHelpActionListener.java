/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import org.gdstash.util.GDConstants;

public class GDHelpActionListener
implements ActionListener {
    private URI uri;

    public GDHelpActionListener(String filename) {
        String s = GDConstants.USER_DIR + GDConstants.FILE_SEPARATOR + "doc" + GDConstants.FILE_SEPARATOR + filename;
        File file = new File(s);
        if (file.exists()) {
            this.uri = file.toURI();
        }
    }

    @Override
    public void actionPerformed(ActionEvent ev) {
        if (this.uri != null) {
            try {
                Desktop.getDesktop().browse(this.uri);
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }
}

