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
import org.gdstash.db.DBSkillTree;
import org.gdstash.db.DBStashItem;
import org.gdstash.db.DBStat;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.description.BonusDetail;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillModifier {
    public static final String TABLE_NAME_ITEM = "GD_ITEM_SKILLMODIFIER";
    public static final String TABLE_NAME_ITEMSET = "GD_ITEMSET_SKILLMODIFIER";
    public static final String TABLE_NAME_AFFIX = "GD_AFFIX_SKILLMODIFIER";
    public static final String FIELD_ID_ITEM = "ITEM_ID";
    public static final String FIELD_ID_ITEMSET = "ITEMSET_ID";
    private static final String FIELD_ID_AFFIX = "AFFIX_ID";
    private static final int ROW_ITEM_ID = 1;
    private static final int ROW_MODIFIER_ID = 2;
    private static final int ROW_SKILL_ID = 3;
    private static final int ROW_MASTERY_ID = 4;
    private String itemID;
    private String modifierID;
    private String skillID;
    private String masteryID;
    private int index;
    private DBSkill dbSkill;
    private DBSkill dbModifier;
    private String masteryName;

    public int getIndex() {
        return this.index;
    }

    public String getSkillID() {
        return this.skillID;
    }

    public String getSkillName() {
        if (this.dbSkill == null) {
            return null;
        }
        return this.dbSkill.getName();
    }

    public String getMasteryName() {
        return this.masteryName;
    }

    public DBSkill getSkill() {
        return this.dbSkill;
    }

    public String getModifierID() {
        return this.modifierID;
    }

    public List<DBStat> getModifierStatList() {
        List<DBStat> list = null;
        list = this.dbModifier == null ? new LinkedList<DBStat>() : this.dbModifier.getStatList();
        return list;
    }

    public DBSkill getSkillModifier() {
        return this.dbModifier;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setSkillID(String skillID) {
        this.skillID = skillID;
    }

    public void setModifierID(String modifierID) {
        this.modifierID = modifierID;
    }

    public static void createItemTable(Connection conn) throws SQLException {
        DBSkillModifier.createTable(conn, TABLE_NAME_ITEM, FIELD_ID_ITEM);
    }

    public static void createItemSetTable(Connection conn) throws SQLException {
        DBSkillModifier.createTable(conn, TABLE_NAME_ITEMSET, FIELD_ID_ITEMSET);
    }

    public static void createAffixTable(Connection conn) throws SQLException {
        DBSkillModifier.createTable(conn, TABLE_NAME_AFFIX, FIELD_ID_AFFIX);
    }

    private static void createTable(Connection conn, String tabName, String idName) throws SQLException {
        String dropTable = "DROP TABLE " + tabName;
        String createTable = "CREATE TABLE " + tabName + " (" + idName + "       VARCHAR(" + "256" + ") NOT NULL, MODIFIER_ID     VARCHAR(" + "256" + ") NOT NULL, SKILL_ID        VARCHAR(" + "256" + ") NOT NULL, MASTERY_ID      VARCHAR(" + "256" + ") , PRIMARY KEY (" + idName + ", MODIFIER_ID, SKILL_ID))";
        try (Statement st = conn.createStatement();){
            if (GDDBUtil.tableExists(conn, tabName)) {
                st.execute(dropTable);
            }
            st.execute(createTable);
            st.close();
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{tabName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_CREATE_TABLE", args);
            GDMsgLogger.addError(msg);
            throw ex;
        }
    }

    public static void deleteItem(Connection conn, String id) throws SQLException {
        DBSkillModifier.delete(conn, TABLE_NAME_ITEM, FIELD_ID_ITEM, id);
    }

    public static void deleteItemSet(Connection conn, String id) throws SQLException {
        DBSkillModifier.delete(conn, TABLE_NAME_ITEMSET, FIELD_ID_ITEMSET, id);
    }

    public static void deleteAffix(Connection conn, String id) throws SQLException {
        DBSkillModifier.delete(conn, TABLE_NAME_AFFIX, FIELD_ID_AFFIX, id);
    }

    private static void delete(Connection conn, String tabName, String idName, String id) throws SQLException {
        String deleteEntry = "DELETE FROM " + tabName + " WHERE " + idName + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.setString(1, id);
            ps.executeUpdate();
            ps.close();
        }
    }

    public static void insertItem(Connection conn, String id, List<DBSkillModifier> modifiers) throws SQLException {
        DBSkillModifier.insert(conn, TABLE_NAME_ITEM, id, modifiers);
    }

    public static void insertItemSet(Connection conn, String id, List<DBSkillModifier> modifiers) throws SQLException {
        DBSkillModifier.insert(conn, TABLE_NAME_ITEMSET, id, modifiers);
    }

    public static void insertAffix(Connection conn, String id, List<DBSkillModifier> modifiers) throws SQLException {
        DBSkillModifier.insert(conn, TABLE_NAME_AFFIX, id, modifiers);
    }

    private static void insert(Connection conn, String tabName, String id, List<DBSkillModifier> modifiers) throws SQLException {
        String insert = "INSERT INTO " + tabName + " VALUES (?,?,?,?)";
        if (modifiers == null) {
            return;
        }
        if (modifiers.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillModifier modifier : modifiers) {
                String msg;
                Object[] args;
                if (modifier.skillID == null) {
                    args = new Object[]{id, tabName};
                    msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args);
                    GDMsgLogger.addWarning(msg);
                    continue;
                }
                if (modifier.modifierID == null) {
                    args = new Object[]{id, tabName};
                    msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args);
                    GDMsgLogger.addWarning(msg);
                    continue;
                }
                try {
                    ps.setString(1, id);
                    ps.setString(2, modifier.modifierID);
                    ps.setString(3, modifier.skillID);
                    ps.setString(4, modifier.masteryID);
                    ps.executeUpdate();
                    ps.clearParameters();
                }
                catch (SQLException ex) {
                    Object[] args2 = new Object[]{id, "GD_ITEM"};
                    String msg2 = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args2);
                    GDMsgLogger.addWarning(msg2);
                    GDMsgLogger.addWarning(ex);
                }
            }
            ps.close();
        }
    }

    public static List<DBSkillModifier> getItem(String id) throws SQLException {
        return DBSkillModifier.get(TABLE_NAME_ITEM, FIELD_ID_ITEM, id);
    }

    public static List<DBSkillModifier> getItemSet(String id) throws SQLException {
        return DBSkillModifier.get(TABLE_NAME_ITEMSET, FIELD_ID_ITEMSET, id);
    }

    public static List<DBSkillModifier> getAffix(String id) throws SQLException {
        return DBSkillModifier.get(TABLE_NAME_AFFIX, FIELD_ID_AFFIX, id);
    }

    private static List<DBSkillModifier> get(String tableName, String idName, String id) {
        List<DBSkillModifier> list = new LinkedList<DBSkillModifier>();
        String command = "SELECT * FROM " + tableName + " WHERE " + idName + " = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery();){
                list = DBSkillModifier.wrap(rs);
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

    public static List<DBSkillModifier> getAllItem() throws SQLException {
        return DBSkillModifier.getAll(TABLE_NAME_ITEM);
    }

    public static List<DBSkillModifier> getAllAffix() throws SQLException {
        return DBSkillModifier.getAll(TABLE_NAME_AFFIX);
    }

    private static List<DBSkillModifier> getAll(String tableName) {
        List<DBSkillModifier> list = new LinkedList<DBSkillModifier>();
        String command = "SELECT * FROM " + tableName;
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBSkillModifier.wrap(rs);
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

    private static List<DBSkillModifier> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkillModifier> list = new LinkedList<DBSkillModifier>();
        while (rs.next()) {
            DBSkill mastery;
            DBSkillTree skillTree;
            DBSkillModifier modifier = new DBSkillModifier();
            modifier.itemID = rs.getString(1);
            modifier.modifierID = rs.getString(2);
            modifier.skillID = rs.getString(3);
            modifier.masteryID = rs.getString(4);
            if (modifier.modifierID != null) {
                modifier.dbModifier = DBSkill.get(modifier.modifierID);
            }
            if (modifier.skillID != null) {
                modifier.dbSkill = DBSkill.get(modifier.skillID);
            }
            if (modifier.dbSkill != null && (skillTree = DBSkillTree.getBySkillID(modifier.dbSkill.getSkillID())) != null && (mastery = skillTree.getMasterySkill()) != null) {
                modifier.masteryName = mastery.getName();
            }
            list.add(modifier);
        }
        return list;
    }

    public static void updateDB() {
        DBSkillModifier.updateItemDB();
        DBSkillModifier.updateItemSetDB();
        DBSkillModifier.updateAffixDB();
    }

    private static void updateItemDB() {
        DBSkillModifier.updateDB(TABLE_NAME_ITEM, FIELD_ID_ITEM);
    }

    private static void updateItemSetDB() {
        DBSkillModifier.updateDB(TABLE_NAME_ITEMSET, FIELD_ID_ITEMSET);
    }

    private static void updateAffixDB() {
        DBSkillModifier.updateDB(TABLE_NAME_AFFIX, FIELD_ID_AFFIX);
    }

    private static void updateDB(String tableName, String fieldName) {
        List<DBSkillModifier> list = DBSkillModifier.getEmptyMasteries(tableName);
        if (list == null) {
            return;
        }
        for (DBSkillModifier modifier : list) {
            if (modifier.skillID == null) continue;
            DBSkill skill = DBSkill.get(modifier.skillID);
            if (skill == null) {
                Object[] args = new Object[]{tableName, modifier.itemID, modifier.skillID, "GD_SKILL"};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_REF_TABLE_ID_FROM_ID", args);
                GDMsgLogger.addWarning(msg);
                continue;
            }
            modifier.masteryID = skill.getMasteryID();
        }
        DBSkillModifier.updateMastery(tableName, fieldName, list);
    }

    private static List<DBSkillModifier> getEmptyMasteries(String tableName) {
        List<DBSkillModifier> list = new LinkedList<DBSkillModifier>();
        String command = "SELECT * FROM " + tableName + " WHERE MASTERY_ID is null";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBSkillModifier.wrap(rs);
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"MASTERY_ID is null", tableName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static void updateMastery(String tableName, String fieldName, List<DBSkillModifier> list) {
        String command = "UPDATE " + tableName + " SET MASTERY_ID = ? WHERE " + fieldName + " = ? AND MODIFIER_ID = ? AND SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            for (DBSkillModifier modifier : list) {
                if (modifier.masteryID == null) continue;
                ps.setString(1, modifier.masteryID);
                ps.setString(2, modifier.itemID);
                ps.setString(3, modifier.modifierID);
                ps.setString(4, modifier.skillID);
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

    public BonusDetail getBonusDetail(DBStashItem item, int detailType, String prefix) {
        BonusDetail bonus = null;
        if (this.dbModifier == null) {
            return bonus;
        }
        bonus = new BonusDetail(this);
        return bonus;
    }
}

