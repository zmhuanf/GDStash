/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.character.GDcharUISkillSet;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDCharUISettings {
    public static final int VERSION_4 = 4;
    public static final int VERSION_5 = 5;
    public static final int VERSION_6 = 6;
    public static final int VERSION_7 = 7;
    private static final int BLOCK = 14;
    private int version;
    private byte equipmentSelection;
    private int skillWindowSelection;
    private byte skillSettingValid;
    private String[] primarySkill;
    private String[] secondarySkill;
    private byte[] skillActive;
    private int numSkillSet;
    private int slotsPerSet;
    private List<GDcharUISkillSet> skillSets = new LinkedList<GDcharUISkillSet>();
    private float cameraDistance;

    public GDCharUISettings() {
        this.primarySkill = new String[5];
        this.secondarySkill = new String[5];
        this.skillActive = new byte[5];
    }

    public void read() throws IOException {
        int i;
        int val = 0;
        GDReader.Block block = new GDReader.Block();
        val = GDReader.readBlockStart(block);
        if (val != 14) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.version = GDReader.readEncInt(true);
        if (this.version != 4 && this.version != 5 && this.version != 6 && this.version != 7) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.equipmentSelection = GDReader.readEncByte();
        this.skillWindowSelection = GDReader.readEncInt(true);
        this.skillSettingValid = GDReader.readEncByte();
        for (i = 0; i < this.primarySkill.length; ++i) {
            this.primarySkill[i] = GDReader.readEncString();
            this.secondarySkill[i] = GDReader.readEncString();
            this.skillActive[i] = GDReader.readEncByte();
        }
        if (this.version >= 7) {
            this.numSkillSet = GDReader.readEncInt(true);
            this.slotsPerSet = GDReader.readEncInt(true);
        } else {
            this.numSkillSet = 1;
            this.slotsPerSet = this.version >= 6 ? 47 : (this.version >= 5 ? 46 : 36);
        }
        this.skillSets.clear();
        for (i = 0; i < this.numSkillSet; ++i) {
            GDcharUISkillSet skillSet = new GDcharUISkillSet(this.slotsPerSet);
            skillSet.read(this.version);
            this.skillSets.add(skillSet);
        }
        this.cameraDistance = GDReader.readEncFloat(true);
        GDReader.readBlockEnd(block);
    }

    public void write() throws IOException {
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 14);
        GDWriter.writeInt(this.version);
        GDWriter.writeByte(this.equipmentSelection);
        GDWriter.writeInt(this.skillWindowSelection);
        GDWriter.writeByte(this.skillSettingValid);
        for (int i = 0; i < this.primarySkill.length; ++i) {
            GDWriter.writeString(this.primarySkill[i]);
            GDWriter.writeString(this.secondarySkill[i]);
            GDWriter.writeByte(this.skillActive[i]);
        }
        if (this.version >= 7) {
            GDWriter.writeInt(this.numSkillSet);
            GDWriter.writeInt(this.slotsPerSet);
        }
        for (GDcharUISkillSet set : this.skillSets) {
            if (set == null) continue;
            set.write(this.version);
        }
        GDWriter.writeFloat(this.cameraDistance);
        GDWriter.writeBlockEnd(block);
    }

    public int getByteSize() {
        int size = 0;
        size += 4;
        size += 4;
        size += 4;
        ++size;
        size += 4;
        ++size;
        for (int i = 0; i < this.primarySkill.length; ++i) {
            size += 4;
            if (this.primarySkill[i] != null) {
                size += this.primarySkill[i].length();
            }
            size += 4;
            if (this.secondarySkill[i] != null) {
                size += this.secondarySkill[i].length();
            }
            ++size;
        }
        if (this.version >= 7) {
            size += 4;
            size += 4;
        }
        for (GDcharUISkillSet set : this.skillSets) {
            if (set == null) continue;
            size += set.getByteSize(this.version);
        }
        size += 4;
        return size += 4;
    }
}

