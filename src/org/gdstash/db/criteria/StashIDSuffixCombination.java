/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db.criteria;

import java.util.List;
import org.gdstash.db.SelectionCriteria;
import org.gdstash.db.criteria.CriteriaCombination;
import org.gdstash.db.criteria.StashIDItemCombination;
import org.gdstash.db.criteria.StashIDPrefixCombination;
import org.gdstash.ui.GDStashFrame;

public class StashIDSuffixCombination
extends StashIDPrefixCombination {
    public StashIDSuffixCombination() {
    }

    public StashIDSuffixCombination(StashIDSuffixCombination combo) {
        super(combo);
    }

    public StashIDSuffixCombination(SelectionCriteria criteria) {
        super(criteria);
    }

    @Override
    public StashIDSuffixCombination clone() {
        StashIDSuffixCombination combo = new StashIDSuffixCombination(this);
        return combo;
    }

    @Override
    public String determineLevel1Statement(CriteriaCombination.Soulbound soulbound, CriteriaCombination.SC_HC schc, boolean isHardcore, String charName) {
        boolean statFilled;
        String command = "SELECT S.STASH_ID FROM STASH_ITEM_V11 S, GD_AFFIX A";
        boolean bl = statFilled = !this.getCriteria().statInfos.isEmpty();
        if (this.getCriteria().isSkillBonusUsed()) {
            command = command + ", " + "GD_AFFIX_SKILLS" + " ASB, " + "GD_AFFIX_SKILL_LEVEL" + " ASBL";
        }
        if (this.getCriteria().isSkillModifierUsed()) {
            command = command + ", " + "GD_AFFIX_SKILLMODIFIER" + " ASM";
        }
        if (statFilled) {
            command = command + ", " + "GD_AFFIX_STAT" + " AST";
        }
        command = command + " WHERE ";
        if (this.getCriteria().isSkillBonusUsed()) {
            command = command + "A.AFFIX_ID = ASB.AFFIX_ID AND A.AFFIX_ID = ASBL.AFFIX_ID AND ASB.TYPE = ASBL.TYPE AND ASB.INDEX = ASBL.INDEX AND ";
        }
        if (this.getCriteria().isSkillModifierUsed()) {
            command = command + "A.AFFIX_ID = ASM.AFFIX_ID AND ";
        }
        if (statFilled) {
            command = command + "A.AFFIX_ID = AST.AFFIX_ID AND ";
        }
        command = command + "S.SUFFIX_ID = A.AFFIX_ID AND A.TYPE = 2 AND S.ITEM_CLASS = ?";
        if (schc == CriteriaCombination.SC_HC.SOFTCORE) {
            command = command + " AND S.HARDCORE = false";
        }
        if (schc == CriteriaCombination.SC_HC.HARDCORE) {
            command = command + " AND S.HARDCORE = true";
        }
        if (schc == CriteriaCombination.SC_HC.SETTING && !GDStashFrame.iniConfig.sectRestrict.transferSCHC) {
            command = isHardcore ? command + " AND S.HARDCORE = true" : command + " AND S.HARDCORE = false";
        }
        if (soulbound == CriteriaCombination.Soulbound.EXCLUDED) {
            command = command + " AND CHARNAME = ''";
        }
        if (soulbound == CriteriaCombination.Soulbound.INCLUDED) {
            if (this.getCriteria().soulboundMode == SelectionCriteria.SoulboundMode.NONBOUND) {
                command = command + " AND CHARNAME = ''";
            }
            if (this.getCriteria().soulboundMode == SelectionCriteria.SoulboundMode.SOULBOUND) {
                command = command + " AND CHARNAME <> ''";
            }
        }
        if (soulbound == CriteriaCombination.Soulbound.SETTING) {
            if (this.getCriteria().soulboundMode == SelectionCriteria.SoulboundMode.ALL && !GDStashFrame.iniConfig.sectRestrict.transferSoulbound) {
                command = charName == null ? command + " AND CHARNAME = ''" : (charName.isEmpty() ? command + " AND CHARNAME = ''" : command + " AND ( CHARNAME = '" + charName + "' OR CHARNAME = '' )");
            }
            if (this.getCriteria().soulboundMode == SelectionCriteria.SoulboundMode.NONBOUND) {
                command = command + " AND CHARNAME = ''";
            }
            if (this.getCriteria().soulboundMode == SelectionCriteria.SoulboundMode.SOULBOUND) {
                command = GDStashFrame.iniConfig.sectRestrict.transferSoulbound ? command + " AND CHARNAME <> ''" : (charName == null ? command + " AND CHARNAME = '___xxx___'" : (charName.isEmpty() ? command + " AND CHARNAME = '___xxx___'" : command + " AND CHARNAME = '" + charName + "'"));
            }
        }
        if (this.usesItemRarity()) {
            command = command + " AND S.RARITY = ?";
        }
        if (this.usesArmorClass()) {
            command = command + " AND S.ARMOR_CLASS = ?";
        }
        if (this.usesArtifactClass()) {
            command = command + " AND S.ARTIFACT_CLASS = ?";
        }
        if (this.usesItemName()) {
            command = command + " AND S.NAME LIKE ?";
        }
        if (this.usesSetItem()) {
            command = command + " AND S.SET_ID IS NOT NULL";
        }
        if (this.usesBonusSkill()) {
            command = command + " AND ASB.BONUS_ENTITY = ? AND ASBL.BONUS_VALUE > 0";
        }
        if (this.usesMasteryBonusSkills()) {
            command = command + " AND ASB.MASTERY_ID = ? AND ASBL.BONUS_VALUE > 0";
        }
        if (this.usesAllSkills()) {
            command = command + " AND S.PLUS_ALLSKILLS > 0";
        }
        if (this.usesSkillModifier()) {
            command = command + " AND ASM.SKILL_ID = ?";
        }
        if (this.usesMasteryModifySkills()) {
            command = command + " AND ASM.MASTERY_ID = ?";
        }
        if (this.usesAllItemSkills()) {
            command = command + " AND A.ITEM_SKILL_ID IS NOT NULL";
        }
        if (this.usesItemSkill()) {
            command = command + " AND A.ITEM_SKILL_ID = ?";
        }
        if (this.getMinLevel() != -1) {
            command = command + " AND S.REQ_LEVEL >= ?";
        }
        if (this.getMaxLevel() != -1) {
            command = command + " AND S.REQ_LEVEL <= ?";
        }
        if (this.getMaxCunning() != -1) {
            command = command + " AND S.REQ_DEX <= ?";
        }
        if (this.getMaxPhysique() != -1) {
            command = command + " AND S.REQ_STR <= ?";
        }
        if (this.getMaxSpirit() != -1) {
            command = command + " AND S.REQ_INT <= ?";
        }
        if (this.usesPetBonus()) {
            command = command + " AND A.PET_AFFIX_ID IS NOT NULL";
        }
        if (this.usesConversionFrom()) {
            command = this.usesConversionTo() ? command + " AND (( A.CONVERT_IN = ? AND A.CONVERT_OUT = ? ) OR ( A.CONVERT_IN_2 = ? AND A.CONVERT_OUT_2 = ? ))" : command + " AND (( A.CONVERT_IN = ? ) OR ( A.CONVERT_IN_2 = ? ))";
        } else if (this.usesConversionTo()) {
            command = command + " AND (( A.CONVERT_OUT = ? ) OR ( A.CONVERT_OUT_2 = ? ))";
        }
        if (this.isNoEnemyOnly()) {
            command = command + " AND S.ENEMY_ONLY = ?";
        }
        command = command + this.determineSlotConditions("S.");
        return command;
    }

    public static List<Integer> getStashIDs(SelectionCriteria criteria, CriteriaCombination.Soulbound soulbound, CriteriaCombination.SC_HC schc, boolean isHardcore, String charName) {
        StashIDSuffixCombination combo = new StashIDSuffixCombination(criteria);
        return StashIDItemCombination.getStashIDs(combo, soulbound, schc, isHardcore, charName);
    }
}

