/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBItem;
import org.gdstash.db.DBItemSetAlloc;
import org.gdstash.db.DBSkillBonus;
import org.gdstash.db.DBSkillModifier;
import org.gdstash.db.DBStat;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARCDecompress;
import org.gdstash.file.ARZRecord;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDColor;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBItemSet {
    private static final String TABLE_NAME = "GD_ITEMSET";
    private static final int ROW_ITEMSET_ID = 1;
    private static final int ROW_NAME = 2;
    private static final int ROW_DESCRIPTION = 3;
    private static final int ROW_SKILL_MOD_LEVEL = 4;
    private String itemSetID;
    private String name;
    private String description;
    private int skillModifierLevel;
    private List<String> itemIDs = new LinkedList<String>();
    private String rarity;
    private int reqLevel;
    private List<DBStat> stats = new LinkedList<DBStat>();
    private List<DBSkillBonus> bonuses = new LinkedList<DBSkillBonus>();
    private List<DBSkillModifier> skillModifiers = new LinkedList<DBSkillModifier>();

    public DBItemSet() {
    }

    public DBItemSet(String name) {
        this();
        this.name = name;
    }

    public DBItemSet(ARZRecord record) {
        this();
        this.itemSetID = record.getFileName();
        this.setName(record.getItemSetNameTag());
        this.setDescription(record.getItemSetDescriptionTag());
        this.itemIDs = record.getItemSetItemIDList();
        this.skillModifierLevel = record.getItemSetSkillModifierLevel();
        this.rarity = record.getRarity();
        this.reqLevel = record.getRequiredLevel();
        this.stats = record.getDBStatList();
        this.bonuses = record.dbSkillBonuses;
        this.skillModifiers = record.getSkillModifierList();
    }

    public String getItemSetID() {
        return this.itemSetID;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public List<String> getItemIDList() {
        return this.itemIDs;
    }

    public List<DBSkillModifier> getSkillModifiers(int level) {
        if (level == this.skillModifierLevel) {
            return this.skillModifiers;
        }
        return null;
    }

    private void setName(String name) {
        this.name = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_ITEMS, name, false);
    }

    private void setDescription(String description) {
        this.description = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_ITEMS, description, true);
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_ITEMSET";
        String createTable = "CREATE TABLE GD_ITEMSET (ITEMSET_ID      VARCHAR(256) NOT NULL, NAME            VARCHAR(256), DESCRIPTION     VARCHAR(1024), SKILL_MOD_LEVEL INT, PRIMARY KEY (ITEMSET_ID))";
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
                DBItemSetAlloc.createTable(conn);
                DBStat.createItemSetTable(conn);
                DBSkillBonus.createItemSetTable(conn);
                DBSkillModifier.createItemSetTable(conn);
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

    public static void delete(String itemSetID) throws SQLException {
        String deleteEntry = "DELETE FROM GD_ITEMSET WHERE ITEMSET_ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, itemSetID);
                ps.executeUpdate();
                ps.close();
                DBItemSetAlloc.delete(conn, itemSetID);
                DBStat.deleteItemSet(conn, itemSetID);
                DBSkillBonus.deleteItemSet(conn, itemSetID);
                DBSkillModifier.deleteItemSet(conn, itemSetID);
                conn.commit();
            }
            catch (SQLException ex) {
                conn.rollback();
                Object[] args = new Object[]{itemSetID, TABLE_NAME};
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
        DBItemSet entry = DBItemSet.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBItemSet itemSet = new DBItemSet(record);
        if (itemSet.itemIDs == null) {
            return;
        }
        if (itemSet.itemIDs.isEmpty()) {
            return;
        }
        String insert = "INSERT INTO GD_ITEMSET VALUES (?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, itemSet.itemSetID);
                ps.setString(2, itemSet.name);
                ps.setString(3, itemSet.description);
                ps.setInt(4, itemSet.skillModifierLevel);
                ps.executeUpdate();
                ps.close();
                DBItemSetAlloc.insert(conn, itemSet);
                DBStat.insertItemSet(conn, itemSet.itemSetID, itemSet.stats);
                DBSkillBonus.insertItemSet(conn, itemSet.itemSetID, itemSet.bonuses);
                DBSkillModifier.insertItemSet(conn, itemSet.itemSetID, itemSet.skillModifiers);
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

    public static DBItemSet get(String itemSetID) {
        DBItemSet set = new DBItemSet();
        String command = "SELECT * FROM GD_ITEMSET WHERE ITEMSET_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, itemSetID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBItemSet> list = DBItemSet.wrap(rs);
                set = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{itemSetID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return set;
    }

    public static List<DBItemSet> getAll() {
        List<DBItemSet> list = null;
        String command = "SELECT * FROM GD_ITEMSET ORDER BY NAME";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);
             ResultSet rs = ps.executeQuery();){
            list = DBItemSet.wrap(rs);
            conn.commit();
        }
        catch (SQLException ex) {
            GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_READ_ITEMSET_ALL"));
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static List<DBItemSet> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBItemSet> list = new LinkedList<DBItemSet>();
        while (rs.next()) {
            String utf8;
            ByteBuffer buffer;
            DBItemSet set = new DBItemSet();
            set.itemSetID = rs.getString(1);
            set.name = rs.getString(2);
            set.description = rs.getString(3);
            set.skillModifierLevel = rs.getInt(4);
            set.itemIDs = DBItemSetAlloc.getByItemSetID(set.itemSetID);
            set.stats = DBStat.getItemSet(set.itemSetID);
            set.bonuses = DBSkillBonus.getItemSet(set.itemSetID);
            set.skillModifiers = DBSkillModifier.getItemSet(set.itemSetID);
            String rarity = null;
            boolean matchRarity = true;
            int reqLevel = 0;
            boolean matchLevel = true;
            if (set.itemIDs != null) {
                List<DBItem.SetInfo> infos = DBItem.getSetInfoByItemIDs(set.itemIDs);
                for (DBItem.SetInfo info : infos) {
                    if (info == null) continue;
                    if (rarity == null) {
                        rarity = info.rarity;
                    } else {
                        boolean bl = matchRarity = matchRarity && rarity.equals(info.rarity);
                    }
                    if (reqLevel == 0) {
                        reqLevel = info.level;
                        continue;
                    }
                    matchLevel = reqLevel == info.level;
                }
                if (matchRarity) {
                    set.rarity = rarity;
                }
                if (matchLevel) {
                    set.reqLevel = reqLevel;
                }
            }
            if (set.name != null) {
                buffer = StandardCharsets.UTF_8.encode(set.name);
                set.name = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            if (set.description != null) {
                buffer = StandardCharsets.UTF_8.encode(set.description);
                set.description = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            list.add(set);
        }
        return list;
    }

    public ArrayList<List<DBStat>> getBonusesPerLevel() {
        if (this.itemIDs == null) {
            return null;
        }
        if (this.itemIDs.size() == 0) {
            return null;
        }
        ArrayList<List<DBStat>> arrStat = new ArrayList<List<DBStat>>(this.itemIDs.size());
        for (int i = 0; i < this.itemIDs.size(); ++i) {
            arrStat.add(DBStat.getStatsForExactLevel(this.stats, i + 1));
        }
        DBItemSet.compactBonuses(arrStat);
        return arrStat;
    }

    private static void compactBonuses(ArrayList<List<DBStat>> arrStat) {
        for (int i = 0; i < arrStat.size(); ++i) {
            Iterator<DBStat> iter = arrStat.get(i).iterator();
            while (iter.hasNext()) {
                DBStat stat1 = iter.next();
                for (int j = 0; j < i; ++j) {
                    for (DBStat stat2 : arrStat.get(j)) {
                        if (!stat1.getStatType().equals(stat2.getStatType())) continue;
                        iter.remove();
                    }
                }
            }
        }
    }

    public ArrayList<List<DBSkillBonus>> getItemSetSkillBonusesPerLevel() {
        if (this.itemIDs == null) {
            return null;
        }
        if (this.itemIDs.isEmpty()) {
            return null;
        }
        ArrayList<List<DBSkillBonus>> arrBonus = new ArrayList<List<DBSkillBonus>>(this.itemIDs.size());
        for (int i = 0; i < this.itemIDs.size(); ++i) {
            arrBonus.add(new LinkedList());
            for (DBSkillBonus bonus : this.bonuses) {
                int value = bonus.getValueForLevel(i);
                if (value <= 0) continue;
                bonus = (DBSkillBonus)bonus.clone();
                bonus.setValue(value);
                arrBonus.get(i).add(bonus);
            }
        }
        DBItemSet.compactSkillBonuses(arrBonus);
        return arrBonus;
    }

    private static void compactSkillBonuses(ArrayList<List<DBSkillBonus>> arrBonus) {
        for (int i = 0; i < arrBonus.size(); ++i) {
            Iterator<DBSkillBonus> iter = arrBonus.get(i).iterator();
            while (iter.hasNext()) {
                DBSkillBonus bonus1 = iter.next();
                block2: for (int j = 0; j < i; ++j) {
                    for (DBSkillBonus bonus2 : arrBonus.get(j)) {
                        if (bonus1.getEntity() == null) {
                            if (bonus2.getEntity() != null) continue;
                            if (bonus1.getValue() != bonus2.getValue()) continue block2;
                            iter.remove();
                            continue block2;
                        }
                        if (!bonus1.getEntity().equals(bonus2.getEntity())) continue;
                        if (bonus1.getValue() != bonus2.getValue()) continue block2;
                        iter.remove();
                        continue block2;
                    }
                }
            }
        }
    }

    public String toString() {
        String s = this.name;
        if (this.reqLevel != 0) {
            Object[] args = new Object[]{String.format("%03d", this.reqLevel)};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbGD, "TXT_LEVEL_NUM", args);
            s = s + " [" + msg + "]";
        }
        if (this.rarity != null) {
            if (this.rarity.equals("Epic")) {
                s = "<html>" + GDColor.HTML_COLOR_EPIC + s + "</font>" + "</html>";
            }
            if (this.rarity.equals("Legendary")) {
                s = "<html>" + GDColor.HTML_COLOR_LEGENDARY + s + "</font>" + "</html>";
            }
        }
        return s;
    }
}

