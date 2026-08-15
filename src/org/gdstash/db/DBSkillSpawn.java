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
import org.gdstash.db.DBPet;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBSkillSpawn {
    public static final String TABLE_NAME = "GD_SKILL_SPAWN";
    public static final String FIELD_ID = "SKILL_ID";
    private static final int ROW_SKILL_ID = 1;
    private static final int ROW_INDEX = 2;
    private static final int ROW_PET_ID = 3;
    private String skillID;
    private int index;
    private String petID;
    private DBPet dbPet;

    private DBSkillSpawn() {
    }

    public DBSkillSpawn(int index, String petID) {
        this.index = index;
        this.petID = petID;
    }

    public String getPetID() {
        return this.petID;
    }

    public DBPet getPet() {
        return this.dbPet;
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GD_SKILL_SPAWN";
        String createTable = "CREATE TABLE GD_SKILL_SPAWN (SKILL_ID  VARCHAR(256) NOT NULL, INDEX             INTEGER, PET_ID            VARCHAR(256), PRIMARY KEY (SKILL_ID, INDEX))";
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

    public static void insert(Connection conn, String skillID, List<DBSkillSpawn> spawns) throws SQLException {
        String insert = "INSERT INTO GD_SKILL_SPAWN VALUES (?,?,?)";
        if (spawns == null) {
            return;
        }
        if (spawns.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBSkillSpawn pet : spawns) {
                ps.setString(1, skillID);
                ps.setInt(2, pet.index);
                ps.setString(3, pet.petID);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
        }
    }

    public static List<DBSkillSpawn> getBySkillID(String skillID) {
        List<DBSkillSpawn> list = new LinkedList<DBSkillSpawn>();
        String command = "SELECT * FROM GD_SKILL_SPAWN WHERE SKILL_ID = ? ORDER BY INDEX";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, skillID);
            try (ResultSet rs = ps.executeQuery();){
                list = DBSkillSpawn.wrap(rs);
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

    private static List<DBSkillSpawn> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBSkillSpawn> list = new LinkedList<DBSkillSpawn>();
        while (rs.next()) {
            DBSkillSpawn pet = new DBSkillSpawn();
            pet.skillID = rs.getString(1);
            pet.index = rs.getInt(2);
            pet.petID = rs.getString(3);
            if (pet.petID != null) {
                pet.dbPet = DBPet.get(pet.petID);
            }
            list.add(pet);
        }
        return list;
    }
}

