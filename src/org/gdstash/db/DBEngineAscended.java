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
import org.gdstash.db.DBAscendBlueprint;
import org.gdstash.db.DBItem;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBEngineAscended {
    private static final String TABLE_NAME = "GDC_ASCEND";
    private static final int ROW_ID = 1;
    private static final int ROW_RECIPE_COMMON = 2;
    private static final int ROW_RECIPE_RARE = 3;
    private static final int ROW_RECIPE_EPIC = 4;
    private static final int ROW_RECIPE_LEGENDARY = 5;
    private static DBEngineAscended singleton;
    private String recipeCommonID;
    private String recipeRareID;
    private String recipeEpicID;
    private String recipeLegendaryID;
    private DBAscendBlueprint dbBPCommon;
    private DBAscendBlueprint dbBPRare;
    private DBAscendBlueprint dbBPEpic;
    private DBAscendBlueprint dbBPLegendary;

    public DBEngineAscended() {
    }

    private DBEngineAscended(ARZRecord record) {
        this.recipeCommonID = record.getAscendedRecipeCommonID();
        this.recipeRareID = record.getAscendedRecipeRareID();
        this.recipeEpicID = record.getAscendedRecipeEpicID();
        this.recipeLegendaryID = record.getAscendedRecipeLegendaryID();
    }

    public String getAscendedRecipeCommonID() {
        return this.recipeCommonID;
    }

    public String getAscendedRecipeRareID() {
        return this.recipeRareID;
    }

    public String getAscendedRecipeEpicID() {
        return this.recipeEpicID;
    }

    public String getAscendedRecipeLegendaryID() {
        return this.recipeLegendaryID;
    }

    public DBAscendBlueprint getAscendedRecipeCommon() {
        return this.dbBPCommon;
    }

    public DBAscendBlueprint getAscendedRecipeRare() {
        return this.dbBPRare;
    }

    public DBAscendBlueprint getAscendedRecipeEpic() {
        return this.dbBPEpic;
    }

    public DBAscendBlueprint getAscendedRecipeLegendary() {
        return this.dbBPLegendary;
    }

    public List<DBAscendBlueprint.DBAscendAffixSet> getAffixSets(DBItem item) {
        List<DBAscendBlueprint.DBAscendAffixSet> list = new LinkedList<DBAscendBlueprint.DBAscendAffixSet>();
        if (item == null) {
            return list;
        }
        String rarity = item.getRarity();
        DBAscendBlueprint dbBP = this.dbBPCommon;
        if (rarity.equals("Rare")) {
            dbBP = this.dbBPRare;
        }
        if (rarity.equals("Epic")) {
            dbBP = this.dbBPEpic;
        }
        if (rarity.equals("Legendary")) {
            dbBP = this.dbBPLegendary;
        }
        if (dbBP == null) {
            return list;
        }
        list = dbBP.getAffixSets(item);
        return list;
    }

    public static void createTable() throws SQLException {
        String dropTable = "DROP TABLE GDC_ASCEND";
        String createTable = "CREATE TABLE GDC_ASCEND (ID               VARCHAR(8) NOT NULL, RECIPE_COMMON    VARCHAR(256), RECIPE_RARE      VARCHAR(256), RECIPE_EPIC      VARCHAR(256), RECIPE_LEGENDARY VARCHAR(256), PRIMARY KEY (ID))";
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
    public static void delete() throws SQLException {
        String deleteEntry = "DELETE FROM GDC_ASCEND WHERE ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, "DEFAULT");
                ps.executeUpdate();
                ps.close();
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
        catch (SQLException sQLException) {
            // empty catch block
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void insert(ARZRecord record) throws SQLException {
        DBEngineAscended ascended = new DBEngineAscended(record);
        singleton = null;
        String sql = "INSERT INTO GDC_ASCEND VALUES (?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql);){
                ps.setString(1, "DEFAULT");
                ps.setString(2, ascended.getAscendedRecipeCommonID());
                ps.setString(3, ascended.getAscendedRecipeRareID());
                ps.setString(4, ascended.getAscendedRecipeEpicID());
                ps.setString(5, ascended.getAscendedRecipeLegendaryID());
                ps.executeUpdate();
                ps.close();
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_IN_ASCENDED_CONFIG"));
                GDMsgLogger.addError(ex);
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBEngineAscended get() {
        if (singleton != null) {
            return singleton;
        }
        singleton = new DBEngineAscended();
        String command = "SELECT * FROM GDC_ASCEND WHERE ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, "DEFAULT");
            try (ResultSet rs = ps.executeQuery();){
                List<DBEngineAscended> list = DBEngineAscended.wrap(rs);
                singleton = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_READ_CONFIG_ASCENDED"));
            GDMsgLogger.addError(ex);
            singleton = null;
        }
        return singleton;
    }

    private static List<DBEngineAscended> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBEngineAscended> list = new LinkedList<DBEngineAscended>();
        while (rs.next()) {
            DBEngineAscended ascended = new DBEngineAscended();
            ascended.recipeCommonID = rs.getString(2);
            ascended.recipeRareID = rs.getString(3);
            ascended.recipeEpicID = rs.getString(4);
            ascended.recipeLegendaryID = rs.getString(5);
            if (ascended.recipeCommonID != null) {
                ascended.dbBPCommon = DBAscendBlueprint.get(ascended.recipeCommonID);
            }
            if (ascended.recipeRareID != null) {
                ascended.dbBPRare = DBAscendBlueprint.get(ascended.recipeRareID);
            }
            if (ascended.recipeEpicID != null) {
                ascended.dbBPEpic = DBAscendBlueprint.get(ascended.recipeEpicID);
            }
            if (ascended.recipeLegendaryID != null) {
                ascended.dbBPLegendary = DBAscendBlueprint.get(ascended.recipeLegendaryID);
            }
            list.add(ascended);
        }
        return list;
    }

    public static void reset() {
        singleton = null;
    }
}

