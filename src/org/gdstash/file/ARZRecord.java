/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

import java.util.LinkedList;
import java.util.List;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.gdstash.db.DBAffixSet;
import org.gdstash.db.DBAscendBlueprint;
import org.gdstash.db.DBConstellationAffinity;
import org.gdstash.db.DBConstellationStar;
import org.gdstash.db.DBEngineLevel;
import org.gdstash.db.DBEngineMasteryTier;
import org.gdstash.db.DBEnginePlayerMasteries;
import org.gdstash.db.DBFactionReputation;
import org.gdstash.db.DBFormula;
import org.gdstash.db.DBFormulaSet;
import org.gdstash.db.DBLootTableAffixSetAlloc;
import org.gdstash.db.DBLootTableItemAlloc;
import org.gdstash.db.DBLootTableSetAlloc;
import org.gdstash.db.DBPetSkill;
import org.gdstash.db.DBSkillBonus;
import org.gdstash.db.DBSkillConnector;
import org.gdstash.db.DBSkillDependency;
import org.gdstash.db.DBSkillGranted;
import org.gdstash.db.DBSkillModifier;
import org.gdstash.db.DBSkillSpawn;
import org.gdstash.db.DBSkillTreeAlloc;
import org.gdstash.db.DBStat;
import org.gdstash.db.DBStatBonusRace;
import org.gdstash.db.ItemSlots;
import org.gdstash.file.ARCDecompress;
import org.gdstash.file.ARZDecompress;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDConstants;

public class ARZRecord {
    public int strID;
    public int len_str;
    public String str;
    public int offset;
    public int len_comp;
    public int len_decomp;
    public byte[] filedata;
    public boolean error = false;
    public boolean storeInDB = false;
    private String fileName;
    private String fileDesc;
    private String recordClass;
    private String template;
    private String factionAltNeutralTag;
    private List<DBEngineMasteryTier> masteryTiers;
    private List<DBFactionReputation> factionReputations;
    private boolean factionBountyEnabled;
    private boolean factionQuestEnabled;
    private String factionTag;
    private List<String> classTableIDs;
    private String merchantFactionID;
    private String merchantTableSetID;
    private List<String> merchantTableIDs;
    private List<String> merchantItemIDs;
    private int playerBaseDex;
    private int playerBaseInt;
    private int playerBaseStr;
    private int playerBaseLife;
    private int playerBaseMana;
    private List<DBEnginePlayerMasteries> masteries;
    private int playerIncDex;
    private int playerIncInt;
    private int playerIncStr;
    private int playerIncLife;
    private int playerIncMana;
    private int playerMaxDevotion;
    private int playerMaxLevel;
    private String xpFormula;
    private List<DBEngineLevel.LevelStats> levelStats;
    private int xOffset;
    private int xSize;
    private int yOffset;
    private int ySize;
    private String ascendedRecipeCommon;
    private String ascendedRecipeRare;
    private String ascendedRecipeEpic;
    private String ascendedRecipeLegendary;
    private String ascendedBlueprintID;
    List<DBAscendBlueprint.DBAscendAffixSet> ascendedBlueprintAffixSets;
    private String constellationNameTag;
    private String constellationInfoTag;
    private List<DBConstellationAffinity> constellationAffinities;
    private List<DBConstellationStar> constellationStars;
    private String shrineNameTag;
    private String shrineName;
    private boolean shrineNormalDisabled;
    private boolean shrineNormalLocked;
    private boolean shrineEpicDisabled;
    private boolean shrineEpicLocked;
    private boolean shrineLegendaryDisabled;
    private boolean shrineLegendaryLocked;
    private String buttonSkillID;
    private int posX;
    private int posY;
    private int offsetX;
    private int offsetY;
    private boolean circularButton;
    private String masteryBarID;
    private String skillPaneID;
    private String masteryBitmapID;
    private List<String> skillButtons;
    private String titleTag;
    private List<DBSkillTreeAlloc> masterySkillIDs;
    private String skillBuffID;
    private String skillDescription;
    private String skillNameTag;
    private String skillName;
    private boolean mastery;
    private boolean devotion = false;
    private boolean exclusive = false;
    private int skillTier;
    private int maxLevel;
    private String bitmapDownID;
    private String bitmapUpID;
    private int skillLevel;
    private int skillDuration;
    private boolean bonusIncrement;
    private boolean skillModified;
    private boolean skillDependencyAll;
    private List<Integer> skillXPLevels;
    private List<DBSkillDependency> skillDependencies;
    private List<DBSkillConnector> skillConnections;
    private int triggerChance;
    private String triggerType;
    private int lootRandomCost;
    private String lootRandomName;
    private String convertIn;
    private String convertOut;
    private String convertIn2;
    private String convertOut2;
    private String petBonusID;
    private String rarity;
    private int reqLevel;
    private String itemSkillID;
    private String itemSkillLevelFormula;
    private int itemSkillLevel;
    private int offensiveChance;
    private int retaliationChance;
    private int rngPercent;
    private String skillControllerID;
    private List<DBSkillModifier> skillModifiers;
    private List<DBAffixSet.DBEntry> randomizers;
    private String itemSetDescTag;
    private int skillModifierLevel;
    private List<String> itemSetItemIDs;
    private String itemSetNameTag;
    private boolean nPre_nSuf;
    private boolean nPre_rSuf;
    private boolean rPre_nSuf;
    private boolean rPre_rSuf;
    private List<DBLootTableItemAlloc> tableItems;
    private List<DBLootTableAffixSetAlloc> tableAffixSets;
    private List<DBLootTableSetAlloc> tableSetAllocs;
    private List<DBFormula> formulaSetFormulas;
    private String armorClass;
    private String artifactClass;
    private String artifactID;
    private String meshID;
    private String baseTextureID;
    private String bumpTextureID;
    private String glowTextureID;
    private String shaderID;
    private String bitmapID;
    private String shardBitmapID;
    private String itemNameTag;
    private String itemDescriptionTag;
    private int genderCode;
    private String itemName;
    private String itemDescription;
    private String qualityTag;
    private String styleTag;
    private String itemSetID;
    private String bonusAffixSetID;
    private String costFormulaSetID;
    private boolean soulbound;
    private boolean hidePrefix;
    private boolean hideSuffix;
    private boolean questItem;
    private boolean cannotPickup;
    private int itemLevel;
    private int plusAllSkills;
    private int componentPieces;
    private int maxStackSize;
    private ItemSlots slots = new ItemSlots();
    private String petName;
    private String petFormulaLevel;
    private String petBioID;
    private String petDieSkillID;
    private List<DBPetSkill> petSkills;
    private String bioFormulaLife;
    private String bioFormulaMana;
    private List<DBStat> dbStats;
    private List<DBSkillGranted> dbGrantedSkills;
    private List<DBStatBonusRace> dbStatBonusRaces;
    private List<DBSkillSpawn> dbSpawnPets;
    public List<DBSkillBonus> dbSkillBonuses;
    private DBFormulaSet dbFormulaSet = null;
    private String dlcRequirement;

    public ARZRecord() {
        this.factionReputations = new LinkedList<DBFactionReputation>();
        this.masteryTiers = new LinkedList<DBEngineMasteryTier>();
        this.classTableIDs = new LinkedList<String>();
        this.skillModifiers = new LinkedList<DBSkillModifier>();
        this.randomizers = new LinkedList<DBAffixSet.DBEntry>();
        this.itemSetItemIDs = new LinkedList<String>();
        this.tableItems = new LinkedList<DBLootTableItemAlloc>();
        this.tableAffixSets = new LinkedList<DBLootTableAffixSetAlloc>();
        this.tableSetAllocs = new LinkedList<DBLootTableSetAlloc>();
        this.formulaSetFormulas = new LinkedList<DBFormula>();
        this.dbGrantedSkills = new LinkedList<DBSkillGranted>();
        this.dbStatBonusRaces = new LinkedList<DBStatBonusRace>();
        this.dbSpawnPets = new LinkedList<DBSkillSpawn>();
        this.dbStats = new LinkedList<DBStat>();
        this.dbSkillBonuses = new LinkedList<DBSkillBonus>();
        this.merchantTableIDs = new LinkedList<String>();
        this.merchantItemIDs = new LinkedList<String>();
        this.masteries = new LinkedList<DBEnginePlayerMasteries>();
        this.levelStats = new LinkedList<DBEngineLevel.LevelStats>();
        this.ascendedBlueprintAffixSets = new LinkedList<DBAscendBlueprint.DBAscendAffixSet>();
        this.constellationAffinities = new LinkedList<DBConstellationAffinity>();
        this.constellationStars = new LinkedList<DBConstellationStar>();
        this.masterySkillIDs = new LinkedList<DBSkillTreeAlloc>();
        this.skillButtons = new LinkedList<String>();
        this.skillXPLevels = new LinkedList<Integer>();
        this.skillDependencies = new LinkedList<DBSkillDependency>();
        this.skillConnections = new LinkedList<DBSkillConnector>();
        this.petSkills = new LinkedList<DBPetSkill>();
    }

