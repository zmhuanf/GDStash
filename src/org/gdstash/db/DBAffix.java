/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.gdstash.db.DBController;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillBonus;
import org.gdstash.db.DBSkillModifier;
import org.gdstash.db.DBStat;
import org.gdstash.db.DBStatBonusRace;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.db.SelectionCriteria;
import org.gdstash.description.BonusDetail;
import org.gdstash.description.DetailComposer;
import org.gdstash.file.ARCDecompress;
import org.gdstash.file.ARZDecompress;
import org.gdstash.file.ARZRecord;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDColor;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBAffix
implements Comparable<DBAffix> {
    public static final String TABLE_NAME = "GD_AFFIX";
    public static final String FIELD_ID = "AFFIX_ID";
    private static final int ROW_AFFIX_ID = 1;
    private static final int ROW_RARITY = 2;
    private static final int ROW_NAME_MS = 3;
    private static final int ROW_NAME_FS = 4;
    private static final int ROW_NAME_NS = 5;
    private static final int ROW_NAME_MP = 6;
    private static final int ROW_NAME_FP = 7;
    private static final int ROW_NAME_NP = 8;
    private static final int ROW_REQ_LEVEL = 9;
    private static final int ROW_TYPE = 10;
    private static final int ROW_CONVERT_IN = 11;
    private static final int ROW_CONVERT_OUT = 12;
    private static final int ROW_CONVERT_IN_2 = 13;
    private static final int ROW_CONVERT_OUT_2 = 14;
    private static final int ROW_OFFENSIVE_CHANCE = 15;
    private static final int ROW_RETALIATION_CHANCE = 16;
    private static final int ROW_LOOT_RANDOM_COST = 17;
    private static final int ROW_PET_AFFIX_ID = 18;
    private static final int ROW_ITEM_SKILL_ID = 19;
    private static final int ROW_ITEM_SKILL_LEVEL = 20;
    private static final int ROW_CONTROLLER_ID = 21;
    private static final int ROW_JITTER_PERCENT = 22;
    public static final int TYPE_UNKNOWN = -1;
    public static final int TYPE_PREFIX = 1;
    public static final int TYPE_SUFFIX = 2;
    public static final int TYPE_MODIFIER = 3;
    public static final int TYPE_COMPLETION = 4;
    public static final int TYPE_ASCENDED = 5;
    private static List<DBAffix> listBuffer = null;
    private static List<DBAffix> listPrefix = null;
    private static List<DBAffix> listSuffix = null;
    private static ConcurrentHashMap<String, DBAffix> hashBuffer = new ConcurrentHashMap();
    private static boolean bufferComplete = false;
    private String affixID;
    private String nameMS;
    private String nameFS;
    private String nameNS;
    private String nameMP;
    private String nameFP;
    private String nameNP;
    private String rarity;
    private int reqLevel;
    private int type;
    private String convertIn;
    private String convertOut;
    private String convertIn2;
    private String convertOut2;
    private int offensiveChance;
    private int retaliationChance;
    private int lootRandomCost;
    private String petAffixID;
    private String itemSkillID;
    private int itemSkillLevel;
    private String controllerID;
    private int jitterPercent;
    private List<DBStat> stats;
    private List<DBStatBonusRace> statBonusRaces;
    private List<DBSkillBonus> bonuses;
    private List<DBSkillModifier> skillModifiers;
    private DBAffix dbPetAffix;
    private DBSkill dbPetSkill;
    private DBSkill dbItemSkill;
    private DBController dbController;
    private String strDescription;

    public DBAffix() {
        this.affixID = null;
        this.nameMS = null;
        this.nameFS = null;
        this.nameNS = null;
        this.nameMP = null;
        this.nameFP = null;
        this.nameNP = null;
        this.rarity = null;
        this.reqLevel = 0;
        this.type = -1;
        this.convertIn = null;
        this.convertOut = null;
        this.convertIn2 = null;
        this.convertOut2 = null;
        this.offensiveChance = 0;
        this.retaliationChance = 0;
        this.lootRandomCost = 0;
        this.petAffixID = null;
        this.itemSkillID = null;
        this.itemSkillLevel = 1;
        this.controllerID = null;
        this.stats = new LinkedList<DBStat>();
        this.statBonusRaces = new LinkedList<DBStatBonusRace>();
        this.bonuses = new LinkedList<DBSkillBonus>();
        this.skillModifiers = new LinkedList<DBSkillModifier>();
        this.dbPetAffix = null;
        this.dbPetSkill = null;
        this.dbItemSkill = null;
        this.jitterPercent = 0;
        this.strDescription = null;
    }

    private DBAffix(ARZRecord record) {
        this.affixID = record.getFileName();
        this.determineAffixType(record.getFileName());
        this.setLootRandomName(record.getLootRandomName());
        this.rarity = record.getRarity();
        this.reqLevel = record.getRequiredLevel();
        this.convertIn = record.getConversionIn();
        this.convertOut = record.getConversionOut();
        this.convertIn2 = record.getConversionIn2();
        this.convertOut2 = record.getConversionOut2();
        this.offensiveChance = record.getOffensiveChance();
        this.retaliationChance = record.getRetaliationChance();
        this.lootRandomCost = record.getLootRandomCost();
        this.petAffixID = record.getPetBonusID();
        this.itemSkillID = record.getItemSkillID();
        this.itemSkillLevel = record.getItemSkillLevel();
        this.controllerID = record.getSkillControllerID();
        this.stats = record.getDBStatList();
        this.statBonusRaces = record.getDBStatBonusRaceList();
        this.bonuses = record.dbSkillBonuses;
        this.skillModifiers = record.getSkillModifierList();
        this.dbPetAffix = null;
        this.dbPetSkill = null;
        this.dbItemSkill = null;
        this.jitterPercent = record.getRNGPercent();
        this.strDescription = null;
    }

    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (!o.getClass().equals(DBAffix.class)) {
            return false;
        }
        DBAffix affix = (DBAffix)o;
        return affix.affixID.equals(this.affixID);
    }

    public int hashCode() {
        return this.affixID.hashCode();
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public int compareTo(DBAffix affix) {
        int aRarity;
        if (this.type < affix.type) {
            return -1;
        }
        if (this.type > affix.type) {
            return 1;
        }
        int oRarity = this.getRarityInt();
        if (oRarity < (aRarity = affix.getRarityInt())) {
            return -1;
        }
        if (oRarity > aRarity) {
            return 1;
        }
        if (this.reqLevel < affix.reqLevel) {
            return -1;
        }
        if (this.reqLevel > affix.reqLevel) {
            return 1;
        }
        if (this.nameMS == null) {
            if (affix.nameMS != null) return -1;
            if (this.affixID == null) {
                if (affix.affixID == null) return 0;
                return -1;
            }
            if (affix.affixID != null) return this.affixID.compareTo(affix.affixID);
            return 1;
        }
        if (affix.nameMS != null) return this.nameMS.compareTo(affix.nameMS);
        return 1;
    }

    public String getAffixID() {
        return this.affixID;
    }

    public String getGenderText(int code) {
        String name = null;
        switch (code) {
            case 0: {
                name = this.nameMS;
                break;
            }
            case 1: {
                name = this.nameFS;
                break;
            }
            case 2: {
                name = this.nameNS;
                break;
            }
            case 3: {
                name = this.nameMP;
                break;
            }
            case 4: {
                name = this.nameFP;
                break;
            }
            case 5: {
                name = this.nameNP;
                break;
            }
            default: {
                name = this.nameMS;
            }
        }
        return name;
    }

    public String getRarity() {
        return this.rarity;
    }

    public int getRequiredlevel() {
        return this.reqLevel;
    }

    public int getAffixType() {
        return this.type;
    }

    public int getOffensiveChance() {
        return this.offensiveChance;
    }

    public int getRetaliationChance() {
        return this.retaliationChance;
    }

    public String getConvertIn() {
        return this.convertIn;
    }

    public String getConvertOut() {
        return this.convertOut;
    }

    public String getConvertIn2() {
        return this.convertIn2;
    }

    public String getConvertOut2() {
        return this.convertOut2;
    }

    public int getConvertPerc() {
        DBStat stat = DBStat.getDBStat(this.stats, "conversionPercentage", 1);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
    }

    public int getConvertPerc2() {
        DBStat stat = DBStat.getDBStat(this.stats, "conversionPercentage2", 1);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
    }

    public int getLootRandomCost() {
        return this.lootRandomCost;
    }

    public int getJitterPercent() {
        return this.jitterPercent;
    }

    public List<DBStat> getStatList() {
        return this.stats;
    }

    public List<DBStat> getStatList(int scalePercent) {
        if (this.stats == null) {
            return null;
        }
        LinkedList<DBStat> list = new LinkedList<DBStat>();
        for (DBStat stat : this.stats) {
            stat = stat.clone();
            list.add(stat);
        }
        DBStat.applyAttributeScale(list, scalePercent);
        return list;
    }

    public List<DBSkillBonus> getSkillBonusList() {
        return this.bonuses;
    }

    public List<DBSkillModifier> getSkillModifierList() {
        return this.skillModifiers;
    }

    public DBAffix getPetAffix() {
        return this.dbPetAffix;
    }

    public DBSkill getPetSkill() {
        return this.dbPetSkill;
    }

    public String getItemSkillID() {
        return this.itemSkillID;
    }

    public int getItemSkillLevel() {
        return this.itemSkillLevel;
    }

    public DBSkill getItemSkill() {
        return this.dbItemSkill;
    }

    public String getControllerID() {
        return this.controllerID;
    }

    public DBController getItemSkillController() {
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

    public void setAffixType(int type) {
        this.type = type;
    }

    public int getTotalAttCount() {
        int total = 0;
        for (DBStat stat : this.stats) {
            if (stat.getStatMin() > 0.0f) {
                ++total;
            }
            if (stat.getStatModifier() > 0) {
                ++total;
            }
            if (stat.getDurationModifier() > 0) {
                ++total;
            }
            if (stat.getMaxResist() <= 0) continue;
            ++total;
        }
        if (this.statBonusRaces != null && !this.statBonusRaces.isEmpty()) {
            total += this.statBonusRaces.size();
        }
        return total;
    }

    private int getRarityInt() {
        if (this.rarity == null) {
            return -1;
        }
        if (this.rarity.equals("Broken")) {
            return 1;
        }
        if (this.rarity.equals("Magical")) {
            return 2;
        }
        if (this.rarity.equals("Rare")) {
            return 3;
        }
        if (this.rarity.equals("Epic")) {
            return 4;
        }
        if (this.rarity.equals("Legendary")) {
            return 5;
        }
        return -1;
    }

    public boolean matchesCriteria(SelectionCriteria criteria) {
        if (criteria.isInitial()) {
            return true;
        }
        if (criteria.combiMode == SelectionCriteria.CombinationMode.OR) {
            return this.matchesCriteriaOr(criteria);
        }
        if (criteria.combiMode == SelectionCriteria.CombinationMode.AND) {
            return this.matchesCriteriaAnd(criteria);
        }
        return false;
    }

    private boolean matchesCriteriaOr(SelectionCriteria criteria) {
        if (criteria.isInitial()) {
            return true;
        }
        if (criteria.levelMin > 0 && this.reqLevel < criteria.levelMin) {
            return false;
        }
        if (criteria.levelMax > 0 && this.reqLevel > criteria.levelMax) {
            return false;
        }
        if (!criteria.itemRarity.isEmpty() && !criteria.itemRarity.contains(this.rarity)) {
            return false;
        }
        if (criteria.dmgConversionFrom != null && !criteria.dmgConversionFrom.equals(this.convertIn) && !criteria.dmgConversionFrom.equals(this.convertIn2)) {
            return false;
        }
        if (criteria.dmgConversionTo != null && !criteria.dmgConversionTo.equals(this.convertOut) && !criteria.dmgConversionTo.equals(this.convertOut2)) {
            return false;
        }
        if (criteria.petBonus && (this.dbPetAffix != null || this.dbPetSkill != null)) {
            return true;
        }
        if (criteria.statInfos == null) {
            return true;
        }
        if (criteria.statInfos.isEmpty()) {
            return true;
        }
        if (this.stats == null) {
            return false;
        }
        for (SelectionCriteria.StatInfo info : criteria.statInfos) {
            for (String statType : info.statTypes) {
                for (DBStat stat : this.stats) {
                    if (!stat.getStatType().equals(statType)) continue;
                    if (info.flat == info.percentage) {
                        if (info.maxResist) {
                            if (info.flat) {
                                if (stat.getStatMin() > 0.0f) {
                                    return true;
                                }
                                if (stat.getStatModifier() > 0) {
                                    return true;
                                }
                            }
                            if (stat.getMaxResist() > 0) {
                                return true;
                            }
                        } else {
                            if (stat.getStatMin() > 0.0f) {
                                return true;
                            }
                            if (stat.getStatModifier() > 0) {
                                return true;
                            }
                        }
                    } else {
                        if (info.flat && stat.getStatMin() > 0.0f) {
                            return true;
                        }
                        if (info.percentage && stat.getStatModifier() > 0) {
                            return true;
                        }
                    }
                    if (!info.maxResist || stat.getMaxResist() <= 0) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private boolean matchesCriteriaAnd(SelectionCriteria criteria) {
        if (criteria.isInitial()) {
            return true;
        }
        if (criteria.levelMin > 0 && this.reqLevel < criteria.levelMin) {
            return false;
        }
        if (criteria.levelMax > 0 && this.reqLevel > criteria.levelMax) {
            return false;
        }
        if (!criteria.itemRarity.isEmpty() && !criteria.itemRarity.contains(this.rarity)) {
            return false;
        }
        if (criteria.dmgConversionFrom != null && !criteria.dmgConversionFrom.equals(this.convertIn) && !criteria.dmgConversionFrom.equals(this.convertIn2)) {
            return false;
        }
        if (criteria.dmgConversionTo != null && !criteria.dmgConversionTo.equals(this.convertOut) && !criteria.dmgConversionTo.equals(this.convertOut2)) {
            return false;
        }
        if (criteria.petBonus && this.dbPetAffix == null && this.dbPetSkill == null) {
            return false;
        }
        boolean fitsAll = false;
        if (criteria.statInfos == null) {
            fitsAll = true;
        } else if (criteria.statInfos.isEmpty()) {
            fitsAll = true;
        }
        if (criteria.statInfos == null) {
            return fitsAll;
        }
        if (criteria.statInfos.isEmpty()) {
            return fitsAll;
        }
        if (this.stats == null) {
            return false;
        }
        fitsAll = true;
        for (SelectionCriteria.StatInfo info : criteria.statInfos) {
            boolean found = false;
            for (String statType : info.statTypes) {
                for (DBStat stat : this.stats) {
                    if (!stat.getStatType().equals(statType)) continue;
                    if (info.flat == info.percentage) {
                        if (info.maxResist) {
                            if (info.flat) {
                                if (stat.getStatMin() > 0.0f) {
                                    found = true;
                                    break;
                                }
                                if (stat.getStatModifier() > 0) {
                                    found = true;
                                    break;
                                }
                            }
                            if (stat.getMaxResist() > 0) {
                                found = true;
                                break;
                            }
                        } else {
                            if (stat.getStatMin() > 0.0f) {
                                found = true;
                                break;
                            }
                            if (stat.getStatModifier() > 0) {
                                found = true;
                                break;
                            }
                        }
                    } else {
                        if (info.flat && stat.getStatMin() > 0.0f) {
                            found = true;
                            break;
                        }
                        if (info.percentage && stat.getStatModifier() > 0) {
                            found = true;
                            break;
                        }
                    }
                    if (!info.maxResist || stat.getMaxResist() <= 0) continue;
                    found = true;
                    break;
                }
                if (!found) continue;
                break;
            }
            if (found) continue;
            fitsAll = false;
            break;
        }
        return fitsAll;
    }

    private void setLootRandomName(String lootRandomName) {
        String text = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_ITEMS, lootRandomName, false);
        if (text != null) {
            String[] genders = ARZDecompress.getGenderTexts(text);
            this.setGenderNames(genders);
        }
    }

    private void setGenderNames(String[] genders) {
        this.nameMS = genders[0];
        this.nameFS = genders[1];
        this.nameNS = genders[2];
        this.nameMP = genders[3];
        this.nameFP = genders[4];
        this.nameNP = genders[5];
    }

    private void determineAffixType(String filename) {
        this.type = -1;
        if (filename.contains("prefix")) {
            this.type = 1;
        }
        if (filename.contains("suffix")) {
            this.type = 2;
        }
        if (filename.contains("crafting")) {
            this.type = 3;
        }
        if (filename.contains("completion")) {
            this.type = 4;
        }
        if (filename.contains("ascended")) {
            this.type = 5;
        }
    }

    public static void clearBuffer() {
        hashBuffer.clear();
        bufferComplete = false;
        if (GDStashFrame.dbConfig != null) {
            DBAffix.fillBuffer();
        }
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_AFFIX";
        String createTable = "CREATE TABLE GD_AFFIX (AFFIX_ID VARCHAR(256) NOT NULL, RARITY           VARCHAR(32), NAME_MS          VARCHAR(256), NAME_FS          VARCHAR(256), NAME_NS          VARCHAR(256), NAME_MP          VARCHAR(256), NAME_FP          VARCHAR(256), NAME_NP          VARCHAR(256), REQ_LEVEL        INTEGER, TYPE             INTEGER, CONVERT_IN       VARCHAR(16), CONVERT_OUT      VARCHAR(16), CONVERT_IN_2     VARCHAR(16), CONVERT_OUT_2    VARCHAR(16), OFFENSE_PRC      INTEGER, RETAL_PRC        INTEGER, LOOT_RAND_COST   INTEGER, PET_AFFIX_ID     VARCHAR(256), ITEM_SKILL_ID    VARCHAR(256), ITEM_SKILL_LEVEL INTEGER, CONTROLLER_ID    VARCHAR(256), RNG_PERCENT      INTEGER, PRIMARY KEY (AFFIX_ID))";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement();){
                if (GDDBUtil.tableExists(conn, TABLE_NAME)) {
                    st.execute(dropTable);
                }
                if (GDDBUtil.tableExists(conn, "GD_AFFIX_CHAR")) {
                    st.execute("DROP TABLE GD_AFFIX_CHAR");
                }
                if (GDDBUtil.tableExists(conn, "GD_AFFIX_CHARRACES")) {
                    st.execute("DROP TABLE GD_AFFIX_CHARRACES");
                }
                if (GDDBUtil.tableExists(conn, "GD_AFFIX_DAMAGE")) {
                    st.execute("DROP TABLE GD_AFFIX_DAMAGE");
                }
                st.execute(createTable);
                st.close();
                conn.commit();
                DBStat.createAffixTable(conn);
                DBStatBonusRace.createAffixTable(conn);
                DBSkillBonus.createAffixTable(conn);
                DBSkillModifier.createAffixTable(conn);
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{TABLE_NAME};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_CREATE_TABLE", args);
                GDMsgLogger.addError(msg);
                throw ex;
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static void delete(String affixID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_AFFIX WHERE AFFIX_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, affixID);
                ps.executeUpdate();
                ps.close();
                DBStat.deleteAffix(conn, affixID);
                DBStatBonusRace.deleteAffix(conn, affixID);
                DBSkillBonus.deleteAffix(conn, affixID);
                DBSkillModifier.deleteAffix(conn, affixID);
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{affixID, TABLE_NAME};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_DEL_TABLE_BY_ID", args);
                GDMsgLogger.addError(msg);
                GDMsgLogger.addError(ex);
                throw ex;
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void insert(ARZRecord record) throws SQLException {
        DBAffix entry = DBAffix.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBAffix affix = new DBAffix(record);
        String insert = "INSERT INTO GD_AFFIX VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, affix.affixID);
                ps.setString(2, affix.rarity);
                ps.setString(3, affix.nameMS);
                ps.setString(4, affix.nameFS);
                ps.setString(5, affix.nameNS);
                ps.setString(6, affix.nameMP);
                ps.setString(7, affix.nameFP);
                ps.setString(8, affix.nameNP);
                ps.setInt(9, affix.reqLevel);
                ps.setInt(10, affix.type);
                ps.setString(11, affix.convertIn);
                ps.setString(12, affix.convertOut);
                ps.setString(13, affix.convertIn2);
                ps.setString(14, affix.convertOut2);
                ps.setInt(15, affix.offensiveChance);
                ps.setInt(16, affix.retaliationChance);
                ps.setInt(17, affix.lootRandomCost);
                ps.setString(18, affix.petAffixID);
                ps.setString(19, affix.itemSkillID);
                ps.setInt(20, affix.itemSkillLevel);
                ps.setString(21, affix.controllerID);
                ps.setInt(22, affix.jitterPercent);
                ps.executeUpdate();
                ps.close();
                DBStat.insertAffix(conn, affix.affixID, affix.stats);
                DBStatBonusRace.insertAffix(conn, affix.affixID, affix.statBonusRaces);
                DBSkillBonus.insertAffix(conn, affix.affixID, affix.bonuses);
                DBSkillModifier.insertAffix(conn, affix.affixID, affix.skillModifiers);
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{record.getFileName(), TABLE_NAME};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args);
                GDMsgLogger.addLowError(msg);
                GDMsgLogger.addLowError(ex);
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBAffix get(String affixID) {
        DBAffix affix = null;
        affix = hashBuffer.get(affixID);
        if (bufferComplete) {
            return affix;
        }
        if (affix == null) {
            affix = DBAffix.getDB(affixID);
        }
        return affix;
    }

    private static DBAffix getDB(String affixID) {
        DBAffix affix = null;
        String command = "SELECT * FROM GD_AFFIX WHERE AFFIX_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, affixID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBAffix> list = DBAffix.wrap(rs);
                affix = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
            catch (SQLException ex) {
                affix = null;
                throw ex;
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{affixID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return affix;
    }

    public static List<DBAffix> getByAffixIDs(List<String> affixIDs) {
        LinkedList<DBAffix> list = new LinkedList<DBAffix>();
        for (String affixID : affixIDs) {
            DBAffix affix = DBAffix.get(affixID);
            if (affix == null) continue;
            list.add(affix);
        }
        return list;
    }

    public static List<DBAffix> getByAffixSetID(List<String> affixIDs) {
        LinkedList<DBAffix> list = new LinkedList<DBAffix>();
        for (String affixID : affixIDs) {
            DBAffix affix = DBAffix.get(affixID);
            if (affix == null) continue;
            list.add(affix);
        }
        return list;
    }

    private static List<DBAffix> getAll() {
        List<DBAffix> list = new LinkedList<DBAffix>();
        String command = "SELECT * FROM GD_AFFIX";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBAffix.wrap(rs);
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"<all>", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private void createBonusRaceStats(DBStat stat) {
        if (stat == null) {
            return;
        }
        if (this.statBonusRaces == null) {
            return;
        }
        if (this.statBonusRaces.isEmpty()) {
            return;
        }
        this.stats.remove(stat);
        List<DBStat> list = DBStat.createStatsFromRaceBonusList(stat, this.statBonusRaces);
        this.stats.addAll(list);
    }

    private static List<DBAffix> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBAffix> list = new LinkedList<DBAffix>();
        while (rs.next()) {
            String utf8;
            ByteBuffer buffer;
            DBAffix affix = new DBAffix();
            affix.affixID = rs.getString(1);
            DBAffix buff = hashBuffer.get(affix.affixID);
            if (buff != null) {
                list.add(buff);
                continue;
            }
            affix.rarity = rs.getString(2);
            affix.nameMS = rs.getString(3);
            affix.nameFS = rs.getString(4);
            affix.nameNS = rs.getString(5);
            affix.nameMP = rs.getString(6);
            affix.nameFP = rs.getString(7);
            affix.nameNP = rs.getString(8);
            affix.reqLevel = rs.getInt(9);
            affix.type = rs.getInt(10);
            affix.convertIn = rs.getString(11);
            affix.convertOut = rs.getString(12);
            affix.convertIn2 = rs.getString(13);
            affix.convertOut2 = rs.getString(14);
            affix.offensiveChance = rs.getInt(15);
            affix.retaliationChance = rs.getInt(16);
            affix.lootRandomCost = rs.getInt(17);
            affix.petAffixID = rs.getString(18);
            affix.itemSkillID = rs.getString(19);
            affix.itemSkillLevel = rs.getInt(20);
            affix.controllerID = rs.getString(21);
            affix.jitterPercent = rs.getInt(22);
            affix.stats = DBStat.getAffix(affix.affixID);
            Collections.sort(affix.stats);
            DBStat stat = DBStat.getByType(affix.stats, "racialBonusPercentDamage", 1);
            if (stat != null) {
                affix.statBonusRaces = DBStatBonusRace.getAffix(affix.affixID);
                affix.createBonusRaceStats(stat);
            }
            affix.bonuses = DBSkillBonus.getAffix(affix.affixID);
            affix.skillModifiers = DBSkillModifier.getAffix(affix.affixID);
            if (affix.petAffixID != null) {
                affix.dbPetAffix = DBAffix.get(affix.petAffixID);
                affix.dbPetSkill = DBSkill.get(affix.petAffixID);
            }
            if (affix.itemSkillID != null) {
                affix.dbItemSkill = DBSkill.get(affix.itemSkillID);
            }
            if (affix.controllerID != null) {
                affix.dbController = DBController.get(affix.controllerID);
            }
            if (affix.nameMS != null) {
                buffer = StandardCharsets.UTF_8.encode(affix.nameMS);
                affix.nameMS = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (affix.nameFS != null) {
                buffer = StandardCharsets.UTF_8.encode(affix.nameFS);
                affix.nameFS = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (affix.nameNS != null) {
                buffer = StandardCharsets.UTF_8.encode(affix.nameNS);
                affix.nameNS = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (affix.nameMP != null) {
                buffer = StandardCharsets.UTF_8.encode(affix.nameMP);
                affix.nameMP = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (affix.nameFP != null) {
                buffer = StandardCharsets.UTF_8.encode(affix.nameFP);
                affix.nameFP = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (affix.nameNP != null) {
                buffer = StandardCharsets.UTF_8.encode(affix.nameNP);
                affix.nameNP = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            list.add(affix);
            hashBuffer.put(affix.affixID, affix);
        }
        return list;
    }

    public static void fillBuffer() {
        if (bufferComplete) {
            return;
        }
        if (!GDStashFrame.dbConfig.configInit || !GDStashFrame.dbConfig.gddbInit) {
            listBuffer = new LinkedList<DBAffix>();
            listPrefix = new LinkedList<DBAffix>();
            listSuffix = new LinkedList<DBAffix>();
            return;
        }
        listBuffer = DBAffix.getAll();
        listPrefix = new LinkedList<DBAffix>();
        listSuffix = new LinkedList<DBAffix>();
        for (DBAffix affix : listBuffer) {
            if (affix.getAffixType() == 1) {
                listPrefix.add(affix);
            }
            if (affix.getAffixType() != 2) continue;
            listSuffix.add(affix);
        }
        Collections.sort(listPrefix, new AffixComparator());
        Collections.sort(listSuffix, new AffixComparator());
        bufferComplete = true;
    }

    public static List<DBAffix> getFullAffixList() {
        DBAffix.fillBuffer();
        return listBuffer;
    }

    public static List<DBAffix> getPrefixList() {
        DBAffix.fillBuffer();
        return listPrefix;
    }

    public static List<DBAffix> getSuffixList() {
        DBAffix.fillBuffer();
        return listSuffix;
    }

    public DetailComposer getBonusComposer(String prefix) {
        String pref;
        Object bonus;
        DetailComposer composer = new DetailComposer();
        if (this.stats != null && !this.stats.isEmpty()) {
            for (DBStat stat : this.stats) {
                bonus = stat.getBonusDetail(null, 1, prefix);
                composer.add((BonusDetail)bonus);
            }
        }
        if (this.bonuses != null && !this.bonuses.isEmpty()) {
            for (DBSkillBonus skillBonus : this.bonuses) {
                bonus = skillBonus.getBonusDetail();
                composer.add((BonusDetail)bonus);
            }
        }
        if (this.dbPetAffix != null) {
            pref = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_PREFIX_PET");
            DetailComposer comp = this.dbPetAffix.getBonusComposer(pref);
            composer.add(comp);
        }
        if (this.dbPetSkill != null) {
            pref = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_PREFIX_PET");
            List<DBStat> stats = DBStat.getByLevel(this.dbPetSkill.getStatList(), 1);
            if (stats != null && !stats.isEmpty()) {
                for (DBStat stat : stats) {
                    BonusDetail bonus2 = stat.getBonusDetail(null, 1, pref);
                    composer.add(bonus2);
                }
            }
        }
        if (this.dbItemSkill != null) {
            BonusDetail bonus3 = this.dbItemSkill.getBonusDetail();
            composer.add(bonus3);
        }
        if (this.skillModifiers != null) {
            for (DBSkillModifier sm : this.skillModifiers) {
                bonus = sm.getBonusDetail(null, 1, prefix);
                composer.add((BonusDetail)bonus);
            }
        }
        return composer;
    }

    private String getString(String prefix) {
        DetailComposer composer = this.getBonusComposer(null);
        if (this.nameMS != null) {
            composer.preText = this.nameMS;
        } else {
            boolean found = false;
            String search = null;
            if (!found) {
                search = "records/items/lootaffixes/crafting/";
                found = this.affixID.startsWith(search);
            }
            composer.preText = null;
            if (found) {
                if (this.affixID.equals("records/items/lootaffixes/crafting/ad05_pierceresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad06_protection.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ac05_physique.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao01_physicaldmg.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_ANGRIM") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_ANGRIM");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ac04_energyregen.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad08_da.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ac05_physique.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad08_elementalresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao05_elementaldmg.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_DUNCAN") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_DUNCAN");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ad09_aetherresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad10_chaosresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ac01_health.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_BLACK_LEGION") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_BLACK_LEGION");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ad01_fireresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao11_firedmg.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao13_lightningdmg.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_KYMONS_CHOSEN") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_KYMONS_CHOSEN");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ad02_coldresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao12_colddmg.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao07_vitalitydmg.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_DEATHS_VIGIL") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_DEATHS_VIGIL");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ac04_energyregen.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad07_bleedresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad12_vitalityresist.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_NECROPOLIS") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_NECROPOLIS");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ad102_stunresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad103_freezeresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad101_blockdamage.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_MALMOUTH_STEELCAP") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_MALMOUTH_STEELCAP");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ad104_poisonresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ac04_energyregen.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao101_crit.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao102_energyregen.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_MALMOUTH_OUTSKIRTS") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_MALMOUTH_OUTSKIRTS");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ac02_healthregen.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad08_da.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ao14_oa.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_TYRANTS_HOLD") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_TYRANTS_HOLD");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ac201_retal.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ac01_health.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ac203_healing.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_WITCHGODS") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_WITCHGODS");
                }
                if (this.affixID.equals("records/items/lootaffixes/crafting/ad201_slowresist.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ac204_runspeed.dbr") || this.affixID.equals("records/items/lootaffixes/crafting/ad202_reflectresist.dbr")) {
                    composer.preText = composer.preText != null ? composer.preText + ", " + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_DESERT") : GDMsgFormatter.getString(GDMsgFormatter.rbGD, "SMITH_DESERT");
                }
            }
        }
        Object[] args = new Object[]{String.format("%03d", this.reqLevel)};
        String msg = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_LEVEL_NUM", args);
        composer.preText = composer.preText == null ? "[" + msg : composer.preText + " [" + msg;
        String s = composer.getAffixText();
        if (this.rarity != null && (this.type == 1 || this.type == 2)) {
            if (this.rarity.equals("Magical")) {
                s = "<html>" + GDColor.HTML_COLOR_MAGIC + s + "</font>" + "</html>";
            }
            if (this.rarity.equals("Rare")) {
                s = "<html>" + GDColor.HTML_COLOR_RARE + s + "</font>" + "</html>";
            }
            if (this.rarity.equals("Epic")) {
                s = "<html>" + GDColor.HTML_COLOR_EPIC + s + "</font>" + "</html>";
            }
            if (this.rarity.equals("Legendary")) {
                s = "<html>" + GDColor.HTML_COLOR_LEGENDARY + s + "</font>" + "</html>";
            }
        }
        return s;
    }

    public void resetDescription() {
        this.strDescription = null;
    }

    public String toString() {
        if (this.strDescription == null) {
            this.strDescription = this.getString(null);
        }
        return this.strDescription;
    }

    public static class AffixComparator
    implements Comparator<DBAffix> {
        @Override
        public int compare(DBAffix affix1, DBAffix affix2) {
            int rarity2;
            if (affix1 == null) {
                if (affix2 == null) {
                    return 0;
                }
                return 1;
            }
            if (affix2 == null) {
                return -1;
            }
            int rarity1 = affix1.getRarityInt();
            if (rarity1 != (rarity2 = affix2.getRarityInt())) {
                return rarity2 - rarity1;
            }
            String str1 = affix1.toString();
            str1 = str1 == null ? "" : str1.toUpperCase(GDMsgFormatter.locale);
            String str2 = affix2.toString();
            str2 = str2 == null ? "" : str2.toUpperCase(GDMsgFormatter.locale);
            return str1.compareTo(str2);
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == null) {
                return false;
            }
            return obj.getClass().equals(AffixComparator.class);
        }
    }
}

