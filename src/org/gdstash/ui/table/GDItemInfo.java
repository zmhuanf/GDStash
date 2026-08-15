/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;
import javax.swing.UIManager;
import org.gdstash.db.DBItem;
import org.gdstash.item.GDItem;

public class GDItemInfo
implements Comparable<GDItemInfo> {
    public static final Color COLOR_GREEN = new Color(0, 72, 0);
    public static final Color COLOR_YELLOW = new Color(128, 48, 0);
    public static final Color COLOR_RED = new Color(72, 0, 0);
    public GDItem gdItem;
    public int scCount;
    public int hcCount;
    public GDItem scBlueprint;
    public GDItem hcBlueprint;

    private GDItemInfo(GDItem item) {
        this.gdItem = item;
        this.scCount = 0;
        this.hcCount = 0;
        this.scBlueprint = null;
        this.hcBlueprint = null;
    }

    @Override
    public int compareTo(GDItemInfo info) {
        int i = this.gdItem.compareTo(info.gdItem);
        if (i != 0) {
            return i;
        }
        if (this.scCount != info.scCount) {
            return this.scCount - info.scCount;
        }
        return this.hcCount - info.hcCount;
    }

    public static List<GDItemInfo> buildItemInfo(List<GDItem> all, List<GDItem> found) {
        if (all == null) {
            return null;
        }
        if (all.isEmpty()) {
            return null;
        }
        LinkedList<GDItemInfo> infos = new LinkedList<GDItemInfo>();
        for (GDItem item : all) {
            GDItemInfo info = new GDItemInfo(item);
            infos.add(info);
            for (GDItem item2 : found) {
                if (!item.getItemID().equals(item2.getItemID())) continue;
                if (item2.isHardcore()) {
                    ++info.hcCount;
                    continue;
                }
                ++info.scCount;
            }
        }
        return infos;
    }

    public BufferedImage getFullImage() {
        BufferedImage bpImg;
        Font font;
        String s;
        if (this.gdItem == null) {
            return null;
        }
        DBItem dbItem = this.gdItem.getDBItem();
        if (this.gdItem.getDBItem() == null) {
            return null;
        }
        BufferedImage img = dbItem.getImage();
        if (img == null) {
            return null;
        }
        int MARGIN_HEIGHT = 6;
        int BLUEPRINT_HEIGHT = 32;
        int INFO_HEIGHT = 82;
        int IMAGE_HEIGHT = 210;
        int IMAGE_WIDTH = 100;
        BufferedImage clone = new BufferedImage(100, 210, img.getType());
        Graphics2D g = clone.createGraphics();
        int xPos = (100 - img.getWidth()) / 2;
        int yPos = (210 - img.getHeight() - 82) / 2;
        g.drawImage((Image)img, xPos, yPos, null);
        img = clone;
        if (this.scCount > 0) {
            s = Integer.toString(this.scCount);
            font = UIManager.getDefaults().getFont("Label.font");
            font = font.deriveFont(1, 10.0f);
            g.setFont(font);
            int h = g.getFontMetrics().getAscent();
            xPos = 6;
            yPos = 210 - h - 6 - 32 - 6;
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos - 1, yPos - 1);
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos - 1, yPos + 1);
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos + 1, yPos - 1);
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos + 1, yPos + 1);
            g.setPaint(Color.WHITE);
            g.drawString(s, xPos, yPos);
        }
        if (this.scBlueprint != null && (bpImg = this.scBlueprint.getImage()) != null) {
            xPos = 100 - bpImg.getWidth() - 6;
            yPos = 210 - bpImg.getHeight() - 6 - 32 - 6;
            g.drawImage((Image)bpImg, xPos, yPos, null);
        }
        if (this.hcCount > 0) {
            s = Integer.toString(this.hcCount);
            font = UIManager.getDefaults().getFont("Label.font");
            font = font.deriveFont(1, 10.0f);
            g.setFont(font);
            int w = g.getFontMetrics().stringWidth(s);
            int h = g.getFontMetrics().getDescent();
            xPos = 6;
            yPos = 210 - h - 6;
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos - 1, yPos - 1);
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos - 1, yPos + 1);
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos + 1, yPos - 1);
            g.setPaint(Color.BLACK);
            g.drawString(s, xPos + 1, yPos + 1);
            g.setPaint(Color.WHITE);
            g.drawString(s, xPos, yPos);
        }
        if (this.hcBlueprint != null && (bpImg = this.hcBlueprint.getImage()) != null) {
            xPos = 100 - bpImg.getWidth() - 6;
            yPos = 210 - bpImg.getHeight() - 6;
            g.drawImage((Image)bpImg, xPos, yPos, null);
        }
        return img;
    }

    public BufferedImage getImage() {
        if (this.gdItem == null) {
            return null;
        }
        return this.gdItem.getImage();
    }
}

