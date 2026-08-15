/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db.criteria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.GDDBData;
import org.gdstash.db.SelectionCriteria;
import org.gdstash.db.criteria.AbstractItemCombination;
import org.gdstash.db.criteria.CriteriaCombination;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class ItemIDItemSetCombination
extends AbstractItemCombination {
    public ItemIDItemSetCombination() {
    }

    public ItemIDItemSetCombination(ItemIDItemSetCombination combo) {
        super(combo);
    }

    public ItemIDItemSetCombination(SelectionCriteria criteria) {
        super(criteria);
    }

    @Override
    public ItemIDItemSetCombination clone() {
        ItemIDItemSetCombination combo = new ItemIDItemSetCombination(this);
        return combo;
    }

    @Override
    public String determineLevel1Statement(CriteriaCombination.Soulbound soulbound, CriteriaCombination.SC_HC schc, boolean isHardcore, String charName) {
        boolean statFilled;
        String command = "SELECT I.ITEM_ID FROM GD_ITEM I";
        boolean bl = statFilled = !this.getCriteria().statInfos.isEmpty();
        if (this.getCriteria().isSkillBonusUsed()) {
            command = command + ", " + "GD_ITEMSET_SKILLS" + " ISB, " + "GD_ITEMSET_SKILL_LEVEL" + " ISBL";
        }
        if (this.getCriteria().isSkillModifierUsed()) {
            command = command + ", " + "GD_ITEMSET_SKILLMODIFIER" + " ISM";
        }
        if (statFilled) {
            command = command + ", " + "GD_ITEMSET_STAT" + " IST";
        }
        command = command + " WHERE ";
        if (this.getCriteria().isSkillBonusUsed()) {
            command = command + "I.SET_ID = ISB.ITEMSET_ID AND I.SET_ID = ISBL.ITEMSET_ID AND ISB.TYPE = ISBL.TYPE AND ISB.INDEX = ISBL.INDEX AND ";
        }
        if (this.getCriteria().isSkillModifierUsed()) {
            command = command + "I.SET_ID = ISM.ITEMSET_ID AND ";
        }
        if (statFilled) {
            command = command + "I.SET_ID = IST.ITEMSET_ID AND ";
        }
        command = command + "I.ITEM_CLASS = ?";
        if (this.usesItemRarity()) {
            command = command + " AND I.RARITY = ?";
        }
        if (this.usesArmorClass()) {
            command = command + " AND I.ARMOR_CLASS = ?";
        }
        if (this.usesArtifactClass()) {
            command = command + " AND I.ARTIFACT_CLASS = ?";
        }
        if (this.usesItemName()) {
            command = command + " AND UPPER(I.NAME_FULL) LIKE ?";
        }
        if (this.usesSetItem()) {
            command = command + " AND I.SET_ID IS NOT NULL";
        }
        if (this.usesBonusSkill()) {
            command = command + " AND ISB.BONUS_ENTITY = ? AND ISBL.BONUS_VALUE > 0";
        }
        if (this.usesMasteryBonusSkills()) {
            command = command + " AND ISB.MASTERY_ID = ? AND ISBL.BONUS_VALUE > 0";
        }
        if (this.usesAllSkills()) {
            command = command + " AND I.PLUS_ALLSKILLS > 0";
        }
        if (this.usesSkillModifier()) {
            command = command + " AND ISM.SKILL_ID = ?";
        }
        if (this.usesMasteryModifySkills()) {
            command = command + " AND ISM.MASTERY_ID = ?";
        }
        if (this.usesAllItemSkills()) {
            command = command + " AND I.ITEM_SKILL_ID IS NOT NULL";
        }
        if (this.usesItemSkill()) {
            command = command + " AND I.ITEM_SKILL_ID = ?";
        }
        if (this.getMinLevel() != -1) {
            command = command + " AND I.REQ_LEVEL >= ?";
        }
        if (this.getMaxLevel() != -1) {
            command = command + " AND I.REQ_LEVEL <= ?";
        }
        if (this.getMaxCunning() != -1) {
            command = command + " AND I.REQ_DEX <= ?";
        }
        if (this.getMaxPhysique() != -1) {
            command = command + " AND I.REQ_STR <= ?";
        }
        if (this.getMaxSpirit() != -1) {
            command = command + " AND I.REQ_INT <= ?";
        }
        if (this.usesPetBonus()) {
            command = command + " AND I.PET_BONUS_SKILL_ID IS NOT NULL";
        }
        if (this.usesConversionFrom()) {
            command = this.usesConversionTo() ? command + " AND (( I.CONVERT_IN = ? AND I.CONVERT_OUT = ? ) OR ( I.CONVERT_IN_2 = ? AND I.CONVERT_OUT_2 = ? ))" : command + " AND (( I.CONVERT_IN = ? ) OR ( I.CONVERT_IN_2 = ? ))";
        } else if (this.usesConversionTo()) {
            command = command + " AND (( I.CONVERT_OUT = ? ) OR ( I.CONVERT_OUT_2 = ? ))";
        }
        if (this.isNoEnemyOnly()) {
            command = command + " AND I.ENEMY_ONLY = ?";
        }
        command = command + this.determineSlotConditions("I.");
        return command;
    }

    @Override
    public void addSingleStringCombo(List<String> listAll, PreparedStatement ps, String command, String statType) throws SQLException, UnsupportedOperationException {
        int nextPos = this.fillLevel1Statement(ps);
        if (statType != null) {
            nextPos = this.fillLevel2Statement(ps, statType, nextPos);
        }
        try (ResultSet rs = ps.executeQuery();){
            List<String> ids = AbstractItemCombination.wrapString(rs, 1);
            if (ids != null) {
                AbstractItemCombination.mergeStringList(listAll, ids);
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{command, this.determineLevel1Parameters()};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_SELECT_FAILED", args);
            GDMsgLogger.addError(msg);
            throw ex;
        }
    }

    public static List<String> getItemIDs(SelectionCriteria criteria, CriteriaCombination.Soulbound soulbound, CriteriaCombination.SC_HC schc, boolean isHardcore, String charName) {
        ItemIDItemSetCombination combo = new ItemIDItemSetCombination(criteria);
        return ItemIDItemSetCombination.getItemIDs(combo, soulbound, schc, isHardcore, charName);
    }

    public static List<String> getItemIDs(ItemIDItemSetCombination combo, CriteriaCombination.Soulbound soulbound, CriteriaCombination.SC_HC schc, boolean isHardcore, String charName) {
        LinkedList<String> listAll = new LinkedList<String>();
        try (Connection conn = GDDBData.getConnection();){
            List<CriteriaCombination> combos = combo.createLevel1Combinations(combo);
            for (CriteriaCombination cc : combos) {
                String command1 = cc.determineLevel1Statement(soulbound, schc, isHardcore, charName);
                if (cc.getCriteria().statInfos.isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(command1);){
                        cc.addSingleStringCombo(listAll, ps, command1, null);
                    }
                    catch (SQLException ex) {
                        Object[] args = new Object[]{command1};
                        String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_PREPARE_FAILED", args);
                        GDMsgLogger.addError(msg);
                    }
                    conn.commit();
                    continue;
                }
                for (SelectionCriteria.StatInfo info : cc.getCriteria().statInfos) {
                    String command2 = cc.determineLevel2Statement(command1, info);
                    for (String statType : info.statTypes) {
                        try (PreparedStatement ps = conn.prepareStatement(command2);){
                            cc.addSingleStringCombo(listAll, ps, command2, statType);
                        }
                        catch (SQLException ex) {
                            Object[] args = new Object[]{command2};
                            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_PREPARE_FAILED", args);
                            GDMsgLogger.addError(msg);
                        }
                        conn.commit();
                    }
                }
            }
        }
        catch (SQLException ex) {
            GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_DB_CONN_FAILED"));
        }
        return listAll;
    }
}

