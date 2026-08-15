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
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBEngineMasteryTier;
import org.gdstash.db.DBFactionReputation;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARCDecompress;
import org.gdstash.file.ARZRecord;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBEngineGame {
    private static final String TABLE_NAME = "GDC_GAME";
    private static final int ROW_ID = 1;
    private static final int ROW_FACTION_ALT_NEUTRAL_TAG = 2;
    private static final int ROW_FACTION_ALT_NEUTRAL_TEXT = 3;
    private static DBEngineGame singleton;
    private String factionAltNeutralTag;
    private String factionAltNeutralText;
    protected List<DBFactionReputation> reputations;
    protected List<DBEngineMasteryTier> masteryTiers;

    public DBEngineGame() {
        this.reputations = new LinkedList<DBFactionReputation>();
        this.masteryTiers = new LinkedList<DBEngineMasteryTier>();
    }

    private DBEngineGame(ARZRecord record) {
        this.setFactionAltNeutralTag(record.getFactionAltNeutralTag());
        this.reputations = record.getFactionReputationList();
        this.masteryTiers = record.getMasteryTierList();
    }

    public String getFactionAltNeutralTag() {
        return this.factionAltNeutralTag;
    }

    public String getFactionAltNeutralText() {
        return this.factionAltNeutralText;
    }

    public List<DBFactionReputation> getReputationList() {
        return this.reputations;
    }

    public int getMaxMasteryLevel() {
        if (this.masteryTiers == null) {
            return 0;
        }
        int level = 0;
        for (DBEngineMasteryTier mt : this.masteryTiers) {
            if (mt.getMasteryLevel() <= level) continue;
            level = mt.getMasteryLevel();
        }
        return level;
    }

    public int getNumReputations() {
        if (this.reputations == null) {
            return 0;
        }
        return this.reputations.size();
    }

    public int getNumSkillTiers() {
        if (this.masteryTiers == null) {
            return 0;
        }
        return this.masteryTiers.size();
    }

    public DBEngineMasteryTier[] getSkillTierArray() {
        if (this.masteryTiers == null) {
            return null;
        }
        DBEngineMasteryTier[] arr = new DBEngineMasteryTier[this.getNumSkillTiers()];
        int i = 0;
        Iterator<DBEngineMasteryTier> iterator = this.masteryTiers.iterator();
        while (iterator.hasNext()) {
            DBEngineMasteryTier mt;
            arr[i] = mt = iterator.next();
            ++i;
        }
        return arr;
    }

    private void setFactionAltNeutralTag(String factionAltNeutralTag) {
        this.factionAltNeutralTag = factionAltNeutralTag;
        this.factionAltNeutralText = factionAltNeutralTag == null ? null : GDStashFrame.arcList.getTag(ARCDecompress.FileModule.All, GDConstants.TAG_TEXT_UI, factionAltNeutralTag, false);
    }

    public static void createTable() throws SQLException {
        String dropTable = "DROP TABLE GDC_GAME";
        String createTable = "CREATE TABLE GDC_GAME (ID          VARCHAR(8) NOT NULL, FACTION_ALT_NEUTRAL_TAG  VARCHAR(64), FACTION_ALT_NEUTRAL_TEXT VARCHAR(64), PRIMARY KEY (ID))";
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
                DBFactionReputation.createTable(conn);
                DBEngineMasteryTier.createTable(conn);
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
        String deleteEntry = "DELETE FROM GDC_GAME WHERE ID = ?";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteEntry);){
                ps.setString(1, "DEFAULT");
                ps.executeUpdate();
                ps.close();
                DBFactionReputation.delete(conn);
                DBEngineMasteryTier.delete(conn);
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
        DBEngineGame game = new DBEngineGame(record);
        singleton = null;
        DBEngineGame entry = DBEngineGame.get();
        if (entry != null) {
            if (entry.getNumSkillTiers() > 0 && game.getNumSkillTiers() > 0) {
                return;
            }
            if (entry.getNumReputations() > 0 && game.getNumReputations() > 0) {
                return;
            }
        }
        boolean factions = record.getFileName().equals("records/game/gamefactions.dbr");
        String sql = null;
        sql = entry == null ? "INSERT INTO GDC_GAME VALUES (?,?,?)" : (factions ? "UPDATE GDC_GAME SET FACTION_ALT_NEUTRAL_TAG = ?, FACTION_ALT_NEUTRAL_TEXT = ? WHERE ID = ?" : null);
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            if (sql != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);){
                    if (entry == null) {
                        ps.setString(1, "DEFAULT");
                        ps.setString(2, game.getFactionAltNeutralTag());
                        ps.setString(3, game.getFactionAltNeutralText());
                    } else if (factions) {
                        ps.setString(1, game.getFactionAltNeutralTag());
                        ps.setString(2, game.getFactionAltNeutralText());
                        ps.setString(3, "DEFAULT");
                    }
                    ps.executeUpdate();
                    ps.close();
                    conn.commit();
                }
                catch (SQLException ex) {
                    conn.rollback();
                    GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_IN_GAME_CONFIG"));
                    GDMsgLogger.addError(ex);
                }
            }
            try {
                if (factions) {
                    for (DBFactionReputation reputation : game.reputations) {
                        DBFactionReputation.insert(conn, record, reputation);
                    }
                } else {
                    for (DBEngineMasteryTier tier : game.masteryTiers) {
                        DBEngineMasteryTier.insert(conn, record, tier);
                    }
                }
            }
            catch (SQLException ex) {
                conn.rollback();
                GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_IN_GAME_CONFIG"));
                GDMsgLogger.addError(ex);
            }
            finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public static DBEngineGame get() {
        if (singleton != null) {
            return singleton;
        }
        singleton = new DBEngineGame();
        String command = "SELECT * FROM GDC_GAME WHERE ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, "DEFAULT");
            try (ResultSet rs = ps.executeQuery();){
                List<DBEngineGame> list = DBEngineGame.wrap(rs);
                singleton = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_READ_CONFIG_GAME"));
            GDMsgLogger.addError(ex);
            singleton = null;
        }
        return singleton;
    }

    private static List<DBEngineGame> wrap(ResultSet rs) throws SQLException {
        List<DBFactionReputation> reputations = DBFactionReputation.get();
        List<DBEngineMasteryTier> masteryTiers = DBEngineMasteryTier.get();
        LinkedList<DBEngineGame> list = new LinkedList<DBEngineGame>();
        while (rs.next()) {
            DBEngineGame game = new DBEngineGame();
            game.factionAltNeutralTag = rs.getString(2);
            game.factionAltNeutralText = rs.getString(3);
            game.reputations = reputations;
            game.masteryTiers = masteryTiers;
            if (game.factionAltNeutralText != null) {
                String utf8;
                ByteBuffer buffer = StandardCharsets.UTF_8.encode(game.factionAltNeutralText);
                game.factionAltNeutralText = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            list.add(game);
        }
        return list;
    }

    public static void reset() {
        singleton = null;
    }
}

