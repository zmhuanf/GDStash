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
import org.gdstash.db.DBEnginePlayer;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBEnginePlayerMasteries {
    public static final String TABLE_NAME = "GDC_PLAYER_MASTERIES";
    private static final int ROW_SKILLTREE_ID = 1;
    private static final int ROW_SKILLTREE_INDEX = 2;
    private String skillTreeID;
    private int index;

    public DBEnginePlayerMasteries() {
    }

    public DBEnginePlayerMasteries(String skillTreeID, int index) {
        this.skillTreeID = skillTreeID;
        this.index = index;
    }

    public String getSkillTreeID() {
        return this.skillTreeID;
    }

    public int getIndex() {
        return this.index;
    }

    public static boolean containsSkillTreeID(List<DBEnginePlayerMasteries> list, String id) {
        boolean found = false;
        for (DBEnginePlayerMasteries mt : list) {
            if (mt.skillTreeID == null || !mt.skillTreeID.equals(id)) continue;
            found = true;
            break;
        }
        return found;
    }

    public static DBEnginePlayerMasteries retrieveID(List<DBEnginePlayerMasteries> list, String id) {
        DBEnginePlayerMasteries epm = null;
        for (DBEnginePlayerMasteries mt : list) {
            if (mt.skillTreeID == null || !mt.skillTreeID.equals(id)) continue;
            epm = mt;
            break;
        }
        return epm;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GDC_PLAYER_MASTERIES";
        String createTable = "CREATE TABLE GDC_PLAYER_MASTERIES (SKILLTREE_ID    VARCHAR(256) NOT NULL, SKILLTREE_INDEX INTEGER NOT NULL, PRIMARY KEY (SKILLTREE_ID))";
        try (Statement st = conn.createStatement();){
            if (GDDBUtil.tableExists(conn, TABLE_NAME)) {
                st.execute(dropTable);
            }
            st.execute(createTable);
            st.close();
            conn.commit();
        }
    }

    public static void delete(Connection conn) throws SQLException {
        String deleteEntry = "DELETE FROM GDC_PLAYER_MASTERIES";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.executeUpdate();
            ps.close();
        }
    }

    public static void insert(Connection conn, DBEnginePlayer dbPlayer) throws SQLException {
        if (dbPlayer.getMasteryTreeList() == null) {
            return;
        }
        if (dbPlayer.getMasteryTreeList().isEmpty()) {
            return;
        }
        String insert = "INSERT INTO GDC_PLAYER_MASTERIES VALUES (?,?)";
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBEnginePlayerMasteries mt : dbPlayer.getMasteryTreeList()) {
                ps.setString(1, mt.skillTreeID);
                ps.setInt(2, mt.index);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
            conn.commit();
        }
    }

    public static List<DBEnginePlayerMasteries> get() {
        List<DBEnginePlayerMasteries> list = null;
        String command = "SELECT * FROM GDC_PLAYER_MASTERIES";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBEnginePlayerMasteries.wrap(rs);
            conn.commit();
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static List<DBEnginePlayerMasteries> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBEnginePlayerMasteries> list = new LinkedList<DBEnginePlayerMasteries>();
        while (rs.next()) {
            DBEnginePlayerMasteries mt = new DBEnginePlayerMasteries();
            mt.skillTreeID = rs.getString(1);
            mt.index = rs.getInt(2);
            list.add(mt);
        }
        return list;
    }
}

