/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.item;

import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBController;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillBonus;
import org.gdstash.db.DBSkillModifier;
import org.gdstash.db.DBStat;

public class ItemInfo {
    public List<DBStat> itemStats = new LinkedList<DBStat>();
    public List<DBStat> petStats = new LinkedList<DBStat>();
    public List<DBStat> componentStats = new LinkedList<DBStat>();
    public List<DBStat> completionStats = new LinkedList<DBStat>();
    public List<DBStat> enchantmentStats = new LinkedList<DBStat>();
    public List<DBStat> ascendantStats = new LinkedList<DBStat>();
    public List<DBSkillBonus> itemSkillBonuses = new LinkedList<DBSkillBonus>();
    public List<DBSkillBonus> componentSkillBonuses = new LinkedList<DBSkillBonus>();
    public List<DBSkillBonus> completionSkillBonuses = new LinkedList<DBSkillBonus>();
    public List<DBSkillBonus> ascendantSkillBonuses = new LinkedList<DBSkillBonus>();
    public List<DBSkillModifier> skillModifiers = new LinkedList<DBSkillModifier>();
    public List<Skill> itemSkills = new LinkedList<Skill>();
    public List<Skill> petSkills = new LinkedList<Skill>();
    public List<Skill> componentSkills = new LinkedList<Skill>();
    public List<Skill> completionSkills = new LinkedList<Skill>();

    public static class Skill {
        private DBSkill dbSkill;
        private int level;
        private DBController dbController;

        Skill(DBSkill skill, int level, DBController controller) {
            this.dbSkill = skill;
            this.dbController = controller;
            this.level = level > 0 ? level : 1;
        }

        Skill(DBSkill skill, int level) {
            this.dbSkill = skill;
            this.dbController = null;
            this.level = level > 0 ? level : 1;
        }

        public DBSkill getSkill() {
            return this.dbSkill;
        }

        public DBController getController() {
            return this.dbController;
        }

        public String getControllerTriggerType() {
            if (this.dbController == null) {
                return null;
            }
            return this.dbController.getTriggerType();
        }

        public int getControllerTriggerChance() {
            if (this.dbController == null) {
                return 0;
            }
            return this.dbController.getTriggerChance();
        }

        public int getLevel() {
            return this.level;
        }
    }
}