    public String getFileDescription() {
        return this.fileDesc;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getRecordClass() {
        return this.recordClass;
    }

    public String getTemplate() {
        return this.template;
    }

    public String getDLCRequirement() {
        return this.dlcRequirement;
    }

    public DBFormulaSet getDBFormulaSet() {
        if (this.dbFormulaSet == null) {
            this.dbFormulaSet = new DBFormulaSet(this);
        }
        return this.dbFormulaSet;
    }

    public List<DBStat> getDBStatList() {
        return this.dbStats;
    }

    public List<DBStatBonusRace> getDBStatBonusRaceList() {
        return this.dbStatBonusRaces;
    }

    public List<DBFactionReputation> getFactionReputationList() {
        return this.factionReputations;
    }

    public List<DBEngineMasteryTier> getMasteryTierList() {
        return this.masteryTiers;
    }

    public String getFactionAltNeutralTag() {
        return this.factionAltNeutralTag;
    }

    public boolean getFactionBountyEnabled() {
        return this.factionBountyEnabled;
    }

    public boolean getFactionQuestEnabled() {
        return this.factionQuestEnabled;
    }

    public String getFactionTag() {
        return this.factionTag;
    }

    public List<String> getSkillMasterList() {
        return this.classTableIDs;
    }

    public String getMerchantFactionID() {
        return this.merchantFactionID;
    }

    public String getMerchantTableSetID() {
        return this.merchantTableSetID;
    }

    public List<String> getMerchantTableIDList() {
        return this.merchantTableIDs;
    }

    public List<String> getMerchantTableItemIDList() {
        return this.merchantItemIDs;
    }

    public int getPlayerBaseDex() {
        return this.playerBaseDex;
    }

    public int getPlayerBaseInt() {
        return this.playerBaseInt;
    }

    public int getPlayerBaseStr() {
        return this.playerBaseStr;
    }

    public int getPlayerBaseLife() {
        return this.playerBaseLife;
    }

    public int getPlayerBaseMana() {
        return this.playerBaseMana;
    }

    public List<DBEnginePlayerMasteries> getMasteryList() {
        return this.masteries;
    }

    public int getPlayerIncDex() {
        return this.playerIncDex;
    }

    public int getPlayerIncInt() {
        return this.playerIncInt;
    }

    public int getPlayerIncStr() {
        return this.playerIncStr;
    }

    public int getPlayerIncLife() {
        return this.playerIncLife;
    }

    public int getPlayerIncMana() {
        return this.playerIncMana;
    }

    public int getPlayerMaxDevotion() {
        return this.playerMaxDevotion;
    }

    public int getPlayerMaxLevel() {
        return this.playerMaxLevel;
    }

    public String getXPFormula() {
        return this.xpFormula;
    }

    public List<DBEngineLevel.LevelStats> getLevelStatList() {
        return this.levelStats;
    }

    public String getAscendedRecipeCommonID() {
        return this.ascendedRecipeCommon;
    }

    public String getAscendedRecipeRareID() {
        return this.ascendedRecipeRare;
    }

    public String getAscendedRecipeEpicID() {
        return this.ascendedRecipeEpic;
    }

    public String getAscendedRecipeLegendaryID() {
        return this.ascendedRecipeLegendary;
    }

    public String getAscendedBlueprintID() {
        return this.ascendedBlueprintID;
    }

    public List<DBAscendBlueprint.DBAscendAffixSet> getAscendedBlueprintAffixSetList() {
        return this.ascendedBlueprintAffixSets;
    }

    public int getXOffset() {
        return this.xOffset;
    }

    public int getXSize() {
        return this.xSize;
    }

    public int getYOffset() {
        return this.yOffset;
    }

    public int getYSize() {
        return this.ySize;
    }

    public String getConstellationNameTag() {
        return this.constellationNameTag;
    }

    public String getConstellationInfoTag() {
        return this.constellationInfoTag;
    }

    public List<DBConstellationAffinity> getConstellationAffinityList() {
        return this.constellationAffinities;
    }

    public List<DBConstellationStar> getConstellationStarList() {
        return this.constellationStars;
    }

    public String getShrineName() {
        return this.shrineName;
    }

    public boolean getShrineNormalDisabled() {
        return this.shrineNormalDisabled;
    }

    public boolean getShrineNormalLocked() {
        return this.shrineNormalLocked;
    }

    public boolean getShrineEpicDisabled() {
        return this.shrineEpicDisabled;
    }

    public boolean getShrineEpicLocked() {
        return this.shrineEpicLocked;
    }

    public boolean getShrineLegendaryDisabled() {
        return this.shrineLegendaryDisabled;
    }

    public boolean getShrineLegendaryLocked() {
        return this.shrineLegendaryLocked;
    }

    public String getButtonSkillID() {
        return this.buttonSkillID;
    }

    public int getPosX() {
        return this.posX;
    }

    public int getPosY() {
        return this.posY;
    }

    public int getOffsetX() {
        return this.offsetX;
    }

    public int getOffsetY() {
        return this.offsetY;
    }

    public boolean getCircularButton() {
        return this.circularButton;
    }

    public String getMasteryBarID() {
        return this.masteryBarID;
    }

    public String getSkillPaneID() {
        return this.skillPaneID;
    }

    public String getMasteryBitmapID() {
        return this.masteryBitmapID;
    }

    public List<String> getSkillButtonList() {
        return this.skillButtons;
    }

    public String getTitleTag() {
        return this.titleTag;
    }

    public List<DBSkillTreeAlloc> getMasterySkillList() {
        return this.masterySkillIDs;
    }

    public String getSkillBuffID() {
        return this.skillBuffID;
    }

    public String getSkillDescription() {
        return this.skillDescription;
    }

    public String getSkillNameTag() {
        return this.skillNameTag;
    }

    public String getSkillName() {
        return this.skillName;
    }

    public boolean isMastery() {
        return this.mastery;
    }

    public boolean isDevotion() {
        return this.devotion;
    }

    public boolean isExclusive() {
        return this.exclusive;
    }

    public int getSkillTier() {
        return this.skillTier;
    }

    public int getSkillMaxLevel() {
        return this.maxLevel;
    }

    public String getSkillBitmapDownID() {
        return this.bitmapDownID;
    }

    public String getSkillBitmapUpID() {
        return this.bitmapUpID;
    }

    public int getSkillLevel() {
        return this.skillLevel;
    }

    public int getSkillDuration() {
        return this.skillDuration;
    }

    public boolean hasSkillBonusIncrement() {
        return this.bonusIncrement;
    }

    public boolean hasSkillModifier() {
        return this.skillModified;
    }

    public boolean isDependencyAll() {
        return this.skillDependencyAll;
    }

    public List<DBSkillGranted> getGrantedSkillList() {
        return this.dbGrantedSkills;
    }

    public List<DBSkillSpawn> getSpawnPetList() {
        return this.dbSpawnPets;
    }

    public List<Integer> getSkillXPLevelList() {
        return this.skillXPLevels;
    }

    public List<DBSkillDependency> getSkillDependencyList() {
        return this.skillDependencies;
    }

    public List<DBSkillConnector> getSkillConnectorList() {
        return this.skillConnections;
    }

    public int getTriggerChance() {
        return this.triggerChance;
    }

    public String getTriggerType() {
        return this.triggerType;
    }

    public int getLootRandomCost() {
        return this.lootRandomCost;
    }

    public String getLootRandomName() {
        return this.lootRandomName;
    }

    public String getConversionIn() {
        return this.convertIn;
    }

    public String getConversionOut() {
        return this.convertOut;
    }

    public String getConversionIn2() {
        return this.convertIn2;
    }

    public String getConversionOut2() {
        return this.convertOut2;
    }

    public String getItemSkillID() {
        return this.itemSkillID;
    }

    public String getItemSkillLevelFormula() {
        return this.itemSkillLevelFormula;
    }

    public int getItemSkillLevel() {
        return this.itemSkillLevel;
    }

    public int getOffensiveChance() {
        return this.offensiveChance;
    }

    public String getPetBonusID() {
        return this.petBonusID;
    }

    public String getRarity() {
        return this.rarity;
    }

    public int getRequiredLevel() {
        return this.reqLevel;
    }

    public int getRetaliationChance() {
        return this.retaliationChance;
    }

    public int getRNGPercent() {
        return this.rngPercent;
    }

    public String getSkillControllerID() {
        return this.skillControllerID;
    }

    public List<DBAffixSet.DBEntry> getAffixSetRandomizerList() {
        return this.randomizers;
    }

    public List<String> getItemSetItemIDList() {
        return this.itemSetItemIDs;
    }

    public String getItemSetDescriptionTag() {
        return this.itemSetDescTag;
    }

    public int getItemSetSkillModifierLevel() {
        return this.skillModifierLevel;
    }

    public String getItemSetNameTag() {
        return this.itemSetNameTag;
    }

    public boolean getTableNormalPrefixSuffix() {
        return this.nPre_nSuf;
    }

    public boolean getTableNormalPrefixRareSuffix() {
        return this.nPre_rSuf;
    }

    public boolean getTableRarePrefixNormalSuffix() {
        return this.rPre_nSuf;
    }

    public boolean getTableRarePrefixSuffix() {
        return this.rPre_rSuf;
    }

    public List<DBLootTableItemAlloc> getTableItemAllocList() {
        return this.tableItems;
    }

    public List<DBLootTableAffixSetAlloc> getTableAffixSetAllocList() {
        return this.tableAffixSets;
    }

    public List<DBLootTableSetAlloc> getTableSetAllocList() {
        return this.tableSetAllocs;
    }

    public List<DBFormula> getFormulaSetFormulaList() {
        return this.formulaSetFormulas;
    }

    public String getArmorClass() {
        return this.armorClass;
    }

    public String getArtifactClass() {
        return this.artifactClass;
    }

    public String getMeshID() {
        return this.meshID;
    }

    public String getBaseTextureID() {
        return this.baseTextureID;
    }

    public String getBumpTextureID() {
        return this.bumpTextureID;
    }

    public String getGlowTextureID() {
        return this.glowTextureID;
    }

    public String getShaderID() {
        return this.shaderID;
    }

    public String getBitmapID() {
        return this.bitmapID;
    }

    public String getShardBitmapID() {
        return this.shardBitmapID;
    }

    public String getItemNameTag() {
        return this.itemNameTag;
    }

    public int getGenderCode() {
        return this.genderCode;
    }

    public String getItemDescription() {
        return this.itemDescription;
    }

    public String getItemName() {
        return this.itemName;
    }

    public String getQualityTag() {
        return this.qualityTag;
    }

    public String getStyleTag() {
        return this.styleTag;
    }

    public String getItemSetID() {
        return this.itemSetID;
    }

    public String getArtifactID() {
        return this.artifactID;
    }

    public String getBonusAffixSetID() {
        return this.bonusAffixSetID;
    }

    public String getCostFormulaSetID() {
        return this.costFormulaSetID;
    }

    public boolean isSoulbound() {
        return this.soulbound;
    }

    public boolean isHidePrefix() {
        return this.hidePrefix;
    }

    public boolean isHideSuffix() {
        return this.hideSuffix;
    }

    public boolean isQuestItem() {
        return this.questItem;
    }

    public boolean isCannotPickup() {
        return this.cannotPickup;
    }

    public int getItemLevel() {
        return this.itemLevel;
    }

    public int getPlusAllSkills() {
        return this.plusAllSkills;
    }

    public int getComponentPieces() {
        return this.componentPieces;
    }

    public int getMaxStackSize() {
        return this.maxStackSize;
    }

    public List<DBSkillModifier> getSkillModifierList() {
        return this.skillModifiers;
    }

    public void addModifierSkillID(int index, String skillID) {
        boolean found = false;
        for (DBSkillModifier modifier : this.skillModifiers) {
            if (modifier.getIndex() != index) continue;
            modifier.setSkillID(skillID);
            found = true;
            break;
        }
        if (!found) {
            DBSkillModifier modifier = new DBSkillModifier();
            modifier.setIndex(index);
            modifier.setSkillID(skillID);
            this.skillModifiers.add(modifier);
        }
    }

    public void addModifierModifierID(int index, String modifierID) {
        boolean found = false;
        for (DBSkillModifier modifier : this.skillModifiers) {
            if (modifier.getIndex() != index) continue;
            modifier.setModifierID(modifierID);
            found = true;
            break;
        }
        if (!found) {
            DBSkillModifier modifier = new DBSkillModifier();
            modifier.setIndex(index);
            modifier.setModifierID(modifierID);
            this.skillModifiers.add(modifier);
        }
    }

    public ItemSlots getItemSlots() {
        return this.slots;
    }

    public String getPetFormulaLevel() {
        return this.petFormulaLevel;
    }

    public String getPetBioID() {
        return this.petBioID;
    }

    public String getPetDieSkillID() {
        return this.petDieSkillID;
    }

    public List<DBPetSkill> getPetSkillList() {
        return this.petSkills;
    }

    public String getPetName() {
        return this.petName;
    }

    public String getBioFormulaLife() {
        return this.bioFormulaLife;
    }

    public String getBioFormulaMana() {
        return this.bioFormulaMana;
    }

    public void setFileDescription(String filedesc) {
        this.fileDesc = filedesc;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setRecordClass(String recordClass) {
        this.recordClass = recordClass;
    }

    public void setTemplate(String template) {
        this.template = template;
        if (template != null) {
            this.mastery = template.equals("database/templates/skill_mastery.tpl");
        }
    }

    public void setDLCRequirement(String dlcRequirement) {
        dlcRequirement = this.dlcRequirement;
    }

    public void setDBFormulaSet(DBFormulaSet dbFormulaSet) {
        this.dbFormulaSet = dbFormulaSet;
    }

    public void addFactionReputationStateTag(int index, String stateTag) {
        boolean found = false;
        for (DBFactionReputation reputation : this.factionReputations) {
            if (reputation.getIndex() != index) continue;
            reputation.setStateTag(stateTag);
            found = true;
            break;
        }
        if (!found) {
            DBFactionReputation reputation = new DBFactionReputation();
            reputation.setIndex(index);
            reputation.setStateTag(stateTag);
            this.factionReputations.add(reputation);
        }
    }

    public void addFactionReputationValue(int index, int value) {
        boolean found = false;
        for (DBFactionReputation reputation : this.factionReputations) {
            if (reputation.getIndex() != index) continue;
            reputation.setValue(value);
            found = true;
            break;
        }
        if (!found) {
            DBFactionReputation reputation = new DBFactionReputation();
            reputation.setIndex(index);
            reputation.setValue(value);
            this.factionReputations.add(reputation);
        }
    }

    public void addMasteryTier(int index, int value) {
        DBEngineMasteryTier mt = new DBEngineMasteryTier(index, value);
        this.masteryTiers.add(mt);
    }

    public void setFactionAltNeutralTag(String factionAltNeutralTag) {
        this.factionAltNeutralTag = factionAltNeutralTag;
    }

    public void setFactionBountyEnabled(boolean factionBountyEnabled) {
        this.factionBountyEnabled = factionBountyEnabled;
    }

    public void setFactionQuestEnabled(boolean factionQuestEnabled) {
        this.factionQuestEnabled = factionQuestEnabled;
    }

    public void setFactionTag(String factionTag) {
        this.factionTag = factionTag;
    }

    public void addSkillMaster(String classTableID) {
        if (this.classTableIDs.contains(classTableID)) {
            return;
        }
        this.classTableIDs.add(classTableID);
    }

    public void setMerchantFactionID(String merchantFactionID) {
        this.merchantFactionID = merchantFactionID;
    }

    public void setMerchantTableSetID(String merchantTableSetID) {
        this.merchantTableSetID = merchantTableSetID;
    }

    public void addMerchantTableSetTableID(String tableID) {
        this.merchantTableIDs.add(tableID);
    }

    public void addMerchantTableItemID(String itemID) {
        this.merchantItemIDs.add(itemID);
    }

    public void setPlayerBaseDex(int playerBaseDex) {
        this.playerBaseDex = playerBaseDex;
    }

    public void setPlayerBaseInt(int playerBaseInt) {
        this.playerBaseInt = playerBaseInt;
    }

    public void setPlayerBaseStr(int playerBaseStr) {
        this.playerBaseStr = playerBaseStr;
    }

    public void setPlayerBaseLife(int playerBaseLife) {
        this.playerBaseLife = playerBaseLife;
    }

    public void setPlayerBaseMana(int playerBaseMana) {
        this.playerBaseMana = playerBaseMana;
    }

    public void addMastery(String tag, String masteryID) {
        String s = tag.substring("skillTree".length());
        int index = 0;
        try {
            index = Integer.parseInt(s);
        }
        catch (NumberFormatException ex) {
            return;
        }
        if (!DBEnginePlayerMasteries.containsSkillTreeID(this.masteries, masteryID)) {
            this.masteries.add(new DBEnginePlayerMasteries(masteryID, index));
        }
    }

    public void setPlayerIncDex(int playerIncDex) {
        this.playerIncDex = playerIncDex;
    }

    public void setPlayerIncInt(int playerIncInt) {
        this.playerIncInt = playerIncInt;
    }

    public void setPlayerIncStr(int playerIncStr) {
        this.playerIncStr = playerIncStr;
    }

    public void setPlayerIncLife(int playerIncLife) {
        this.playerIncLife = playerIncLife;
    }

    public void setPlayerIncMana(int playerIncMana) {
        this.playerIncMana = playerIncMana;
    }

    public void setPlayerMaxDevotion(int playerMaxDevotion) {
        this.playerMaxDevotion = playerMaxDevotion;
    }

    public void setPlayerMaxLevel(int playerMaxLevel) {
        this.playerMaxLevel = playerMaxLevel;
    }

    public void setXPFormula(String xpFormula) {
        this.xpFormula = xpFormula;
    }

    public void addLevelStatPoints(int points, int index) {
        DBEngineLevel.LevelStats stats = null;
        int skillPoints = 0;
        for (DBEngineLevel.LevelStats ls : this.levelStats) {
            int p = ls.getSkillPoints();
            if (p != 0) {
                skillPoints = p;
            }
            if (stats.getLevel() != index) continue;
            stats = ls;
            break;
        }
        boolean statExists = false;
        if (stats == null) {
            statExists = false;
        } else {
            boolean bl = statExists = stats.getLevel() == index;
        }
        if (statExists) {
            stats.setStatPoints(points);
        } else {
            stats = new DBEngineLevel.LevelStats();
            stats.setLevel(index);
            stats.setStatPoints(points);
            stats.setSkillPoints(skillPoints);
            this.levelStats.add(stats);
        }
    }

    public void addLevelSkillPoints(int points, int index) {
        DBEngineLevel.LevelStats stats = null;
        int statPoints = 0;
        for (DBEngineLevel.LevelStats ls : this.levelStats) {
            int p = ls.getStatPoints();
            if (p != 0) {
                statPoints = p;
            }
            if (ls.getLevel() != index) continue;
            stats = ls;
            break;
        }
        boolean statExists = false;
        if (stats == null) {
            statExists = false;
        } else {
            boolean bl = statExists = stats.getLevel() == index;
        }
        if (statExists) {
            stats.setSkillPoints(points);
        } else {
            stats = new DBEngineLevel.LevelStats();
            stats.setLevel(index);
            stats.setStatPoints(statPoints);
            stats.setSkillPoints(points);
            this.levelStats.add(stats);
        }
    }

    public void setAscendedRecipeCommonID(String ascendedRecipeCommon) {
        this.ascendedRecipeCommon = ascendedRecipeCommon;
    }

    public void setAscendedRecipeRareID(String ascendedRecipeRare) {
        this.ascendedRecipeRare = ascendedRecipeRare;
    }

    public void setAscendedRecipeEpicID(String ascendedRecipeEpic) {
        this.ascendedRecipeEpic = ascendedRecipeEpic;
    }

    public void setAscendedRecipeLegendaryID(String ascendedRecipeLegendary) {
        this.ascendedRecipeLegendary = ascendedRecipeLegendary;
    }

    public void setAscendedBlueprintID(String ascendedBlueprintID) {
        this.ascendedBlueprintID = ascendedBlueprintID;
    }

    public void addAscendedBlueprintAffixSetRecord(String value, int itemCategory, int tableCategory) {
        if (value == null) {
            return;
        }
        if (value.isEmpty()) {
            return;
        }
        if (itemCategory == -1) {
            return;
        }
        if (tableCategory == -1) {
            return;
        }
        DBAscendBlueprint.DBAscendAffixSet set = new DBAscendBlueprint.DBAscendAffixSet(this.fileName, value, itemCategory, tableCategory);
        this.ascendedBlueprintAffixSets.add(set);
    }

    public void setXOffset(int xOffset) {
        this.xOffset = xOffset;
    }

    public void setXSize(int xSize) {
        this.xSize = xSize;
    }

    public void setYOffset(int yOffset) {
        this.yOffset = yOffset;
    }

    public void setYSize(int ySize) {
        this.ySize = ySize;
    }

    public void setConstellationNameTag(String constellationNameTag) {
        this.constellationNameTag = constellationNameTag;
    }

    public void getConstellationInfoTag(String constellationInfoTag) {
        this.constellationInfoTag = constellationInfoTag;
    }

    public void addConstellationAffinityName(String tag, String name) {
        boolean found = false;
        boolean required = tag.startsWith("affinityRequired");
        int index = 0;
        String s = null;
        s = required ? tag.substring("affinityRequiredName".length()) : tag.substring("affinityGivenName".length());
        try {
            index = Integer.parseInt(s);
        }
        catch (NumberFormatException ex) {
            return;
        }
        for (DBConstellationAffinity dbAffinity : this.constellationAffinities) {
            if (dbAffinity.getIndex() != index || dbAffinity.isRequired() != required) continue;
            dbAffinity.setAffinity(name);
            found = true;
            break;
        }
        if (!found) {
            DBConstellationAffinity dbAffinity = new DBConstellationAffinity();
            dbAffinity.setIndex(index);
            dbAffinity.setRequired(required);
            dbAffinity.setAffinity(name);
            this.constellationAffinities.add(dbAffinity);
        }
    }

    public void addConstellationAffinityPoints(String tag, int points) {
        boolean found = false;
        boolean required = tag.startsWith("affinityRequired");
        int index = 0;
        String s = null;
        s = required ? tag.substring("affinityRequired".length()) : tag.substring("affinityGiven".length());
        try {
            index = Integer.parseInt(s);
        }
        catch (NumberFormatException ex) {
            return;
        }
        for (DBConstellationAffinity dbAffinity : this.constellationAffinities) {
            if (dbAffinity.getIndex() != index || dbAffinity.isRequired() != required) continue;
            dbAffinity.setPoints(points);
            found = true;
            break;
        }
        if (!found) {
            DBConstellationAffinity dbAffinity = new DBConstellationAffinity();
            dbAffinity.setIndex(index);
            dbAffinity.setRequired(required);
            dbAffinity.setPoints(points);
            this.constellationAffinities.add(dbAffinity);
        }
    }

    public void addConstellationStar(String tag, String skillID) {
        int index = 0;
        String s = null;
        s = tag.substring("devotionButton".length());
        try {
            index = Integer.parseInt(s);
        }
        catch (NumberFormatException ex) {
            return;
        }
        DBConstellationStar dbStar = new DBConstellationStar();
        dbStar.setIndex(index);
        dbStar.setButtonID(skillID);
        this.constellationStars.add(dbStar);
    }

    public void setShrineName(String shrineNameTag) {
        this.shrineName = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_SHRINES, shrineNameTag, false);
    }

    public void setShrineNormalDisabled(boolean shrineNormalDisabled) {
        this.shrineNormalDisabled = shrineNormalDisabled;
    }

    public void setShrineNormalLocked(boolean shrineNormalLocked) {
        this.shrineNormalLocked = shrineNormalLocked;
    }

    public void setShrineEpicDisabled(boolean shrineEpicDisabled) {
        this.shrineEpicDisabled = shrineEpicDisabled;
    }

    public void setShrineEpicLocked(boolean shrineEpicLocked) {
        this.shrineEpicLocked = shrineEpicLocked;
    }

    public void setShrineLegendaryDisabled(boolean shrineLegendaryDisabled) {
        this.shrineLegendaryDisabled = shrineLegendaryDisabled;
    }

    public void setShrineLegendaryLocked(boolean shrineLegendaryLocked) {
        this.shrineLegendaryLocked = shrineLegendaryLocked;
    }

    public void setButtonSkillID(String buttonSkillID) {
        this.buttonSkillID = buttonSkillID;
    }

    public void setPosX(int posX) {
        this.posX = posX;
    }

    public void setPosY(int posY) {
        this.posY = posY;
    }

    public void setOffsetX(int offsetX) {
        this.offsetX = offsetX;
    }

    public void setOffsetY(int offsetY) {
        this.offsetY = offsetY;
    }

    public void setCircularButton(boolean circularButton) {
        this.circularButton = circularButton;
    }

    public void setMasteryBarID(String masteryBarID) {
        this.masteryBarID = masteryBarID;
    }

    public void setSkillPaneID(String skillPaneID) {
        this.skillPaneID = skillPaneID;
    }

    public void setMasteryBitmapID(String masteryBitmapID) {
        this.masteryBitmapID = masteryBitmapID;
    }

    public void addSkillButton(String skillButton) {
        this.skillButtons.add(skillButton);
    }

    public void setTitleTag(String titleTag) {
        this.titleTag = titleTag;
    }

    public void addMasterySkill(String skillID, int index) {
        DBSkillTreeAlloc alloc = new DBSkillTreeAlloc(skillID, index);
        this.masterySkillIDs.add(alloc);
    }

    public void setSkillBuffID(String skillBuffID) {
        this.skillBuffID = skillBuffID;
    }

    public void setSkillDescription(String skillBaseDescription) {
        this.skillDescription = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_SKILLS, skillBaseDescription, true);
    }

