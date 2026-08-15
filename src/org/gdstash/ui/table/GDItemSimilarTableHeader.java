/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import java.awt.Point;
import java.awt.event.MouseEvent;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import org.gdstash.util.GDMsgFormatter;

public class GDItemSimilarTableHeader
extends JTableHeader {
    public static String[] toolTips = null;

    public GDItemSimilarTableHeader(TableColumnModel columnModel) {
        super(columnModel);
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Point p = e.getPoint();
        int index = this.columnModel.getColumnIndexAtX(p.x);
        int realIndex = this.columnModel.getColumn(index).getModelIndex();
        return toolTips[realIndex];
    }

    public static void updateToolTips() {
        if (toolTips == null) {
            toolTips = new String[6];
        }
        GDItemSimilarTableHeader.toolTips[0] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_NUM_ITEM");
        GDItemSimilarTableHeader.toolTips[1] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_NUM_ITEM_CLASS");
        GDItemSimilarTableHeader.toolTips[2] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_NUM_PREFIX");
        GDItemSimilarTableHeader.toolTips[3] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_LEVEL_PREFIX");
        GDItemSimilarTableHeader.toolTips[4] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_NUM_SUFFIX");
        GDItemSimilarTableHeader.toolTips[5] = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_LEVEL_SUFFIX");
    }

    static {
        GDItemSimilarTableHeader.updateToolTips();
    }
}

