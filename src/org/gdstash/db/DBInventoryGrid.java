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

public class DBInventoryGrid {
    private static final String TABLE_NAME = "GDC_INVENTORY_GRID";
    private static final int ROW_RECORD_ID = 1;
    private static final int ROW_X_OFFSET = 2;
    private static final int ROW_X_SIZE = 3;
    private static final int ROW_Y_OFFSET = 4;
    private static final int ROW_Y_SIZE = 5;
    private static ConcurrentHashMap<String, DBInventoryGrid> hashBuffer = new ConcurrentHashMap();
    private String recordID = null;
    private int xOffset;
    private int xSize;
    private int yOffset;
    private int ySize;

    public DBInventoryGrid() {
    }

    public DBInventoryGrid(ARZRecord record) {
        this();
        this.recordID = record.getFileName();
        this.xOffset = record.getXOffset();
        this.xSize = record.getXSize();
        this.yOffset = record.getYOffset();
        this.ySize = record.getYSize();
    }

    public int getXOffset() {
        return this.xOffset;
    }

    public int getXSize() {
        return this.xSize;
    }

    public int getYOffset() {
        return this.yOffset;
    }

    public int getYSize() {
        return this.ySize;
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTable() throws SQLException {
        String dropTable = "DROP TABLE GDC_INVENTORY_GRID";
        String createTable = "CREATE TABLE GDC_INVENTORY_GRID (RECORD_ID        VARCHAR(256) NOT NULL, X_OFFSET         INTEGER, X_SIZE           INTEGER, Y_OFFSET         INTEGER, Y_SIZE           INTEGER, PRIMARY KEY (RECORD_ID))";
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
        DBInventoryGrid entry = DBInventoryGrid.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBInventoryGrid grid = new DBInventoryGrid(record);
        String insertBitmap = "INSERT INTO GDC_INVENTORY_GRID VALUES (?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertBitmap);){
                ps.setString(1, grid.recordID);
                ps.setInt(2, grid.xOffset);
                ps.setInt(3, grid.xSize);
                ps.setInt(4, grid.yOffset);
                ps.setInt(5, grid.ySize);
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

    public static DBInventoryGrid get(String recordID) {
        DBInventoryGrid grid = null;
        grid = hashBuffer.get(recordID);
        if (grid == null) {
            grid = DBInventoryGrid.getDB(recordID);
        }
        return grid;
    }

    private static DBInventoryGrid getDB(String recordID) {
        DBInventoryGrid grid = null;
        String command = "SELECT * FROM GDC_INVENTORY_GRID WHERE RECORD_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, recordID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBInventoryGrid> list = DBInventoryGrid.wrap(rs);
                grid = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{recordID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return grid;
    }

    private static List<DBInventoryGrid> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBInventoryGrid> list = new LinkedList<DBInventoryGrid>();
        Object blob = null;
        while (rs.next()) {
            DBInventoryGrid grid = new DBInventoryGrid();
            grid.recordID = rs.getString(1);
            DBInventoryGrid buff = hashBuffer.get(grid.recordID);
            if (buff != null) {
                list.add(buff);
                continue;
            }
            grid.xOffset = rs.getInt(2);
            grid.xSize = rs.getInt(3);
            grid.yOffset = rs.getInt(4);
            grid.ySize = rs.getInt(5);
            list.add(grid);
            hashBuffer.put(grid.recordID, grid);
        }
        return list;
    }
}