    public void setDevotion(boolean devotion) {
        this.devotion = devotion;
    }

    public void setExclusive(boolean exclusive) {
        this.exclusive = exclusive;
    }

    public void setSkillTier(int skillTier) {
        this.skillTier = skillTier;
    }

    public void setSkillMaxLevel(int maxLevel) {
        this.maxLevel = maxLevel;
    }

    public void setSkillBitmapDownID(String bitmapDownID) {
        this.bitmapDownID = bitmapDownID;
    }

    public void setSkillBitmapUpID(String bitmapUpID) {
        this.bitmapUpID = bitmapUpID;
    }

    public void setSkillLevel(int skillLevel) {
        this.skillLevel = skillLevel;
    }

    public void setSkillDuration(int skillDuration) {
        this.skillDuration = skillDuration;
    }

    public void setSkillBonusIncrement(boolean bonusIncrement) {
        this.bonusIncrement = bonusIncrement;
    }

    public void setSkillModified(boolean skillModified) {
        this.skillModified = skillModified;
    }

    public void setDependencyAll(boolean skillDependencyAll) {
        this.skillDependencyAll = skillDependencyAll;
    }

    public void addGrantedSkill(String grantedID) {
        DBSkillGranted skill = new DBSkillGranted(grantedID);
        this.dbGrantedSkills.add(skill);
    }

