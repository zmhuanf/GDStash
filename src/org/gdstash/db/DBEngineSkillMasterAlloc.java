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
import org.gdstash.db.DBEngineSkillMaster;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBEngineSkillMasterAlloc {
    public static final String TABLE_NAME = "GDC_SKILL_MASTER";
    private static final int ROW_CLASSTABLE_ID = 1;

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GDC_SKILL_MASTER";
        String createTable = "CREATE TABLE GDC_SKILL_MASTER (CLASSTABLE_ID  VARCHAR(256) NOT NULL, PRIMARY KEY (CLASSTABLE_ID))";
        try (Statement st = conn.createStatement();){
            if (GDDBUtil.tableExists(conn, TABLE_NAME)) {
                st.execute(dropTable);
            }
            st.execute(createTable);
            st.close();
            conn.commit();
        }
    }

    public static void insert(Connection conn, DBEngineSkillMaster dbSkillMaster) throws SQLException {
        if (dbSkillMaster.getClassTableList() == null) {
            return;
        }
        if (dbSkillMaster.getClassTableList().isEmpty()) {
            return;
        }
        String insert = "INSERT INTO GDC_SKILL_MASTER VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (String classTableID : dbSkillMaster.getClassTableList()) {
                ps.setString(1, classTableID);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
            conn.commit();
        }
    }

    public static List<String> get() {
        List<String> classTableIDs = null;
        String command = "SELECT * FROM GDC_SKILL_MASTER";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            classTableIDs = DBEngineSkillMasterAlloc.wrap(rs);
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return classTableIDs;
    }

    private static List<String> wrap(ResultSet rs) throws SQLException {
        LinkedList<String> list = new LinkedList<String>();
        while (rs.next()) {
            String classTableID = rs.getString(1);
            list.add(classTableID);
        }
        return list;
    }
}

