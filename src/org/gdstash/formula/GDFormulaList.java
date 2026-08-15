/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.formula;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBItem;
import org.gdstash.file.GDParseException;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.formula.GDFormulaEntry;
import org.gdstash.item.GDItem;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDFormulaList {
    private static final String FORMULAS_VERSION = "formulasVersion";
    private static final String NUM_ENTRIES = "numEntries";
    private static final String EXPANSION_STATUS = "expansionStatus";
    private static final String ITEM_NAME = "itemName";
    private static final String FORMULA_READ = "formulaRead";
    private File file;
    private String filename;
    private boolean hardcore;
    private boolean error;
    private byte[] beginBlock;
    private int version;
    private int numEntries;
    private byte expansionStatus;
    private byte[] endBlock;
    private List<GDFormulaEntry> entries;

    public GDFormulaList(File file) {
        this.file = file;
        this.filename = file.getName().toUpperCase(GDConstants.LOCALE_US);
        this.hardcore = false;
        if (this.filename.endsWith(".BSH")) {
            this.hardcore = true;
        }
        if (this.filename.endsWith(".CSH")) {
            this.hardcore = true;
        }
        if (this.filename.endsWith(".GSH")) {
            this.hardcore = true;
        }
        this.entries = new LinkedList<GDFormulaEntry>();
    }

    public boolean hasErrors() {
        return this.error;
    }

    public void addBlueprints() {
        List<DBItem> bp = DBItem.getBlueprints();
        for (DBItem item : bp) {
            boolean found = false;
            for (GDFormulaEntry entry : this.entries) {
                if (!entry.getFormulaID().equals(item.getItemID())) continue;
                found = true;
                break;
            }
            if (found) continue;
            GDFormulaEntry entry = new GDFormulaEntry(item.getItemID());
            this.entries.add(entry);
        }
    }

    public List<GDItem> getItems() {
        LinkedList<GDItem> items = new LinkedList<GDItem>();
        for (GDFormulaEntry entry : this.entries) {
            DBItem dbi = DBItem.get(entry.getFormulaID());
            GDItem item = new GDItem(dbi);
            items.add(item);
        }
        return items;
    }

    public void read() {
        Object path = null;
        this.error = false;
        this.entries.clear();
        try (BufferedInputStream reader = new BufferedInputStream(new FileInputStream(this.file));){
            String s = null;
            boolean len = false;
            s = GDReader.readString(reader);
            if (!"begin_block".equals(s)) {
                Object[] args = new Object[]{"begin_block", path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                throw new GDParseException(msg, 0L);
            }
            this.beginBlock = GDReader.readBytes4(reader);
            s = GDReader.readString(reader);
            if (!FORMULAS_VERSION.equals(s)) {
                Object[] args = new Object[]{FORMULAS_VERSION, path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                throw new GDParseException(msg, 0L);
            }
            this.version = GDReader.readUInt(reader);
            if (this.version != 2 && this.version != 3) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            s = GDReader.readString(reader);
            if (!NUM_ENTRIES.equals(s)) {
                Object[] args = new Object[]{NUM_ENTRIES, path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                throw new GDParseException(msg, 0L);
            }
            this.numEntries = GDReader.readUInt(reader);
            if (this.version >= 3) {
                s = GDReader.readString(reader);
                if (!EXPANSION_STATUS.equals(s)) {
                    Object[] args = new Object[]{EXPANSION_STATUS, path};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                    throw new GDParseException(msg, 0L);
                }
                this.expansionStatus = GDReader.readByte(reader);
            }
            String name = null;
            int fRead = 0;
            for (int i = 0; i < this.numEntries; ++i) {
                Object[] args;
                s = GDReader.readString(reader);
                if (!ITEM_NAME.equals(s)) {
                    args = new Object[]{ITEM_NAME, path};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                    throw new GDParseException(msg, 0L);
                }
                name = GDReader.readString(reader);
                s = GDReader.readString(reader);
                if (!FORMULA_READ.equals(s)) {
                    args = new Object[]{FORMULA_READ, path};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                    throw new GDParseException(msg, 0L);
                }
                fRead = GDReader.readUInt(reader);
                GDFormulaEntry entry = new GDFormulaEntry(name, fRead);
                this.entries.add(entry);
            }
            s = GDReader.readString(reader);
            if (!"end_block".equals(s)) {
                Object[] args = new Object[]{"end_block", path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                throw new GDParseException(msg, 0L);
            }
            this.endBlock = GDReader.readBytes4(reader);
        }
        catch (FileNotFoundException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_NOT_FOUND", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addError(ex);
            this.error = true;
        }
        catch (FileVersionException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addInfo(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_UPDATE_GDSTASH"));
            GDMsgLogger.addError(ex);
            this.error = true;
        }
        catch (Exception ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addError(ex);
            this.error = true;
        }
    }

    public void write() throws IOException {
        String msg;
        Object[] args;
        String path = this.file.getParent() + GDConstants.FILE_SEPARATOR;
        String tname = "formulas.t";
        if (this.filename.endsWith(".BST")) {
            tname = "formulas.bt";
        }
        if (this.filename.endsWith(".BSH")) {
            tname = "formulas.bh";
        }
        if (this.filename.endsWith(".CST")) {
            tname = "formulas.ct";
        }
        if (this.filename.endsWith(".CSH")) {
            tname = "formulas.ch";
        }
        if (this.filename.endsWith(".DST")) {
            tname = "formulas.dt";
        }
        if (this.filename.endsWith(".DSH")) {
            tname = "formulas.dh";
        }
        if (this.filename.endsWith(".GSH")) {
            tname = "formulas.h";
        }
        File temp = new File(path + "temp_tmp.tmp");
        temp.createNewFile();
        Object s = null;
        try (BufferedOutputStream writer = new BufferedOutputStream(new FileOutputStream(temp));){
            GDWriter.writeString(writer, "begin_block");
            GDWriter.writeBytes(writer, this.beginBlock);
            GDWriter.writeString(writer, FORMULAS_VERSION);
            GDWriter.writeInt(writer, this.version);
            GDWriter.writeString(writer, NUM_ENTRIES);
            GDWriter.writeInt(writer, this.entries.size());
            if (this.version == 3) {
                GDWriter.writeString(writer, EXPANSION_STATUS);
                GDWriter.writeByte(writer, this.expansionStatus);
            }
            for (GDFormulaEntry entry : this.entries) {
                GDWriter.writeString(writer, ITEM_NAME);
                GDWriter.writeString(writer, entry.getFormulaID());
                GDWriter.writeString(writer, FORMULA_READ);
                GDWriter.writeInt(writer, entry.getFormulaRead());
            }
            GDWriter.writeString(writer, "end_block");
            GDWriter.writeBytes(writer, this.endBlock);
            ((OutputStream)writer).flush();
        }
        catch (FileNotFoundException ex) {
            if (path != null) {
                args = new Object[]{path};
                msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_NOT_FOUND", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addError(ex);
            this.error = true;
        }
        catch (Exception ex) {
            if (path != null) {
                args = new Object[]{path};
                msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addError(ex);
            this.error = true;
        }
        if (this.error) {
            return;
        }
        File fCurr = new File(path + tname + String.format("%02d", 0));
        File fNew = null;
        for (int count = 9; count >= 0; --count) {
            fCurr = new File(path + tname + String.format("%02d", count));
            fNew = new File(path + tname + String.format("%02d", count + 1));
            if (!fCurr.exists()) continue;
            if (count == 9) {
                fCurr.delete();
                continue;
            }
            fCurr.renameTo(fNew);
        }
        this.file.renameTo(fCurr);
        temp.renameTo(this.file);
    }

    public void write2() throws IOException {
        String path = this.file.getParent() + GDConstants.FILE_SEPARATOR;
        String tname = "formulas.t";
        if (this.filename.endsWith(".BST")) {
            tname = "formulas.bt";
        }
        if (this.filename.endsWith(".BSH")) {
            tname = "formulas.bh";
        }
        if (this.filename.endsWith(".CST")) {
            tname = "formulas.ct";
        }
        if (this.filename.endsWith(".CSH")) {
            tname = "formulas.ch";
        }
        if (this.filename.endsWith(".DST")) {
            tname = "formulas.dt";
        }
        if (this.filename.endsWith(".DSH")) {
            tname = "formulas.dh";
        }
        if (this.filename.endsWith(".GSH")) {
            tname = "formulas.h";
        }
        File fCurr = new File(path + tname + String.format("%02d", 0));
        File fNew = null;
        for (int count = 9; count >= 0; --count) {
            fCurr = new File(path + tname + String.format("%02d", count));
            fNew = new File(path + tname + String.format("%02d", count + 1));
            if (!fCurr.exists()) continue;
            if (count == 9) {
                fCurr.delete();
                continue;
            }
            fCurr.renameTo(fNew);
        }
        GDWriter.copyFile(this.file, fCurr);
        try (BufferedOutputStream writer = new BufferedOutputStream(new FileOutputStream(this.file));){
            GDWriter.writeString(writer, "begin_block");
            GDWriter.writeBytes(writer, this.beginBlock);
            GDWriter.writeString(writer, FORMULAS_VERSION);
            GDWriter.writeInt(writer, this.version);
            GDWriter.writeString(writer, NUM_ENTRIES);
            GDWriter.writeInt(writer, this.entries.size());
            if (this.version == 3) {
                GDWriter.writeString(writer, EXPANSION_STATUS);
                GDWriter.writeByte(writer, this.expansionStatus);
            }
            for (GDFormulaEntry entry : this.entries) {
                GDWriter.writeString(writer, ITEM_NAME);
                GDWriter.writeString(writer, entry.getFormulaID());
                GDWriter.writeString(writer, FORMULA_READ);
                GDWriter.writeInt(writer, entry.getFormulaRead());
            }
            GDWriter.writeString(writer, "end_block");
            GDWriter.writeBytes(writer, this.endBlock);
            ((OutputStream)writer).flush();
        }
        catch (FileNotFoundException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_NOT_FOUND", args);
                GDMsgLogger.addError(msg);
            }
            this.error = true;
            throw ex;
        }
        catch (IOException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                GDMsgLogger.addError(msg);
            }
            this.error = true;
            GDWriter.copyFile(fCurr, this.file);
            throw ex;
        }
    }
}