    public void addSpawnPet(int index, String petID) {
        DBSkillSpawn pet = new DBSkillSpawn(index, petID);
        this.dbSpawnPets.add(pet);
    }

    public void addSkillXPLevel(String xp) {
        try {
            Integer i = Integer.valueOf(xp);
            this.skillXPLevels.add(i);
            if (i > 0) {
                this.devotion = true;
            }
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
    }

    public void addSkillConnectionOff(String connector, int index) {
        boolean found = false;
        for (DBSkillConnector connection : this.skillConnections) {
            if (connection.getIndex() != index) continue;
            found = true;
            connection.setConnectionOffID(connector);
            break;
        }
        if (!found) {
            DBSkillConnector connection = new DBSkillConnector(index, connector, null);
            this.skillConnections.add(connection);
        }
    }

    public void addSkillConnectionOn(String connector, int index) {
        boolean found = false;
        for (DBSkillConnector connection : this.skillConnections) {
            if (connection.getIndex() != index) continue;
            found = true;
            connection.setConnectionOnID(connector);
            break;
        }
        if (!found) {
            DBSkillConnector connection = new DBSkillConnector(index, null, connector);
            this.skillConnections.add(connection);
        }
    }

    public void addSkillDependency(String skillDep) {
        DBSkillDependency dep = new DBSkillDependency(null, skillDep);
        this.skillDependencies.add(dep);
    }

    public void setSkillNameTag(String skillNameTag) {
        this.skillNameTag = skillNameTag;
        if (skillNameTag != null) {
            this.skillName = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_SKILLS, skillNameTag, false);
        }
    }

