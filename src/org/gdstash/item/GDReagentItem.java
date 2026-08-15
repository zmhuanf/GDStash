/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.item;

import java.io.IOException;
import java.io.InputStream;
import org.gdstash.file.GDFileSize;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDLog;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDReagentItem
implements GDFileSize {
    private static final int BLOCK = 0;
    private String itemID;
    private int count;
    private boolean changed = false;
    private InputStream reader;
    private boolean error = false;
    private String filename;

    public GDReagentItem(InputStream reader, int containerVersion, boolean hardcore, String filename, GDLog log) {
        this.filename = filename;
        this.reader = reader;
        GDLog tLog = new GDLog();
        this.read(containerVersion, tLog);
        if (log == null) {
            GDMsgLogger.addLog(tLog);
        } else {
            log.addLog(tLog);
        }
    }

    public String getItemID() {
        return this.itemID;
    }

    public int getStackCount() {
        return this.count;
    }

    public boolean hasChanged() {
        return this.changed;
    }

    public boolean hasErrors() {
        return this.error;
    }

    public void setItemID(String itemID) {
        this.itemID = itemID;
    }

    public void setStackCount(int count) {
        this.count = count;
    }

    private void read(int containerVersion, GDLog log) {
        try {
            String s = null;
            int i = 0;
            GDReader.Block block = new GDReader.Block();
            int val = GDReader.readBlockStart(block);
            if (val != 0) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            s = GDReader.readEncString();
            this.setItemID(s);
            i = GDReader.readEncInt(true);
            this.setStackCount(i);
            GDReader.readBlockEnd(block);
        }
        catch (IOException ex) {
            if (this.getItemID() != null) {
                Object[] args = new Object[]{this.filename, this.getItemID()};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_ITEM", args);
                log.addError(msg);
            } else {
                Object[] args = new Object[]{this.filename};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_ITEM_UNKNOWN", args);
                log.addError(msg);
            }
            this.error = true;
        }
    }

    @Override
    public int getByteSize() {
        int size = 0;
        String s = null;
        size += 4;
        size += 4;
        size += 4;
        s = this.getItemID();
        if (s != null) {
            size += s.length();
        }
        size += 4;
        return size += 4;
    }

    public void write() throws IOException {
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 0);
        GDWriter.writeString(this.getItemID());
        GDWriter.writeInt(this.getStackCount());
        GDWriter.writeBlockEnd(block);
        this.changed = false;
    }
}

