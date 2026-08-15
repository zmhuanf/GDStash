/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.description;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBAffix;
import org.gdstash.db.DBController;
import org.gdstash.db.DBItem;
import org.gdstash.db.DBPet;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillBonus;
import org.gdstash.db.DBSkillModifier;
import org.gdstash.db.DBStashItem;
import org.gdstash.db.DBStat;
import org.gdstash.description.AffixComparator;
import org.gdstash.description.BonusDetail;
import org.gdstash.description.BonusInfo;
import org.gdstash.description.BonusInfoSort;
import org.gdstash.description.ItemComparator;
import org.gdstash.item.GDItem;
import org.gdstash.item.ItemInfo;
import org.gdstash.util.GDColor;
import org.gdstash.util.GDMsgFormatter;

public class DetailComposer {
    public static final String GD_NEWLINE = "{^n}";
    public static final String HTML_HTMLTAG_START = "<html>";
    public static final String HTML_HTMLTAG_END = "</html>";
    public static final String HTML_NEWLINE = "<br>";
    public static final String HTML_LIST_UNSORTED_START = "<ul>";
    public static final String HTML_LIST_UNSORTED_END = "</ul>";
    public static final String HTML_LISTITEM_START = "<li>";
    public static final String HTML_LISTITEM_END = "</li>";
    public static final int DETAIL_ITEM = 1;
    public static final int DETAIL_COMPONENT = 2;
    public static final int DETAIL_ASCENDANT = 3;
    private static AffixComparator compAffix = new AffixComparator();
    private static ItemComparator compItem = new ItemComparator();
    public String preText = null;
    public List<BonusDetail> bonuses = new LinkedList<BonusDetail>();
    public List<BonusInfoSort> sorted;

    public void add(BonusDetail bonus) {
        if (bonus == null) {
            return;
        }
        if (bonus.infos == null) {
            return;
        }
        if (bonus.infos.size() > 0) {
            this.bonuses.add(bonus);
        }
    }

    public void add(DetailComposer composer) {
        if (composer == null) {
            return;
        }
        if (composer.bonuses == null) {
            return;
        }
        if (composer.bonuses.size() > 0) {
            this.bonuses.addAll(composer.bonuses);
        }
    }

    private void sortAffixBonuses() {
        this.sorted = new LinkedList<BonusInfoSort>();
        BonusInfoSort sort = null;
        for (BonusDetail bonus : this.bonuses) {
            for (BonusInfo info : bonus.infos) {
                sort = new BonusInfoSort(bonus, info);
                this.sorted.add(sort);
            }
        }
        Collections.sort(this.sorted, compAffix);
    }

    public String getAffixText() {
        boolean bracket;
        this.sortAffixBonuses();
        String s = this.preText;
        boolean separator = bracket = this.preText.indexOf("[") != -1;
        int count = 0;
        for (BonusInfoSort sort : this.sorted) {
            if (count > 0 && (sort.info.dmgChance || sort.info.dmgGlobal || sort.info.infoType == 3) || sort.info.dmgDuration && count > 1) continue;
            if (!bracket) {
                s = s == null ? "[" : s + " [";
                bracket = true;
            }
            if (separator) {
                s = s + ". ";
            } else {
                separator = true;
            }
            s = s + sort.info.text;
            if (++count < 4) continue;
            break;
        }
        if (bracket) {
            s = s + "]";
        }
        return s;
    }

    private void sortItemBonuses() {
        this.sorted = new LinkedList<BonusInfoSort>();
        BonusInfoSort sort = null;
        for (BonusDetail bonus : this.bonuses) {
            for (BonusInfo info : bonus.infos) {
                sort = new BonusInfoSort(bonus, info);
                this.sorted.add(sort);
            }
        }
        Collections.sort(this.sorted, compItem);
    }

