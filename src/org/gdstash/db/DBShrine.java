/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBShrine {
    public static final String TABLE_NAME = "GD_SHRINE";
    public static final String FIELD_ID = "SHRINE_ID";
    private static final int ROW_SHRINE_ID = 1;
    private static final int ROW_NAME = 2;
    private static final int ROW_NORMAL_DISABLED = 3;
    private static final int ROW_NORMAL_LOCKED = 4;
    private static final int ROW_EPIC_DISABLED = 5;
    private static final int ROW_EPIC_LOCKED = 6;
    private static final int ROW_LEGENDARY_DISABLED = 7;
    private static final int ROW_LEGENDARY_LOCKED = 8;
    private static ConcurrentHashMap<String, DBShrine> hashBuffer = new ConcurrentHashMap();
    private String shrineID;
    private String name;
    private boolean normalDisabled;
    private boolean normalLocked;
    private boolean epicDisabled;
    private boolean epicLocked;
    private boolean legendaryDisabled;
    private boolean legendaryLocked;

    public DBShrine() {
        this.shrineID = null;
        this.name = null;
        this.normalDisabled = false;
        this.normalLocked = false;
        this.epicDisabled = false;
        this.epicLocked = false;
        this.legendaryDisabled = false;
        this.legendaryLocked = false;
    }

    private DBShrine(ARZRecord record) {
        this.shrineID = record.getFileName();
        this.name = record.getShrineName();
        this.normalDisabled = record.getShrineNormalDisabled();
        this.normalLocked = record.getShrineNormalLocked();
        this.epicDisabled = record.getShrineEpicDisabled();
        this.epicLocked = record.getShrineEpicLocked();
        this.legendaryDisabled = record.getShrineLegendaryDisabled();
        this.legendaryLocked = record.getShrineLegendaryLocked();
    }

    public String getShrineID() {
        return this.shrineID;
    }

    public String getName() {
        return this.name;
    }

    public boolean isActive(int difficulty) {
        if (difficulty == 0) {
            return !this.normalDisabled;
        }
        if (difficulty == 1) {
            return !this.epicDisabled;
        }
        if (difficulty == 2) {
            return !this.legendaryDisabled;
        }
        return false;
    }

    public static boolean doesExist(String shrineID) {
        DBShrine shrine;
        String id = shrineID;
        if (!id.startsWith("records/interactive/")) {
            id = "records/interactive/" + id;
        }
        return (shrine = DBShrine.get(id)) != null;
    }

    public static boolean isActive(String shrineID, int difficulty) {
        DBShrine shrine;
        String id = shrineID;
        if (!id.startsWith("records/interactive/")) {
            id = "records/interactive/" + id;
        }
        if ((shrine = DBShrine.get(id)) == null) {
            return false;
        }
        return shrine.isActive(difficulty);
    }

    public static Info getShrineInfo(String shrineID, int difficulty) {
        DBShrine shrine;
        Info info = new Info();
        try {
            if (!GDDBUtil.tableExists(TABLE_NAME)) {
                return info;
            }
        }
        catch (SQLException ex) {
            return info;
        }
        String id = shrineID;
        if (!id.startsWith("records/")) {
            id = "records/interactive/" + id;
        }
        boolean bl = info.exists = (shrine = DBShrine.get(id)) != null;
        if (info.exists) {
            info.active = shrine.isActive(difficulty);
        }
        return info;
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_SHRINE";
        String createTable = "CREATE TABLE GD_SHRINE (SHRINE_ID VARCHAR(256) NOT NULL, NAME               VARCHAR(256), NORMAL_DISBALED    BOOLEAN, NORMAL_LOCKED      BOOLEAN, EPIC_DISBALED      BOOLEAN, EPIC_LOCKED        BOOLEAN, LEGENDARY_DISBALED BOOLEAN, LEGEBNDARY_LOCKED  BOOLEAN, PRIMARY KEY (SHRINE_ID))";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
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
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static void delete(String shrineID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_SHRINE WHERE SHRINE_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, shrineID);
                ps.executeUpdate();
                ps.close();
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{shrineID, TABLE_NAME};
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
        DBShrine entry = DBShrine.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBShrine shrine = new DBShrine(record);
        String insert = "INSERT INTO GD_SHRINE VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, shrine.shrineID);
                ps.setString(2, shrine.name);
                ps.setBoolean(3, shrine.normalDisabled);
                ps.setBoolean(4, shrine.normalLocked);
                ps.setBoolean(5, shrine.epicDisabled);
                ps.setBoolean(6, shrine.epicLocked);
                ps.setBoolean(7, shrine.legendaryDisabled);
                ps.setBoolean(8, shrine.legendaryLocked);
                ps.executeUpdate();
                ps.close();
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{record.getFileName(), TABLE_NAME};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args);
                GDMsgLogger.addError(msg);
                GDMsgLogger.addError(ex);
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBShrine get(String shrineID) {
        DBShrine shrine = null;
        shrine = hashBuffer.get(shrineID);
        if (shrine == null && (shrine = DBShrine.getDB(shrineID)) != null) {
            hashBuffer.put(shrine.shrineID, shrine);
        }
        return shrine;
    }

    private static DBShrine getDB(String shrineID) {
        DBShrine shrine = null;
        String command = "SELECT * FROM GD_SHRINE WHERE SHRINE_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, shrineID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBShrine> list = DBShrine.wrap(rs);
                shrine = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{shrineID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return shrine;
    }

    private static List<DBShrine> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBShrine> list = new LinkedList<DBShrine>();
        while (rs.next()) {
            DBShrine shrine = new DBShrine();
            shrine.shrineID = rs.getString(1);
            shrine.name = rs.getString(2);
            shrine.normalDisabled = rs.getBoolean(3);
            shrine.normalLocked = rs.getBoolean(4);
            shrine.epicDisabled = rs.getBoolean(5);
            shrine.epicLocked = rs.getBoolean(6);
            shrine.legendaryDisabled = rs.getBoolean(7);
            shrine.legendaryLocked = rs.getBoolean(8);
            if (shrine.name != null) {
                String utf8;
                ByteBuffer buffer = StandardCharsets.UTF_8.encode(shrine.name);
                shrine.name = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            list.add(shrine);
        }
        return list;
    }

    public static class Info {
        public boolean exists = false;
        public boolean active = false;
    }
}

