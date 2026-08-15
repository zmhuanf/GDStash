/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharStashPage;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.item.GDAbstractContainer;
import org.gdstash.item.GDItem;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDCharStash
extends GDAbstractContainer {
    private static final int BLOCK = 4;
    public static final int VERSION_5 = 5;
    public static final int VERSION_6 = 6;
    public static final int VERSION_8 = 8;
    public static final int VERSION_10 = 10;
    public static final int VERSION_11 = 11;
    private int version;
    private GDChar gdc;
    private int numPages;
    private List<GDCharStashPage> pages;

    public GDCharStash(GDChar gdc) {
        super(3);
        this.gdc = gdc;
        this.pages = new LinkedList<GDCharStashPage>();
    }

    public int getHeight() {
        if (this.pages == null) {
            return 18;
        }
        GDAbstractContainer page = this.pages.get(0);
        if (page == null) {
            return 18;
        }
        return page.getContainerHeight();
    }

    public int getWidth() {
        if (this.pages == null) {
            return 10;
        }
        GDAbstractContainer page = this.pages.get(0);
        if (page == null) {
            return 10;
        }
        return page.getContainerWidth();
    }

    public List<GDCharStashPage> getStashPages() {
        return this.pages;
    }

    @Override
    public List<GDItem> getItemList() {
        LinkedList<GDItem> list = new LinkedList<GDItem>();
        if (this.pages == null) {
            return list;
        }
        for (GDAbstractContainer page : this.pages) {
            if (page == null) continue;
            list.addAll(page.getItemList());
        }
        return list;
    }

    @Override
    public List<GDItem> getRemovedItemList() {
        LinkedList<GDItem> list = new LinkedList<GDItem>();
        if (this.pages == null) {
            return list;
        }
        for (GDAbstractContainer page : this.pages) {
            if (page == null) continue;
            list.addAll(page.getRemovedItemList());
        }
        return list;
    }

    @Override
    public boolean addItem(GDItem item) {
        if (this.pages == null) {
            return false;
        }
        GDAbstractContainer page = this.pages.get(0);
        if (page == null) {
            return false;
        }
        return page.addItem(item);
    }

    @Override
    public boolean removeItem(GDItem item) {
        if (this.pages == null) {
            return false;
        }
        GDAbstractContainer page = this.pages.get(0);
        if (page == null) {
            return false;
        }
        return page.removeItem(item);
    }

    @Override
    public boolean hasChanged() {
        if (this.pages == null) {
            return false;
        }
        boolean changed = false;
        for (GDAbstractContainer page : this.pages) {
            if (!page.hasChanged()) continue;
            changed = true;
            break;
        }
        return changed;
    }

    @Override
    public int getContainerHeight() {
        if (this.pages == null) {
            return 0;
        }
        GDAbstractContainer page = this.pages.get(0);
        if (page == null) {
            return 0;
        }
        return page.getContainerHeight();
    }

    @Override
    public int getContainerWidth() {
        if (this.pages == null) {
            return 0;
        }
        GDAbstractContainer page = this.pages.get(0);
        if (page == null) {
            return 0;
        }
        return page.getContainerWidth();
    }

    @Override
    public int getContainerType() {
        if (this.pages == null) {
            return 3;
        }
        GDAbstractContainer page = this.pages.get(0);
        if (page == null) {
            return 3;
        }
        return page.getContainerType();
    }

    @Override
    public void refresh() {
        if (this.pages == null) {
            return;
        }
        for (GDAbstractContainer page : this.pages) {
            if (page == null) continue;
            page.refresh();
        }
    }

    public void read() throws IOException {
        int val = 0;
        GDReader.Block block = new GDReader.Block();
        val = GDReader.readBlockStart(block);
        if (val != 4) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.version = GDReader.readEncInt(true);
        if (this.version != 5 && this.version != 6 && this.version != 8 && this.version != 10 && this.version != 11) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.numPages = this.version >= 6 ? GDReader.readEncInt(true) : 1;
        this.pages.clear();
        for (int i = 0; i < this.numPages; ++i) {
            GDCharStashPage page = new GDCharStashPage(this.gdc, this.version);
            page.read(this.version);
            this.pages.add(page);
        }
        GDReader.readBlockEnd(block);
        this.changed = false;
    }

    public void write() throws IOException {
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 4);
        GDWriter.writeInt(this.version);
        if (this.version >= 6) {
            GDWriter.writeInt(this.numPages);
        }
        for (GDCharStashPage gDCharStashPage : this.pages) {
            if (gDCharStashPage == null) continue;
            gDCharStashPage.write(this.version);
        }
        GDWriter.writeBlockEnd(block);
        this.changed = false;
    }

    public int getByteSize() {
        int size = 0;
        size += 4;
        size += 4;
        size += 4;
        if (this.version >= 6) {
            size += 4;
        }
        for (GDCharStashPage gDCharStashPage : this.pages) {
            size += gDCharStashPage.getByteSize(this.version);
        }
        return size += 4;
    }
}