    public static DetailComposer createComposer(DBStashItem item, int detailType, List<DBStat> stats, List<DBSkillBonus> skillBonuses) {
        DetailComposer comp = new DetailComposer();
        BonusDetail bonus = null;
        for (DBStat stat : stats) {
            String prefix = null;
            if (stat != null && stat.isPetStat()) {
                prefix = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_PREFIX_PET", null);
            }
            bonus = new BonusDetail(item, detailType, stat, prefix);
            if (bonus.infos == null || bonus.infos.isEmpty()) continue;
            comp.add(bonus);
        }
        if (skillBonuses != null && !skillBonuses.isEmpty()) {
            for (DBSkillBonus skillBonus : skillBonuses) {
                bonus = skillBonus.getBonusDetail(item);
                if (bonus.infos.isEmpty()) continue;
                comp.add(bonus);
            }
        }
        return comp;
    }

    public static DetailComposer createComposerSkillMod(DBStashItem item, int detailType, List<DBSkillModifier> modifiers) {
        DetailComposer comp = new DetailComposer();
        BonusDetail bonus = null;
        for (DBSkillModifier sm : modifiers) {
            List<DBStat> stats = DBStat.getStatsForLevel(sm.getModifierStatList(), 1);
            for (DBStat stat : stats) {
                bonus = new BonusDetail(item, detailType, stat, sm);
                if (bonus.infos == null || bonus.infos.isEmpty()) continue;
                comp.add(bonus);
            }
        }
        return comp;
    }

    public static DetailComposer createComposer(DBStashItem item, int detailType, List<DBStat> stats) {
        return DetailComposer.createComposer(item, detailType, stats, null);
    }

    public static DetailComposer createComposer(DBSkill skill, List<DBStat> stats) {
        DetailComposer comp = new DetailComposer();
        BonusDetail bonus = null;
        for (DBStat stat : stats) {
            String prefix = null;
            if (stat != null && stat.isPetStat()) {
                prefix = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_PREFIX_PET", null);
            }
            bonus = new BonusDetail(skill, stat, prefix);
            if (bonus.infos == null || bonus.infos.isEmpty()) continue;
            comp.add(bonus);
        }
        return comp;
    }

