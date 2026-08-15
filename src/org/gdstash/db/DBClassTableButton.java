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
import org.gdstash.db.DBSkillButton;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBClassTableButton {
    private static final String TABLE_NAME = "GDC_CLASSTABLE_BUTTON";
    private static final int ROW_CLASSTABLE_ID = 1;
    private static final int ROW_BUTTON_ID = 2;
    private static final int ROW_INDEX = 3;
    private String classTableID;
    private String buttonID;
    private int index;
    private DBSkillButton dbButton;
    private DBSkill dbSkill;

    public DBClassTableButton() {
        this.classTableID = null;
        this.buttonID = null;
        this.index = -1;
    }

    public DBClassTableButton(String classTableID, String buttonID, int index) {
        this.classTableID = classTableID;
        this.buttonID = buttonID;
        this.index = index;
    }

    public String getButtonID() {
        return this.buttonID;
    }

    public int getIndex() {
        return this.index;
    }

    public DBSkillButton getButton() {
        return this.dbButton;
    }

    public DBSkill getSkill() {
        return this.dbSkill;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GDC_CLASSTABLE_BUTTON";
        String createTable = "CREATE TABLE GDC_CLASSTABLE_BUTTON (CLASSTABLE_ID      VARCHAR(256) NOT NULL, BUTTON_ID          VARCHAR(256), INDEX              INTEGER, PRIMARY KEY (CLASSTABLE_ID, BUTTON_ID))";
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

    public static void insertButtons(Connection conn, String id, List<DBClassTableButton> buttons) throws SQLException {
        String insert = "INSERT INTO GDC_CLASSTABLE_BUTTON VALUES (?,?,?)";
        if (buttons == null) {
            return;
        }
        if (buttons.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBClassTableButton button : buttons) {
                ps.setString(1, id);
                ps.setString(2, button.buttonID);
                ps.setInt(3, button.index);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
        }
    }

    public static List<DBClassTableButton> getButtons(String id) throws SQLException {
        List<DBClassTableButton> list = new LinkedList<DBClassTableButton>();
        String command = "SELECT * FROM GDC_CLASSTABLE_BUTTON WHERE CLASSTABLE_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery();){
                list = DBClassTableButton.wrap(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{id, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static List<DBClassTableButton> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBClassTableButton> list = new LinkedList<DBClassTableButton>();
        while (rs.next()) {
            DBClassTableButton ctb = new DBClassTableButton();
            ctb.classTableID = rs.getString(1);
            ctb.buttonID = rs.getString(2);
            ctb.index = rs.getInt(3);
            if (ctb.buttonID != null) {
                ctb.dbButton = DBSkillButton.getByButtonID(ctb.buttonID);
                if (ctb.dbButton != null) {
                    ctb.dbSkill = DBSkill.get(ctb.dbButton.getSkillID());
                }
            }
            list.add(ctb);
        }
        return list;
    }
}

