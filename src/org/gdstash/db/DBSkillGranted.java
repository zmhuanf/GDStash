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
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillGranted {
    public static final String TABLE_NAME = "GD_SKILL_GRANTED";
    public static final String FIELD_ID = "SKILL_ID";
    private static final int ROW_SKILL_ID = 1;
    private static final int ROW_GRANTED_SKILL_ID = 2;
    private String skillID;
    private String grantedID;
    private DBSkill dbGranted;

    private DBSkillGranted() {
    }

    public DBSkillGranted(String grantedID) {
        this.grantedID = grantedID;
    }

    public String getGrantedSkillID() {
        return this.grantedID;
    }

    public DBSkill getGrantedSkill() {
        return this.dbGranted;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GD_SKILL_GRANTED";
        String createTable = "CREATE TABLE GD_SKILL_GRANTED (SKILL_ID  VARCHAR(256) NOT NULL, GRANTED_ID        VARCHAR(256), PRIMARY KEY (SKILL_ID, GRANTED_ID))";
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

    public static void insert(Connection conn, String skillID, List<DBSkillGranted> skills) throws SQLException {
        String insert = "INSERT INTO GD_SKILL_GRANTED VALUES (?,?)";
        if (skills == null) {
            return;
        }
        if (skills.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillGranted skill : skills) {
                ps.setString(1, skillID);
                ps.setString(2, skill.grantedID);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
        }
    }

    public static List<DBSkillGranted> getBySkillID(String skillID) {
        List<DBSkillGranted> list = new LinkedList<DBSkillGranted>();
        String command = "SELECT * FROM GD_SKILL_GRANTED WHERE SKILL_ID = ? ORDER BY GRANTED_ID";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillID);
            try (ResultSet rs = ps.executeQuery();){
                list = DBSkillGranted.wrap(rs);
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

    private static List<DBSkillGranted> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkillGranted> list = new LinkedList<DBSkillGranted>();
        while (rs.next()) {
            DBSkillGranted skill = new DBSkillGranted();
            skill.skillID = rs.getString(1);
            skill.grantedID = rs.getString(2);
            if (skill.grantedID != null) {
                skill.dbGranted = DBSkill.get(skill.grantedID);
            }
            list.add(skill);
        }
        return list;
    }
}

