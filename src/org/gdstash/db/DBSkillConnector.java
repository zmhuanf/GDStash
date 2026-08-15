/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.DDSLoader;
import org.gdstash.file.GDParseException;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillConnector {
    public static final String TABLE_NAME = "GD_SKILL_CONNECTOR";
    public static final String FIELD_ID = "SKILL_ID";
    private static final int ROW_SKILL_ID = 1;
    private static final int ROW_INDEX = 2;
    private static final int ROW_CONNECTION_OFF_ID = 3;
    private static final int ROW_CONNECTION_OFF = 4;
    private static final int ROW_CONNECTION_ON_ID = 5;
    private static final int ROW_CONNECTION_ON = 6;
    private String skillID;
    private int index;
    private String connectionOffID;
    private String connectionOnID;
    private byte[] connectionOff;
    private byte[] connectionOn;
    private BufferedImage imageOff;
    private BufferedImage imageOn;

    public DBSkillConnector() {
    }

    public DBSkillConnector(int index, String connectionOffID, String connectionOnID) {
        this.index = index;
        this.connectionOffID = connectionOffID;
        this.connectionOnID = connectionOnID;
    }

    public int getIndex() {
        return this.index;
    }

    public String getConnectionOffID() {
        return this.connectionOffID;
    }

    public String getConnectionOnID() {
        return this.connectionOnID;
    }

    public BufferedImage getConnectionOff() {
        return this.imageOff;
    }

    public BufferedImage getConnectionOn() {
        return this.imageOn;
    }

    public void setConnectionOffID(String connectionOffID) {
        this.connectionOffID = connectionOffID;
    }

    public void setConnectionOnID(String connectionOnID) {
        this.connectionOnID = connectionOnID;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GD_SKILL_CONNECTOR";
        String createTable = "CREATE TABLE GD_SKILL_CONNECTOR (SKILL_ID  VARCHAR(256) NOT NULL, INDEX             INTEGER, CONNECTION_OFF_ID VARCHAR(256), CONNECTION_OFF    BLOB(128K), CONNECTION_ON_ID  VARCHAR(256), CONNECTION_ON     BLOB(128K), PRIMARY KEY (SKILL_ID, INDEX))";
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
        String deleteEntry = "DELETE FROM GD_SKILL_CONNECTOR WHERE SKILL_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
            ps.setString(1, skillID);
            ps.executeUpdate();
            ps.close();
        }
    }

    public static void insert(Connection conn, String skillID, List<DBSkillConnector> connections) throws SQLException {
        String insert = "INSERT INTO GD_SKILL_CONNECTOR VALUES (?,?,?,?,?,?)";
        if (connections == null) {
            return;
        }
        if (connections.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillConnector connection : connections) {
                ps.setString(1, skillID);
                ps.setInt(2, connection.index);
                ps.setString(3, connection.connectionOffID);
                if (connection.connectionOff == null) {
                    ps.setBlob(4, (Blob)null);
                } else {
                    ps.setBlob(4, new ByteArrayInputStream(connection.connectionOff));
                }
                ps.setString(5, connection.connectionOnID);
                if (connection.connectionOn == null) {
                    ps.setBlob(6, (Blob)null);
                } else {
                    ps.setBlob(6, new ByteArrayInputStream(connection.connectionOn));
                }
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
        }
    }

    public static List<DBSkillConnector> getBySkillID(String skillID) {
        if (skillID == null) {
            return null;
        }
        List<DBSkillConnector> list = new LinkedList<DBSkillConnector>();
        String command = "SELECT * FROM GD_SKILL_CONNECTOR WHERE SKILL_ID = ?ORDER BY INDEX";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillID);
            try (ResultSet rs = ps.executeQuery();){
                list = DBSkillConnector.wrap(rs);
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

    private static List<DBSkillConnector> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkillConnector> list = new LinkedList<DBSkillConnector>();
        Blob blob = null;
        while (rs.next()) {
            String msg;
            Object[] args;
            DBSkillConnector connection = new DBSkillConnector();
            connection.skillID = rs.getString(1);
            connection.index = rs.getInt(2);
            connection.connectionOffID = rs.getString(3);
            blob = rs.getBlob(4);
            connection.connectionOff = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
            if (connection.connectionOff != null) {
                try {
                    connection.imageOff = DDSLoader.getImage(connection.connectionOff);
                }
                catch (GDParseException ex) {
                    args = new Object[]{connection.skillID};
                    msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_BITMAP_DECODE_FAILED", args);
                    GDMsgLogger.addError(msg);
                    connection.imageOff = null;
                }
            }
            connection.connectionOnID = rs.getString(5);
            blob = rs.getBlob(6);
            connection.connectionOn = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
            if (connection.connectionOn != null) {
                try {
                    connection.imageOn = DDSLoader.getImage(connection.connectionOn);
                }
                catch (GDParseException ex) {
                    args = new Object[]{connection.skillID};
                    msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_BITMAP_DECODE_FAILED", args);
                    GDMsgLogger.addError(msg);
                    connection.imageOn = null;
                }
            }
            list.add(connection);
        }
        return list;
    }

    public static List<ImageInfo> getImageInfos(String id) {
        LinkedList<ImageInfo> list = new LinkedList<ImageInfo>();
        Blob blob = null;
        String command = "SELECT SKILL_ID, INDEX, CONNECTION_OFF_ID, CONNECTION_OFF, CONNECTION_ON_ID, CONNECTION_ON FROM GD_SKILL_CONNECTOR WHERE ((CONNECTION_OFF_ID LIKE '" + id + "%' AND CONNECTION_OFF IS NULL) OR (CONNECTION_ON_ID LIKE '" + id + "%' AND CONNECTION_ON IS NULL))";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            while (rs.next()) {
                ImageInfo info = new ImageInfo();
                info.skillID = rs.getString(1);
                info.index = rs.getInt(2);
                info.connectionOffID = rs.getString(3);
                blob = rs.getBlob(4);
                info.connectionOff = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
                info.connectionOnID = rs.getString(5);
                blob = rs.getBlob(6);
                info.connectionOn = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
                list.add(info);
            }
            conn.commit();
        }
        catch (Exception ex) {
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    public static void deleteNoImageSkills() {
        String command = "DELETE FROM GD_SKILL_CONNECTOR WHERE BITMAP_UP IS NULL";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.execute();
            conn.commit();
        }
        catch (Exception ex) {
            GDMsgLogger.addError(ex);
        }
    }

    public static void updateImageInfo(List<ImageInfo> list) {
        if (list == null) {
            return;
        }
        String command = "UPDATE GD_SKILL_CONNECTOR SET CONNECTION_OFF = ?, CONNECTION_ON = ? WHERE SKILL_ID = ? AND INDEX = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            for (ImageInfo info : list) {
                try {
                    PreparedStatement ps = conn.prepareStatement(command);
                    Throwable throwable = null;
                    try {
                        if (info.connectionOff == null && info.connectionOn == null) continue;
                        if (info.connectionOff == null) {
                            ps.setBlob(1, (Blob)null);
                        } else {
                            ps.setBlob(1, new ByteArrayInputStream(info.connectionOff));
                        }
                        if (info.connectionOn == null) {
                            ps.setBlob(2, (Blob)null);
                        } else {
                            ps.setBlob(2, new ByteArrayInputStream(info.connectionOn));
                        }
                        ps.setString(3, info.skillID);
                        ps.setInt(4, info.index);
                        ps.executeUpdate();
                        ps.close();
                        conn.commit();
                    }
                    catch (Throwable throwable2) {
                        throwable = throwable2;
                        throw throwable2;
                    }
                    finally {
                        if (ps == null) continue;
                        if (throwable != null) {
                            try {
                                ps.close();
                            }
                            catch (Throwable throwable3) {
                                throwable.addSuppressed(throwable3);
                            }
                            continue;
                        }
                        ps.close();
                    }
                }
                catch (SQLException ex) {
                    conn.rollback();
                    Object[] args = new Object[]{info.skillID};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_IN_ITEM_IMAGE_SIZE", args);
                    GDMsgLogger.addWarning(msg);
                    GDMsgLogger.addWarning(ex);
                }
            }
        }
        catch (SQLException ex) {
            GDMsgLogger.addError(ex);
        }
    }

    public static class ImageInfo {
        public String skillID;
        public int index;
        public String connectionOffID;
        public String connectionOnID;
        public byte[] connectionOff;
        public byte[] connectionOn;
    }
}

