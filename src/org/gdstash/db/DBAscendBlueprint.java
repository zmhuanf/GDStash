/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.gdstash.db.DBItem;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBAscendBlueprint {
    private static ConcurrentHashMap<String, DBAscendBlueprint> hashBuffer = new ConcurrentHashMap();
    private static final String TABLE_NAME = "GD_ASCEND_TABLE";
    private static final int ROW_ASCEND_BP_ID = 1;
    private static final int ROW_AFFIXSET_ID = 2;
    private static final int ROW_ITEM_CATEGORY = 3;
    private static final int ROW_TABLE_CATEGORY = 4;
    public static final int CATEGORY_ITEM_UNKNOWN = -1;
    public static final int CATEGORY_ITEM_ACCESSORY = 1;
    public static final int CATEGORY_ITEM_ARMOR = 2;
    public static final int CATEGORY_ITEM_OFFHAND = 3;
    public static final int CATEGORY_ITEM_MELEE_1H = 4;
    public static final int CATEGORY_ITEM_RANGED_1H = 5;
    public static final int CATEGORY_ITEM_SHIELD = 6;
    public static final int CATEGORY_ITEM_MELEE_2H = 7;
    public static final int CATEGORY_ITEM_RANGED_2H = 8;
    public static final int CATEGORY_TABLE_UNKNOWN = -1;
    public static final int CATEGORY_TABLE_AFFIX = 1;
    public static final int CATEGORY_TABLE_MASTERY = 2;
    private String blueprintID;
    List<DBAscendAffixSet> affixSets;

    public DBAscendBlueprint() {
        this.affixSets = new LinkedList<DBAscendAffixSet>();
    }

    private DBAscendBlueprint(ARZRecord record) {
        this.blueprintID = record.getFileName();
        this.affixSets = record.getAscendedBlueprintAffixSetList();
    }

    public String getAscendedBlueprintID() {
        return this.blueprintID;
    }

    public List<DBAscendAffixSet> getAffixSets() {
        return this.affixSets;
    }

    public List<DBAscendAffixSet> getAffixSets(int itemCategory, int tableCategory) {
        LinkedList<DBAscendAffixSet> list = new LinkedList<DBAscendAffixSet>();
        for (DBAscendAffixSet set : this.affixSets) {
            if (set.getItemCategory() != itemCategory || set.getTableCategory() != tableCategory) continue;
            list.add(set);
        }
        return list;
    }

    public List<DBAscendAffixSet> getAffixSets(DBItem item) {
        List<DBAscendAffixSet> affix = null;
        List<DBAscendAffixSet> mastery = null;
        List<DBAscendAffixSet> list = new LinkedList<DBAscendAffixSet>();
        if (item.isAccessory()) {
            affix = this.getAffixSets(1, 1);
            mastery = this.getAffixSets(1, 2);
        }
        if (item.isArmorNoBelt()) {
            affix = this.getAffixSets(2, 1);
            mastery = this.getAffixSets(2, 2);
        }
        if (item.isFocus()) {
            affix = this.getAffixSets(3, 1);
            mastery = this.getAffixSets(3, 2);
        }
        if (item.isShield()) {
            affix = this.getAffixSets(6, 1);
            mastery = this.getAffixSets(6, 2);
        }
        if (item.is1HMelee()) {
            affix = this.getAffixSets(4, 1);
            mastery = this.getAffixSets(4, 2);
        }
        if (item.is1HRanged()) {
            affix = this.getAffixSets(5, 1);
            mastery = this.getAffixSets(5, 2);
        }
        if (item.is2HMelee()) {
            affix = this.getAffixSets(7, 1);
            mastery = this.getAffixSets(7, 2);
        }
        if (item.is2HRanged()) {
            affix = this.getAffixSets(8, 1);
            mastery = this.getAffixSets(8, 2);
        }
        if (affix != null) {
            list = affix;
        }
        if (mastery != null) {
            list.addAll(mastery);
        }
        return list;
    }

    public static int getItemCategory(String s) {
        int category = -1;
        if (s.equals("accessoryTablesAffix") || s.equals("accessoryTablesMastery")) {
            category = 1;
        }
        if (s.equals("armorTablesAffix") || s.equals("armorTablesMastery")) {
            category = 2;
        }
        if (s.equals("offhandTablesAffix") || s.equals("offhandTablesMastery")) {
            category = 3;
        }
        if (s.equals("oneHandMeleeTablesAffix") || s.equals("oneHandMeleeTablesMastery")) {
            category = 4;
        }
        if (s.equals("oneHandRangedTablesAffix") || s.equals("oneHandRangedTablesMastery")) {
            category = 5;
        }
        if (s.equals("shieldTablesAffix") || s.equals("shieldTablesMastery")) {
            category = 6;
        }
        if (s.equals("twoHandMeleeTablesAffix") || s.equals("twoHandMeleeTablesMastery")) {
            category = 7;
        }
        if (s.equals("twoHandRangedTablesAffix") || s.equals("twoHandRangedTablesMastery")) {
            category = 8;
        }
        return category;
    }

    public static int getTableCategory(String s) {
        int category = -1;
        if (s.equals("accessoryTablesAffix") || s.equals("armorTablesAffix") || s.equals("offhandTablesAffix") || s.equals("oneHandMeleeTablesAffix") || s.equals("oneHandRangedTablesAffix") || s.equals("shieldTablesAffix") || s.equals("twoHandMeleeTablesAffix") || s.equals("twoHandRangedTablesAffix")) {
            category = 1;
        }
        if (s.equals("accessoryTablesMastery") || s.equals("armorTablesMastery") || s.equals("offhandTablesMastery") || s.equals("oneHandMeleeTablesMastery") || s.equals("oneHandRangedTablesMastery") || s.equals("shieldTablesMastery") || s.equals("twoHandMeleeTablesMastery") || s.equals("twoHandRangedTablesMastery")) {
            category = 2;
        }
        return category;
    }

    public static void createTable() throws SQLException {
        String dropTable = "DROP TABLE GD_ASCEND_TABLE";
        String createTable = "CREATE TABLE GD_ASCEND_TABLE (ASCEND_BP_ID     VARCHAR(256) NOT NULL, AFFIXSET_ID      VARCHAR(256) NOT NULL, ITEM_CATEGORY    INTEGER NOT NULL, TABLE_CATEGORY   INTEGER NOT NULL, PRIMARY KEY (ASCEND_BP_ID, AFFIXSET_ID, ITEM_CATEGORY, TABLE_CATEGORY))";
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
    public static void delete(String blueprintID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_ASCEND_TABLE WHERE ASCEND_BP_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, blueprintID);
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
        DBAscendBlueprint blueprint = new DBAscendBlueprint(record);
        List<DBAscendAffixSet> affixSets = blueprint.getAffixSets();
        if (affixSets == null) {
            return;
        }
        if (affixSets.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO GD_ASCEND_TABLE VALUES (?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            DBAscendAffixSet old = null;
            try (PreparedStatement ps = conn.prepareStatement(sql);){
                for (DBAscendAffixSet set : affixSets) {
                    try {
                        old = set;
                        ps.setString(1, blueprint.getAscendedBlueprintID());
                        ps.setString(2, set.getAffixSetID());
                        ps.setInt(3, set.getItemCategory());
                        ps.setInt(4, set.getTableCategory());
                        ps.executeUpdate();
                    }
                    catch (SQLIntegrityConstraintViolationException ex) {
                        if (ex.getSQLState().equals("23505")) {
                            Object[] args = new Object[]{blueprint.getAscendedBlueprintID()};
                            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_ASCENDED_BP_DUPLICATE", args);
                            GDMsgLogger.addWarning(msg);
                            GDMsgLogger.addWarning(ex);
                        }
                        throw ex;
                    }
                    ps.clearParameters();
                }
                ps.close();
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_IN_ASCENDED_BLUEPRINT"));
                GDMsgLogger.addError(ex);
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBAscendBlueprint get(String blueprintID) {
        DBAscendBlueprint blueprint = null;
        blueprint = hashBuffer.get(blueprintID);
        if (blueprint == null && (blueprint = DBAscendBlueprint.getDB(blueprintID)) != null) {
            hashBuffer.put(blueprint.blueprintID, blueprint);
        }
        return blueprint;
    }

    public static DBAscendBlueprint getDB(String blueprintID) {
        DBAscendBlueprint blueprint = null;
        String command = "SELECT * FROM GD_ASCEND_TABLE WHERE ASCEND_BP_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, blueprintID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBAscendAffixSet> list = DBAscendBlueprint.wrap(rs);
                blueprint = new DBAscendBlueprint();
                blueprint.blueprintID = blueprintID;
                blueprint.affixSets = list;
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{blueprintID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
            blueprint = null;
        }
        return blueprint;
    }

    private static List<DBAscendAffixSet> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBAscendAffixSet> list = new LinkedList<DBAscendAffixSet>();
        while (rs.next()) {
            DBAscendAffixSet set = new DBAscendAffixSet();
            set.blueprintID = rs.getString(1);
            set.affixSetID = rs.getString(2);
            set.itemCategory = rs.getInt(3);
            set.tableCategory = rs.getInt(4);
            list.add(set);
        }
        return list;
    }

    public static class DBAscendAffixSet {
        private String blueprintID;
        private String affixSetID;
        private int itemCategory;
        private int tableCategory;

        public DBAscendAffixSet() {
        }

        public DBAscendAffixSet(String bpID, String setID, int itemCat, int tableCat) {
            this.blueprintID = bpID;
            this.affixSetID = setID;
            this.itemCategory = itemCat;
            this.tableCategory = tableCat;
        }

        public String getBlueprintID() {
            return this.blueprintID;
        }

        public String getAffixSetID() {
            return this.affixSetID;
        }

        public int getItemCategory() {
            return this.itemCategory;
        }

        public int getTableCategory() {
            return this.tableCategory;
        }
    }
}

