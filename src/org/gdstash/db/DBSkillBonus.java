/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillBonusLevel;
import org.gdstash.db.DBStashItem;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.description.BonusDetail;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillBonus
implements Cloneable {
    public static final String TABLE_NAME_ITEM = "GD_ITEM_SKILLS";
    public static final String TABLE_NAME_ITEMSET = "GD_ITEMSET_SKILLS";
    public static final String TABLE_NAME_AFFIX = "GD_AFFIX_SKILLS";
    private static final String FIELD_ID_ITEM = "ITEM_ID";
    private static final String FIELD_ID_ITEMSET = "ITEMSET_ID";
    private static final String FIELD_ID_AFFIX = "AFFIX_ID";
    private static final int ROW_ITEM_ID = 1;
    private static final int ROW_BONUS_TYPE = 2;
    private static final int ROW_INDEX = 3;
    private static final int ROW_BONUS_ENTITY = 4;
    private static final int ROW_ENTITY_NAME = 5;
    private static final int ROW_MASTERY_ID = 6;
    public static final int TYPE_MASTERY = 1;
    public static final int TYPE_CLASS_SKILL = 2;
    public static final int TYPE_GRANTED_SKILL = 3;
    public static final int TYPE_PLUS_TO_ALL = 4;
    private String itemID;
    private int type;
    private int index;
    private String bonusEntity;
    private String entityName;
    private String masteryID;
    private List<DBSkillBonusLevel> levels;
    private int currBonus;
    private String masteryName;

    public DBSkillBonus() {
        this.itemID = null;
        this.type = 0;
        this.index = 0;
        this.bonusEntity = null;
        this.entityName = null;
        this.masteryID = null;
        this.masteryName = null;
        this.levels = new LinkedList<DBSkillBonusLevel>();
    }

    public DBSkillBonus(int index, int type, String bonusEntity) {
        this.itemID = null;
        this.type = type;
        this.index = index;
        this.bonusEntity = bonusEntity;
        this.entityName = null;
        this.masteryID = null;
        this.masteryName = null;
        this.levels = new LinkedList<DBSkillBonusLevel>();
    }

    public DBSkillBonus(int index, int type) {
        this.itemID = null;
        this.type = type;
        this.index = index;
        this.bonusEntity = null;
        this.entityName = null;
        this.masteryID = null;
        this.masteryName = null;
        this.levels = new LinkedList<DBSkillBonusLevel>();
    }

    private DBSkillBonus(DBSkillBonus bonus) {
        this.itemID = bonus.itemID;
        this.type = bonus.type;
        this.index = bonus.index;
        this.bonusEntity = bonus.bonusEntity;
        this.levels = bonus.levels;
        this.entityName = bonus.entityName;
        this.masteryID = bonus.masteryID;
        this.masteryName = bonus.masteryName;
        this.currBonus = bonus.currBonus;
    }

    public Object clone() {
        return new DBSkillBonus(this);
    }

    public String getID() {
        return this.itemID;
    }

    public int getSkillBonusType() {
        return this.type;
    }

    public int getIndex() {
        return this.index;
    }

    public String getEntity() {
        return this.bonusEntity;
    }

    public String getEntityName() {
        return this.entityName;
    }

    public String getMasteryName() {
        return this.masteryName;
    }

    public int getValue() {
        return this.currBonus;
    }

    public int getValueForLevel(int level) {
        int value = 0;
        for (DBSkillBonusLevel bl : this.levels) {
            value = bl.getValue();
            if (bl.getLevel() != level) continue;
            break;
        }
        return value;
    }

    public List<DBSkillBonusLevel> getLevelList() {
        return this.levels;
    }

    public void setValue(int value) {
        this.currBonus = value;
    }

    public static void addEntity(List<DBSkillBonus> list, int bonusIndex, int type, String bonusEntity) {
        boolean found = false;
        for (DBSkillBonus bonus : list) {
            if (bonus.getIndex() != bonusIndex || bonus.getSkillBonusType() != type) continue;
            bonus.setEntity(bonusEntity);
            found = true;
            break;
        }
        if (!found) {
            DBSkillBonus bonus = new DBSkillBonus(bonusIndex, type, bonusEntity);
            list.add(bonus);
        }
    }

    public static void addValue(List<DBSkillBonus> list, int bonusIndex, int type, int bonusValue, int valueIndex) {
        boolean found = false;
        for (DBSkillBonus bonus : list) {
            if (bonus.getIndex() != bonusIndex || bonus.getSkillBonusType() != type) continue;
            bonus.levels.add(new DBSkillBonusLevel(bonusValue, valueIndex));
            bonus.currBonus = bonusValue;
            found = true;
            break;
        }
        if (!found) {
            DBSkillBonus bonus = new DBSkillBonus(bonusIndex, type);
            bonus.levels.add(new DBSkillBonusLevel(bonusValue, valueIndex));
            bonus.currBonus = bonusValue;
            list.add(bonus);
        }
    }

    public void setID(String itemID) {
        this.itemID = itemID;
    }

    public void setSkillBonusType(int type) {
        this.type = type;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setEntity(String bonusEntity) {
        this.bonusEntity = bonusEntity;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public static void createItemTable(Connection conn) throws SQLException {
        DBSkillBonus.createTable(conn, TABLE_NAME_ITEM, "GD_ITEM_SKILL_LEVEL", FIELD_ID_ITEM);
    }

    public static void createItemSetTable(Connection conn) throws SQLException {
        DBSkillBonus.createTable(conn, TABLE_NAME_ITEMSET, "GD_ITEMSET_SKILL_LEVEL", FIELD_ID_ITEMSET);
    }

    public static void createAffixTable(Connection conn) throws SQLException {
        DBSkillBonus.createTable(conn, TABLE_NAME_AFFIX, "GD_AFFIX_SKILL_LEVEL", FIELD_ID_AFFIX);
    }

    private static void createTable(Connection conn, String tabName, String tabNameLevel, String idName) throws SQLException {
        String dropTable = "DROP TABLE " + tabName;
        String createTable = "CREATE TABLE " + tabName + " (" + idName + "    VARCHAR(" + "256" + ") NOT NULL, TYPE         INTEGER, INDEX        INTEGER, BONUS_ENTITY VARCHAR(" + "256" + "), ENTITY_NAME  VARCHAR(" + "256" + "), MASTERY_ID   VARCHAR(" + "256" + "), PRIMARY KEY (" + idName + ", TYPE, INDEX))";
        try (Statement st = conn.createStatement();){
            if (GDDBUtil.tableExists(conn, tabName)) {
                st.execute(dropTable);
            }
            st.execute(createTable);
            st.close();
            conn.commit();
            DBSkillBonusLevel.createTable(conn, tabNameLevel, idName);
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{tabName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_CREATE_TABLE", args);
            GDMsgLogger.addError(msg);
            throw ex;
        }
    }

    public static void deleteItem(Connection conn, String id) throws SQLException {
        DBSkillBonus.delete(conn, TABLE_NAME_ITEM, "GD_ITEM_SKILL_LEVEL", FIELD_ID_ITEM, id);
    }

    public static void deleteItemSet(Connection conn, String id) throws SQLException {
        DBSkillBonus.delete(conn, TABLE_NAME_ITEMSET, "GD_ITEMSET_SKILL_LEVEL", FIELD_ID_ITEMSET, id);
    }

    public static void deleteAffix(Connection conn, String id) throws SQLException {
        DBSkillBonus.delete(conn, TABLE_NAME_AFFIX, "GD_AFFIX_SKILL_LEVEL", FIELD_ID_AFFIX, id);
    }

    private static void delete(Connection conn, String tabName, String tabNameLevel, String fieldName, String itemID) throws SQLException {
        String deleteEntry = "DELETE FROM " + tabName + " WHERE " + fieldName + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.setString(1, itemID);
            ps.executeUpdate();
            ps.close();
            DBSkillBonusLevel.delete(conn, tabNameLevel, fieldName, itemID);
        }
        catch (SQLException ex) {
            conn.rollback();
        }
    }

    public static void insertItem(Connection conn, String id, List<DBSkillBonus> bonuses) throws SQLException {
        DBSkillBonus.insert(conn, TABLE_NAME_ITEM, "GD_ITEM_SKILL_LEVEL", id, bonuses);
    }

    public static void insertItemSet(Connection conn, String id, List<DBSkillBonus> bonuses) throws SQLException {
        DBSkillBonus.insert(conn, TABLE_NAME_ITEMSET, "GD_ITEMSET_SKILL_LEVEL", id, bonuses);
    }

    public static void insertAffix(Connection conn, String id, List<DBSkillBonus> bonuses) throws SQLException {
        DBSkillBonus.insert(conn, TABLE_NAME_AFFIX, "GD_AFFIX_SKILL_LEVEL", id, bonuses);
    }

    private static void insert(Connection conn, String tabName, String tabNameLevel, String id, List<DBSkillBonus> bonuses) throws SQLException {
        String insert = "INSERT INTO " + tabName + " VALUES (?,?,?,?,?,?)";
        if (bonuses == null) {
            return;
        }
        if (bonuses.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillBonus bonus : bonuses) {
                if (bonus.bonusEntity == null && bonus.type != 4) continue;
                ps.setString(1, id);
                ps.setInt(2, bonus.type);
                ps.setInt(3, bonus.index);
                ps.setString(4, bonus.bonusEntity);
                ps.setString(5, bonus.entityName);
                ps.setString(6, bonus.masteryID);
                ps.executeUpdate();
                ps.clearParameters();
                DBSkillBonusLevel.insert(conn, tabNameLevel, id, bonus);
            }
            ps.close();
        }
    }

    public static List<DBSkillBonus> getItem(String id) throws SQLException {
        return DBSkillBonus.get(TABLE_NAME_ITEM, "GD_ITEM_SKILL_LEVEL", FIELD_ID_ITEM, id);
    }

    public static List<DBSkillBonus> getItemSet(String id) throws SQLException {
        return DBSkillBonus.get(TABLE_NAME_ITEMSET, "GD_ITEMSET_SKILL_LEVEL", FIELD_ID_ITEMSET, id);
    }

    public static List<DBSkillBonus> getAffix(String id) throws SQLException {
        return DBSkillBonus.get(TABLE_NAME_AFFIX, "GD_AFFIX_SKILL_LEVEL", FIELD_ID_AFFIX, id);
    }

    private static List<DBSkillBonus> get(String tableName, String tableNameLevel, String fieldName, String id) {
        List<DBSkillBonus> list = new LinkedList<DBSkillBonus>();
        String command = "SELECT * FROM " + tableName + " WHERE " + fieldName + " = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery();){
                list = DBSkillBonus.wrap(rs, tableNameLevel, fieldName);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{id, tableName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    public static List<DBSkillBonus> getAllItem() throws SQLException {
        return DBSkillBonus.getAll(TABLE_NAME_ITEM, "GD_ITEM_SKILL_LEVEL", FIELD_ID_ITEM);
    }

    public static List<DBSkillBonus> getAllAffix() throws SQLException {
        return DBSkillBonus.getAll(TABLE_NAME_AFFIX, "GD_AFFIX_SKILL_LEVEL", FIELD_ID_AFFIX);
    }

    private static List<DBSkillBonus> getAll(String tableName, String tableNameLevel, String fieldName) {
        List<DBSkillBonus> list = new LinkedList<DBSkillBonus>();
        String command = "SELECT * FROM " + tableName;
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBSkillBonus.wrap(rs, tableNameLevel, fieldName);
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"*", tableName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static List<DBSkillBonus> wrap(ResultSet rs, String tableNameLevel, String fieldName) throws SQLException {
        LinkedList<DBSkillBonus> list = new LinkedList<DBSkillBonus>();
        while (rs.next()) {
            DBSkill mastery;
            DBSkillBonus bonus = new DBSkillBonus();
            bonus.itemID = rs.getString(1);
            bonus.type = rs.getInt(2);
            bonus.index = rs.getInt(3);
            bonus.bonusEntity = rs.getString(4);
            bonus.entityName = rs.getString(5);
            bonus.masteryID = rs.getString(6);
            bonus.levels = DBSkillBonusLevel.get(tableNameLevel, fieldName, bonus);
            bonus.currBonus = bonus.getValueForLevel(0);
            if (bonus.type == 2 && bonus.masteryID != null && (mastery = DBSkill.get(bonus.masteryID)) != null) {
                bonus.masteryName = mastery.getName();
            }
            list.add(bonus);
        }
        return list;
    }

    public static void updateDB() {
        DBSkillBonus.updateItemDB();
        DBSkillBonus.updateItemSetDB();
        DBSkillBonus.updateAffixDB();
    }

    private static void updateItemDB() {
        DBSkillBonus.updateDB(TABLE_NAME_ITEM, "GD_ITEM_SKILL_LEVEL", FIELD_ID_ITEM);
    }

    private static void updateItemSetDB() {
        DBSkillBonus.updateDB(TABLE_NAME_ITEMSET, "GD_ITEMSET_SKILL_LEVEL", FIELD_ID_ITEMSET);
    }

    private static void updateAffixDB() {
        DBSkillBonus.updateDB(TABLE_NAME_AFFIX, "GD_AFFIX_SKILL_LEVEL", FIELD_ID_AFFIX);
    }

    private static void updateDB(String tableName, String tableNameLevel, String fieldName) {
        List<DBSkillBonus> list = DBSkillBonus.getEmptyNames(tableName, tableNameLevel, fieldName);
        if (list == null) {
            return;
        }
        for (DBSkillBonus bonus : list) {
            if (bonus.bonusEntity == null) continue;
            DBSkill skill = DBSkill.get(bonus.bonusEntity);
            if (skill == null) {
                Object[] args = new Object[]{tableName, bonus.itemID, bonus.bonusEntity, "GD_SKILL"};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_REF_TABLE_ID_FROM_ID", args);
                GDMsgLogger.addWarning(msg);
                continue;
            }
            bonus.entityName = skill.getName();
            bonus.masteryID = skill.getMasteryID();
        }
        DBSkillBonus.updateNames(tableName, fieldName, list);
    }

    private static List<DBSkillBonus> getEmptyNames(String tableName, String tableNameLevel, String fieldName) {
        List<DBSkillBonus> list = new LinkedList<DBSkillBonus>();
        String command = "SELECT * FROM " + tableName + " WHERE ENTITY_NAME is null or MASTERY_ID is null";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBSkillBonus.wrap(rs, tableNameLevel, fieldName);
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"ENTITY_NAME is null", tableName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static void updateNames(String tableName, String fieldName, List<DBSkillBonus> list) {
        String command = "UPDATE " + tableName + " SET ENTITY_NAME = ?, MASTERY_ID = ? WHERE " + fieldName + " = ? AND TYPE = ? AND INDEX = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            for (DBSkillBonus bonus : list) {
                if (bonus.entityName == null && bonus.masteryID == null) continue;
                ps.setString(1, bonus.entityName);
                ps.setString(2, bonus.masteryID);
                ps.setString(3, bonus.itemID);
                ps.setInt(4, bonus.type);
                ps.setInt(5, bonus.index);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", tableName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
    }

    public static void add(List<DBSkillBonus> list, List<DBSkillBonus> addList) {
        if (addList == null) {
            return;
        }
        for (DBSkillBonus bonusAdd : addList) {
            if (bonusAdd == null || bonusAdd.bonusEntity == null) continue;
            bonusAdd = (DBSkillBonus)bonusAdd.clone();
            boolean found = false;
            for (DBSkillBonus bonus : list) {
                if (bonus == null || bonusAdd.type != bonus.type || !bonusAdd.bonusEntity.equals(bonus.bonusEntity)) continue;
                bonus.setValue(bonus.getValue() + bonusAdd.getValue());
                found = true;
                break;
            }
            if (found) continue;
            list.add(bonusAdd);
        }
    }

    public BonusDetail getBonusDetail() {
        BonusDetail bonus = new BonusDetail(this);
        return bonus;
    }

    public BonusDetail getBonusDetail(DBStashItem item) {
        BonusDetail bonus = new BonusDetail(item, this);
        return bonus;
    }
}

