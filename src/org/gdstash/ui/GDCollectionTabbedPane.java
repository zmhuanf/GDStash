/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.Font;
import javax.swing.UIManager;
import org.gdstash.ui.GDCollectionPane;
import org.gdstash.ui.GDCollectionSetPane;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.util.AdjustableTabbedPane;
import org.gdstash.util.GDImagePool;
import org.gdstash.util.GDMsgFormatter;

public class GDCollectionTabbedPane
extends AdjustableTabbedPane {
    private GDStashFrame frame;
    private GDCollectionPane pnlItemCollection;
    private GDCollectionSetPane pnlSetCollection;

    public GDCollectionTabbedPane(GDStashFrame frame) {
        this.frame = frame;
        this.pnlItemCollection = new GDCollectionPane(frame);
        this.pnlSetCollection = new GDCollectionSetPane(frame);
        this.add(this.pnlItemCollection);
        this.add(this.pnlSetCollection);
        this.adjustUI();
    }

    @Override
    public void adjustUI() {
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntTabbed = UIManager.getDefaults().getFont("TabbedPane.font");
        fntTabbed = fntTabbed.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        this.setFont(fntTabbed);
        int index = 0;
        this.setTitleAt(index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_ITEM_COLL"));
        this.setIconAt(index, GDImagePool.iconTabCollection16);
        this.setTitleAt(++index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_SET_COLL"));
        this.setIconAt(index, GDImagePool.iconTabCollectionSet16);
        ++index;
        this.pnlItemCollection.adjustUI();
        this.pnlSetCollection.adjustUI();
    }

    public void updateConfig() {
        if (this.pnlItemCollection != null) {
            this.pnlItemCollection.updateConfig();
        }
    }
}

