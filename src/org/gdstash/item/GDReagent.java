/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.item;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.file.GDFileSize;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.item.GDReagentItem;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDLog;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDReagent
implements GDFileSize {
    private static final int BLOCK = 20;
    public static final int VERSION_1 = 1;
    private File file;
    private int key;
    private int version;
    private int saveVersion;
    private byte[] baModName;
    private String modName;
    private String dirName;
    private String displayModName;
    private List<GDReagentItem> items;
    private List<GDReagentItem> removedItems;
    String filename;
    private boolean hardcore;
    private boolean changed;
    private boolean itemError;
    private boolean stashError;

    public GDReagent(File file) {
        this(file, null);
    }

    public GDReagent(File file, GDLog log) {
        this.file = file;
        this.changed = false;
        this.itemError = false;
        this.stashError = false;
        this.items = new LinkedList<GDReagentItem>();
        this.removedItems = new LinkedList<GDReagentItem>();
        this.filename = file.getName().toUpperCase(GDConstants.LOCALE_US);
        this.hardcore = false;
        if (this.filename.endsWith(".BSH")) {
            this.hardcore = true;
        }
        if (this.filename.endsWith(".CSH")) {
            this.hardcore = true;
        }
        if (this.filename.endsWith(".DSH")) {
            this.hardcore = true;
        }
        if (this.filename.endsWith(".GSH")) {
            this.hardcore = true;
        }
    }

    public boolean hasChanged() {
        if (this.changed) {
            return true;
        }
        boolean change = false;
        for (GDReagentItem item : this.items) {
            change = change || item.hasChanged();
        }
        return change;
    }

    public void read(GDLog log) {
        String path = null;
        int val = 0;
        try (BufferedInputStream reader = new BufferedInputStream(new FileInputStream(this.file));){
            path = this.file.getCanonicalPath();
            GDReader.readEncFileToBuffer(this.file);
            this.key = GDReader.readKey();
            val = GDReader.readEncInt(true);
            if (val != 1) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            GDReader.Block block = new GDReader.Block();
            val = GDReader.readBlockStart(block);
            if (val != 20) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            this.version = GDReader.readEncInt(true);
            if (this.version != 1) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            val = GDReader.readEncInt(false);
            if (val != 0) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            this.baModName = GDReader.readEncStringBytes();
            this.modName = GDReader.convBytesToString(this.baModName);
            this.dirName = this.file.getParentFile().getCanonicalPath();
            this.dirName = this.dirName.length() > GDStashFrame.iniConfig.sectDir.savePath.length() ? this.dirName.substring(GDStashFrame.iniConfig.sectDir.savePath.length() + 1) : null;
            this.displayModName = this.modName == null ? null : (this.modName.length() == this.baModName.length ? this.modName : this.dirName);
            int numItems = GDReader.readEncInt(true);
            this.items.clear();
            this.removedItems.clear();
            for (int i = 0; i < numItems; ++i) {
                GDReagentItem item = new GDReagentItem(reader, this.version, this.hardcore, path, log);
                if (item.hasErrors()) {
                    this.removedItems.add(item);
                    this.itemError = true;
                    break;
                }
                this.items.add(item);
            }
            GDReader.readBlockEnd(block);
        }
        catch (FileNotFoundException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_NOT_FOUND", args);
                if (log == null) {
                    GDMsgLogger.addError(msg);
                } else {
                    log.addError(msg);
                }
            }
            if (log == null) {
                GDMsgLogger.addError(ex);
            } else {
                log.addError(ex);
            }
            this.stashError = true;
        }
        catch (FileVersionException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                if (log == null) {
                    GDMsgLogger.addError(msg);
                } else {
                    log.addError(msg);
                }
            }
            if (log == null) {
                GDMsgLogger.addInfo(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_UPDATE_GDSTASH"));
                GDMsgLogger.addError(ex);
            } else {
                log.addInfo(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_UPDATE_GDSTASH"));
                log.addError(ex);
            }
            this.stashError = true;
        }
        catch (Exception ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                if (log == null) {
                    GDMsgLogger.addError(msg);
                } else {
                    log.addError(msg);
                }
            }
            if (log == null) {
                GDMsgLogger.addError(ex);
            } else {
                log.addError(ex);
            }
            this.stashError = true;
        }
    }

    @Override
    public int getByteSize() {
        int size = 0;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        if (this.baModName != null) {
            size += this.baModName.length;
        }
        if (this.version >= 5) {
            ++size;
        }
        size += 4;
        for (GDReagentItem item : this.items) {
            size += item.getByteSize();
        }
        for (GDReagentItem item : this.removedItems) {
            size += item.getByteSize();
        }
        return size += 4;
    }

    private void createBuffer() throws IOException {
        GDWriter.reserveBuffer(this);
        GDWriter.writeInt(0x55555555);
        GDWriter.writeInt(1);
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 20);
        GDWriter.writeInt(this.version);
        GDWriter.writeInt(0);
        GDWriter.writeStringBytes(this.baModName);
        int size = this.items.size() + this.removedItems.size();
        GDWriter.writeInt(size);
        for (GDReagentItem item : this.items) {
            item.write();
        }
        for (GDReagentItem item : this.removedItems) {
            item.write();
        }
        GDWriter.writeBlockEnd(block);
    }

    public void write() throws IOException {
        this.createBuffer();
        String path = this.file.getParent() + GDConstants.FILE_SEPARATOR;
        String tname = "reagents.t";
        if (this.filename.endsWith(".BST")) {
            tname = "reagents.bt";
        }
        if (this.filename.endsWith(".BSH")) {
            tname = "reagents.bh";
        }
        if (this.filename.endsWith(".CST")) {
            tname = "reagents.ct";
        }
        if (this.filename.endsWith(".CSH")) {
            tname = "reagents.ch";
        }
        if (this.filename.endsWith(".DST")) {
            tname = "reagents.dt";
        }
        if (this.filename.endsWith(".DSH")) {
            tname = "reagents.dh";
        }
        if (this.filename.endsWith(".GSH")) {
            tname = "reagents.h";
        }
        File temp = new File(path + "temp_tmp.tmp");
        temp.createNewFile();
        GDWriter.writeBuffer(temp);
        File fCurr = new File(path + tname + String.format("%02d", 0));
        File fNew = null;
        for (int i = 9; i >= 0; --i) {
            fCurr = new File(path + tname + String.format("%02d", i));
            fNew = new File(path + tname + String.format("%02d", i + 1));
            if (!fCurr.exists()) continue;
            if (i == 9) {
                fCurr.delete();
                continue;
            }
            fCurr.renameTo(fNew);
        }
        this.file.renameTo(fCurr);
        temp.renameTo(this.file);
        this.changed = false;
    }
}