    public void setTriggerChance(int triggerChance) {
        this.triggerChance = triggerChance;
    }

    public void setTriggerType(String triggerType) {
        this.triggerType = triggerType;
    }

    public void setLootRandomCost(int lootRandomCost) {
        this.lootRandomCost = lootRandomCost;
    }

    public void setLootRandomName(String lootRandomName) {
        this.lootRandomName = lootRandomName;
    }

    private static boolean isValidConversionType(String convert) {
        if (convert == null) {
            return false;
        }
        return convert.equals("Physical") || convert.equals("Pierce") || convert.equals("Elemental") || convert.equals("Cold") || convert.equals("Fire") || convert.equals("Poison") || convert.equals("Lightning") || convert.equals("Life") || convert.equals("Chaos") || convert.equals("Aether") || convert.equals("Stun");
    }

    public void setConversionIn(String convertIn) {
        if (!ARZRecord.isValidConversionType(convertIn)) {
            return;
        }
        this.convertIn = convertIn;
    }

    public void setConversionOut(String convertOut) {
        if (!ARZRecord.isValidConversionType(convertOut)) {
            return;
        }
        this.convertOut = convertOut;
    }

    public void setConversionIn2(String convertIn) {
        if (!ARZRecord.isValidConversionType(convertIn)) {
            return;
        }
        this.convertIn2 = convertIn;
    }

    public void setConversionOut2(String convertOut) {
        if (!ARZRecord.isValidConversionType(convertOut)) {
            return;
        }
        this.convertOut2 = convertOut;
    }

    public void addRace(String tag, String name) {
        boolean found = false;
        for (DBStatBonusRace race : this.dbStatBonusRaces) {
            if (!race.getRaceTag().equals(tag)) continue;
            found = true;
            break;
        }
        if (!found) {
            DBStatBonusRace race = new DBStatBonusRace();
            race.setID(this.fileName);
            race.setRaceTag(tag);
            race.setRaceName(name);
            this.dbStatBonusRaces.add(race);
        }
    }

    public void setItemSkillID(String itemSkillID) {
        this.itemSkillID = itemSkillID;
    }

    public void setItemSkillLevelFormula(String itemSkillLevelFormula) {
        this.itemSkillLevelFormula = itemSkillLevelFormula;
    }

    public void setItemSkillLevel(int itemSkillLevel) {
        this.itemSkillLevel = itemSkillLevel;
    }

    public void setOffensiveChance(int offensiveChance) {
        this.offensiveChance = offensiveChance;
    }

    public void setPetBonusID(String petBonusID) {
        this.petBonusID = petBonusID;
    }

    public void setRarity(String rarity) {
        if (rarity == null) {
            return;
        }
        if (rarity.equals("Common;Magical;Rare;Epic;Legendary;Broken;")) {
            return;
        }
        if (rarity.equals("Common;Magical;Rare;Epic;Legendary;Quest")) {
            return;
        }
        this.rarity = rarity;
    }

    public void setRequiredLevel(int reqLevel) {
        this.reqLevel = reqLevel;
    }

    public void setRetaliationChance(int retaliationChance) {
        this.retaliationChance = retaliationChance;
    }

    public void setRNGPercent(int rngPercent) {
        this.rngPercent = rngPercent;
    }

    public void setSkillControllerID(String skillControllerID) {
        this.skillControllerID = skillControllerID;
    }

    public void addRandomizerAffixIDEntry(int index, String affixID) {
        boolean found = false;
        for (DBAffixSet.DBEntry entry : this.randomizers) {
            if (entry.getIndex() != index) continue;
            entry.setAffixID(affixID);
            found = true;
            break;
        }
        if (!found) {
            DBAffixSet.DBEntry entry = new DBAffixSet.DBEntry();
            entry.setIndex(index);
            entry.setAffixID(affixID);
            this.randomizers.add(entry);
        }
    }

    public void addRandomizerMaxLevelEntry(int index, int level) {
        boolean found = false;
        for (DBAffixSet.DBEntry entry : this.randomizers) {
            if (entry.getIndex() != index) continue;
            entry.setMaxLevel(level);
            found = true;
            break;
        }
        if (!found) {
            DBAffixSet.DBEntry entry = new DBAffixSet.DBEntry();
            entry.setIndex(index);
            entry.setMaxLevel(level);
            this.randomizers.add(entry);
        }
    }

    public void addRandomizerMinLevelEntry(int index, int level) {
        boolean found = false;
        for (DBAffixSet.DBEntry entry : this.randomizers) {
            if (entry.getIndex() != index) continue;
            entry.setMinLevel(level);
            found = true;
            break;
        }
        if (!found) {
            DBAffixSet.DBEntry entry = new DBAffixSet.DBEntry();
            entry.setIndex(index);
            entry.setMinLevel(level);
            this.randomizers.add(entry);
        }
    }

    public void addItemSetItemID(String itemID) {
        this.itemSetItemIDs.add(itemID);
    }

    public void setItemSetDescriptionTag(String itemSetDescTag) {
        this.itemSetDescTag = itemSetDescTag;
    }

    public void setItemSetSkillModifierLevel(int value, int index) {
        if (value == 1 && this.skillModifierLevel == 0) {
            this.skillModifierLevel = index;
        }
    }

