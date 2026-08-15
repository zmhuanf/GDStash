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
import org.gdstash.db.DBSkillTree;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillTreeAlloc {
    public static final String TABLE_NAME = "GD_SKILLTREE_ALLOC";
    private static final int ROW_SKILLTREE_ID = 1;
    private static final int ROW_SKILL_ID = 2;
    private static final int ROW_INDEX = 3;
    private String treeID = null;
    private String skillID;
    private int index;

    public DBSkillTreeAlloc() {
        this.skillID = null;
        this.index = 0;
    }

    public DBSkillTreeAlloc(String skillID, int index) {
        this.skillID = skillID;
        this.index = index;
    }

    public String getSkillID() {
        return this.skillID;
    }

    public String getTreeID() {
        return this.treeID;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GD_SKILLTREE_ALLOC";
        String createTable = "CREATE TABLE GD_SKILLTREE_ALLOC (SKILLTREE_ID       VARCHAR(256) NOT NULL, SKILL_ID           VARCHAR(256) NOT NULL, INDEX              INTEGER NOT NULL, PRIMARY KEY (SKILLTREE_ID, SKILL_ID, INDEX))";
        try (Statement st = conn.createStatement();){
            if (GDDBUtil.tableExists(conn, TABLE_NAME)) {
                st.execute(dropTable);
            }
            st.execute(createTable);
            st.close();
            conn.commit();
        }
    }

    public static void delete(Connection conn, String skillTreeID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_SKILLTREE_ALLOC WHERE SKILLTREE_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.setString(1, skillTreeID);
            ps.executeUpdate();
            ps.close();
        }
    }

    public static void insert(Connection conn, DBSkillTree dbSkillTree) throws SQLException {
        if (dbSkillTree.getSkillIDList() == null) {
            return;
        }
        if (dbSkillTree.getSkillIDList().isEmpty()) {
            return;
        }
        String insert = "INSERT INTO GD_SKILLTREE_ALLOC VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillTreeAlloc alloc : dbSkillTree.getSkillAllocList()) {
                ps.setString(1, dbSkillTree.getSkillTreeID());
                ps.setString(2, alloc.skillID);
                ps.setInt(3, alloc.index);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
            conn.commit();
        }
    }

    public static List<DBSkillTreeAlloc> getAllocByTreeID(String skillTreeID) {
        List<DBSkillTreeAlloc> skillIDs = null;
        String command = "SELECT * FROM GD_SKILLTREE_ALLOC WHERE SKILLTREE_ID = ? ORDER BY INDEX";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillTreeID);
            try (ResultSet rs = ps.executeQuery();){
                skillIDs = DBSkillTreeAlloc.wrapAlloc(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{skillTreeID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skillIDs;
    }

    public static List<DBSkillTreeAlloc> getAllocBySkillID(String skillID) {
        List<DBSkillTreeAlloc> skillIDs = null;
        String command = "SELECT * FROM GD_SKILLTREE_ALLOC WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillID);
            try (ResultSet rs = ps.executeQuery();){
                skillIDs = DBSkillTreeAlloc.wrapAlloc(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{skillID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skillIDs;
    }

    public static List<String> getSkillIDByTreeID(String skillTreeID) {
        List<String> skillIDs = null;
        String command = "SELECT * FROM GD_SKILLTREE_ALLOC WHERE SKILLTREE_ID = ? ORDER BY INDEX";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillTreeID);
            try (ResultSet rs = ps.executeQuery();){
                skillIDs = DBSkillTreeAlloc.wrapSkill(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{skillTreeID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skillIDs;
    }

    public static String getTreeIDBySkillID(String skillID) {
        List<String> skillIDs = null;
        String command = "SELECT * FROM GD_SKILLTREE_ALLOC, GDC_PLAYER_MASTERIES WHERE GD_SKILLTREE_ALLOC.SKILL_ID = ? AND GD_SKILLTREE_ALLOC.SKILLTREE_ID = GDC_PLAYER_MASTERIES.SKILLTREE_ID";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillID);
            try (ResultSet rs = ps.executeQuery();){
                skillIDs = DBSkillTreeAlloc.wrapTree(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{skillID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        if (skillIDs == null) {
            return null;
        }
        if (skillIDs.isEmpty()) {
            return null;
        }
        return skillIDs.get(0);
    }

    private static List<String> wrapSkill(ResultSet rs) throws SQLException {
        LinkedList<String> list = new LinkedList<String>();
        while (rs.next()) {
            String skillID = rs.getString(2);
            list.add(skillID);
        }
        return list;
    }

    private static List<String> wrapTree(ResultSet rs) throws SQLException {
        LinkedList<String> list = new LinkedList<String>();
        while (rs.next()) {
            String treeID = rs.getString(1);
            list.add(treeID);
        }
        return list;
    }

    private static List<DBSkillTreeAlloc> wrapAlloc(ResultSet rs) throws SQLException {
        LinkedList<DBSkillTreeAlloc> list = new LinkedList<DBSkillTreeAlloc>();
        while (rs.next()) {
            DBSkillTreeAlloc alloc = new DBSkillTreeAlloc();
            alloc.treeID = rs.getString(1);
            alloc.skillID = rs.getString(2);
            alloc.index = rs.getInt(3);
            list.add(alloc);
        }
        return list;
    }
}

