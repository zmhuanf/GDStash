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
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillDependency {
    public static final String TABLE_NAME = "GD_SKILL_DEPEND";
    public static final String FIELD_ID = "SKILL_ID";
    private static final int ROW_SKILL_ID = 1;
    private static final int ROW_DEP_SKILL_ID = 2;
    private String skillID;
    private String depSkillID;

    public DBSkillDependency() {
    }

    public DBSkillDependency(String skillID, String depSkillID) {
        this.skillID = skillID;
        this.depSkillID = depSkillID;
    }

    public String getDependentSkillID() {
        return this.depSkillID;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GD_SKILL_DEPEND";
        String createTable = "CREATE TABLE GD_SKILL_DEPEND (SKILL_ID  VARCHAR(256) NOT NULL, DEP_SKILL_ID VARCHAR(256), PRIMARY KEY (SKILL_ID, DEP_SKILL_ID))";
        try (Statement st = conn.createStatement();){
            if (GDDBUtil.tableExists(conn, TABLE_NAME)) {
                st.execute(dropTable);
            }
            st.execute(createTable);
            st.close();
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_CREATE_TABLE", args);
            GDMsgLogger.addError(msg);
            throw ex;
        }
    }

    public static void delete(Connection conn, String skillID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_SKILL_DEPEND WHERE SKILL_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.setString(1, skillID);
            ps.executeUpdate();
            ps.close();
        }
    }

    public static void insert(Connection conn, String skillID, List<DBSkillDependency> dependencies) throws SQLException {
        String insert = "INSERT INTO GD_SKILL_DEPEND VALUES (?,?)";
        if (dependencies == null) {
            return;
        }
        if (dependencies.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillDependency dep : dependencies) {
                ps.setString(1, skillID);
                ps.setString(2, dep.depSkillID);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
        }
    }

    public static List<DBSkillDependency> getBySkillID(String skillID) {
        if (skillID == null) {
            return null;
        }
        List<DBSkillDependency> list = new LinkedList<DBSkillDependency>();
        String command = "SELECT * FROM GD_SKILL_DEPEND WHERE SKILL_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillID);
            try (ResultSet rs = ps.executeQuery();){
                list = DBSkillDependency.wrap(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{skillID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static List<DBSkillDependency> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkillDependency> list = new LinkedList<DBSkillDependency>();
        Object blob = null;
        while (rs.next()) {
            DBSkillDependency dep = new DBSkillDependency();
            dep.skillID = rs.getString(1);
            dep.depSkillID = rs.getString(2);
            list.add(dep);
        }
        return list;
    }
}

