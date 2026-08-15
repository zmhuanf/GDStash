/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.gdstash.db.DBPet;
import org.gdstash.db.DBSkillBonus;
import org.gdstash.db.DBSkillConnector;
import org.gdstash.db.DBSkillDependency;
import org.gdstash.db.DBSkillExperience;
import org.gdstash.db.DBSkillGranted;
import org.gdstash.db.DBSkillModifier;
import org.gdstash.db.DBSkillSpawn;
import org.gdstash.db.DBSkillTree;
import org.gdstash.db.DBStat;
import org.gdstash.db.DBStatBonusRace;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.description.BonusDetail;
import org.gdstash.description.DetailComposer;
import org.gdstash.file.ARZRecord;
import org.gdstash.file.DDSLoader;
import org.gdstash.file.GDParseException;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkill {
    public static final String TABLE_NAME = "GD_SKILL";
    public static final String FIELD_ID = "SKILL_ID";
    public static final String TEMPLATE_MASTERY = "database/templates/skill_mastery.tpl";
    private static final int ROW_SKILL_ID = 1;
    private static final int ROW_REC_CLASS = 2;
    private static final int ROW_NAME = 3;
    private static final int ROW_DESCRIPTION = 4;
    private static final int ROW_MASTERY = 5;
    private static final int ROW_DEVOTION = 6;
    private static final int ROW_MASTERY_ID = 7;
    private static final int ROW_EXCLUSIVE = 8;
    private static final int ROW_SKILL_TIER = 9;
    private static final int ROW_MAX_LEVEL = 10;
    private static final int ROW_BITMAP_DOWN_ID = 11;
    private static final int ROW_BITMAP_DOWN = 12;
    private static final int ROW_BITMAP_UP_ID = 13;
    private static final int ROW_BITMAP_UP = 14;
    private static final int ROW_SKILL_LEVEL = 15;
    private static final int ROW_SKILL_DURATION = 16;
    private static final int ROW_BONUS_INC = 17;
    private static final int ROW_MODIFIED = 18;
    private static final int ROW_BUFF_SKILL_ID = 19;
    private static final int ROW_PET_SKILL_ID = 20;
    private static final int ROW_CONVERT_IN = 21;
    private static final int ROW_CONVERT_OUT = 22;
    private static final int ROW_CONVERT_IN_2 = 23;
    private static final int ROW_CONVERT_OUT_2 = 24;
    private static final int ROW_DEPENDENCY_ALL = 25;
    private static final String CLASS_MODIFIER = "Skill_Modifier";
    private static final String CLASS_MODIFIER_PROJECTILE = "Skill_ProjectileModifier";
    private static final String CLASS_MODIFIER_COOLDOWN = "Skill_RefreshCooldownModifier";
    private static final String CLASS_MODIFIER_PET = "SkillSecondary_PetModifier";
    private static final String CLASS_TRANSMUTER = "Skill_Transmuter";
    private static final String CLASS_TRANSMUTER_PROJECTILE = "Skill_ProjectileTransmuter";
    private static final String CLASS_TRANSMUTER_PET = "Skill_SpawnPetTransmuter";
    private static ConcurrentHashMap<String, DBSkill> hashBuffer = new ConcurrentHashMap();
    private String skillID;
    private String recClass;
    private String name;
    private String description;
    private boolean mastery;
    private boolean devotion;
    private String masteryID;
    private boolean exclusive;
    private int skillTier;
    private int maxLevel;
    private String bitmapDownID;
    private byte[] bitmapDown;
    private String bitmapUpID;
    private byte[] bitmapUp;
    private int level;
    private int duration;
    private boolean bonusIncrement;
    private boolean modified;
    private String buffSkillID;
    private String petSkillID;
    private String convertIn;
    private String convertOut;
    private String convertIn2;
    private String convertOut2;
    private boolean dependencyAll;
    private List<Integer> xpLevels;
    private List<DBStat> stats;
    private List<DBSkillGranted> grantedSkills;
    private List<DBStatBonusRace> statBonusRaces;
    private List<DBSkillSpawn> spawnPets;
    private List<DBSkillDependency> dependencies;
    private List<DBSkillConnector> connections;
    private DBSkill dbBuffSkill;
    private DBSkill dbPetSkill;
    private int numXPLevels;
    private DBSkill dbMastery;
    private BufferedImage imageDown;
    private BufferedImage imageUp;

    public DBSkill() {
        this.skillID = null;
        this.recClass = null;
        this.name = null;
        this.description = null;
        this.mastery = false;
        this.devotion = false;
        this.masteryID = null;
        this.exclusive = false;
        this.skillTier = 0;
        this.maxLevel = 0;
        this.bitmapDownID = null;
        this.bitmapDown = null;
        this.bitmapUpID = null;
        this.bitmapUp = null;
        this.level = 0;
        this.duration = 0;
        this.bonusIncrement = false;
        this.modified = false;
        this.buffSkillID = null;
        this.petSkillID = null;
        this.convertIn = null;
        this.convertOut = null;
        this.convertIn2 = null;
        this.convertOut2 = null;
        this.dependencyAll = false;
        this.numXPLevels = 0;
        this.xpLevels = null;
        this.stats = new LinkedList<DBStat>();
        this.grantedSkills = new LinkedList<DBSkillGranted>();
        this.statBonusRaces = new LinkedList<DBStatBonusRace>();
        this.spawnPets = new LinkedList<DBSkillSpawn>();
        this.dependencies = new LinkedList<DBSkillDependency>();
        this.connections = new LinkedList<DBSkillConnector>();
    }

    public DBSkill(String name) {
        this();
        this.name = name;
    }

    public DBSkill(String name, String skillID) {
        this();
        this.name = name;
        this.skillID = skillID;
    }

    private DBSkill(ARZRecord record) {
        this.skillID = record.getFileName();
        this.name = record.getSkillName();
        this.recClass = record.getRecordClass();
        this.description = record.getSkillDescription();
        this.mastery = record.isMastery();
        this.devotion = record.isDevotion();
        this.masteryID = null;
        this.exclusive = record.isExclusive();
        this.skillTier = record.getSkillTier();
        this.maxLevel = record.getSkillMaxLevel();
        this.bitmapDownID = record.getSkillBitmapDownID();
        this.bitmapUpID = record.getSkillBitmapUpID();
        this.level = record.getSkillLevel();
        this.duration = record.getSkillDuration();
        this.bonusIncrement = record.hasSkillBonusIncrement();
        this.modified = record.hasSkillModifier();
        this.buffSkillID = record.getSkillBuffID();
        this.petSkillID = record.getPetBonusID();
        this.convertIn = record.getConversionIn();
        this.convertOut = record.getConversionOut();
        this.convertIn2 = record.getConversionIn2();
        this.convertOut2 = record.getConversionOut2();
        this.dependencyAll = record.isDependencyAll();
        this.xpLevels = record.getSkillXPLevelList();
        this.numXPLevels = this.xpLevels.size();
        this.stats = record.getDBStatList();
        this.grantedSkills = record.getGrantedSkillList();
        this.statBonusRaces = record.getDBStatBonusRaceList();
        this.spawnPets = record.getSpawnPetList();
        this.dependencies = record.getSkillDependencyList();
        this.connections = record.getSkillConnectorList();
    }

    public String getSkillID() {
        return this.skillID;
    }

    public String getRecordClass() {
        return this.recClass;
    }

    public boolean isBaseSkill() {
        if (this.recClass.equals(CLASS_TRANSMUTER)) {
            return false;
        }
        if (this.recClass.equals(CLASS_TRANSMUTER_PROJECTILE)) {
            return false;
        }
        if (this.recClass.equals(CLASS_TRANSMUTER_PET)) {
            return false;
        }
        if (this.recClass.equals(CLASS_MODIFIER)) {
            return false;
        }
        if (this.recClass.equals(CLASS_MODIFIER_PROJECTILE)) {
            return false;
        }
        if (this.recClass.equals(CLASS_MODIFIER_COOLDOWN)) {
            return false;
        }
        if (this.recClass.equals(CLASS_MODIFIER_PET)) {
            return false;
        }
        return !this.recClass.startsWith("SkillSecondary_");
    }

    public String getName() {
        if (this.name != null) {
            return this.name;
        }
        if (this.dbBuffSkill != null && this.dbBuffSkill.name != null) {
            return this.dbBuffSkill.name;
        }
        if (this.dbPetSkill != null && this.dbPetSkill.name != null) {
            return this.dbPetSkill.name;
        }
        return null;
    }

    public String getMasteryName() {
        if (this.isMastery()) {
            return this.getName();
        }
        if (this.dbMastery != null) {
            return this.dbMastery.getName();
        }
        return null;
    }

    public String getMasteryID() {
        return this.masteryID;
    }

    public String getDescription() {
        if (this.description != null) {
            return this.description;
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getDescription();
        }
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getDescription();
        }
        return null;
    }

    public boolean isMastery() {
        return this.mastery;
    }

    public boolean isDevotion() {
        return this.devotion;
    }

    public boolean isExclusive() {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.isExclusive();
        }
        return this.exclusive;
    }

    public boolean isDependencyAll() {
        return this.dependencyAll;
    }

    public boolean hasBonusIncrement() {
        return this.bonusIncrement;
    }

    public boolean hasSkillModifier() {
        return this.modified;
    }

    public int getSkillTier() {
        int tier;
        if (this.dbPetSkill != null && (tier = this.dbPetSkill.getSkillTier()) > 0) {
            return tier;
        }
        if (this.dbBuffSkill != null && (tier = this.dbBuffSkill.getSkillTier()) > 0) {
            return tier;
        }
        return this.skillTier;
    }

    public int getMaxLevel() {
        int level;
        if (this.dbPetSkill != null && (level = this.dbPetSkill.getMaxLevel()) > 0) {
            return level;
        }
        if (this.dbBuffSkill != null && (level = this.dbBuffSkill.getMaxLevel()) > 0) {
            return level;
        }
        if (this.numXPLevels > 0) {
            return this.numXPLevels;
        }
        return this.maxLevel;
    }

    public BufferedImage getImageDown() {
        if (this.imageDown != null) {
            return this.imageDown;
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getImageDown();
        }
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getImageDown();
        }
        return null;
    }

    public List<DBSkillGranted> getGrantedSkillList() {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getGrantedSkillList();
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getGrantedSkillList();
        }
        return this.grantedSkills;
    }

    public List<DBSkillDependency> getSkillDependencyList() {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getSkillDependencyList();
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getSkillDependencyList();
        }
        return this.dependencies;
    }

    public List<DBSkillConnector> getSkillConnectionList() {
        if (!this.connections.isEmpty()) {
            return this.connections;
        }
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getSkillConnectionList();
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getSkillConnectionList();
        }
        return null;
    }

    public BufferedImage getImageUp() {
        if (this.imageUp != null) {
            return this.imageUp;
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getImageUp();
        }
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getImageUp();
        }
        return null;
    }

    public int getSkillLevel() {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.level;
        }
        return this.level;
    }

    public int getSkillDuration() {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.duration;
        }
        return this.duration;
    }

    public int getXPForLevel(int level) {
        List<Integer> list = null;
        list = this.dbBuffSkill != null ? this.dbBuffSkill.xpLevels : this.xpLevels;
        int lvl = 1;
        int xp = 0;
        for (int i : list) {
            if (lvl == level) {
                xp = i;
                break;
            }
            ++lvl;
        }
        return xp;
    }

    public DBPet getPet(int index) {
        DBPet pet = null;
        int i = 0;
        for (DBSkillSpawn spawn : this.spawnPets) {
            pet = spawn.getPet();
            if (++i != index) continue;
            break;
        }
        return pet;
    }

    public int getManaCost(int index) {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getManaCost(index);
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getManaCost(index);
        }
        DBStat stat = DBStat.getDBStat(this.stats, "skillManaCost", index);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
    }

    public float getCooldownTime(int index) {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getCooldownTime(index);
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getCooldownTime(index);
        }
        DBStat stat = DBStat.getDBStat(this.stats, "skillCooldownTime", index);
        if (stat == null) {
            return 0.0f;
        }
        return stat.getStatMin();
    }

    public int getActiveDuration(int index) {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getActiveDuration(index);
        }
        if (this.dbPetSkill != null) {
            return this.dbPetSkill.getActiveDuration(index);
        }
        if (this.duration > 0) {
            return this.duration;
        }
        DBStat stat = DBStat.getDBStat(this.stats, "skillActiveDuration", index);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
    }

    public int getTriggerLifePerc(int index) {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getTriggerLifePerc(index);
        }
        DBStat stat = DBStat.getDBStat(this.stats, "lifeMonitorPercent", index);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
    }

    public int getWeaponDamagePerc(int index) {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.getWeaponDamagePerc(index);
        }
        DBStat stat = DBStat.getDBStat(this.stats, "weaponDamagePct", index);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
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
        return this.getConvertPerc(1);
    }

    public int getConvertPerc(int level) {
        DBStat stat = DBStat.getDBStat(this.stats, "conversionPercentage", level);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
    }

    public int getConvertPerc2() {
        return this.getConvertPerc2(1);
    }

    public int getConvertPerc2(int level) {
        DBStat stat = DBStat.getDBStat(this.stats, "conversionPercentage2", level);
        if (stat == null) {
            return 0;
        }
        return (int)stat.getStatMin();
    }

    public List<DBStat> getStatList() {
        return this.getStatList(null, SkillDetail.ALL, false);
    }

    public List<DBStat> getStatList(String[] statExclude, SkillDetail detail) {
        return this.getStatList(statExclude, detail, false);
    }

    public List<DBStat> getStatList(String[] statExclude, SkillDetail detail, boolean petStat) {
        LinkedList<DBStat> list = new LinkedList<DBStat>();
        if (petStat && detail != SkillDetail.SKILL || !petStat && detail != SkillDetail.PET) {
            for (DBStat stat : this.stats) {
                boolean exclude = false;
                if (statExclude != null) {
                    for (String se : statExclude) {
                        if (!stat.getStatType().equals(se)) continue;
                        exclude = true;
                        break;
                    }
                }
                if (exclude) continue;
                if (detail == SkillDetail.PET) {
                    stat.setPetStat(false);
                } else {
                    stat.setPetStat(petStat);
                }
                list.add(stat);
            }
        }
        if (this.dbBuffSkill != null) {
            list.addAll(this.dbBuffSkill.getStatList(statExclude, detail, petStat));
        }
        if (this.dbPetSkill != null) {
            list.addAll(this.dbPetSkill.getStatList(statExclude, detail, true));
        }
        return list;
    }

    public List<DBStat> getStatListNoPet() {
        if (this.dbBuffSkill != null) {
            return this.dbBuffSkill.stats;
        }
        return this.stats;
    }

    public String getBuffSkillID() {
        return this.buffSkillID;
    }

    public DBSkill getBuffSkill() {
        return this.dbBuffSkill;
    }

    public String getPetSkillID() {
        return this.petSkillID;
    }

    public DBSkill getPetSkill() {
        return this.dbPetSkill;
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_SKILL";
        String createTable = "CREATE TABLE GD_SKILL (SKILL_ID  VARCHAR(256) NOT NULL, REC_CLASS         VARCHAR(64), NAME              VARCHAR(256), DESCRIPTION       VARCHAR(16000), MASTERY           BOOLEAN, DEVOTION          BOOLEAN, MASTERY_ID        VARCHAR(256), EXCLUSIVE         BOOLEAN, SKILL_TIER        INTEGER, MAX_LEVEL         INTEGER, BITMAP_DOWN_ID    VARCHAR(256), BITMAP_DOWN       BLOB(128K), BITMAP_UP_ID      VARCHAR(256), BITMAP_UP         BLOB(128K), LEVEL             INTEGER, DURATION          INTEGER, BONUS_INCREMENT   BOOLEAN, MODIFIED          BOOLEAN, BUFF_SKILL_ID     VARCHAR(256), PET_SKILL_ID      VARCHAR(256), CONVERT_IN        VARCHAR(16), CONVERT_OUT       VARCHAR(16), CONVERT_IN_2      VARCHAR(16), CONVERT_OUT_2     VARCHAR(16), DEPEND_ALL        BOOLEAN, PRIMARY KEY (SKILL_ID))";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement();){
                if (GDDBUtil.tableExists(conn, TABLE_NAME)) {
                    st.execute(dropTable);
                }
                if (GDDBUtil.tableExists(conn, "GD_SKILL_CHAR")) {
                    st.execute("DROP TABLE GD_SKILL_CHAR");
                }
                if (GDDBUtil.tableExists(conn, "GD_SKILL_GRANTED")) {
                    st.execute("DROP TABLE GD_SKILL_GRANTED");
                }
                if (GDDBUtil.tableExists(conn, "GD_SKILL_CHARRACES")) {
                    st.execute("DROP TABLE GD_SKILL_CHARRACES");
                }
                if (GDDBUtil.tableExists(conn, "GD_SKILL_DAMAGE")) {
                    st.execute("DROP TABLE GD_SKILL_DAMAGE");
                }
                st.execute(createTable);
                st.close();
                conn.commit();
                DBStat.createSkillTable(conn);
                DBSkillGranted.createTable(conn);
                DBStatBonusRace.createSkillTable(conn);
                DBSkillSpawn.createTable(conn);
                DBSkillExperience.createTable(conn);
                DBSkillDependency.createTable(conn);
                DBSkillConnector.createTable(conn);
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

    public static void delete(String skillID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_SKILL WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, skillID);
                ps.executeUpdate();
                ps.close();
                DBStat.deleteSkill(conn, skillID);
                DBStatBonusRace.deleteSkill(conn, skillID);
                DBSkillExperience.delete(conn, skillID);
                DBSkillConnector.delete(conn, skillID);
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{skillID, TABLE_NAME};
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
        DBSkill entry = DBSkill.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBSkill skill = new DBSkill(record);
        String insert = "INSERT INTO GD_SKILL VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, skill.skillID);
                ps.setString(2, skill.recClass);
                ps.setString(3, skill.name);
                ps.setString(4, skill.description);
                ps.setBoolean(5, skill.mastery);
                ps.setBoolean(6, skill.devotion);
                ps.setString(7, skill.masteryID);
                ps.setBoolean(8, skill.exclusive);
                ps.setInt(9, skill.skillTier);
                ps.setInt(10, skill.maxLevel);
                ps.setString(11, skill.bitmapDownID);
                if (skill.bitmapDown == null) {
                    ps.setBlob(12, (Blob)null);
                } else {
                    ps.setBlob(12, new ByteArrayInputStream(skill.bitmapDown));
                }
                ps.setString(13, skill.bitmapUpID);
                if (skill.bitmapUp == null) {
                    ps.setBlob(14, (Blob)null);
                } else {
                    ps.setBlob(14, new ByteArrayInputStream(skill.bitmapUp));
                }
                ps.setInt(15, skill.level);
                ps.setInt(16, skill.duration);
                ps.setBoolean(17, skill.bonusIncrement);
                ps.setBoolean(18, skill.modified);
                ps.setString(19, skill.buffSkillID);
                ps.setString(20, skill.petSkillID);
                ps.setString(21, skill.convertIn);
                ps.setString(22, skill.convertOut);
                ps.setString(23, skill.convertIn2);
                ps.setString(24, skill.convertOut2);
                ps.setBoolean(25, skill.dependencyAll);
                ps.executeUpdate();
                ps.close();
                DBStat.insertSkill(conn, skill.skillID, skill.stats);
                DBSkillGranted.insert(conn, skill.skillID, skill.grantedSkills);
                DBStatBonusRace.insertSkill(conn, skill.skillID, skill.statBonusRaces);
                DBSkillSpawn.insert(conn, skill.skillID, skill.spawnPets);
                DBSkillExperience.insert(conn, skill.skillID, skill.xpLevels);
                DBSkillDependency.insert(conn, skill.skillID, skill.dependencies);
                DBSkillConnector.insert(conn, skill.skillID, skill.connections);
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{record.getFileName(), TABLE_NAME};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args);
                if (skill.isDevotion()) {
                    GDMsgLogger.addError(msg);
                    GDMsgLogger.addError(ex);
                } else {
                    GDMsgLogger.addLowError(msg);
                    GDMsgLogger.addLowError(ex);
                }
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBSkill get(String skillID) {
        if (skillID == null) {
            return null;
        }
        DBSkill skill = null;
        skill = hashBuffer.get(skillID);
        if (skill == null && (skill = DBSkill.getDB(skillID)) != null) {
            hashBuffer.put(skill.skillID, skill);
        }
        return skill;
    }

    public static List<DBSkill> getAll() {
        String command = "SELECT SKILL_ID FROM GD_SKILL";
        LinkedList<DBSkill> skills = new LinkedList<DBSkill>();
        LinkedList<String> skillIDs = new LinkedList<String>();
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            try (ResultSet rs = ps.executeQuery();){
                while (rs.next()) {
                    String s = rs.getString(1);
                    skillIDs.add(s);
                }
            }
            conn.commit();
            for (String skillID : skillIDs) {
                DBSkill skill = DBSkill.get(skillID);
                skills.add(skill);
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skills;
    }

    public static List<DBSkill> getBonusSkills() {
        String command = "SELECT SKILL_ID FROM GD_SKILL WHERE BONUS_INCREMENT = true ORDER BY MASTERY DESC, NAME ASC";
        LinkedList<DBSkill> skills = new LinkedList<DBSkill>();
        LinkedList<String> skillIDs = new LinkedList<String>();
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            try (ResultSet rs = ps.executeQuery();){
                while (rs.next()) {
                    String s = rs.getString(1);
                    skillIDs.add(s);
                }
            }
            conn.commit();
            for (String skillID : skillIDs) {
                DBSkill skill = DBSkill.get(skillID);
                skills.add(skill);
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skills;
    }

    public static List<DBSkill> getModifiedSkills() {
        String command = "SELECT SKILL_ID FROM GD_SKILL WHERE MODIFIED = true ORDER BY MASTERY DESC, NAME ASC";
        LinkedList<DBSkill> skills = new LinkedList<DBSkill>();
        LinkedList<String> skillIDs = new LinkedList<String>();
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            try (ResultSet rs = ps.executeQuery();){
                while (rs.next()) {
                    String s = rs.getString(1);
                    skillIDs.add(s);
                }
            }
            conn.commit();
            for (String skillID : skillIDs) {
                DBSkill skill = DBSkill.get(skillID);
                skills.add(skill);
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skills;
    }

    private static DBSkill getDB(String skillID) {
        DBSkill skill = null;
        String command = "SELECT * FROM GD_SKILL WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBSkill> list = DBSkill.wrap(rs);
                skill = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{skillID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skill;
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

    private static List<DBSkill> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkill> list = new LinkedList<DBSkill>();
        Blob blob = null;
        while (rs.next()) {
            String utf8;
            ByteBuffer buffer;
            String msg;
            Object[] args;
            DBSkill skill = new DBSkill();
            skill.skillID = rs.getString(1);
            skill.recClass = rs.getString(2);
            skill.name = rs.getString(3);
            skill.description = rs.getString(4);
            skill.mastery = rs.getBoolean(5);
            skill.devotion = rs.getBoolean(6);
            skill.masteryID = rs.getString(7);
            skill.exclusive = rs.getBoolean(8);
            skill.skillTier = rs.getInt(9);
            skill.maxLevel = rs.getInt(10);
            skill.bitmapDownID = rs.getString(11);
            blob = rs.getBlob(12);
            skill.bitmapDown = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
            if (skill.bitmapDown != null) {
                try {
                    skill.imageDown = DDSLoader.getImage(skill.bitmapDown);
                }
                catch (GDParseException ex) {
                    args = new Object[]{skill.skillID};
                    msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_BITMAP_DECODE_FAILED", args);
                    GDMsgLogger.addError(msg);
                    skill.imageDown = null;
                }
            }
            skill.bitmapUpID = rs.getString(13);
            blob = rs.getBlob(14);
            skill.bitmapUp = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
            if (skill.bitmapUp != null) {
                try {
                    skill.imageUp = DDSLoader.getImage(skill.bitmapUp);
                }
                catch (GDParseException ex) {
                    args = new Object[]{skill.skillID};
                    msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_BITMAP_DECODE_FAILED", args);
                    GDMsgLogger.addError(msg);
                    skill.imageUp = null;
                }
            }
            skill.level = rs.getInt(15);
            skill.duration = rs.getInt(16);
            skill.bonusIncrement = rs.getBoolean(17);
            skill.modified = rs.getBoolean(18);
            skill.buffSkillID = rs.getString(19);
            skill.petSkillID = rs.getString(20);
            skill.convertIn = rs.getString(21);
            skill.convertOut = rs.getString(22);
            skill.convertIn2 = rs.getString(23);
            skill.convertOut2 = rs.getString(24);
            skill.dependencyAll = rs.getBoolean(25);
            skill.xpLevels = DBSkillExperience.getBySkillID(skill.skillID);
            skill.numXPLevels = skill.xpLevels.size();
            skill.stats = DBStat.getSkill(skill.skillID);
            Collections.sort(skill.stats);
            skill.grantedSkills = DBSkillGranted.getBySkillID(skill.skillID);
            DBStat stat = DBStat.getByType(skill.stats, "racialBonusPercentDamage", 1);
            if (stat != null) {
                skill.statBonusRaces = DBStatBonusRace.getSkill(skill.skillID);
                skill.createBonusRaceStats(stat);
            }
            skill.spawnPets = DBSkillSpawn.getBySkillID(skill.skillID);
            skill.dependencies = DBSkillDependency.getBySkillID(skill.skillID);
            skill.connections = DBSkillConnector.getBySkillID(skill.skillID);
            if (skill.masteryID != null && !skill.masteryID.equals(skill.skillID)) {
                skill.dbMastery = DBSkill.get(skill.masteryID);
            }
            if (skill.buffSkillID != null && !skill.buffSkillID.equals(skill.skillID)) {
                skill.dbBuffSkill = DBSkill.get(skill.buffSkillID);
            }
            if (skill.petSkillID != null && !skill.petSkillID.equals(skill.skillID)) {
                skill.dbPetSkill = DBSkill.get(skill.petSkillID);
            }
            if (skill.name != null) {
                buffer = StandardCharsets.UTF_8.encode(skill.name);
                skill.name = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (skill.description != null) {
                buffer = StandardCharsets.UTF_8.encode(skill.description);
                skill.description = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            list.add(skill);
        }
        return list;
    }

    public static List<ImageInfo> getImageInfos(String id) {
        LinkedList<ImageInfo> list = new LinkedList<ImageInfo>();
        Blob blob = null;
        String command = "SELECT SKILL_ID, BITMAP_DOWN_ID, BITMAP_DOWN, BITMAP_UP_ID, BITMAP_UP FROM GD_SKILL WHERE ((BITMAP_DOWN_ID LIKE '" + id + "%' AND BITMAP_DOWN IS NULL) OR (BITMAP_UP_ID LIKE '" + id + "%' AND BITMAP_UP IS NULL))";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            while (rs.next()) {
                ImageInfo info = new ImageInfo();
                info.skillID = rs.getString(1);
                info.bitmapDownID = rs.getString(2);
                blob = rs.getBlob(3);
                info.bitmapDown = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
                info.bitmapUpID = rs.getString(4);
                blob = rs.getBlob(5);
                info.bitmapUp = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
                list.add(info);
            }
            conn.commit();
        }
        catch (Exception ex) {
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    public static void updateImageInfo(List<ImageInfo> list) {
        if (list == null) {
            return;
        }
        String command = "UPDATE GD_SKILL SET BITMAP_DOWN = ?, BITMAP_UP = ? WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            for (ImageInfo info : list) {
                try {
                    PreparedStatement ps = conn.prepareStatement(command);
                    Throwable throwable = null;
                    try {
                        if (info.bitmapDown == null && info.bitmapUp == null) continue;
                        if (info.bitmapDown == null) {
                            ps.setBlob(1, (Blob)null);
                        } else {
                            ps.setBlob(1, new ByteArrayInputStream(info.bitmapDown));
                        }
                        if (info.bitmapUp == null) {
                            ps.setBlob(2, (Blob)null);
                        } else {
                            ps.setBlob(2, new ByteArrayInputStream(info.bitmapUp));
                        }
                        ps.setString(3, info.skillID);
                        ps.executeUpdate();
                        ps.close();
                        conn.commit();
                    }
                    catch (Throwable throwable2) {
                        throwable = throwable2;
                        throw throwable2;
                    }
                    finally {
                        if (ps == null) continue;
                        if (throwable != null) {
                            try {
                                ps.close();
                            }
                            catch (Throwable throwable3) {
                                throwable.addSuppressed(throwable3);
                            }
                            continue;
                        }
                        ps.close();
                    }
                }
                catch (SQLException ex) {
                    conn.rollback();
                    Object[] args = new Object[]{info.skillID};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_IN_ITEM_IMAGE_SIZE", args);
                    GDMsgLogger.addWarning(msg);
                    GDMsgLogger.addWarning(ex);
                }
            }
        }
        catch (SQLException ex) {
            GDMsgLogger.addError(ex);
        }
    }

    public static void updateDB() {
        DBSkill.setMasteryID();
        DBSkill.updateBonusIncFlag();
        DBSkill.updateModifiedFlag();
        DBSkill.updateSkillNames();
    }

    public static void setMasteryID() {
        String command = "UPDATE GD_SKILL SET MASTERY_ID = ? WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            List<DBSkillTree> trees = DBSkillTree.getMasteryTrees();
            List<DBSkill> skills = DBSkill.getAll();
            block20: for (DBSkill skill : skills) {
                for (DBSkillTree tree : trees) {
                    if (!tree.getSkillIDList().contains(skill.skillID)) continue;
                    DBSkill mastery = tree.getMasterySkill();
                    if (mastery == null) continue block20;
                    ps.setString(1, mastery.getSkillID());
                    ps.setString(2, skill.skillID);
                    ps.executeUpdate();
                    ps.clearParameters();
                    continue block20;
                }
            }
            ps.close();
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
    }

    public static void updateBonusIncFlag() {
        String skillID;
        List<DBSkillBonus> bonuses2;
        LinkedList<String> list = new LinkedList<String>();
        try {
            bonuses2 = DBSkillBonus.getAllItem();
            if (bonuses2 != null) {
                for (DBSkillBonus bonus : bonuses2) {
                    skillID = bonus.getEntity();
                    if (skillID == null || list.contains(skillID)) continue;
                    list.add(skillID);
                }
            }
        }
        catch (SQLException ex2) {
            // empty catch block
        }
        try {
            bonuses2 = DBSkillBonus.getAllAffix();
            if (bonuses2 != null) {
                for (DBSkillBonus bonus : bonuses2) {
                    skillID = bonus.getEntity();
                    if (skillID == null || list.contains(skillID)) continue;
                    list.add(skillID);
                }
            }
        }
        catch (SQLException sQLException) {
            // empty catch block
        }
        DBSkill.updateBonusIncFlag(list);
    }

    private static void updateBonusIncFlag(List<String> list) {
        String command = "UPDATE GD_SKILL SET BONUS_INCREMENT = true WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            for (String skillID : list) {
                if (skillID == null) continue;
                ps.setString(1, skillID);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
    }

    public static void updateModifiedFlag() {
        String skillID;
        List<DBSkillModifier> modifiers2;
        LinkedList<String> list = new LinkedList<String>();
        try {
            modifiers2 = DBSkillModifier.getAllItem();
            if (modifiers2 != null) {
                for (DBSkillModifier modifier : modifiers2) {
                    skillID = modifier.getSkillID();
                    if (list.contains(skillID)) continue;
                    list.add(skillID);
                }
            }
        }
        catch (SQLException ex2) {
            // empty catch block
        }
        try {
            modifiers2 = DBSkillModifier.getAllAffix();
            if (modifiers2 != null) {
                for (DBSkillModifier modifier : modifiers2) {
                    skillID = modifier.getSkillID();
                    if (list.contains(skillID)) continue;
                    list.add(skillID);
                }
            }
        }
        catch (SQLException sQLException) {
            // empty catch block
        }
        DBSkill.updateModifiedFlag(list);
    }

    private static void updateModifiedFlag(List<String> list) {
        String command = "UPDATE GD_SKILL SET MODIFIED = true WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            for (String skillID : list) {
                if (skillID == null) continue;
                ps.setString(1, skillID);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
    }

    public static void updateSkillNames() {
        boolean changed = true;
        while (changed) {
            changed = false;
            List<DBSkill> list = DBSkill.getEmptyNames();
            if (list == null) continue;
            for (DBSkill skill : list) {
                if (skill == null) continue;
                String id = null;
                if (skill.getPetSkillID() != null) {
                    id = skill.getPetSkillID();
                }
                if (skill.getBuffSkillID() != null) {
                    id = skill.getBuffSkillID();
                }
                if (id == null) continue;
                DBSkill dbs = DBSkill.get(id);
                if (dbs == null) {
                    int pos = skill.skillID.indexOf("/old/");
                    if (pos != -1) continue;
                    Object[] args = new Object[]{TABLE_NAME, skill.skillID, id, TABLE_NAME};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_REF_TABLE_ID_FROM_ID", args);
                    GDMsgLogger.addWarning(msg);
                    continue;
                }
                skill.name = dbs.getName();
                if (skill.name == null) continue;
                changed = true;
            }
            if (!changed) continue;
            DBSkill.updateNames(list);
        }
    }

    private static List<DBSkill> getEmptyNames() {
        List<DBSkill> list = new LinkedList<DBSkill>();
        String command = "SELECT * FROM GD_SKILL WHERE NAME is null AND ((BUFF_SKILL_ID is not null) OR (PET_SKILL_ID is not null))";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBSkill.wrap(rs);
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"NAME is null", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static void updateNames(List<DBSkill> list) {
        String command = "UPDATE GD_SKILL SET NAME = ? WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            for (DBSkill skill : list) {
                if (skill.name == null) continue;
                ps.setString(1, skill.name);
                ps.setString(2, skill.skillID);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
    }

    public BonusDetail getBonusDetail() {
        BonusDetail bonus = new BonusDetail(this);
        return bonus;
    }

    public String toString() {
        String s = this.name;
        if (this.isMastery()) {
            s = s + " (" + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_MASTERY") + ")";
        } else {
            String m = this.getMasteryName();
            if (m != null) {
                s = s + " (" + m + ")";
            }
        }
        return s;
    }

    public String getSkillDescription(int level, int charLevel) {
        return DetailComposer.getSkillDescription(this, level, charLevel, false, true);
    }

    public String getSkillNextLevelDescription(int level, int charLevel) {
        return DetailComposer.getSkillDescription(this, level, charLevel, true, true);
    }

    public String getSkillDescription(int level, int charLevel, boolean fullHTML) {
        return DetailComposer.getSkillDescription(this, level, charLevel, false, fullHTML);
    }

    public static class ImageInfo {
        public String skillID;
        public String bitmapDownID;
        public String bitmapUpID;
        public byte[] bitmapDown;
        public byte[] bitmapUp;
    }

    public static enum SkillDetail {
        ALL,
        SKILL,
        PET;

    }
}

