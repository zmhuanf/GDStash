/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.item;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBItem;
import org.gdstash.db.ItemClass;
import org.gdstash.file.GDFileSize;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDLog;
import org.gdstash.util.GDMsgFormatter;

public class GDTransmuteType
implements GDFileSize {
    private static final int BLOCK = 0;
    private int itemType;
    private List<String> items = new LinkedList<String>();

    public GDTransmuteType() {
    }

    public GDTransmuteType(int itemType) {
        this();
        this.itemType = itemType;
    }

    public int getTransmuteType() {
        return this.itemType;
    }

    public void insertItem(DBItem item) {
        if (item == null) {
            return;
        }
        int type = ItemClass.getTransmuteType(item.getItemClass());
        String meshID = item.getMeshID();
        String baseID = item.getBaseTextureID();
        String bumpID = item.getBumpTextureID();
        String glowID = item.getGlowTextureID();
        String shaderID = item.getShaderID();
        String itemID = item.getItemID();
        int level = item.getItemLevel();
        if (type != this.itemType) {
            return;
        }
        if (meshID == null) {
            return;
        }
        if (meshID.equals("items/gearaccessories/medals/medal_visible.msh")) {
            return;
        }
        if (itemID == null) {
            return;
        }
        if (item.isEnemyOnly()) {
            return;
        }
        boolean found = false;
        Iterator<String> iter = this.items.iterator();
        while (iter.hasNext()) {
            String s = iter.next();
            DBItem dbi = DBItem.get(s);
            if (dbi == null) continue;
            if (itemID.equals(dbi.getItemID())) {
                found = true;
                break;
            }
            if (!meshID.equals(dbi.getMeshID())) continue;
            String base2 = dbi.getBaseTextureID();
            String bump2 = dbi.getBumpTextureID();
            String glow2 = dbi.getGlowTextureID();
            String shader2 = dbi.getShaderID();
            boolean baseFound = false;
            boolean bumpFound = false;
            boolean glowFound = false;
            boolean shaderFound = false;
            if (baseID == null) {
                if (base2 == null) {
                    baseFound = true;
                }
            } else if (baseID.equals(base2)) {
                baseFound = true;
            }
            if (bumpID == null) {
                if (bump2 == null) {
                    bumpFound = true;
                }
            } else if (bumpID.equals(bump2)) {
                bumpFound = true;
            }
            if (glowID == null) {
                if (glow2 == null) {
                    glowFound = true;
                }
            } else if (glowID.equals(glow2)) {
                glowFound = true;
            }
            if (shaderID == null) {
                if (shader2 == null) {
                    shaderFound = true;
                }
            } else if (shaderID.equals(shader2)) {
                shaderFound = true;
            }
            if (!baseFound || !bumpFound || !glowFound || !shaderFound) continue;
            if (level < dbi.getItemLevel()) {
                iter.remove();
                continue;
            }
            found = true;
            break;
        }
        if (!found) {
            this.items.add(itemID);
        }
    }

    public void removeItem(DBItem item) {
        if (item == null) {
            return;
        }
        int type = ItemClass.getTransmuteType(item.getItemClass());
        String meshID = item.getMeshID();
        String baseID = item.getBaseTextureID();
        String bumpID = item.getBumpTextureID();
        String itemID = item.getItemID();
        int level = item.getItemLevel();
        if (type != this.itemType) {
            return;
        }
        Iterator<String> iter = this.items.iterator();
        while (iter.hasNext()) {
            String s = iter.next();
            if (!itemID.equals(s)) continue;
            iter.remove();
            break;
        }
    }

    public void read(GDLog log) throws IOException {
        GDReader.Block block = new GDReader.Block();
        int val = GDReader.readBlockStart(block);
        if (val != 0) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.itemType = GDReader.readEncInt(true);
        int numItems = GDReader.readEncInt(true);
        this.items.clear();
        for (int i = 0; i < numItems; ++i) {
            String itemName = GDReader.readEncString();
            this.items.add(itemName);
        }
        GDReader.readBlockEnd(block);
    }

    @Override
    public int getByteSize() {
        int size = 0;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        for (String s : this.items) {
            size += 4;
            size += s.length();
        }
        return size += 4;
    }

    public void write() throws IOException {
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 0);
        GDWriter.writeInt(this.itemType);
        GDWriter.writeInt(this.items.size());
        for (String s : this.items) {
            GDWriter.writeString(s);
        }
        GDWriter.writeBlockEnd(block);
    }
}

