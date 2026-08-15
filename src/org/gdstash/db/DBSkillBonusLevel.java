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
import org.gdstash.db.DBSkillBonus;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillBonusLevel {
    public static final String TABLE_NAME_ITEM = "GD_ITEM_SKILL_LEVEL";
    public static final String TABLE_NAME_ITEMSET = "GD_ITEMSET_SKILL_LEVEL";
    public static final String TABLE_NAME_AFFIX = "GD_AFFIX_SKILL_LEVEL";
    private static final String FIELD_ID_ITEM = "ITEM_ID";
    private static final String FIELD_ID_ITEMSET = "ITEMSET_ID";
    private static final String FIELD_ID_AFFIX = "AFFIX_ID";
    private static final int ROW_ITEM_ID = 1;
    private static final int ROW_BONUS_TYPE = 2;
    private static final int ROW_INDEX = 3;
    private static final int ROW_BONUS_LEVEL = 4;
    private static final int ROW_BONUS_VALUE = 5;
    private String itemID = null;
    private int type;
    private int index;
    private int bonusLevel;
    private int bonusValue;

    public DBSkillBonusLevel() {
    }

    public DBSkillBonusLevel(int bonusValue, int bonusLevel) {
        this.bonusLevel = bonusLevel;
        this.bonusValue = bonusValue;
    }

    public int getLevel() {
        return this.bonusLevel;
    }

    public int getValue() {
        return this.bonusValue;
    }

    public static void createTable(Connection conn, String tabName, String idName) throws SQLException {
        String dropTable = "DROP TABLE " + tabName;
        String createTable = "CREATE TABLE " + tabName + " (" + idName + "    VARCHAR(" + "256" + ") NOT NULL, TYPE         INTEGER, INDEX        INTEGER, LEVEL        INTEGER, BONUS_VALUE  INTEGER, PRIMARY KEY (" + idName + ", TYPE, INDEX, LEVEL))";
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

    public static void delete(Connection conn, String tabName, String idName, String itemID) throws SQLException {
        String deleteEntry = "DELETE FROM " + tabName + " WHERE " + idName + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.setString(1, itemID);
            ps.executeUpdate();
            ps.close();
        }
        catch (SQLException ex) {
            conn.rollback();
        }
    }

    public static void insert(Connection conn, String tabName, String id, DBSkillBonus bonus) throws SQLException {
        String insert = "INSERT INTO " + tabName + " VALUES (?,?,?,?,?)";
        if (bonus.getLevelList() == null) {
            return;
        }
        if (bonus.getLevelList().isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillBonusLevel level : bonus.getLevelList()) {
                ps.setString(1, id);
                ps.setInt(2, bonus.getSkillBonusType());
                ps.setInt(3, bonus.getIndex());
                ps.setInt(4, level.bonusLevel);
                ps.setInt(5, level.bonusValue);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
        }
    }

    public static List<DBSkillBonusLevel> get(String tableName, String fieldName, DBSkillBonus bonus) {
        List<DBSkillBonusLevel> list = new LinkedList<DBSkillBonusLevel>();
        String command = "SELECT * FROM " + tableName + " WHERE " + fieldName + " = ? AND TYPE = ? AND INDEX = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, bonus.getID());
            ps.setInt(2, bonus.getSkillBonusType());
            ps.setInt(3, bonus.getIndex());
            try (ResultSet rs = ps.executeQuery();){
                list = DBSkillBonusLevel.wrap(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{bonus.getID(), tableName};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static List<DBSkillBonusLevel> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkillBonusLevel> list = new LinkedList<DBSkillBonusLevel>();
        while (rs.next()) {
            DBSkillBonusLevel level = new DBSkillBonusLevel();
            level.itemID = rs.getString(1);
            level.type = rs.getInt(2);
            level.index = rs.getInt(3);
            level.bonusLevel = rs.getInt(4);
            level.bonusValue = rs.getInt(5);
            list.add(level);
        }
        return list;
    }
}

