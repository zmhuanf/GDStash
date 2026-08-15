/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.stash;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.event.MouseInputAdapter;
import org.gdstash.file.DDSLoader;
import org.gdstash.item.GDItem;
import org.gdstash.item.GDItemContainer;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.GDUITransfer;
import org.gdstash.ui.stash.GDUIContainer;
import org.gdstash.ui.stash.GDUIInventory;
import org.gdstash.util.GDImagePool;

public class GDContainerPane
extends JLabel
implements GDUIContainer {
    protected static final Color COLOR_RED = Color.RED;
    protected static final Color COLOR_DARK_RED = new Color(127, 0, 0);
    protected static final Color COLOR_WHITE = Color.WHITE;
    protected static final Color COLOR_GREEN = new Color(83, 255, 40);
    protected GDItemContainer container;
    protected int containerType;
    protected GDUIInventory uiInventory;
    protected GDUITransfer uiTransfer;
    protected Rectangle mouseRect;
    protected int xOffset;
    protected int yOffset;
    protected GDStashFrame frame;

    public GDContainerPane(int containerType, int xOffset, int yOffset, GDStashFrame frame, GDUIInventory uiInventory, GDUITransfer uiTransfer) {
        this.frame = frame;
        this.containerType = containerType;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.uiInventory = uiInventory;
        this.uiTransfer = uiTransfer;
        this.mouseRect = null;
        this.addMouseListener(new GDContainerPageMouseListener());
        this.addMouseMotionListener(new GDContainerPageMouseListener());
    }

    @Override
    public void setContainer(GDItemContainer container) {
        this.container = container;
        if (container != null) {
            this.containerType = container.getContainerType();
        }
        this.layoutPage();
    }

    @Override
    public BufferedImage getBackgroundImage() {
        BufferedImage img = null;
        switch (this.containerType) {
            case 1: {
                img = GDImagePool.getSharedStashGrid();
                break;
            }
            case 2: {
                img = GDImagePool.getCraftingStashGrid();
                break;
            }
            case 3: {
                img = GDImagePool.getCharStashGrid();
                break;
            }
            case 4: {
                img = GDImagePool.imgCharInventory;
                break;
            }
            case 5: {
                img = GDImagePool.imgCharBag;
                break;
            }
            case 6: {
                img = GDImagePool.imgCharEquipped;
                break;
            }
            default: {
                img = GDImagePool.getSharedStashGrid();
            }
        }
        return img;
    }

    @Override
    public BufferedImage drawGraphics() {
        GDItem selItem = null;
        if (this.uiTransfer != null) {
            selItem = this.uiTransfer.getSelectedItem();
        }
        BufferedImage imgBG = this.getBackgroundImage();
        BufferedImage image = new BufferedImage(imgBG.getWidth(), imgBG.getHeight(), imgBG.getType());
        Graphics2D g = image.createGraphics();
        if (this.container == null) {
            g.setColor(COLOR_DARK_RED);
            g.setComposite(AlphaComposite.getInstance(10, 0.8f));
            g.fillRect(0, 0, imgBG.getWidth(), imgBG.getHeight());
        }
        g.drawImage((Image)imgBG, 0, 0, null);
        Rectangle rect = null;
        if (this.container != null) {
            for (GDItem item : this.container.getItemList()) {
                BufferedImage img = item.getFullImage();
                int x = item.getX() * 32 + GDImagePool.getSharedStashXOffset();
                int y = item.getY() * 32 + GDImagePool.getSharedStashYOffset();
                if (img != null) {
                    Color color = item.getOverlayColor();
                    if (color != null) {
                        g.setColor(color);
                        g.setComposite(AlphaComposite.getInstance(10, 0.3f));
                        g.fillRect(x + 1, y + 1, img.getWidth() - 2, img.getHeight() - 2);
                        g.setComposite(AlphaComposite.getInstance(10, 1.0f));
                        g.drawRect(x + 1, y + 1, img.getWidth() - 2, img.getHeight() - 2);
                    }
                    g.drawImage((Image)img, x, y, null);
                }
                if (item != selItem) continue;
                rect = new Rectangle(x, y, img.getWidth(), img.getHeight());
            }
        }
        if (rect != null) {
            g.setColor(COLOR_GREEN);
            g.drawRect((int)rect.getX(), (int)rect.getY(), (int)rect.getWidth(), (int)rect.getHeight());
            g.drawRect((int)rect.getX() + 1, (int)rect.getY() - 1, (int)rect.getWidth() - 2, (int)rect.getHeight() + 2);
        }
        if (this.mouseRect != null) {
            if (this.isBlocked()) {
                g.setColor(COLOR_RED);
            } else {
                g.setColor(COLOR_WHITE);
            }
            g.drawRect((int)this.mouseRect.getX(), (int)this.mouseRect.getY(), (int)this.mouseRect.getWidth(), (int)this.mouseRect.getHeight());
            g.drawRect((int)this.mouseRect.getX() + 1, (int)this.mouseRect.getY() - 1, (int)this.mouseRect.getWidth() - 2, (int)this.mouseRect.getHeight() + 2);
        }
        return image;
    }

    @Override
    public int getXOffset() {
        return this.xOffset;
    }

    @Override
    public int getYOffset() {
        return this.yOffset;
    }

    @Override
    public int getHeight() {
        return this.getPreferredHeight();
    }

    @Override
    public int getWidth() {
        return this.getPreferredWidth();
    }

    @Override
    public boolean addItem(GDItem item, int action, int xCoord, int yCoord) {
        boolean added = false;
        if (this.container != null) {
            int xPos = xCoord;
            int yPos = yCoord;
            int xOff = this.getXOffset();
            int yOff = this.getYOffset();
            if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                xOff = xOff * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
                yOff = yOff * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            }
            xPos -= xOff;
            yPos -= yOff;
            if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                xPos = xPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
                yPos = yPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
            }
            item.setX(xPos /= 32);
            item.setY(yPos /= 32);
            added = this.container.addItem(item);
        }
        return added;
    }

    @Override
    public boolean deleteItem(GDItem item, int action, boolean update) {
        if (item == null) {
            return true;
        }
        boolean deleted = false;
        if (this.container != null) {
            deleted = this.container.removeItem(item);
            if (update) {
                this.layoutPage();
            }
        }
        return deleted;
    }

    @Override
    public boolean hasChanged() {
        if (this.container == null) {
            return false;
        }
        return this.container.hasChanged();
    }

    @Override
    public List<GDItem> getItemList(int action) {
        LinkedList<GDItem> list = new LinkedList<GDItem>();
        if (this.container == null) {
            return list;
        }
        return this.container.getItemList();
    }

    @Override
    public void refresh() {
        if (this.container != null) {
            this.container.refresh();
            this.layoutPage();
        }
    }

    @Override
    public void updateConfig() {
        this.layoutPage();
    }

    @Override
    public Dimension getPreferredSize() {
        BufferedImage image = this.getBackgroundImage();
        int w = image.getWidth() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
        int h = image.getHeight() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
        return new Dimension(w, h);
    }

    @Override
    public Dimension getMaximumSize() {
        return this.getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        return this.getPreferredSize();
    }

    public int getPreferredWidth() {
        return (int)this.getPreferredSize().getWidth();
    }

    public int getPreferredHeight() {
        return (int)this.getPreferredSize().getHeight();
    }

    public void layoutPage() {
        if (this.uiTransfer == null) {
            this.mouseRect = null;
        } else if (this.uiTransfer.getSelectedItem() == null) {
            this.mouseRect = null;
        }
        BufferedImage image = this.drawGraphics();
        if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
            int w = image.getWidth() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            int h = image.getHeight() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            image = DDSLoader.getScaledImage(image, w, h);
        }
        this.setIcon(new ImageIcon(image));
    }

    private boolean isBlocked() {
        if (this.mouseRect == null) {
            return true;
        }
        if (this.container == null) {
            return true;
        }
        int xr = (int)this.mouseRect.getX();
        int yr = (int)this.mouseRect.getY();
        int wr = (int)this.mouseRect.getWidth();
        int hr = (int)this.mouseRect.getHeight();
        int wp = this.getPreferredWidth();
        int hp = this.getPreferredHeight();
        if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
            wp = wp * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
            hp = hp * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
        }
        if (xr + wr >= wp) {
            return true;
        }
        if (yr + hr >= hp) {
            return true;
        }
        if (this.container != null) {
            GDItem selItem = this.uiInventory.getSelectedItem();
            for (GDItem item : this.container.getItemList()) {
                BufferedImage img;
                if (item == selItem || (img = item.getImage()) == null) continue;
                int xi = item.getX() * 32 + GDImagePool.getSharedStashXOffset();
                int yi = item.getY() * 32 + GDImagePool.getSharedStashYOffset();
                int wi = img.getWidth();
                int hi = img.getHeight();
                if (xr >= xi && xr <= xi + wi) {
                    if (yr >= yi && yr <= yi + hi) {
                        return true;
                    }
                    if (yr + hr >= yi && yr + hr <= yi + hi) {
                        return true;
                    }
                }
                if (xr + wr < xi || xr + wr > xi + wi) continue;
                if (yr >= yi && yr <= yi + hi) {
                    return true;
                }
                if (yr + hr < yi || yr + hr > yi + hi) continue;
                return true;
            }
        }
        return false;
    }

    private class GDContainerPageMouseListener
    extends MouseInputAdapter {
        private GDContainerPageMouseListener() {
        }

        @Override
        public void mousePressed(MouseEvent e) {
            this.selectItem(e);
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            GDItem item = null;
            if (GDContainerPane.this.uiTransfer != null) {
                item = GDContainerPane.this.uiTransfer.getSelectedItem();
            }
            if (item == null) {
                return;
            }
            BufferedImage img = item.getImage();
            if (img == null) {
                return;
            }
            int x = e.getX();
            int y = e.getY();
            int xOff = GDContainerPane.this.getXOffset();
            int yOff = GDContainerPane.this.getYOffset();
            int w = GDContainerPane.this.getWidth();
            int h = GDContainerPane.this.getHeight();
            if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                xOff = xOff * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
                yOff = yOff * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            }
            if (x < xOff || x > xOff + w || y < yOff || y > yOff + h) {
                return;
            }
            x -= xOff;
            y -= yOff;
            if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                x = x * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
                y = y * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
                w = w * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
                h = h * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
            }
            if (x < 10 || x > w - 10 || y < 10 || y > h - 10) {
                GDContainerPane.this.mouseRect = null;
            } else {
                x /= 32;
                y /= 32;
                x = x * 32 + GDImagePool.getSharedStashXOffset() + 1;
                y = y * 32 + GDImagePool.getSharedStashXOffset() + 1;
                GDContainerPane.this.mouseRect = new Rectangle(x, y, img.getWidth() - 2, img.getHeight() - 2);
            }
            GDContainerPane.this.layoutPage();
        }

        private void selectItem(MouseEvent e) {
            if (GDContainerPane.this.container == null) {
                return;
            }
            int button = e.getButton();
            if (button == 3 && GDContainerPane.this.uiInventory != null) {
                GDContainerPane.this.uiInventory.setSelectedItem(null);
            }
            if (button != 1) {
                return;
            }
            int x = e.getX();
            int y = e.getY();
            int xOff = GDContainerPane.this.getXOffset();
            int yOff = GDContainerPane.this.getYOffset();
            int w = GDContainerPane.this.getWidth();
            int h = GDContainerPane.this.getHeight();
            if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                xOff = xOff * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
                yOff = yOff * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            }
            if (x < xOff || x > xOff + w || y < yOff || y > yOff + h) {
                GDContainerPane.this.layoutPage();
                return;
            }
            x -= xOff;
            y -= yOff;
            if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                x = x * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
                y = y * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
            }
            GDItem selItem = null;
            if (GDContainerPane.this.uiTransfer != null) {
                selItem = GDContainerPane.this.uiTransfer.getSelectedItem();
            }
            for (GDItem item : GDContainerPane.this.container.getItemList()) {
                BufferedImage img = item.getImage();
                if (img == null) continue;
                int x1 = item.getX() * 32 + GDImagePool.getSharedStashXOffset();
                int y1 = item.getY() * 32 + GDImagePool.getSharedStashYOffset();
                int x2 = x1 + img.getWidth();
                int y2 = y1 + img.getHeight();
                if (x < x1 || x > x2 || y < y1 || y > y2) continue;
                if (item == selItem) break;
                if (GDContainerPane.this.uiInventory != null) {
                    GDContainerPane.this.uiInventory.setSelectedItem(item);
                }
                selItem = item;
                GDContainerPane.this.layoutPage();
                return;
            }
            GDItem item = null;
            if (GDContainerPane.this.uiTransfer != null) {
                item = GDContainerPane.this.uiTransfer.getSelectedItem();
            }
            if (item != null && !GDContainerPane.this.isBlocked()) {
                GDContainerPane.this.mouseRect = null;
                if (GDContainerPane.this.uiTransfer.getItemLocation() == 1) {
                    GDContainerPane.this.uiTransfer.transferSelectedItem(1, e.getX(), e.getY());
                }
                if (GDContainerPane.this.uiTransfer.getItemLocation() == 2) {
                    GDContainerPane.this.uiTransfer.transferSelectedItem(4, e.getX(), e.getY());
                }
            }
        }
    }
}