    public static String getComposerBonuses(DetailComposer comp, boolean showBase, boolean showRest, boolean separateBase) {
        String utf8;
        ByteBuffer buffer;
        comp.sortItemBonuses();
        boolean inBase = false;
        boolean inOffGlobal = false;
        int offPercent = 0;
        boolean inRetGlobal = false;
        int retPercent = 0;
        String s = null;
        for (BonusInfoSort sort : comp.sorted) {
            if (!showBase && sort.isBaseStat() || !showRest && !sort.isBaseStat()) continue;
            if (sort.isBaseStat()) {
                inBase = true;
            } else if (inBase) {
                if (separateBase) {
                    s = s == null ? "" : s + HTML_NEWLINE;
                }
                inBase = false;
            }
            if (sort.isGlobal()) {
                String title;
                Object[] args;
                if (sort.getInfoType() == 2) {
                    if (!inOffGlobal) {
                        inOffGlobal = true;
                        offPercent = sort.getGlobalOffensePerc();
                        if (offPercent == 0) continue;
                        args = new Object[]{offPercent};
                        title = "";
                        title = sort.isXOR() ? GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CHANCE_XOR", args) : GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CHANCE_GLOBAL", args);
                        s = s == null ? title + HTML_NEWLINE + HTML_LIST_UNSORTED_START : s + title + HTML_NEWLINE + HTML_LIST_UNSORTED_START;
                        s = s + HTML_LISTITEM_START + sort.info.text + HTML_LISTITEM_END;
                    } else {
                        if (offPercent == 0) continue;
                        s = s == null ? HTML_LISTITEM_START + sort.info.text + HTML_LISTITEM_END : s + HTML_LISTITEM_START + sort.info.text + HTML_LISTITEM_END;
                    }
                }
                if (sort.getInfoType() != 3) continue;
                if (!inRetGlobal) {
                    inRetGlobal = true;
                    retPercent = sort.getGlobalRetaliationPerc();
                    if (retPercent == 0) continue;
                    args = new Object[]{retPercent};
                    title = "";
                    title = sort.isXOR() ? GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CHANCE_XOR", args) : GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CHANCE_GLOBAL", args);
                    s = s == null ? title + HTML_NEWLINE + HTML_LIST_UNSORTED_START : s + title + HTML_NEWLINE + HTML_LIST_UNSORTED_START;
                    s = s + HTML_LISTITEM_START + sort.info.text + HTML_LISTITEM_END;
                    continue;
                }
                if (retPercent == 0) continue;
                if (s == null) {
                    s = HTML_LISTITEM_START + sort.info.text + HTML_LISTITEM_END;
                    continue;
                }
                s = s + HTML_LISTITEM_START + sort.info.text + HTML_LISTITEM_END;
                continue;
            }
            if (inOffGlobal) {
                if (offPercent != 0) {
                    s = s == null ? "" : s + HTML_LIST_UNSORTED_END;
                }
                inOffGlobal = false;
            }
            if (inRetGlobal) {
                if (retPercent != 0) {
                    s = s == null ? "" : s + HTML_LIST_UNSORTED_END;
                }
                inRetGlobal = false;
            }
            if (s == null) {
                s = sort.info.text + HTML_NEWLINE;
                continue;
            }
            s = s + sort.info.text + HTML_NEWLINE;
        }
        if (inOffGlobal && offPercent != 0) {
            s = s == null ? "" : s + HTML_LIST_UNSORTED_END;
        }
        if (inRetGlobal && retPercent != 0) {
            s = s == null ? "" : s + HTML_LIST_UNSORTED_END;
        }
        if (s != null) {
            buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        if (s != null) {
            buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    private static String getDamageType(String s) {
        if (s == null) {
            return null;
        }
        String tag = null;
        if (s.equals("Aether")) {
            tag = "OFF_AETHER";
        }
        if (s.equals("Chaos")) {
            tag = "OFF_CHAOS";
        }
        if (s.equals("Cold")) {
            tag = "OFF_COLD";
        }
        if (s.equals("Elemental")) {
            tag = "OFF_ELEMENTAL";
        }
        if (s.equals("Fire")) {
            tag = "OFF_FIRE";
        }
        if (s.equals("Life")) {
            tag = "OFF_LIFE";
        }
        if (s.equals("Lightning")) {
            tag = "OFF_LIGHTNING";
        }
        if (s.equals("Physical")) {
            tag = "OFF_PHYSICAL";
        }
        if (s.equals("Pierce")) {
            tag = "OFF_PIERCE";
        }
        if (s.equals("Poison")) {
            tag = "OFF_POISON";
        }
        if (tag == null) {
            return null;
        }
        return GDMsgFormatter.format(GDMsgFormatter.rbGD, tag, null);
    }

    private static String getConversion(DBItem item) {
        String part;
        Object[] args;
        String out;
        String in;
        String s = null;
        if (item.getConvertPerc() > 0) {
            in = DetailComposer.getDamageType(item.getConvertIn());
            out = DetailComposer.getDamageType(item.getConvertOut());
            if (in != null && out != null) {
                args = new Object[]{item.getConvertPerc(), in, out};
                part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CONVERT_FROM_TO", args);
                s = s == null ? part + HTML_NEWLINE : s + part + HTML_NEWLINE;
            }
        }
        if (item.getConvertPerc2() > 0) {
            in = DetailComposer.getDamageType(item.getConvertIn2());
            out = DetailComposer.getDamageType(item.getConvertOut2());
            if (in != null && out != null) {
                args = new Object[]{item.getConvertPerc2(), in, out};
                part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CONVERT_FROM_TO", args);
                s = s == null ? part + HTML_NEWLINE : s + part + HTML_NEWLINE;
            }
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    private static String getConversion(DBAffix affix) {
        String part;
        Object[] args;
        String out;
        String in;
        if (affix == null) {
            return null;
        }
        String s = null;
        if (affix.getConvertPerc() > 0) {
            in = DetailComposer.getDamageType(affix.getConvertIn());
            out = DetailComposer.getDamageType(affix.getConvertOut());
            if (in != null && out != null) {
                args = new Object[]{affix.getConvertPerc(), in, out};
                part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CONVERT_FROM_TO", args);
                s = s == null ? part + HTML_NEWLINE : s + part + HTML_NEWLINE;
            }
        }
        if (affix.getConvertPerc2() > 0) {
            in = DetailComposer.getDamageType(affix.getConvertIn2());
            out = DetailComposer.getDamageType(affix.getConvertOut2());
            if (in != null && out != null) {
                args = new Object[]{affix.getConvertPerc2(), in, out};
                part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CONVERT_FROM_TO", args);
                s = s == null ? part + HTML_NEWLINE : s + part + HTML_NEWLINE;
            }
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    private static String getConversion(DBSkill skill, DBSkill modifiedSkill) {
        return DetailComposer.getConversion(skill, modifiedSkill, 1);
    }

    private static String getConversion(DBSkill skill, DBSkill modifiedSkill, int level) {
        Object[] args2;
        String skillName;
        String part;
        Object[] args;
        String out;
        String in;
        if (skill == null) {
            return null;
        }
        String s = null;
        if (skill.getConvertPerc(level) > 0) {
            in = DetailComposer.getDamageType(skill.getConvertIn());
            out = DetailComposer.getDamageType(skill.getConvertOut());
            if (in != null && out != null) {
                args = new Object[]{skill.getConvertPerc(level), in, out};
                part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CONVERT_FROM_TO", args);
                if (modifiedSkill != null) {
                    skillName = modifiedSkill.getName();
                    if (modifiedSkill.getMasteryName() != null) {
                        skillName = skillName + " (" + modifiedSkill.getMasteryName() + ")";
                    }
                    args2 = new Object[]{part, skillName};
                    part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_MODIFIER_TO_SKILL", args2);
                }
                s = s == null ? part + HTML_NEWLINE : s + part + HTML_NEWLINE;
            }
        }
        if (skill.getConvertPerc2(level) > 0) {
            in = DetailComposer.getDamageType(skill.getConvertIn2());
            out = DetailComposer.getDamageType(skill.getConvertOut2());
            if (in != null && out != null) {
                args = new Object[]{skill.getConvertPerc2(level), in, out};
                part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_CONVERT_FROM_TO", args);
                if (modifiedSkill != null) {
                    skillName = modifiedSkill.getName();
                    if (modifiedSkill.getMasteryName() != null) {
                        skillName = skillName + " (" + modifiedSkill.getMasteryName() + ")";
                    }
                    args2 = new Object[]{part, skillName};
                    part = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_MODIFIER_TO_SKILL", args2);
                }
                s = s == null ? part + HTML_NEWLINE : s + part + HTML_NEWLINE;
            }
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    private static String getConversion(DBSkillModifier skillModifier) {
        if (skillModifier == null) {
            return null;
        }
        DBSkill modifier = skillModifier.getSkillModifier();
        if (modifier == null) {
            return null;
        }
        DBSkill skill = skillModifier.getSkill();
        if (skill == null) {
            return null;
        }
        String s = DetailComposer.getConversion(modifier, skill);
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    private static String getSkills(DBStashItem item, int detailType, List<ItemInfo.Skill> list) {
        String utf8;
        ByteBuffer buffer;
        if (list == null) {
            return null;
        }
        if (list.isEmpty()) {
            return null;
        }
        if (item != null) {
            if (detailType == 1 && item.isComponent() && item.isIncompleteComponent()) {
                return null;
            }
            if (detailType == 2) {
                if (item.getDBComponent() == null) {
                    return null;
                }
                if (item.isIncompleteComponent()) {
                    return null;
                }
            }
        }
        String s = null;
        for (ItemInfo.Skill iis : list) {
            DBSkill skill = iis.getSkill();
            String text = DetailComposer.getSkillDescription(item, skill, iis.getLevel(), iis.getController());
            if (s == null) {
                s = text;
                continue;
            }
            if (text == null) continue;
            s = s + text;
        }
        if (s != null) {
            buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        if (s != null) {
            buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    public static String getSkillDescription(DBSkill skill, int level, int charLevel, boolean nextLevel, boolean fullHTML) {
        DBPet pet;
        String line;
        DBSkill petSkill;
        if (skill == null) {
            return null;
        }
        String s = "";
        if (fullHTML) {
            s = HTML_HTMLTAG_START;
        }
        String text = null;
        text = skill.getName();
        if (text != null) {
            s = s + GDColor.HTML_COLOR_SKILL + text + "</font>" + HTML_NEWLINE;
        }
        if ((text = skill.getDescription()) != null) {
            s = s + text + HTML_NEWLINE;
        }
        if (skill.isExclusive()) {
            text = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SKILL_EXCLUSIVE");
            s = s + GDColor.HTML_COLOR_COMPONENT + text + "</font>" + HTML_NEWLINE;
        }
        if (level > 0) {
            String petText;
            Object[] iArgs;
            if (fullHTML) {
                float fVal;
                s = s + HTML_NEWLINE;
                int value = 0;
                value = skill.getManaCost(level);
                if (value > 0) {
                    Object[] iArgs2 = new Object[]{value};
                    text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_ENERGY_COST", iArgs2);
                    s = s + text + HTML_NEWLINE;
                }
                if ((double)(fVal = skill.getCooldownTime(level)) > 0.0) {
                    Object[] fArgs = new Object[]{Float.valueOf(fVal)};
                    text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_COOLDOWN_TIME", fArgs);
                    s = s + text + HTML_NEWLINE;
                }
                if ((value = skill.getActiveDuration(level)) > 0) {
                    iArgs = new Object[]{value};
                    text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_ACTIVE_DURATION", iArgs);
                    s = s + text + HTML_NEWLINE;
                }
            }
            text = DetailComposer.getSkillLevelStatDescription(skill, level, DBSkill.SkillDetail.SKILL, false);
            petSkill = skill.getPetSkill();
            if (petSkill != null && (petText = DetailComposer.getSkillLevelStatDescription(petSkill, level, DBSkill.SkillDetail.PET, true)) != null) {
                line = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_PET_BONUS");
                text = text == null ? GDColor.HTML_COLOR_SKILL + line + "</font>" + HTML_NEWLINE + petText : text + HTML_NEWLINE + GDColor.HTML_COLOR_SKILL + line + "</font>" + HTML_NEWLINE + petText;
            }
            if (text != null) {
                String lvl = "";
                if (fullHTML) {
                    iArgs = new Object[]{level};
                    lvl = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_SKILL_LEVEL", iArgs);
                    lvl = GDColor.HTML_COLOR_SKILL + lvl + "</font>" + HTML_NEWLINE;
                }
                s = s + HTML_NEWLINE + lvl + text;
            }
            if ((pet = skill.getPet(level)) != null) {
                pet.setPlayerLevel(charLevel);
                s = s + HTML_NEWLINE + pet.getPetDescription(false);
            }
        }
        if (nextLevel && skill.getMaxLevel() > level) {
            String petText;
            s = s + HTML_NEWLINE;
            text = DetailComposer.getSkillLevelStatDescription(skill, level + 1, DBSkill.SkillDetail.SKILL, false);
            petSkill = skill.getPetSkill();
            if (petSkill != null && (petText = DetailComposer.getSkillLevelStatDescription(petSkill, level + 1, DBSkill.SkillDetail.PET, true)) != null) {
                line = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_PET_BONUS");
                text = text == null ? GDColor.HTML_COLOR_SKILL + line + "</font>" + HTML_NEWLINE + petText : text + HTML_NEWLINE + GDColor.HTML_COLOR_SKILL + line + "</font>" + HTML_NEWLINE + petText;
            }
            if (text != null) {
                String lvl = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_SKILL_NEXT_LEVEL");
                s = s + HTML_NEWLINE + GDColor.HTML_COLOR_SKILL + lvl + "</font>" + HTML_NEWLINE;
                s = s + text + HTML_NEWLINE;
            }
            if ((pet = skill.getPet(level + 1)) != null) {
                pet.setPlayerLevel(charLevel);
                s = s + HTML_NEWLINE + pet.getPetDescription(false) + HTML_NEWLINE;
            }
        }
        if (fullHTML) {
            s = s + HTML_HTMLTAG_END;
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    public static String getSkillLevelStatDescription(DBSkill skill, int level, DBSkill.SkillDetail detail) {
        return DetailComposer.getSkillLevelStatDescription(skill, level, detail, false);
    }

    public static String getSkillLevelStatDescription(DBSkill skill, int level, DBSkill.SkillDetail detail, boolean petSkill) {
        String[] exclude;
        List<DBStat> stats;
        DetailComposer comp;
        if (skill == null) {
            return null;
        }
        if (level == 0) {
            return null;
        }
        String s = "";
        String part = DetailComposer.getConversion(skill, null, level);
        if (part != null) {
            s = s + part;
        }
        if ((part = DetailComposer.getComposerBonuses(comp = DetailComposer.createComposer(skill, stats = DBStat.getByLevel(skill.getStatList(exclude = new String[]{"skillCooldownTime", "skillActiveDuration", "skillMaxLevel"}, detail, petSkill), level)), true, true, true)) != null) {
            s = s + part;
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    public static String getPetDescription(DBPet pet, boolean fullHTML) {
        Object[] iArgs;
        if (pet == null) {
            return null;
        }
        String s = "";
        if (fullHTML) {
            s = HTML_HTMLTAG_START;
        }
        String text = null;
        text = pet.getName();
        s = s + GDColor.HTML_COLOR_SKILL + text + "</font>" + HTML_NEWLINE;
        int value = 0;
        value = pet.getHealth();
        if (value > 0) {
            iArgs = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_PET_HEALTH", iArgs);
            s = s + text + HTML_NEWLINE;
        }
        if ((value = pet.getMana()) > 0) {
            iArgs = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_PET_MANA", iArgs);
            s = s + text + HTML_NEWLINE;
        }
        s = s + HTML_NEWLINE;
        text = pet.getPetSkillDescriptions();
        if (text != null && !text.isEmpty()) {
            s = s + text;
        }
        if (fullHTML) {
            s = s + HTML_HTMLTAG_END;
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    public static String getSkillDescription(DBStashItem item, DBSkill skill, int level, DBController dbController) {
        List<DBStat> stats;
        DetailComposer comp;
        String part;
        float fVal;
        String trigger;
        Object[] iArgs;
        if (skill == null) {
            return null;
        }
        String s = null;
        String text = null;
        if (skill.getName() == null) {
            text = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_PET_BONUS");
        } else {
            Object[] args = new Object[]{skill.getName()};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_SKILL_GRANTED", args);
        }
        s = s == null ? GDColor.HTML_COLOR_SKILL + text + "</font>" + HTML_NEWLINE : s + GDColor.HTML_COLOR_SKILL + text + "</font>" + HTML_NEWLINE;
        if (skill.getDescription() != null) {
            s = s + skill.getDescription() + HTML_NEWLINE + HTML_NEWLINE;
        }
        int value = 0;
        value = skill.getTriggerLifePerc(level);
        if (value > 0) {
            iArgs = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_TRIGGER_HEALTH", iArgs);
            s = s + text + HTML_NEWLINE;
        } else if (dbController != null && (trigger = dbController.getTriggerType()) != null && (value = dbController.getTriggerChance()) > 0 && (text = DBController.getTriggerDescription(trigger, value)) != null) {
            s = s + text + HTML_NEWLINE;
        }
        value = skill.getManaCost(level);
        if (value > 0) {
            iArgs = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_ENERGY_COST", iArgs);
            s = s + text + HTML_NEWLINE;
        }
        if ((double)(fVal = skill.getCooldownTime(level)) > 0.0) {
            Object[] fArgs = new Object[]{Float.valueOf(fVal)};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_COOLDOWN_TIME", fArgs);
            s = s + text + HTML_NEWLINE;
        }
        if ((value = skill.getActiveDuration(level)) > 0) {
            Object[] iArgs2 = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_ACTIVE_DURATION", iArgs2);
            s = s + text + HTML_NEWLINE;
        }
        String[] exclude = new String[]{"skillCooldownTime", "skillActiveDuration", "skillMaxLevel"};
        int skillLevel = skill.getSkillLevel();
        if (skillLevel == 0) {
            skillLevel = level;
        }
        if ((part = DetailComposer.getComposerBonuses(comp = DetailComposer.createComposer(item, 1, stats = DBStat.getByLevel(skill.getStatList(exclude, DBSkill.SkillDetail.ALL), skillLevel)), true, true, true)) != null) {
            s = s + part;
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    private static String getItemReqs(GDItem item) {
        String text;
        Object[] args;
        String s = null;
        int value = 0;
        value = item.getRequiredLevel();
        if (value > 0) {
            args = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_REQ_LEVEL", args);
            s = s == null ? text + HTML_NEWLINE : s + text + HTML_NEWLINE;
        }
        if ((value = item.getRequiredPhysique()) > 0) {
            args = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_REQ_PHYSIQUE", args);
            s = s == null ? text + HTML_NEWLINE : s + text + HTML_NEWLINE;
        }
        if ((value = item.getRequiredCunning()) > 0) {
            args = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_REQ_CUNNING", args);
            s = s == null ? text + HTML_NEWLINE : s + text + HTML_NEWLINE;
        }
        if ((value = item.getRequiredSpirit()) > 0) {
            args = new Object[]{value};
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_REQ_SPIRIT", args);
            s = s == null ? text + HTML_NEWLINE : s + text + HTML_NEWLINE;
        }
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    public static String getItemText(GDItem item, ItemInfo info) {
        String text;
        DetailComposer compItem = DetailComposer.createComposer(item.getDBStashItem(), 1, info.itemStats, info.itemSkillBonuses);
        DetailComposer compSkillModifier = DetailComposer.createComposerSkillMod(item.getDBStashItem(), 1, info.skillModifiers);
        DetailComposer compPet = DetailComposer.createComposer(item.getDBStashItem(), 1, info.petStats);
        DetailComposer compComponent = DetailComposer.createComposer(item.getDBStashItem(), 2, info.componentStats, info.componentSkillBonuses);
        DetailComposer compCompletion = DetailComposer.createComposer(item.getDBStashItem(), 1, info.completionStats, info.completionSkillBonuses);
        DetailComposer compEnchantment = DetailComposer.createComposer(item.getDBStashItem(), 1, info.enchantmentStats);
        DetailComposer compAscendant = DetailComposer.createComposer(item.getDBStashItem(), 3, info.ascendantStats, info.ascendantSkillBonuses);
        boolean fCompletion = false;
        String s = HTML_HTMLTAG_START;
        String part = null;
        part = item.getItemCategory();
        if (part != null) {
            s = s + part + HTML_NEWLINE + HTML_NEWLINE;
        }
        if (item.isElixir() || item.isFactionBooster() || item.isNote() || item.isPotion() || item.isQuestItem()) {
            s = s + item.getItemDescription() + HTML_NEWLINE;
        }
        boolean base = false;
        part = DetailComposer.getComposerBonuses(compItem, true, false, true);
        if (part != null) {
            s = s + part;
            base = true;
        }
        if ((part = DetailComposer.getConversion(item.getDBItem())) != null) {
            s = s + part;
            base = true;
        }
        if ((part = DetailComposer.getConversion(item.getPrefix())) != null) {
            s = s + part;
            base = true;
        }
        if ((part = DetailComposer.getConversion(item.getSuffix())) != null) {
            s = s + part;
            base = true;
        }
        if (base) {
            s = s + HTML_NEWLINE;
        }
        if ((part = DetailComposer.getComposerBonuses(compItem, false, true, true)) != null) {
            s = s + part;
        }
        for (DBSkillModifier sm : info.skillModifiers) {
            part = DetailComposer.getConversion(sm);
            if (part == null) continue;
            s = s + part;
        }
        part = DetailComposer.getComposerBonuses(compSkillModifier, true, true, false);
        if (part != null) {
            s = s + part;
        }
        if ((part = DetailComposer.getComposerBonuses(compPet, true, true, true)) != null) {
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_PET_BONUS", null);
            s = s + HTML_NEWLINE + text + HTML_NEWLINE + part;
        }
        if (item.getPlusAllSkills() > 0) {
            Object[] args = new Object[]{item.getPlusAllSkills()};
            String text2 = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_PLUS_ALLSKILLS", args);
            s = s + text2 + HTML_NEWLINE;
        }
        if ((part = DetailComposer.getSkills(item.getDBStashItem(), 1, info.itemSkills)) != null) {
            s = s + HTML_NEWLINE + part;
        }
        if ((part = DetailComposer.getSkills(item.getDBStashItem(), 1, info.petSkills)) != null) {
            s = s + HTML_NEWLINE + part;
        }
        if ((part = DetailComposer.getComposerBonuses(compComponent, true, true, false)) != null) {
            text = GDColor.HTML_COLOR_COMPONENT + item.getComponentName() + "</font>";
            s = s + HTML_NEWLINE + text + HTML_NEWLINE + part;
        }
        if ((part = DetailComposer.getSkills(item.getDBStashItem(), 2, info.componentSkills)) != null) {
            s = s + HTML_NEWLINE + part;
        }
        if (!item.isComponent() && item.getComponentName() == null && (part = DetailComposer.getComposerBonuses(compCompletion, true, true, true)) != null && !fCompletion) {
            text = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_COMPLETION_BONUS", null);
            text = GDColor.HTML_COLOR_ITEM_TYPE + text + "</font>";
            s = s + HTML_NEWLINE + text + HTML_NEWLINE + part;
            fCompletion = true;
        }
        if ((part = DetailComposer.getComposerBonuses(compAscendant, true, true, false)) != null) {
            text = GDColor.HTML_COLOR_ASCENDANT + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_ASCENDED_BONUS") + "</font>";
            s = s + HTML_NEWLINE + text + HTML_NEWLINE + part;
        }
        if ((part = DetailComposer.getComposerBonuses(compEnchantment, true, true, false)) != null) {
            text = GDColor.HTML_COLOR_ENCHANTMENT + item.getEnchantmentName() + "</font>";
            s = s + HTML_NEWLINE + text + HTML_NEWLINE + part;
        }
        if ((part = item.getItemSetBonuses()) != null) {
            s = s + HTML_NEWLINE + part;
        }
        if ((part = DetailComposer.getItemReqs(item)) != null) {
            s = s + HTML_NEWLINE + part;
        }
        if ((s = s + HTML_HTMLTAG_END) != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }
}