    public void setItemSetNameTag(String itemSetNameTag) {
        this.itemSetNameTag = itemSetNameTag;
    }

    public void addTableItemID(String itemID) {
        DBLootTableItemAlloc alloc = new DBLootTableItemAlloc(this.fileName, itemID);
        this.tableItems.add(alloc);
    }

    public void addTableAffixSetID(int index, int type, String affixSetID) {
        boolean found = false;
        for (DBLootTableAffixSetAlloc affixSet : this.tableAffixSets) {
            if (affixSet.getIndex() != index || affixSet.getAffixType() != type) continue;
            affixSet.setAffixSetID(affixSetID);
            found = true;
            break;
        }
        if (!found) {
            DBLootTableAffixSetAlloc affixSet = new DBLootTableAffixSetAlloc();
            affixSet.setIndex(index);
            affixSet.setAffixType(type);
            affixSet.setAffixSetID(affixSetID);
            this.tableAffixSets.add(affixSet);
        }
    }

    public void addTableMaxLevel(int index, int type, int levelMax) {
        boolean found = false;
        for (DBLootTableAffixSetAlloc affixSet : this.tableAffixSets) {
            if (affixSet.getIndex() != index || affixSet.getAffixType() != type) continue;
            affixSet.setMaxLevel(levelMax);
            found = true;
            break;
        }
        if (!found) {
            DBLootTableAffixSetAlloc affixSet = new DBLootTableAffixSetAlloc();
            affixSet.setIndex(index);
            affixSet.setAffixType(type);
            affixSet.setMaxLevel(levelMax);
            this.tableAffixSets.add(affixSet);
        }
    }

    public void addTableMinLevel(int index, int type, int levelMin) {
        boolean found = false;
        for (DBLootTableAffixSetAlloc affixSet : this.tableAffixSets) {
            if (affixSet.getIndex() != index || affixSet.getAffixType() != type) continue;
            affixSet.setMinLevel(levelMin);
            found = true;
            break;
        }
        if (!found) {
            DBLootTableAffixSetAlloc affixSet = new DBLootTableAffixSetAlloc();
            affixSet.setIndex(index);
            affixSet.setAffixType(type);
            affixSet.setMinLevel(levelMin);
            this.tableAffixSets.add(affixSet);
        }
    }

    public void setTableNormalPrefixSuffix(boolean nPre_nSuf) {
        this.nPre_nSuf = nPre_nSuf;
    }

    public void setTableNormalPrefixRareSuffix(boolean nPre_rSuf) {
        this.nPre_rSuf = nPre_rSuf;
    }

    public void setTableRarePrefixNormalSuffix(boolean rPre_nSuf) {
        this.rPre_nSuf = rPre_nSuf;
    }

    public void setTableRarePrefixSuffix(boolean rPre_rSuf) {
        this.rPre_rSuf = rPre_rSuf;
    }

    public void addTableSetTableID(String tableID) {
        boolean found = false;
        for (DBLootTableSetAlloc entry : this.tableSetAllocs) {
            if (entry.getTableID() != null) continue;
            entry.setTableID(tableID);
            found = true;
            break;
        }
        if (!found) {
            DBLootTableSetAlloc entry = new DBLootTableSetAlloc();
            entry.setTableID(tableID);
            this.tableSetAllocs.add(entry);
        }
    }

    public void addTableSetMinLevel(int levelMin) {
        boolean found = false;
        for (DBLootTableSetAlloc entry : this.tableSetAllocs) {
            if (entry.getMinLevel() != -1) continue;
            entry.setMinLevel(levelMin);
            found = true;
            break;
        }
        if (!found) {
            DBLootTableSetAlloc entry = new DBLootTableSetAlloc();
            entry.setMinLevel(levelMin);
            this.tableSetAllocs.add(entry);
        }
    }

    public void addFormulaSetFormula(String formulaID, String formula) {
        if (formula == null) {
            return;
        }
        if (formula.isEmpty()) {
            return;
        }
        DBFormula dbf = new DBFormula();
        dbf.setFormulaID(formulaID);
        dbf.setFormula(formula);
        this.formulaSetFormulas.add(dbf);
    }

    public void setArmorClass(String armorClass) {
        if (armorClass == null) {
            return;
        }
        if (armorClass.equals("Caster;Light;Heavy;")) {
            return;
        }
        this.armorClass = armorClass;
    }

    public void setArtifactClass(String artifactClass) {
        if (artifactClass == null) {
            return;
        }
        if (artifactClass.equals("Lesser;Greater;Divine;")) {
            return;
        }
        this.artifactClass = artifactClass;
    }

    public void setMeshID(String meshID) {
        this.meshID = meshID;
    }

    public void setBaseTextureID(String baseTextureID) {
        this.baseTextureID = baseTextureID;
    }

    public void addBaseTextureID(String baseTextureID) {
        this.baseTextureID = this.baseTextureID == null ? baseTextureID : this.baseTextureID + ";" + baseTextureID;
    }

    public void setBumpTextureID(String bumpTextureID) {
        this.bumpTextureID = bumpTextureID;
    }

    public void addBumpTextureID(String bumpTextureID) {
        this.bumpTextureID = this.bumpTextureID == null ? bumpTextureID : this.bumpTextureID + ";" + bumpTextureID;
    }

    public void setGlowTextureID(String glowTextureID) {
        this.glowTextureID = glowTextureID;
    }

    public void addGlowTextureID(String glowTextureID) {
        this.glowTextureID = this.glowTextureID == null ? glowTextureID : this.glowTextureID + ";" + glowTextureID;
    }

    public void setShaderID(String shaderID) {
        this.shaderID = shaderID;
    }

    public void setBitmapID(String bitmapID) {
        this.bitmapID = bitmapID;
    }

    public void setShardBitmapID(String shardBitmapID) {
        this.shardBitmapID = shardBitmapID;
    }

