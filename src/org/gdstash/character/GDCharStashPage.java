/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import org.gdstash.character.GDChar;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.item.GDAbstractContainer;
import org.gdstash.item.GDItem;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDCharStashPage
extends GDAbstractContainer {
    private static final int BLOCK = 0;
    private GDChar gdc;
    private int stashVersion;
    private int borderIndex;
    private int borderColorindex;
    private int symbolIndex;
    private int symbolColorIndex;
    private String buttonName;

    public GDCharStashPage(GDChar gdc, int stashVersion) {
        super(3);
        this.gdc = gdc;
        this.stashVersion = stashVersion;
        this.changed = false;
    }

    public int getHeight() {
        int h = this.getContainerHeight();
        for (GDItem item : this.items) {
            int y = item.getY() + item.getImage().getHeight() / 32;
            if (h >= y) continue;
            h = y;
        }
        return h;
    }

    public int getWidth() {
        int w = this.getContainerWidth();
        for (GDItem item : this.items) {
            int x = item.getX() + item.getImage().getWidth() / 32;
            if (w >= x) continue;
            w = x;
        }
        return w;
    }

    @Override
    public String getPageName(int i) {
        if (this.buttonName != null) {
            return this.buttonName;
        }
        String s = null;
        if (i == 0) {
            s = "I";
        }
        if (i == 1) {
            s = "II";
        }
        if (i == 2) {
            s = "III";
        }
        if (i == 3) {
            s = "IV";
        }
        if (i == 4) {
            s = "V";
        }
        if (i == 5) {
            s = "VI";
        }
        if (i == 6) {
            s = "VII";
        }
        if (i == 7) {
            s = "VIII";
        }
        if (i == 8) {
            s = "IX";
        }
        if (i == 9) {
            s = "X";
        }
        return s;
    }

    public void read(int containerVersion) throws IOException {
        int val = 0;
        GDReader.Block block = new GDReader.Block();
        if (containerVersion >= 6 && (val = GDReader.readBlockStart(block)) != 0) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.width = GDReader.readEncInt(true);
        this.height = GDReader.readEncInt(true);
        this.items.clear();
        this.removedItems.clear();
        val = GDReader.readEncInt(true);
        for (int i = 0; i < val; ++i) {
            GDItem item = new GDItem(this.gdc.getCharName(), this.gdc.isHardcore(), 3);
            item.read(containerVersion);
            if (!item.hasErrors()) {
                this.items.add(item);
                continue;
            }
            this.removedItems.add(item);
        }
        if (containerVersion >= 10) {
            this.borderIndex = GDReader.readEncInt(true);
            this.borderColorindex = GDReader.readEncInt(true);
            this.symbolIndex = GDReader.readEncInt(true);
            this.symbolColorIndex = GDReader.readEncInt(true);
            this.buttonName = GDReader.readEncWideString();
        }
        if (containerVersion >= 6) {
            GDReader.readBlockEnd(block);
        }
        this.changed = false;
    }

    public void write(int containerVersion) throws IOException {
        GDReader.Block block = new GDReader.Block();
        if (containerVersion >= 6) {
            GDWriter.writeBlockStart(block, 0);
        }
        GDWriter.writeInt(this.width);
        GDWriter.writeInt(this.height);
        int val = this.items.size() + this.removedItems.size();
        GDWriter.writeInt(val);
        for (GDItem item : this.items) {
            item.write(containerVersion);
        }
        for (GDItem item : this.removedItems) {
            item.write(containerVersion);
        }
        if (containerVersion >= 10) {
            GDWriter.writeInt(this.borderIndex);
            GDWriter.writeInt(this.borderColorindex);
            GDWriter.writeInt(this.symbolIndex);
            GDWriter.writeInt(this.symbolColorIndex);
            GDWriter.writeWideString(this.buttonName);
        }
        if (containerVersion >= 6) {
            GDWriter.writeBlockEnd(block);
        }
        this.changed = false;
    }

    public int getByteSize(int containerVersion) {
        int size = 0;
        if (containerVersion >= 6) {
            size += 4;
            size += 4;
        }
        size += 4;
        size += 4;
        size += 4;
        for (GDItem item : this.items) {
            size += item.getByteSize(containerVersion);
        }
        for (GDItem item : this.removedItems) {
            size += item.getByteSize(containerVersion);
        }
        if (containerVersion >= 10) {
            size += 4;
            size += 4;
            size += 4;
            size += 4;
            size += 4;
            if (this.buttonName != null) {
                size += this.buttonName.length() * 2;
            }
        }
        if (containerVersion >= 6) {
            size += 4;
        }
        return size;
    }
}

