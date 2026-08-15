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
import java.util.concurrent.ConcurrentHashMap;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBCaravanWindow {
    private static final String TABLE_NAME = "GDC_CARAVAN_WINDOW";
    private static final int ROW_RECORD_ID = 1;
    private static final int ROW_HEIGHT = 2;
    private static final int ROW_WIDTH = 3;
    private static final int ROW_X_POS = 4;
    private static final int ROW_Y_POS = 5;
    private static ConcurrentHashMap<String, DBCaravanWindow> hashBuffer = new ConcurrentHashMap();
    private String recordID = null;
    private int height;
    private int width;
    private int xPos;
    private int yPos;

    public DBCaravanWindow() {
    }

    public DBCaravanWindow(ARZRecord record) {
        this();
        this.recordID = record.getFileName();
        this.height = record.getYSize();
        this.width = record.getXSize();
        this.xPos = record.getXOffset();
        this.yPos = record.getYOffset();
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public int getXPos() {
        return this.xPos;
    }

    public int getYPos() {
        return this.yPos;
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTable() throws SQLException {
        String dropTable = "DROP TABLE GDC_CARAVAN_WINDOW";
        String createTable = "CREATE TABLE GDC_CARAVAN_WINDOW (RECORD_ID        VARCHAR(256) NOT NULL, HEIGHT           INTEGER, WIDTH            INTEGER, X_POS            INTEGER, Y_POS            INTEGER, PRIMARY KEY (RECORD_ID))";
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void insert(ARZRecord record) throws SQLException {
        DBCaravanWindow entry = DBCaravanWindow.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBCaravanWindow cw = new DBCaravanWindow(record);
        String insertBitmap = "INSERT INTO GDC_CARAVAN_WINDOW VALUES (?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertBitmap);){
                ps.setString(1, cw.recordID);
                ps.setInt(2, cw.height);
                ps.setInt(3, cw.width);
                ps.setInt(4, cw.xPos);
                ps.setInt(5, cw.yPos);
                ps.executeUpdate();
                ps.close();
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{record.getFileName(), TABLE_NAME};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args);
                GDMsgLogger.addLowError(msg);
                GDMsgLogger.addLowError(ex);
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBCaravanWindow get(String recordID) {
        DBCaravanWindow cw = null;
        cw = hashBuffer.get(recordID);
        if (cw == null) {
            cw = DBCaravanWindow.getDB(recordID);
        }
        return cw;
    }

    private static DBCaravanWindow getDB(String recordID) {
        DBCaravanWindow cw = null;
        String command = "SELECT * FROM GDC_CARAVAN_WINDOW WHERE RECORD_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, recordID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBCaravanWindow> list = DBCaravanWindow.wrap(rs);
                cw = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{recordID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return cw;
    }

    private static List<DBCaravanWindow> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBCaravanWindow> list = new LinkedList<DBCaravanWindow>();
        Object blob = null;
        while (rs.next()) {
            DBCaravanWindow cw = new DBCaravanWindow();
            cw.recordID = rs.getString(1);
            DBCaravanWindow buff = hashBuffer.get(cw.recordID);
            if (buff != null) {
                list.add(buff);
                continue;
            }
            cw.height = rs.getInt(2);
            cw.width = rs.getInt(3);
            cw.xPos = rs.getInt(4);
            cw.yPos = rs.getInt(5);
            list.add(cw);
            hashBuffer.put(cw.recordID, cw);
        }
        return list;
    }
}

