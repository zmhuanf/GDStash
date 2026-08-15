/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBEngineSkillMasterAlloc;
import org.gdstash.db.GDDBData;
import org.gdstash.file.ARZRecord;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBEngineSkillMaster {
    private static DBEngineSkillMaster singleton;
    private List<String> classTableIDs;

    public DBEngineSkillMaster() {
        this.classTableIDs = new LinkedList<String>();
    }

    public DBEngineSkillMaster(ARZRecord record) {
        this.classTableIDs = record.getSkillMasterList();
    }

    public List<String> getClassTableList() {
        return this.classTableIDs;
    }

    public static void createTables() throws SQLException {
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                DBEngineSkillMasterAlloc.createTable(conn);
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{"GDC_SKILL_MASTER"};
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
        singleton = null;
        DBEngineSkillMaster entry = DBEngineSkillMaster.get();
        if (entry != null && entry.classTableIDs != null && !entry.classTableIDs.isEmpty()) {
            return;
        }
        DBEngineSkillMaster skillMaster = new DBEngineSkillMaster(record);
        if (skillMaster.classTableIDs == null) {
            return;
        }
        if (skillMaster.classTableIDs.isEmpty()) {
            return;
        }
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                DBEngineSkillMasterAlloc.insert(conn, skillMaster);
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{record.getFileName(), "GDC_SKILL_MASTER"};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_INS_TABLE_BY_ID", args);
                GDMsgLogger.addLowError(msg);
                GDMsgLogger.addLowError(ex);
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBEngineSkillMaster get() {
        if (singleton != null) {
            return singleton;
        }
        singleton = new DBEngineSkillMaster();
        DBEngineSkillMaster.singleton.classTableIDs = DBEngineSkillMasterAlloc.get();
        return singleton;
    }

    public static void reset() {
        singleton = null;
    }
}

