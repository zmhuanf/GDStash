/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import org.gdstash.character.GDCharUISlot;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;

public class GDcharUISkillSet {
    private int skillSetID = 0;
    private GDCharUISlot[] slots;

    public GDcharUISkillSet(int numSlots) {
        this.slots = new GDCharUISlot[numSlots];
    }

    public void read(int containerVersion) throws IOException {
        if (containerVersion >= 7) {
            this.skillSetID = GDReader.readEncInt(true);
        }
        for (int i = 0; i < this.slots.length; ++i) {
            GDCharUISlot slot = new GDCharUISlot();
            slot.read();
            this.slots[i] = slot;
        }
    }

    public void write(int version) throws IOException {
        if (version >= 7) {
            GDWriter.writeInt(this.skillSetID);
        }
        for (int i = 0; i < this.slots.length; ++i) {
            this.slots[i].write();
        }
    }

    public int getByteSize(int version) {
        int size = 0;
        if (version >= 7) {
            size += 4;
        }
        for (int i = 0; i < this.slots.length; ++i) {
            size += this.slots[i].getByteSize();
        }
        return size;
    }
}

