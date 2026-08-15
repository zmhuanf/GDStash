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
import java.util.concurrent.ConcurrentHashMap;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.file.DDSLoader;
import org.gdstash.file.GDParseException;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBBitmap {
    public static final String TABLE_NAME = "GDC_BITMAP";
    private static final int ROW_RECORD_ID = 1;
    private static final int ROW_BITMAP_ID = 2;
    private static final int ROW_BITMAP = 3;
    private static final int ROW_POS_X = 4;
    private static final int ROW_POS_Y = 5;
    private static ConcurrentHashMap<String, DBBitmap> hashBuffer = new ConcurrentHashMap();
    private String recordID = null;
    private String bitmapID = null;
    private byte[] bitmap = null;
    private int posX = 0;
    private int posY = 0;
    private BufferedImage image = null;

    public DBBitmap() {
    }

    public DBBitmap(ARZRecord record) {
        this();
        this.recordID = record.getFileName();
        this.bitmapID = record.getBitmapID();
        this.posX = record.getPosX();
        this.posY = record.getPosY();
    }

    public BufferedImage getImage() {
        return this.image;
    }

    public int getPosX() {
        return this.posX;
    }

    public int getPosY() {
        return this.posY;
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTable() throws SQLException {
        String dropTable = "DROP TABLE GDC_BITMAP";
        String createTable = "CREATE TABLE GDC_BITMAP (RECORD_ID        VARCHAR(256) NOT NULL, BITMAP_ID        VARCHAR(256), BITMAP           BLOB(32M), POS_X            INTEGER, POS_Y            INTEGER, PRIMARY KEY (RECORD_ID))";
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
        DBBitmap entry = DBBitmap.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBBitmap bitmap = new DBBitmap(record);
        String insertBitmap = "INSERT INTO GDC_BITMAP VALUES (?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertBitmap);){
                ps.setString(1, bitmap.recordID);
                ps.setString(2, bitmap.bitmapID);
                if (bitmap.bitmap == null) {
                    ps.setBlob(3, (Blob)null);
                } else {
                    ps.setBlob(3, new ByteArrayInputStream(bitmap.bitmap));
                }
                ps.setInt(4, bitmap.posX);
                ps.setInt(5, bitmap.posY);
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

    public static DBBitmap get(String recordID) {
        DBBitmap bitmap = null;
        bitmap = hashBuffer.get(recordID);
        if (bitmap == null) {
            bitmap = DBBitmap.getDB(recordID);
        }
        return bitmap;
    }

    private static DBBitmap getDB(String recordID) {
        DBBitmap bitmap = null;
        String command = "SELECT * FROM GDC_BITMAP WHERE RECORD_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, recordID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBBitmap> list = DBBitmap.wrap(rs);
                bitmap = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{recordID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return bitmap;
    }

    private static List<DBBitmap> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBBitmap> list = new LinkedList<DBBitmap>();
        Blob blob = null;
        while (rs.next()) {
            DBBitmap bitmap = new DBBitmap();
            bitmap.recordID = rs.getString(1);
            DBBitmap buff = hashBuffer.get(bitmap.recordID);
            if (buff != null) {
                list.add(buff);
                continue;
            }
            bitmap.bitmapID = rs.getString(2);
            blob = rs.getBlob(3);
            bitmap.bitmap = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
            if (bitmap.bitmap != null) {
                try {
                    bitmap.image = DDSLoader.getImage(bitmap.bitmap);
                }
                catch (GDParseException ex) {
                    Object[] args = new Object[]{bitmap.recordID};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_BITMAP_DECODE_FAILED", args);
                    GDMsgLogger.addError(msg);
                    bitmap.image = null;
                }
            }
            bitmap.posX = rs.getInt(4);
            bitmap.posY = rs.getInt(5);
            list.add(bitmap);
            hashBuffer.put(bitmap.recordID, bitmap);
        }
        return list;
    }

    public static List<ImageInfo> getImageInfos(String id) {
        LinkedList<ImageInfo> list = new LinkedList<ImageInfo>();
        Blob blob = null;
        String command = "SELECT RECORD_ID, BITMAP_ID, BITMAP FROM GDC_BITMAP WHERE (BITMAP_ID LIKE '" + id + "%' AND BITMAP IS NULL)";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            while (rs.next()) {
                ImageInfo info = new ImageInfo();
                info.recordID = rs.getString(1);
                info.bitmapID = rs.getString(2);
                blob = rs.getBlob(3);
                info.bitmap = (byte[])(blob == null ? null : blob.getBytes(1L, (int)blob.length()));
                list.add(info);
            }
            conn.commit();
        }
        catch (Exception ex) {
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    public static void deleteNoImageBitmaps() {
        String command = "DELETE FROM GDC_BITMAP WHERE BITMAP IS NULL";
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
        String command = "UPDATE GDC_BITMAP SET BITMAP = ? WHERE RECORD_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            for (ImageInfo info : list) {
                try {
                    PreparedStatement ps = conn.prepareStatement(command);
                    Throwable throwable = null;
                    try {
                        if (info.bitmap == null) continue;
                        ps.setBlob(1, new ByteArrayInputStream(info.bitmap));
                        ps.setString(2, info.recordID);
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
                    Object[] args = new Object[]{info.recordID};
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
        public String recordID;
        public String bitmapID;
        public byte[] bitmap;
    }
}