    public void setItemDescriptionTag(String itemDescriptionTag) {
        this.itemDescriptionTag = itemDescriptionTag;
        this.itemDescription = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_ITEMS, itemDescriptionTag, true);
        if (this.itemDescription == null) {
            this.itemDescription = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_STORY, itemDescriptionTag, true);
        }
    }

    private String insertLineBreaks(String s) {
        String newS = "";
        int len = 0;
        int posBlank = s.indexOf(" ");
        while (posBlank != -1) {
            String word;
            int posBreak = s.indexOf("<br>");
            if (posBreak != -1 && posBreak < posBlank) {
                word = s.substring(0, posBreak + 4);
                s = s.substring(posBreak + 4);
                newS = newS + word;
                len = 0;
            } else {
                word = s.substring(0, posBlank);
                s = s.substring(posBlank + 1);
                newS = newS + word;
                if ((len += word.length()) < 80) {
                    newS = newS + " ";
                } else {
                    newS = newS + "<br>";
                    len = 0;
                }
            }
            posBlank = s.indexOf(" ");
        }
        newS = newS + s;
        return newS;
    }

    public void setItemNameTag(String itemNameTag) {
        this.itemNameTag = itemNameTag;
        String s = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_ITEMS, itemNameTag, false);
        if (s == null) {
            s = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_STORY, itemNameTag, false);
        }
        this.genderCode = -1;
        if (s != null && s.startsWith("[")) {
            String code = s.substring(0, 4);
            s = s.substring(4);
            this.genderCode = ARZDecompress.getGenderCode(code);
        }
        if (this.genderCode == -1) {
            this.genderCode = 0;
        }
        this.itemName = s;
    }

    public void setQualityTag(String qualityTag) {
        this.qualityTag = qualityTag;
    }

    public void setStyleTag(String styleTag) {
        this.styleTag = styleTag;
    }

    public void setItemSetID(String itemSetID) {
        this.itemSetID = itemSetID;
    }

    public void setArtifactID(String artifactID) {
        this.artifactID = artifactID;
    }

    public void setBonusAffixSetID(String bonusAffixSetID) {
        this.bonusAffixSetID = bonusAffixSetID;
    }

    public void setCostFormulaSetID(String costFormulaSetID) {
        this.costFormulaSetID = costFormulaSetID;
    }

    public void setSoulbound(boolean soulbound) {
        this.soulbound = soulbound;
    }

    public void setHidePrefix(boolean hidePrefix) {
        this.hidePrefix = hidePrefix;
    }

    public void setHideSuffix(boolean hideSuffix) {
        this.hideSuffix = hideSuffix;
    }

    public void setQuestItem(boolean questItem) {
        this.questItem = questItem;
    }

    public void setCannotPickup(boolean cannotPickup) {
        this.cannotPickup = cannotPickup;
    }

    public void setItemLevel(int itemLevel) {
        this.itemLevel = itemLevel;
    }

    public void setPlusAllSkills(int plusAllSkills) {
        this.plusAllSkills = plusAllSkills;
    }

    public void setComponentPieces(int componentPieces) {
        this.componentPieces = componentPieces;
    }

    public void setMaxStackSize(int maxStackSize) {
        this.maxStackSize = maxStackSize;
    }

    public void setSlotAxe1H(boolean slotAxe1H) {
        this.slots.slotAxe1H = slotAxe1H;
    }

    public void setSlotAxe2H(boolean slotAxe2H) {
        this.slots.slotAxe2H = slotAxe2H;
    }

    public void setSlotDagger1H(boolean slotDagger1H) {
        this.slots.slotDagger1H = slotDagger1H;
    }

    public void setSlotMace1H(boolean slotMace1H) {
        this.slots.slotMace1H = slotMace1H;
    }

    public void setSlotMace2H(boolean slotMace2H) {
        this.slots.slotMace2H = slotMace2H;
    }

    public void setSlotScepter1H(boolean slotScepter1H) {
        this.slots.slotScepter1H = slotScepter1H;
    }

    public void setSlotSpear1H(boolean slotSpear1H) {
        this.slots.slotSpear1H = slotSpear1H;
    }

    public void setSlotSpear2H(boolean slotSpear2H) {
        this.slots.slotSpear2H = slotSpear2H;
    }

    public void setSlotStaff2H(boolean slotStaff2H) {
        this.slots.slotStaff2H = slotStaff2H;
    }

    public void setSlotSword1H(boolean slotSword1H) {
        this.slots.slotSword1H = slotSword1H;
    }

    public void setSlotSword2H(boolean slotSword2H) {
        this.slots.slotSword2H = slotSword2H;
    }

    public void setSlotRanged1H(boolean slotRanged1H) {
        this.slots.slotRanged1H = slotRanged1H;
    }

    public void setSlotRanged2H(boolean slotRanged2H) {
        this.slots.slotRanged2H = slotRanged2H;
    }

    public void setSlotShield(boolean slotShield) {
        this.slots.slotShield = slotShield;
    }

    public void setSlotOffhand(boolean slotOffhand) {
        this.slots.slotOffhand = slotOffhand;
    }

    public void setSlotAmulet(boolean slotAmulet) {
        this.slots.slotAmulet = slotAmulet;
    }

    public void setSlotBelt(boolean slotBelt) {
        this.slots.slotBelt = slotBelt;
    }

    public void setSlotMedal(boolean slotMedal) {
        this.slots.slotMedal = slotMedal;
    }

    public void setSlotRing(boolean slotRing) {
        this.slots.slotRing = slotRing;
    }

    public void setSlotHead(boolean slotHead) {
        this.slots.slotHead = slotHead;
    }

    public void setSlotShoulders(boolean slotShoulders) {
        this.slots.slotShoulders = slotShoulders;
    }

    public void setSlotChest(boolean slotChest) {
        this.slots.slotChest = slotChest;
    }

    public void setSlotHands(boolean slotHands) {
        this.slots.slotHands = slotHands;
    }

    public void setSlotLegs(boolean slotLegs) {
        this.slots.slotLegs = slotLegs;
    }

    public void setSlotFeet(boolean slotFeet) {
        this.slots.slotFeet = slotFeet;
    }

    public DBStat getCreateDBStat(String search, int index) {
        DBStat dbStat = null;
        DBStat first = null;
        boolean found = false;
        int level = index + 1;
        for (DBStat dbs : this.dbStats) {
            if (dbs == null || !dbs.getStatType().equals(search)) continue;
            if (first == null) {
                first = dbs;
            }
            if (dbs.getSkillLevel() != level) continue;
            dbStat = dbs;
            found = true;
            break;
        }
        if (!found) {
            dbStat = first == null ? new DBStat() : first.clone();
            dbStat.setStatType(search);
            dbStat.setSkillLevel(level);
            this.dbStats.add(dbStat);
        }
        return dbStat;
    }

    public void processItemSkillLevelFormula() {
        if (this.itemSkillLevelFormula == null) {
            return;
        }
        try {
            int value;
            ExpressionBuilder builder = new ExpressionBuilder(this.itemSkillLevelFormula);
            builder = builder.variables("itemLevel");
            Expression expression = builder.build();
            expression.setVariable("itemLevel", this.getRequiredLevel());
            this.itemSkillLevel = value = (int)expression.evaluate();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public void setPetNameTag(String petNameTag) {
        this.skillNameTag = petNameTag;
        if (petNameTag != null) {
            this.petName = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_PETS, petNameTag, false);
        }
    }

    public void setPetFormulaLevel(String petFormulaLevel) {
        this.petFormulaLevel = petFormulaLevel;
    }

    public void setPetBioID(String petBioID) {
        this.petBioID = petBioID;
    }

    public void setPetDieSkillID(String petDieSkillID) {
        this.petDieSkillID = petDieSkillID;
    }

    public void addPetSkillsSkillID(int index, String skillID) {
        boolean found = false;
        for (DBPetSkill psk : this.petSkills) {
            if (psk.getIndex() != index) continue;
            psk.setSkillID(skillID);
            found = true;
            break;
        }
        if (!found) {
            DBPetSkill psk = new DBPetSkill();
            psk.setIndex(index);
            psk.setSkillID(skillID);
            this.petSkills.add(psk);
        }
    }

    public void addPetSkillsFormulaLevel(int index, String formulaLevel) {
        boolean found = false;
        for (DBPetSkill psk : this.petSkills) {
            if (psk.getIndex() != index) continue;
            psk.setFormulaLevel(formulaLevel);
            found = true;
            break;
        }
        if (!found) {
            DBPetSkill psk = new DBPetSkill();
            psk.setIndex(index);
            psk.setFormulaLevel(formulaLevel);
            this.petSkills.add(psk);
        }
    }

    public void setBioFormulaLife(String bioFormulaLife) {
        this.bioFormulaLife = bioFormulaLife;
    }

    public void setBioFormulaMana(String bioFormulaMana) {
        this.bioFormulaMana = bioFormulaMana;
    }

    public static boolean processDir(String dir) {
        if (dir.startsWith("records/controllers/itemskills/basetemplates/")) {
            return false;
        }
        if (dir.startsWith("records/default/")) {
            return false;
        }
        if (dir.startsWith("records/fx/")) {
            return false;
        }
        if (dir.startsWith("records/game/old/")) {
            return false;
        }
        if (dir.startsWith("records/game/reqformula031116/")) {
            return false;
        }
        if (dir.startsWith("records/ingameui/")) {
            return false;
        }
        if (dir.startsWith("records/items/lootchests/")) {
            return false;
        }
        if (dir.startsWith("records/items/testitems/")) {
            return false;
        }
        if (dir.startsWith("records/items/crafting/crafting_")) {
            return false;
        }
        if (dir.startsWith("records/level art/")) {
            return false;
        }
        if (dir.startsWith("records/proxies/")) {
            return false;
        }
        if (dir.startsWith("records/sandbox/")) {
            return false;
        }
        if (dir.startsWith("records/soundgenerators/")) {
            return false;
        }
        if (dir.startsWith("records/sounds/")) {
            return false;
        }
        if (dir.startsWith("records/terraintextures/")) {
            return false;
        }
        if (dir.startsWith("records/triggervolumes/")) {
            return false;
        }
        if (dir.startsWith("records/watertype/")) {
            return false;
        }
        if (dir.startsWith("records/items/gearweapons/staff/crafting/")) {
            return false;
        }
        if (dir.startsWith("records/items/gearweapons/spears/crafting/%")) {
            return false;
        }
        if (dir.startsWith("records/items/crafting/blueprints/weapon/crafting_")) {
            return false;
        }
        if (dir.startsWith("records/creatures/pc/malepc01.dbr")) {
            return true;
        }
        if (dir.startsWith("records/creatures/pc/playerlevels.dbr")) {
            return true;
        }
        if (dir.startsWith("records/creatures/npcs/merchants/")) {
            return true;
        }
        if (dir.startsWith("records/creatures/npcs/npcgear/")) {
            return true;
        }
        if (dir.startsWith("records/creatures/")) {
            return false;
        }
        if (dir.startsWith("records/ui/")) {
            return true;
        }
        return !dir.startsWith("records/ui load tables/");
    }

    public static boolean processTemplate(String template, boolean extractItems) {
        if (template.equals("database/templates/armor_chest.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/armor_feet.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/armor_hands.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/armor_head.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/armor_legs.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/armor_shoulders.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_axe.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_mace.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_dagger.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_scepter.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_spear.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_staff.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_sword.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_ranged1h.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_ranged2h.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_axe2h.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_mace2h.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_spear2h.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_sword2h.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weapon_offhand.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/weaponarmor_shield.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/jewelry_amulet.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/jewelry_medal.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/jewelry_ring.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/armor_waist.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemusableskill.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemtransmuter.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemtransmuterset.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemartifactformula.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/questitem.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_scroll.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_endlessdungeon.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_potion.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_skillunlock.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemenchantment.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemrelic.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemartifact.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemnote.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemfactionbooster.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemfactionwarrant.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemdifficultyunlock.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_food.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_potionmana.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_potionhealth.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemdevotionreset.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemattributereset.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/oneshot_sack.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/itemset.tpl")) {
            return extractItems;
        }
        if (template.equals("database/templates/lootrandomizer.tpl")) {
            return true;
        }
        if (template.equals("database/templates/lootrandomizertabledynamic.tpl")) {
            return true;
        }
        if (template.equals("database/templates/itemascensionformula.tpl")) {
            return true;
        }
        if (template.equals("database/templates/leveltable.tpl")) {
            return true;
        }
        if (template.equals("database/templates/lootitemtable_dynweighted_dynaffix.tpl")) {
            return true;
        }
        if (template.equals("database/templates/skilltree.tpl")) {
            return true;
        }
        if (template.equals("database/templates/skilltree_expanded.tpl")) {
            return true;
        }
        if (template.equals("database/templates/skilltree_100.tpl")) {
            return true;
        }
        if (template.startsWith("database/templates/skill")) {
            return true;
        }
        if (template.equals("database/templates/petbonus.tpl")) {
            return true;
        }
        if (template.equals("database/templates/fixeditemskill_buff.tpl")) {
            return true;
        }
        if (template.equals("database/templates/skillautocastcontroller.tpl")) {
            return true;
        }
        if (template.equals("database/templates/pet.tpl")) {
            return true;
        }
        if (template.equals("database/templates/petplayerscaling.tpl")) {
            return true;
        }
        if (template.equals("database/templates/characterattributeequations.tpl")) {
            return true;
        }
        if (template.equals("database/templates/staticshrine.tpl")) {
            return true;
        }
        if (template.equals("database/templates/factionpack.tpl")) {
            return true;
        }
        if (template.equals("database/templates/npcmerchant.tpl")) {
            return true;
        }
        if (template.equals("database/templates/factionmarket.tpl")) {
            return true;
        }
        if (template.equals("database/templates/factiontier.tpl")) {
            return true;
        }
        if (template.equals("database/templates/gameengine.tpl")) {
            return true;
        }
        if (template.equals("database/templates/gamefactions.tpl")) {
            return true;
        }
        if (template.equals("database/templates/itemcost.tpl")) {
            return true;
        }
        if (template.equals("database/templates/player.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/itemascensionwindow.tpl")) {
            return true;
        }
        if (template.equals("database/templates/experiencelevelcontrol.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/devotionconstellation.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/skillbutton.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/bitmapsingle.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/inventorygrid.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/caravanwindowprivate.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/caravanwindowpublic.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/bargraph.tpl")) {
            return true;
        }
        if (template.equals("database/templates/ingameui/skillpanectrl.tpl")) {
            return true;
        }
        return template.equals("database/templates/ingameui/skillswindow.tpl");
    }

    public static boolean processFile(String filename, String template) {
        if (template.equals("database/templates/gameengine.tpl")) {
            return filename.equals("records/game/gameengine.dbr");
        }
        if (template.equals("database/templates/ingameui/itemascensionwindow.tpl")) {
            return filename.equals("records/ui/itemascension/itemascension_table.dbr");
        }
        if (filename.equals("records/items/loottables/weapons/tdyn_gun2hcrossbow_c01.dbr")) {
            return false;
        }
        if (filename.equals("records/items/loottables/weapons/tdyn_gun2hcrossbow_c01b.dbr")) {
            return false;
        }
        if (filename.equals("records/items/loottables/weapons/tdyn_gun2hcrossbow_d01.dbr")) {
            return false;
        }
        if (filename.endsWith("_blank.dbr")) {
            return false;
        }
        return !filename.contains("/old/");
    }

    public boolean isGameEngine() {
        if (this.fileName.equals("records/game/gameengine.dbr")) {
            return true;
        }
        return this.fileName.equals("records/game/gamefactions.dbr");
    }

    public boolean isFaction() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/factionpack.tpl");
    }

    public boolean isMerchant() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/npcmerchant.tpl");
    }

    public boolean isMerchantTableSet() {
        if (this.template == null) {
            return true;
        }
        if (this.template.equals("database/templates/npcmerchant.tpl")) {
            return true;
        }
        if (this.template.equals("database/templates/factionmarket.tpl")) {
            return true;
        }
        return this.template.equals("database/templates/factiontier.tpl");
    }

    public boolean isMerchantTable() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/factiontier.tpl");
    }

    public boolean isPlayerEngine() {
        if (this.fileName.equals("records/creatures/pc/playerlevels.dbr")) {
            return true;
        }
        return this.fileName.equals("records/creatures/pc/malepc01.dbr");
    }

    public boolean isAscendedEngine() {
        return this.fileName.equals("records/ui/itemascension/itemascension_table.dbr");
    }

    public boolean isAscendedBlueprint() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/itemascensionformula.tpl");
    }

    public boolean isConstellation() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/ingameui/devotionconstellation.tpl");
    }

    public boolean isSkillButton() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/ingameui/skillbutton.tpl");
    }

    public boolean isBitmap() {
        if (this.template == null) {
            return true;
        }
        if (this.template.equals("database/templates/ingameui/bitmapsingle.tpl")) {
            return true;
        }
        return this.template.equals("database/templates/ingameui/bargraph.tpl");
    }

    public boolean isInventoryGrid() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/ingameui/inventorygrid.tpl");
    }

    public boolean isCaravanWindow() {
        if (this.template == null) {
            return true;
        }
        if (this.template.equals("database/templates/ingameui/caravanwindowprivate.tpl")) {
            return true;
        }
        return this.template.equals("database/templates/ingameui/caravanwindowpublic.tpl");
    }

    public boolean isClassTable() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/ingameui/skillpanectrl.tpl");
    }

    public boolean isSkillMaster() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/ingameui/skillswindow.tpl");
    }

    public boolean isShrine() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/staticshrine.tpl");
    }

    public boolean isSkillTree() {
        if (this.template == null) {
            return true;
        }
        if (this.template.equals("database/templates/skilltree.tpl")) {
            return true;
        }
        if (this.template.equals("database/templates/skilltree_expanded.tpl")) {
            return true;
        }
        return this.template.equals("database/templates/skilltree_100.tpl");
    }

    public boolean isSkill() {
        if (this.template == null) {
            return true;
        }
        if (this.template.equals("database/templates/skilltree.tpl")) {
            return false;
        }
        if (this.template.equals("database/templates/skilltree_expanded.tpl")) {
            return false;
        }
        if (this.template.equals("database/templates/skilltree_100.tpl")) {
            return false;
        }
        if (this.template.equals("database/templates/skillautocastcontroller.tpl")) {
            return false;
        }
        if (this.template.startsWith("database/templates/skill")) {
            return true;
        }
        if (this.template.equals("database/templates/petbonus.tpl") && !this.fileName.startsWith("records/items/lootaffixes/")) {
            return true;
        }
        return this.template.equals("database/templates/fixeditemskill_buff.tpl");
    }

    public boolean isPet() {
        if (this.template == null) {
            return true;
        }
        if (this.template.equals("database/templates/pet.tpl")) {
            return true;
        }
        return this.template.equals("database/templates/petplayerscaling.tpl");
    }

    public boolean isPetBio() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/characterattributeequations.tpl");
    }

    public boolean isController() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/skillautocastcontroller.tpl");
    }

    public boolean isAffix() {
        if (this.template == null) {
            return true;
        }
        if (this.template.equals("database/templates/lootrandomizer.tpl")) {
            return true;
        }
        return this.template.equals("database/templates/petbonus.tpl") && this.fileName.startsWith("records/items/lootaffixes/");
    }

    public boolean isAffixSet() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/lootrandomizertabledynamic.tpl");
    }

    public boolean isFormulaSet() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/itemcost.tpl");
    }

    public boolean isItemSet() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/itemset.tpl");
    }

    public boolean isLootTable() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/lootitemtable_dynweighted_dynaffix.tpl");
    }

    public boolean isLootTableSet() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/leveltable.tpl");
    }

    public boolean isAscendedTable() {
        if (this.template == null) {
            return true;
        }
        return this.template.equals("database/templates/templatebase/lootitemtable_ascendedaffixtable.tpl");
    }
}

