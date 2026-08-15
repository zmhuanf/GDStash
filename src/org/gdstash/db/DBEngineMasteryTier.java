/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBEngineMasteryTier {
    private static final String TABLE_NAME = "GDC_MASTERY_TIER";
    private static final int ROW_ID = 1;
    private static final int ROW_INDEX = 2;
    private static final int ROW_MASTERY_LEVEL = 3;
    private String id;
    private int index;
    private int masteryLevel;

    public DBEngineMasteryTier() {
    }

    public DBEngineMasteryTier(int index, int masteryLevel) {
        this.id = "DEFAULT";
        this.index = index;
        this.masteryLevel = masteryLevel;
    }

    public int getMasteryTier() {
        return this.index + 1;
    }

    public int getMasteryLevel() {
        return this.masteryLevel;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GDC_MASTERY_TIER";
        String createTable = "CREATE TABLE GDC_MASTERY_TIER (ID            VARCHAR(8) NOT NULL, INDEX         INTEGER, MASTERY_LEVEL INTEGER, PRIMARY KEY (ID, INDEX))";
        try (Statement st = conn.createStatement();){
            if (GDDBUtil.tableExists(conn, TABLE_NAME)) {
                st.execute(dropTable);
            }
            st.execute(createTable);
            st.close();
            conn.commit();
        }
        catch (SQLException ex) {
            conn.rollback();
            Object[] args = new Object[]{TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_CREATE_TABLE", args);
            GDMsgLogger.addError(msg);
            throw ex;
        }
    }

    public static void delete(Connection conn) throws SQLException {
        String deleteEntry = "DELETE FROM GDC_MASTERY_TIER";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.executeUpdate();
            ps.close();
        }
        catch (SQLException ex) {
            conn.rollback();
        }
    }

    public static void insert(Connection conn, ARZRecord record, DBEngineMasteryTier masteryTier) throws SQLException {
        String insert = "INSERT INTO GDC_MASTERY_TIER VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            ps.setString(1, "DEFAULT");
            ps.setInt(2, masteryTier.index);
            ps.setInt(3, masteryTier.masteryLevel);
            ps.executeUpdate();
            ps.clearParameters();
            ps.close();
            conn.commit();
        }
    }

    public static List<DBEngineMasteryTier> get() {
        List<DBEngineMasteryTier> list = null;
        String command = "SELECT * FROM GDC_MASTERY_TIER ORDER BY INDEX";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBEngineMasteryTier.wrap(rs);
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

    private static List<DBEngineMasteryTier> wrap(ResultSet rs) throws SQLException {
        ArrayList<DBEngineMasteryTier> list = new ArrayList<DBEngineMasteryTier>(8);
        while (rs.next()) {
            DBEngineMasteryTier mt = new DBEngineMasteryTier();
            mt.id = rs.getString(1);
            mt.index = rs.getInt(2);
            mt.masteryLevel = rs.getInt(3);
            list.add(mt);
        }
        return list;
    }
}

