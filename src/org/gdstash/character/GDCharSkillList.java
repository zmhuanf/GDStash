/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharItemSkill;
import org.gdstash.character.GDCharSkill;
import org.gdstash.character.GDCharSubSkill;
import org.gdstash.db.DBSkillTree;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.ui.character.GDCharMasteryImagePane;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDCharSkillList {
    private static final int BLOCK = 8;
    private static final int VERSION_5 = 5;
    private static final int VERSION_6 = 6;
    private static final int VERSION_7 = 7;
    private static final int VERSION_8 = 8;
    private int version;
    private List<GDCharSkill> charSkills = new LinkedList<GDCharSkill>();
    private List<GDCharItemSkill> itemSkills = new LinkedList<GDCharItemSkill>();
    private int masteriesAllowed;
    private int skillReclamationPointsUsed;
    private int devotionReclamationPointsUsed;
    private List<GDCharSubSkill> subSkills = new LinkedList<GDCharSubSkill>();
    private boolean changed;

    public int getSkillReclaimPoints() {
        return this.skillReclamationPointsUsed;
    }

    public int getDevotionReclaimPoints() {
        return this.devotionReclamationPointsUsed;
    }

    public List<GDCharSkill> getMasteries() {
        LinkedList<GDCharSkill> masteries = new LinkedList<GDCharSkill>();
        if (this.charSkills != null) {
            for (GDCharSkill skill : this.charSkills) {
                if (!skill.isMastery()) continue;
                masteries.add(skill);
            }
        }
        return masteries;
    }

    public List<GDCharSkill> getCharSkillList() {
        return this.charSkills;
    }

    public List<GDCharSkill> getSkillsByMastery(String masteryID) {
        LinkedList<GDCharSkill> list = new LinkedList<GDCharSkill>();
        if (this.charSkills != null) {
            for (GDCharSkill skill : this.charSkills) {
                if (skill.getMasteryID() == null || !skill.getMasteryID().equals(masteryID)) continue;
                list.add(skill);
            }
        }
        return list;
    }

    public List<GDCharSkill> getDevotions() {
        LinkedList<GDCharSkill> devotions = new LinkedList<GDCharSkill>();
        if (this.charSkills != null) {
            for (GDCharSkill skill : this.charSkills) {
                if (!skill.isDevotion() || skill.getSkillLevel() <= 0) continue;
                devotions.add(skill);
            }
        }
        return devotions;
    }

    public int getSkillMaxLevel(String skillID) {
        int maxLevel = 0;
        if (this.charSkills != null) {
            for (GDCharSkill skill : this.charSkills) {
                if (!skill.getID().equals(skillID)) continue;
                maxLevel = skill.getMaxLevel();
                break;
            }
        }
        return maxLevel;
    }

    public boolean hasChanged() {
        return this.changed;
    }

    public void setSkillReclaimPoints(int skillReclamationPointsUsed) {
        this.skillReclamationPointsUsed = skillReclamationPointsUsed;
        this.changed = true;
    }

    public void setDevotionReclaimPoints(int devotionReclamationPointsUsed) {
        this.devotionReclamationPointsUsed = devotionReclamationPointsUsed;
        this.changed = true;
    }

    public void setSkillLevel(GDChar.SkillInfo[] infos) {
        if (infos == null) {
            return;
        }
        block0: for (int i = 0; i < infos.length; ++i) {
            for (GDCharSkill skill : this.charSkills) {
                if (!skill.getID().equals(infos[i].id)) continue;
                skill.setLevel(infos[i].points);
                continue block0;
            }
        }
        this.changed = true;
    }

    public void setMasterySkills(String masteryID, List<GDCharMasteryImagePane.Skill> list) {
        Object cs;
        if (list == null) {
            return;
        }
        if (list.isEmpty()) {
            return;
        }
        if (this.charSkills == null) {
            return;
        }
        LinkedList<GDCharSkill> newList = new LinkedList<GDCharSkill>();
        for (GDCharSkill skill : this.charSkills) {
            if (skill.getMasteryID() == null) {
                newList.add(skill);
                continue;
            }
            if (!skill.getMasteryID().equals(masteryID)) {
                newList.add(skill);
                continue;
            }
            GDCharMasteryImagePane.Skill match = null;
            for (GDCharMasteryImagePane.Skill mps : list) {
                if (!mps.skill.getSkillID().equals(skill.getID())) continue;
                match = mps;
                break;
            }
            if (match == null || match.skillLevel <= 0) continue;
            cs = new GDCharSkill(match.skill.getSkillID(), match.skillLevel);
            if (skill.getAutoCastController() != null) {
                ((GDCharSkill)cs).setAutoCastController(skill.getAutoCastController());
            }
            if (skill.getAutoCastSkill() != null) {
                ((GDCharSkill)cs).setAutoCastSkill(skill.getAutoCastSkill());
            }
            newList.add((GDCharSkill)cs);
        }
        for (GDCharMasteryImagePane.Skill mps : list) {
            if (mps.skillLevel == 0) continue;
            boolean found = false;
            for (GDCharSkill skill : newList) {
                if (!mps.skill.getSkillID().equals(skill.getID())) continue;
                found = true;
                break;
            }
            if (found) continue;
            cs = new GDCharSkill(mps.skill.getSkillID(), mps.skillLevel);
            newList.add((GDCharSkill)cs);
        }
        this.charSkills = newList;
        this.changed = true;
    }

    public void setMasteriesAllowed(int num) {
        this.masteriesAllowed = num;
    }

    public int refundMastery(String masteryID) {
        if (masteryID == null) {
            return 0;
        }
        DBSkillTree tree = DBSkillTree.getBySkillID(masteryID);
        if (tree == null) {
            return 0;
        }
        int points = 0;
        Iterator<GDCharSkill> itSkill = this.charSkills.iterator();
        while (itSkill.hasNext()) {
            GDCharSkill skill = itSkill.next();
            if (!tree.getSkillIDList().contains(skill.getID())) continue;
            if (!tree.isGrantedSkill(skill.getID())) {
                points += skill.getSkillLevel();
            }
            itSkill.remove();
        }
        return points;
    }

    public void read() throws IOException {
        Object skill;
        int i;
        int val = 0;
        GDReader.Block block = new GDReader.Block();
        val = GDReader.readBlockStart(block);
        if (val != 8) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.version = GDReader.readEncInt(true);
        if (this.version != 5 && this.version != 6 && this.version != 7 && this.version != 8) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.charSkills.clear();
        val = GDReader.readEncInt(true);
        for (i = 0; i < val; ++i) {
            skill = new GDCharSkill();
            ((GDCharSkill)skill).read(this.version);
            this.charSkills.add((GDCharSkill)skill);
        }
        this.masteriesAllowed = GDReader.readEncInt(true);
        this.skillReclamationPointsUsed = GDReader.readEncInt(true);
        this.devotionReclamationPointsUsed = GDReader.readEncInt(true);
        this.itemSkills.clear();
        val = GDReader.readEncInt(true);
        for (i = 0; i < val; ++i) {
            skill = new GDCharItemSkill();
            ((GDCharItemSkill)skill).read();
            this.itemSkills.add((GDCharItemSkill)skill);
        }
        if (this.version >= 6) {
            this.subSkills.clear();
            val = GDReader.readEncInt(true);
            for (i = 0; i < val; ++i) {
                skill = new GDCharSubSkill();
                ((GDCharSubSkill)skill).read();
                this.subSkills.add((GDCharSubSkill)skill);
            }
        }
        GDReader.readBlockEnd(block);
        this.changed = false;
    }

    public void write() throws IOException {
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 8);
        GDWriter.writeInt(this.version);
        int val = this.charSkills.size();
        GDWriter.writeInt(val);
        for (GDCharSkill gDCharSkill : this.charSkills) {
            if (gDCharSkill == null) continue;
            gDCharSkill.write(this.version);
        }
        GDWriter.writeInt(this.masteriesAllowed);
        GDWriter.writeInt(this.skillReclamationPointsUsed);
        GDWriter.writeInt(this.devotionReclamationPointsUsed);
        val = this.itemSkills.size();
        GDWriter.writeInt(val);
        for (GDCharItemSkill gDCharItemSkill : this.itemSkills) {
            if (gDCharItemSkill == null) continue;
            gDCharItemSkill.write();
        }
        if (this.version >= 6) {
            val = this.subSkills.size();
            GDWriter.writeInt(val);
            for (GDCharSubSkill gDCharSubSkill : this.subSkills) {
                if (gDCharSubSkill == null) continue;
                gDCharSubSkill.write();
            }
        }
        GDWriter.writeBlockEnd(block);
        this.changed = false;
    }

    public int getByteSize() {
        int size = 0;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        for (GDCharSkill gDCharSkill : this.charSkills) {
            if (gDCharSkill == null) continue;
            size += gDCharSkill.getByteSize(this.version);
        }
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        for (GDCharItemSkill gDCharItemSkill : this.itemSkills) {
            if (gDCharItemSkill == null) continue;
            size += gDCharItemSkill.getByteSize();
        }
        if (this.version >= 6) {
            size += 4;
            for (GDCharSubSkill gDCharSubSkill : this.subSkills) {
                if (gDCharSubSkill == null) continue;
                size += gDCharSubSkill.getByteSize();
            }
        }
        return size += 4;
    }
}

