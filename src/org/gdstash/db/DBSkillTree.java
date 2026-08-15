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
import org.gdstash.db.DBEnginePlayer;
import org.gdstash.db.DBEnginePlayerMasteries;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillGranted;
import org.gdstash.db.DBSkillTreeAlloc;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillTree {
    public static final String TABLE_NAME = "GD_SKILLTREE";
    private static final int ROW_SKILLTREE_ID = 1;
    private static ConcurrentHashMap<String, DBSkillTree> hashBuffer = new ConcurrentHashMap();
    private String skillTreeID;
    private List<DBSkillTreeAlloc> skillIDs;

    public DBSkillTree() {
        this.skillTreeID = null;
        this.skillIDs = new LinkedList<DBSkillTreeAlloc>();
    }

    public DBSkillTree(String skillTreeID) {
        this();
        this.skillTreeID = skillTreeID;
    }

    private DBSkillTree(ARZRecord record) {
        this.skillTreeID = record.getFileName();
        this.skillIDs = record.getMasterySkillList();
    }

    public String getSkillTreeID() {
        return this.skillTreeID;
    }

    public List<String> getGrantedSkillIDList() {
        LinkedList<String> list = new LinkedList<String>();
        for (DBSkillTreeAlloc alloc : this.skillIDs) {
            DBSkill skill = DBSkill.get(alloc.getSkillID());
            if (skill == null) continue;
            List<DBSkillGranted> grantedSkills = skill.getGrantedSkillList();
            for (DBSkillGranted grantedSkill : grantedSkills) {
                String grantedSkillID = grantedSkill.getGrantedSkillID();
                if (list.contains(grantedSkillID)) continue;
                list.add(grantedSkillID);
            }
        }
        return list;
    }

    public boolean isGrantedSkill(String skillID) {
        List<String> grantedSkillIDs = this.getGrantedSkillIDList();
        if (grantedSkillIDs == null) {
            return false;
        }
        return grantedSkillIDs.contains(skillID);
    }

    public List<String> getOriginalSkillIDList() {
        LinkedList<String> list = new LinkedList<String>();
        List<String> allSkillIDs = this.getSkillIDList();
        List<String> grantedSkillIDs = this.getGrantedSkillIDList();
        for (String id : allSkillIDs) {
            if (grantedSkillIDs.contains(id)) continue;
            list.add(id);
        }
        return list;
    }

    public List<String> getSkillIDList() {
        LinkedList<String> list = new LinkedList<String>();
        for (DBSkillTreeAlloc alloc : this.skillIDs) {
            list.add(alloc.getSkillID());
        }
        return list;
    }

    public List<DBSkillTreeAlloc> getSkillAllocList() {
        return this.skillIDs;
    }

    public DBSkill getMasterySkill() {
        if (this.skillIDs == null) {
            return null;
        }
        for (DBSkillTreeAlloc alloc : this.skillIDs) {
            DBSkill skill = DBSkill.get(alloc.getSkillID());
            if (skill == null || !skill.isMastery()) continue;
            return skill;
        }
        return null;
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_SKILLTREE";
        String createTable = "CREATE TABLE GD_SKILLTREE (SKILLTREE_ID      VARCHAR(256) NOT NULL, PRIMARY KEY (SKILLTREE_ID))";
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
                DBSkillTreeAlloc.createTable(conn);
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

    public static void delete(String skillTreeID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_SKILLTREE WHERE SKILLTREE_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, skillTreeID);
                ps.executeUpdate();
                ps.close();
                DBSkillTreeAlloc.delete(conn, skillTreeID);
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{skillTreeID, TABLE_NAME};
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
        DBSkillTree entry = DBSkillTree.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBSkillTree skillTree = new DBSkillTree(record);
        if (skillTree.skillIDs == null) {
            return;
        }
        if (skillTree.skillIDs.isEmpty()) {
            return;
        }
        String insert = "INSERT INTO GD_SKILLTREE VALUES (?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, skillTree.skillTreeID);
                ps.executeUpdate();
                ps.close();
                conn.commit();
                DBSkillTreeAlloc.insert(conn, skillTree);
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

    public static List<DBSkillTree> getMasteryTrees() {
        LinkedList<DBSkillTree> list = new LinkedList<DBSkillTree>();
        List<DBEnginePlayerMasteries> masteries = DBEnginePlayerMasteries.get();
        if (masteries == null) {
            return list;
        }
        for (DBEnginePlayerMasteries mt : masteries) {
            DBSkillTree tree = DBSkillTree.get(mt.getSkillTreeID());
            if (tree == null) continue;
            list.add(tree);
        }
        return list;
    }

    public static DBSkillTree get(String skillTreeID) {
        DBSkillTree tree = null;
        tree = hashBuffer.get(skillTreeID);
        if (tree == null) {
            tree = DBSkillTree.getDB(skillTreeID);
        }
        return tree;
    }

    private static DBSkillTree getDB(String skillTreeID) {
        DBSkillTree skillTree = new DBSkillTree();
        String command = "SELECT * FROM GD_SKILLTREE WHERE SKILLTREE_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillTreeID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBSkillTree> list = DBSkillTree.wrap(rs);
                skillTree = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{skillTreeID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return skillTree;
    }

    public static DBSkillTree getBySkillID(String skillID) {
        DBEnginePlayer player = DBEnginePlayer.get();
        if (player == null) {
            return null;
        }
        List<DBEnginePlayerMasteries> masteries = player.getMasteryTreeList();
        List<DBSkillTreeAlloc> treeIDs = DBSkillTreeAlloc.getAllocBySkillID(skillID);
        if (masteries == null) {
            return null;
        }
        if (treeIDs == null) {
            return null;
        }
        if (treeIDs.isEmpty()) {
            return null;
        }
        String id = null;
        for (DBSkillTreeAlloc alloc : treeIDs) {
            if (!DBEnginePlayerMasteries.containsSkillTreeID(masteries, alloc.getTreeID())) continue;
            id = alloc.getTreeID();
            break;
        }
        if (id == null) {
            return null;
        }
        DBSkillTree skillTree = DBSkillTree.get(id);
        return skillTree;
    }

    private static List<DBSkillTree> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkillTree> list = new LinkedList<DBSkillTree>();
        while (rs.next()) {
            DBSkillTree skillTree = new DBSkillTree();
            skillTree.skillTreeID = rs.getString(1);
            DBSkillTree buff = hashBuffer.get(skillTree.skillTreeID);
            if (buff != null) {
                list.add(buff);
                continue;
            }
            skillTree.skillIDs = DBSkillTreeAlloc.getAllocByTreeID(skillTree.skillTreeID);
            list.add(skillTree);
            hashBuffer.put(skillTree.skillTreeID, skillTree);
        }
        return list;
    }
}

