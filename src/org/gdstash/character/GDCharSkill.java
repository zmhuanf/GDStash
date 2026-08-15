/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import org.gdstash.db.DBSkill;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;

public class GDCharSkill {
    private String name;
    private String autoCastSkill;
    private String autoCastController;
    private int level;
    private int devotionLevel;
    private int experience;
    private int active_int;
    private byte active_byte;
    private byte enabled;
    private byte locked;
    private byte transition;
    private int subLevel;
    private DBSkill dbSkill;

    public GDCharSkill() {
    }

    public GDCharSkill(String skillID, int level) {
        this.name = skillID;
        this.level = level;
        this.enabled = 1;
        this.devotionLevel = 0;
        this.experience = 0;
        this.active_int = 0;
        this.active_byte = 0;
        this.locked = 0;
        this.transition = 0;
        this.autoCastSkill = null;
        this.autoCastController = null;
        this.subLevel = 0;
        if (this.name != null) {
            this.dbSkill = DBSkill.get(this.name);
        }
    }

    public String getID() {
        return this.name;
    }

    public int getLevel() {
        if (this.isDevotion()) {
            if (this.level == 0) {
                return 0;
            }
            return this.devotionLevel;
        }
        return this.level;
    }

    public int getSkillLevel() {
        return this.level;
    }

    public int getDevotionLevel() {
        return this.devotionLevel;
    }

    public int getMaxLevel() {
        if (this.dbSkill == null) {
            return 0;
        }
        return this.dbSkill.getMaxLevel();
    }

    public boolean isMastery() {
        if (this.dbSkill == null) {
            return false;
        }
        return this.dbSkill.isMastery();
    }

    public boolean isDevotion() {
        if (this.dbSkill == null) {
            return false;
        }
        return this.dbSkill.isDevotion();
    }

    public boolean isEnabled() {
        return this.enabled == 1;
    }

    public String getMasteryID() {
        if (this.dbSkill == null) {
            return null;
        }
        return this.dbSkill.getMasteryID();
    }

    public String getSkillName() {
        if (this.dbSkill == null) {
            return null;
        }
        return this.dbSkill.getName();
    }

    public String getAutoCastSkill() {
        return this.autoCastSkill;
    }

    public String getAutoCastController() {
        return this.autoCastController;
    }

    public void setLevel(int level) {
        if (this.isDevotion()) {
            if (this.devotionLevel == level) {
                return;
            }
            this.devotionLevel = level > this.dbSkill.getMaxLevel() ? this.dbSkill.getMaxLevel() : level;
            this.level = this.devotionLevel > 0 ? 1 : 0;
            this.experience = this.dbSkill.getXPForLevel(this.devotionLevel);
        } else {
            this.level = level;
        }
    }

    public void setAutoCastSkill(String autoCastSkill) {
        this.autoCastSkill = autoCastSkill;
    }

    public void setAutoCastController(String autoCastController) {
        this.autoCastController = autoCastController;
    }

    public void read(int version) throws IOException {
        if (version <= 6) {
            this.name = GDReader.readEncString();
            this.level = GDReader.readEncInt(true);
            this.enabled = GDReader.readEncByte();
            this.devotionLevel = GDReader.readEncInt(true);
            this.experience = GDReader.readEncInt(true);
            this.active_int = GDReader.readEncInt(true);
            this.locked = GDReader.readEncByte();
            this.transition = GDReader.readEncByte();
            this.autoCastSkill = GDReader.readEncString();
            this.autoCastController = GDReader.readEncString();
        }
        if (version >= 7) {
            this.name = GDReader.readEncString();
            this.level = GDReader.readEncInt(true);
            this.enabled = GDReader.readEncByte();
            this.locked = GDReader.readEncByte();
            this.devotionLevel = GDReader.readEncInt(true);
            this.experience = GDReader.readEncInt(true);
            this.subLevel = GDReader.readEncInt(true);
            this.active_byte = GDReader.readEncByte();
            this.transition = GDReader.readEncByte();
            this.autoCastSkill = GDReader.readEncString();
            this.autoCastController = GDReader.readEncString();
        }
        if (this.name != null) {
            this.dbSkill = DBSkill.get(this.name);
        }
    }

    public void write(int version) throws IOException {
        if (version <= 6) {
            GDWriter.writeString(this.name);
            GDWriter.writeInt(this.level);
            GDWriter.writeByte(this.enabled);
            GDWriter.writeInt(this.devotionLevel);
            GDWriter.writeInt(this.experience);
            GDWriter.writeInt(this.active_int);
            GDWriter.writeByte(this.locked);
            GDWriter.writeByte(this.transition);
            GDWriter.writeString(this.autoCastSkill);
            GDWriter.writeString(this.autoCastController);
        }
        if (version >= 7) {
            GDWriter.writeString(this.name);
            GDWriter.writeInt(this.level);
            GDWriter.writeByte(this.enabled);
            GDWriter.writeByte(this.locked);
            GDWriter.writeInt(this.devotionLevel);
            GDWriter.writeInt(this.experience);
            GDWriter.writeInt(this.subLevel);
            GDWriter.writeByte(this.active_byte);
            GDWriter.writeByte(this.transition);
            GDWriter.writeString(this.autoCastSkill);
            GDWriter.writeString(this.autoCastController);
        }
    }

    public int getByteSize(int version) {
        int size = 0;
        size += 4;
        if (this.name != null) {
            size += this.name.length();
        }
        size += 4;
        ++size;
        size += 4;
        size += 4;
        if (version >= 7) {
            size += 4;
        }
        if (version <= 6) {
            size += 4;
        }
        if (version >= 7) {
            ++size;
        }
        ++size;
        ++size;
        size += 4;
        if (this.autoCastSkill != null) {
            size += this.autoCastSkill.length();
        }
        size += 4;
        if (this.autoCastController != null) {
            size += this.autoCastController.length();
        }
        return size;
    }
}

