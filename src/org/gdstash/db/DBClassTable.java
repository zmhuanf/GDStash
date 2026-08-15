/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.awt.image.BufferedImage;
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
import org.gdstash.db.DBBitmap;
import org.gdstash.db.DBClassTableButton;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARCDecompress;
import org.gdstash.file.ARZDecompress;
import org.gdstash.file.ARZRecord;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBClassTable {
    public static final String TABLE_NAME = "GDC_CLASSTABLE";
    private static final int ROW_CLASSTABLE_ID = 1;
    private static final int ROW_MASTERY_BAR_ID = 2;
    private static final int ROW_SKILL_PANE_ID = 3;
    private static final int ROW_MASTERY_BITMAP_ID = 4;
    private static final int ROW_MASTERY_ID = 5;
    private static final int ROW_TITLE_TAG = 6;
    private static final int ROW_TITLE_TEXT_MALE = 7;
    private static final int ROW_TITLE_TEXT_FEMALE = 8;
    private static ConcurrentHashMap<String, DBClassTable> hashBuffer = new ConcurrentHashMap();
    private static ConcurrentHashMap<String, String> hashID = new ConcurrentHashMap();
    private String classTableID;
    private String masteryBarID;
    private String skillPaneID;
    private String masteryBitmapID;
    private String masteryID;
    private String titleTag;
    private String titleMale;
    private String titleFemale;
    private DBBitmap dbMasteryBar;
    private DBBitmap dbSillPane;
    private DBBitmap dbMasteryBitmap;
    private List<DBClassTableButton> buttons = new LinkedList<DBClassTableButton>();

    public DBClassTable() {
    }

    public DBClassTable(ARZRecord record) {
        this();
        this.classTableID = record.getFileName();
        this.masteryBarID = record.getMasteryBarID();
        this.skillPaneID = record.getSkillPaneID();
        this.masteryBitmapID = record.getMasteryBitmapID();
        this.setTitleTag(record.getTitleTag());
        String id1 = null;
        String id2 = null;
        int i = 1;
        for (String s : record.getSkillButtonList()) {
            DBClassTableButton button = new DBClassTableButton(this.classTableID, s, i);
            this.buttons.add(button);
            if (i == 1) {
                id1 = s;
            }
            if (s.contains("classtraining")) {
                id2 = s;
            }
            this.masteryID = id2 != null ? id2 : id1;
            ++i;
        }
    }

    public BufferedImage getMasteryBar() {
        if (this.dbMasteryBar == null) {
            return null;
        }
        return this.dbMasteryBar.getImage();
    }

    public DBBitmap getMasteryBarDB() {
        return this.dbMasteryBar;
    }

    public BufferedImage getSkillPane() {
        if (this.dbSillPane == null) {
            return null;
        }
        return this.dbSillPane.getImage();
    }

    public DBBitmap getSkillPaneDB() {
        return this.dbSillPane;
    }

    public BufferedImage getMasteryBitmap() {
        if (this.dbMasteryBitmap == null) {
            return null;
        }
        return this.dbMasteryBitmap.getImage();
    }

    public DBBitmap getMasteryBitmapDB() {
        return this.dbMasteryBitmap;
    }

    public String getMasteryID() {
        return this.masteryID;
    }

    public List<DBClassTableButton> getButtonList() {
        return this.buttons;
    }

    public String getMasteryTitle(int genderCode) {
        String title = this.titleMale;
        if (genderCode == 1) {
            title = this.titleFemale;
        }
        return title;
    }

    private void setTitleTag(String titleTag) {
        this.titleTag = titleTag;
        if (titleTag == null) {
            this.titleMale = null;
            this.titleFemale = null;
        } else {
            this.titleMale = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_SKILLS, titleTag, false);
            if (this.titleMale != null) {
                String[] genders = ARZDecompress.getGenderTexts(this.titleMale);
                this.titleMale = genders[0];
                this.titleFemale = genders[1];
            }
        }
    }

    public static void clearBuffer() {
        hashBuffer.clear();
        hashID.clear();
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GDC_CLASSTABLE";
        String createTable = "CREATE TABLE GDC_CLASSTABLE (CLASSTABLE_ID      VARCHAR(256) NOT NULL, MASTERY_BAR_ID     VARCHAR(256), SKILLPANE_ID       VARCHAR(256), MASTERY_BITMAP_ID  VARCHAR(256), MASTERY_ID         VARCHAR(256), TITLE_TAG          VARCHAR(64), TITLE_MALE         VARCHAR(64), TITLE_FEMALE       VARCHAR(64), PRIMARY KEY (CLASSTABLE_ID))";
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
                DBClassTableButton.createTable(conn);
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
        DBClassTable entry = DBClassTable.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBClassTable ct = new DBClassTable(record);
        String insertItem = "INSERT INTO GDC_CLASSTABLE VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertItem);){
                ps.setString(1, ct.classTableID);
                ps.setString(2, ct.masteryBarID);
                ps.setString(3, ct.skillPaneID);
                ps.setString(4, ct.masteryBitmapID);
                ps.setString(5, ct.masteryID);
                ps.setString(6, ct.titleTag);
                ps.setString(7, ct.titleMale);
                ps.setString(8, ct.titleFemale);
                ps.executeUpdate();
                ps.close();
                DBClassTableButton.insertButtons(conn, ct.classTableID, ct.buttons);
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

    public static DBClassTable getByMasteryID(String masteryID) {
        String classTableID = hashID.get(masteryID);
        if (classTableID != null) {
            return DBClassTable.get(classTableID);
        }
        String command = "SELECT GDC_CLASSTABLE.CLASSTABLE_ID FROM GDC_CLASSTABLE, GDC_SKILL_MASTER WHERE GDC_CLASSTABLE.MASTERY_ID = ? AND GDC_CLASSTABLE.CLASSTABLE_ID = GDC_SKILL_MASTER.CLASSTABLE_ID";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, masteryID);
            try (ResultSet rs = ps.executeQuery();){
                if (rs.next()) {
                    classTableID = rs.getString(1);
                }
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{masteryID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        if (classTableID == null) {
            return null;
        }
        hashID.put(masteryID, classTableID);
        return DBClassTable.get(classTableID);
    }

    public static DBClassTable get(String classTableID) {
        DBClassTable ct = null;
        ct = hashBuffer.get(classTableID);
        if (ct == null) {
            ct = DBClassTable.getDB(classTableID);
        }
        return ct;
    }

    public static List<DBClassTable> getAll() {
        String command = "SELECT CLASSTABLE_ID FROM GDC_CLASSTABLE";
        LinkedList<DBClassTable> cTabs = new LinkedList<DBClassTable>();
        LinkedList<String> ctIDs = new LinkedList<String>();
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            try (ResultSet rs = ps.executeQuery();){
                while (rs.next()) {
                    String s = rs.getString(1);
                    ctIDs.add(s);
                }
            }
            conn.commit();
            for (String ctID : ctIDs) {
                DBClassTable ct = DBClassTable.get(ctID);
                cTabs.add(ct);
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{"-", TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return cTabs;
    }

    private static DBClassTable getDB(String classTableID) {
        DBClassTable ct = null;
        String command = "SELECT * FROM GDC_CLASSTABLE WHERE CLASSTABLE_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, classTableID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBClassTable> list = DBClassTable.wrap(rs);
                ct = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{classTableID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return ct;
    }

    private static List<DBClassTable> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBClassTable> list = new LinkedList<DBClassTable>();
        Object blob = null;
        while (rs.next()) {
            String utf8;
            ByteBuffer buffer;
            DBClassTable ct = new DBClassTable();
            ct.classTableID = rs.getString(1);
            DBClassTable buff = hashBuffer.get(ct.classTableID);
            if (buff != null) {
                list.add(buff);
                continue;
            }
            ct.masteryBarID = rs.getString(2);
            ct.skillPaneID = rs.getString(3);
            ct.masteryBitmapID = rs.getString(4);
            ct.masteryID = rs.getString(5);
            ct.titleTag = rs.getString(6);
            ct.titleMale = rs.getString(7);
            ct.titleFemale = rs.getString(8);
            ct.buttons = DBClassTableButton.getButtons(ct.classTableID);
            if (ct.masteryBarID != null) {
                ct.dbMasteryBar = DBBitmap.get(ct.masteryBarID);
            }
            if (ct.skillPaneID != null) {
                ct.dbSillPane = DBBitmap.get(ct.skillPaneID);
            }
            if (ct.masteryBitmapID != null) {
                ct.dbMasteryBitmap = DBBitmap.get(ct.masteryBitmapID);
            }
            if (ct.titleMale != null) {
                buffer = StandardCharsets.UTF_8.encode(ct.titleMale);
                ct.titleMale = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (ct.titleFemale != null) {
                buffer = StandardCharsets.UTF_8.encode(ct.titleFemale);
                ct.titleFemale = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            list.add(ct);
            hashBuffer.put(ct.classTableID, ct);
        }
        return list;
    }
}

