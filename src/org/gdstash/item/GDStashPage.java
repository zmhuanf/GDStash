/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.item;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.item.GDAbstractContainer;
import org.gdstash.item.GDItem;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDLog;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDStashPage
extends GDAbstractContainer {
    private static final int BLOCK = 0;
    private static Color[] bgColor = new Color[10];
    private InputStream reader;
    private String filename;
    private int stashType;
    private boolean itemError = false;
    private boolean pageError = false;
    private int borderIndex;
    private int borderColorindex;
    private int symbolIndex;
    private int symbolColorIndex;
    private String buttonName;

    public GDStashPage(InputStream reader, int stashType, int containerVersion, int w, boolean hardcore, String filename, int page, GDLog log) {
        super(1);
        this.reader = reader;
        this.filename = filename;
        this.stashType = stashType;
        this.width = w;
        if (stashType == 0) {
            this.readOldFormat(hardcore, page + 1, containerVersion);
        }
        if (stashType == 1) {
            this.readNewFormat(hardcore, page + 1, containerVersion, log);
        }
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

    @Override
    public Color getPageBGColor() {
        Color c = null;
        if (this.borderColorindex >= 0 && this.borderColorindex < bgColor.length) {
            c = bgColor[this.borderColorindex];
        }
        return c;
    }

    public boolean hasItemErrors() {
        return this.itemError;
    }

    public boolean hasPageErrors() {
        return this.pageError;
    }

    private void readNewFormat(boolean hardcore, int page, int containerVersion, GDLog log) {
        try {
            int val = 0;
            GDReader.Block block = new GDReader.Block();
            val = GDReader.readBlockStart(block);
            if (val != 0) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            this.width = GDReader.readEncInt(true);
            this.height = GDReader.readEncInt(true);
            int numItems = GDReader.readEncInt(true);
            this.items.clear();
            this.removedItems.clear();
            for (int i = 0; i < numItems; ++i) {
                GDItem item = new GDItem(this.reader, this.stashType, containerVersion, hardcore, this.filename, page, log);
                if (!item.hasErrors()) {
                    this.items.add(item);
                    continue;
                }
                this.removedItems.add(item);
                this.itemError = true;
            }
            if (containerVersion >= 9) {
                this.borderIndex = GDReader.readEncInt(true);
                this.borderColorindex = GDReader.readEncInt(true);
                this.symbolIndex = GDReader.readEncInt(true);
                this.symbolColorIndex = GDReader.readEncInt(true);
                this.buttonName = GDReader.readEncWideString();
            }
            GDReader.readBlockEnd(block);
            this.changed = false;
        }
        catch (Exception ex) {
            this.pageError = true;
            GDMsgLogger.addError(ex);
        }
    }

    private void readOldFormat(boolean hardcore, int page, int containerVersion) {
        try {
            int numItems = 0;
            int len = 0;
            while (len != -1) {
                len = GDReader.readUInt(this.reader);
                if (len == -1) continue;
                String s = GDReader.readString(this.reader, len);
                if (s.equals("sackWidth")) {
                    this.width = GDReader.readInt(this.reader);
                }
                if (s.equals("sackHeight")) {
                    this.height = GDReader.readInt(this.reader);
                }
                if (!s.equals("numItems")) continue;
                numItems = GDReader.readUInt(this.reader);
                break;
            }
            this.items.clear();
            for (int i = 0; i < numItems; ++i) {
                GDItem item = new GDItem(this.reader, this.stashType, containerVersion, hardcore, this.filename, page, null);
                if (!item.hasErrors()) {
                    this.items.add(item);
                    continue;
                }
                this.itemError = true;
            }
            this.removedItems.clear();
            this.changed = false;
        }
        catch (IOException ex) {
            this.pageError = true;
        }
    }

    public int getByteSize(int containerVersion) {
        int size = 0;
        size += 4;
        size += 4;
        size += 4;
        for (GDItem item : this.items) {
            size += item.getByteSize(containerVersion);
        }
        for (GDItem item : this.removedItems) {
            size += item.getByteSize(containerVersion);
        }
        if (containerVersion >= 9) {
            size += 4;
            size += 4;
            size += 4;
            size += 4;
            size += 4;
            if (this.buttonName != null) {
                size += this.buttonName.length() * 2;
            }
        }
        return size;
    }

    public void write(int containerVersion) throws IOException {
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 0);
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
        if (containerVersion >= 9) {
            GDWriter.writeInt(this.borderIndex);
            GDWriter.writeInt(this.borderColorindex);
            GDWriter.writeInt(this.symbolIndex);
            GDWriter.writeInt(this.symbolColorIndex);
            GDWriter.writeWideString(this.buttonName);
        }
        GDWriter.writeBlockEnd(block);
        this.changed = false;
    }

    public void writeOldFormat(FileOutputStream writer, Charset cs) throws IOException {
        writer.write(GDWriter.lengthToBytes4("sackWidth"));
        writer.write("sackWidth".getBytes(cs));
        writer.write(GDWriter.intToBytes4(this.width));
        writer.write(GDWriter.lengthToBytes4("sackHeight"));
        writer.write("sackHeight".getBytes(cs));
        writer.write(GDWriter.intToBytes4(this.height));
        writer.write(GDWriter.lengthToBytes4("numItems"));
        writer.write("numItems".getBytes(cs));
        int val = this.items.size() + this.removedItems.size();
        GDWriter.writeInt(val);
        writer.write(GDWriter.intToBytes4(val));
        for (GDItem item : this.items) {
            item.writeOldFormat(writer, cs);
        }
        for (GDItem item : this.removedItems) {
            item.writeOldFormat(writer, cs);
        }
        this.changed = false;
    }

    static {
        GDStashPage.bgColor[0] = null;
        GDStashPage.bgColor[1] = new Color(200, 0, 20);
        GDStashPage.bgColor[2] = new Color(170, 100, 0);
        GDStashPage.bgColor[3] = new Color(180, 130, 0);
        GDStashPage.bgColor[4] = new Color(140, 175, 0);
        GDStashPage.bgColor[5] = new Color(70, 140, 0);
        GDStashPage.bgColor[6] = new Color(0, 200, 170);
        GDStashPage.bgColor[7] = new Color(0, 75, 210);
        GDStashPage.bgColor[8] = new Color(75, 0, 200);
        GDStashPage.bgColor[9] = new Color(150, 30, 170);
    }
}

