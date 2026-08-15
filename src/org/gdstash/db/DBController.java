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

public class DBController {
    public static final String TABLE_NAME = "GD_CONTROLLER";
    public static final String FIELD_ID = "CONTROLLER_ID";
    private static final int ROW_CONTROLLER_ID = 1;
    private static final int ROW_TRIGGER_CHANCE = 2;
    private static final int ROW_TRIGGER_TYPE = 3;
    public static final String TRIGGER_ENEMY_KILL = "OnKill";
    public static final String TRIGGER_ENEMY_HIT = "AttackEnemy";
    public static final String TRIGGER_ENEMY_CRIT = "AttackEnemyCrit";
    public static final String TRIGGER_SELF_HIT = "HitByEnemy";
    public static final String TRIGGER_SELF_CRIT = "HitByCrit";
    public static final String TRIGGER_SELF_HIT_RANGE = "HitByProjectile";
    public static final String TRIGGER_SELF_HIT_MELEE = "HitByMelee";
    public static final String TRIGGER_SELF_BLOCK = "Block";
    public static final String TRIGGER_SELF_LOW_HEALTH = "LowHealth";
    private static ConcurrentHashMap<String, DBController> hashBuffer = new ConcurrentHashMap();
    private String controllerID;
    private int triggerChance;
    private String triggerType;

    public DBController() {
        this.controllerID = null;
        this.triggerChance = 0;
        this.triggerType = null;
    }

    private DBController(ARZRecord record) {
        this.controllerID = record.getFileName();
        this.triggerChance = record.getTriggerChance();
        this.triggerType = record.getTriggerType();
    }

    public String getControllerID() {
        return this.controllerID;
    }

    public int getTriggerChance() {
        return this.triggerChance;
    }

    public String getTriggerType() {
        return this.triggerType;
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_CONTROLLER";
        String createTable = "CREATE TABLE GD_CONTROLLER (CONTROLLER_ID  VARCHAR(256) NOT NULL, TRIGGER_CHANCE    INTEGER    , TRIGGER_TYPE      VARCHAR(32), PRIMARY KEY (CONTROLLER_ID))";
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

    public static void delete(String controllerID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_CONTROLLER WHERE CONTROLLER_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, controllerID);
                ps.executeUpdate();
                ps.close();
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{controllerID, TABLE_NAME};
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
        DBController entry = DBController.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBController controller = new DBController(record);
        String insert = "INSERT INTO GD_CONTROLLER VALUES (?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, controller.controllerID);
                ps.setInt(2, controller.triggerChance);
                ps.setString(3, controller.triggerType);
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

    public static DBController get(String controllerID) {
        DBController controller = hashBuffer.get(controllerID);
        if (controller == null && (controller = DBController.getDB(controllerID)) != null) {
            hashBuffer.put(controller.controllerID, controller);
        }
        return controller;
    }

    private static DBController getDB(String controllerID) {
        DBController controller = null;
        String command = "SELECT * FROM GD_CONTROLLER WHERE CONTROLLER_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, controllerID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBController> list = DBController.wrap(rs);
                controller = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{controllerID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return controller;
    }

    private static List<DBController> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBController> list = new LinkedList<DBController>();
        while (rs.next()) {
            DBController controller = new DBController();
            controller.controllerID = rs.getString(1);
            controller.triggerChance = rs.getInt(2);
            controller.triggerType = rs.getString(3);
            list.add(controller);
        }
        return list;
    }

    public static String getTriggerDescription(String triggerType, int triggerChance) {
        if (triggerType == null) {
            return null;
        }
        if (triggerChance == 0) {
            return null;
        }
        String tag = null;
        if (triggerType.equals(TRIGGER_ENEMY_KILL)) {
            tag = "SKILL_TRIGGER_ENEMY_KILL";
        }
        if (triggerType.equals(TRIGGER_ENEMY_HIT)) {
            tag = "SKILL_TRIGGER_ENEMY_HIT";
        }
        if (triggerType.equals(TRIGGER_ENEMY_CRIT)) {
            tag = "SKILL_TRIGGER_ENEMY_CRIT";
        }
        if (triggerType.equals(TRIGGER_SELF_HIT)) {
            tag = "SKILL_TRIGGER_SELF_HIT";
        }
        if (triggerType.equals(TRIGGER_SELF_CRIT)) {
            tag = "SKILL_TRIGGER_SELF_CRIT";
        }
        if (triggerType.equals(TRIGGER_SELF_HIT_RANGE)) {
            tag = "SKILL_TRIGGER_SELF_HIT_RANGE";
        }
        if (triggerType.equals(TRIGGER_SELF_HIT_MELEE)) {
            tag = "SKILL_TRIGGER_SELF_HIT_MELEE";
        }
        if (triggerType.equals(TRIGGER_SELF_BLOCK)) {
            tag = "SKILL_TRIGGER_SELF_BLOCK";
        }
        if (triggerType.equals(TRIGGER_SELF_LOW_HEALTH)) {
            tag = "SKILL_TRIGGER_SELF_LOW_HEALTH";
        }
        if (tag == null) {
            return null;
        }
        String text = null;
        Object[] iArgs = new Object[]{triggerChance};
        text = GDMsgFormatter.format(GDMsgFormatter.rbGD, tag, iArgs);
        return text;
    }
}

