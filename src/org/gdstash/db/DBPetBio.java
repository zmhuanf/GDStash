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
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARZRecord;
import org.gdstash.file.GDParseException;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBPetBio {
    public static final String TABLE_NAME = "GD_PET_BIO";
    public static final String FIELD_ID = "BIO_ID";
    private static final int ROW_BIO_ID = 1;
    private static final int ROW_FORMULA_LIFE = 2;
    private static final int ROW_FORMULA_MANA = 3;
    private static ConcurrentHashMap<String, DBPetBio> hashBuffer = new ConcurrentHashMap();
    private String bioID;
    private String formulaLife;
    private String formulaMana;
    private Expression expressionLife;
    private Expression expressionMana;

    private DBPetBio() {
    }

    private DBPetBio(ARZRecord record) {
        this.bioID = record.getFileName();
        this.formulaLife = record.getBioFormulaLife();
        this.formulaMana = record.getBioFormulaMana();
    }

    public int getLifeByPetLevel(int level) {
        int lvl = 1;
        if (level > lvl) {
            lvl = level;
        }
        this.setPetLifeLevel(lvl);
        return (int)(this.getPetLife() + 0.1);
    }

    private void setPetLifeLevel(int level) {
        if (this.expressionLife == null) {
            return;
        }
        this.expressionLife.setVariable("CHARLEVEL", level);
    }

    private double getPetLife() {
        if (this.expressionLife == null) {
            return 1.0;
        }
        double value = this.expressionLife.evaluate();
        return value;
    }

    public int getManaByPetLevel(int level) {
        int lvl = 1;
        if (level > lvl) {
            lvl = level;
        }
        this.setPetManaLevel(lvl);
        return (int)(this.getPetMana() + 0.1);
    }

    private void setPetManaLevel(int level) {
        if (this.expressionMana == null) {
            return;
        }
        this.expressionMana.setVariable("CHARLEVEL", level);
    }

    private double getPetMana() {
        if (this.expressionMana == null) {
            return 1.0;
        }
        double value = this.expressionMana.evaluate();
        return value;
    }

    private void setLifeFormula(String formulaLife) throws GDParseException {
        this.formulaLife = formulaLife;
        if (formulaLife != null) {
            ExpressionBuilder builder = new ExpressionBuilder(formulaLife);
            builder = builder.variables("CHARLEVEL");
            try {
                this.expressionLife = builder.build();
            }
            catch (Throwable ex) {
                this.expressionLife = null;
                throw new GDParseException(ex.getMessage());
            }
        }
    }

    private void setManaFormula(String formulaMana) throws GDParseException {
        this.formulaMana = formulaMana;
        if (formulaMana != null) {
            ExpressionBuilder builder = new ExpressionBuilder(formulaMana);
            builder = builder.variables("CHARLEVEL");
            try {
                this.expressionMana = builder.build();
            }
            catch (Throwable ex) {
                this.expressionMana = null;
                throw new GDParseException(ex.getMessage());
            }
        }
    }

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_PET_BIO";
        String createTable = "CREATE TABLE GD_PET_BIO (BIO_ID  VARCHAR(256) NOT NULL, FORMULA_LIFE      VARCHAR(256), FORMULA_MANA      VARCHAR(256), PRIMARY KEY (BIO_ID))";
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
    public static void insert(ARZRecord record) throws SQLException {
        DBPetBio entry = DBPetBio.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBPetBio bio = new DBPetBio(record);
        String insert = "INSERT INTO GD_PET_BIO VALUES (?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, bio.bioID);
                ps.setString(2, bio.formulaLife);
                ps.setString(3, bio.formulaMana);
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

    public static DBPetBio get(String bioID) {
        if (bioID == null) {
            return null;
        }
        DBPetBio bio = null;
        bio = hashBuffer.get(bioID);
        if (bio == null && (bio = DBPetBio.getDB(bioID)) != null) {
            hashBuffer.put(bio.bioID, bio);
        }
        return bio;
    }

    private static DBPetBio getDB(String bioID) {
        DBPetBio bio = null;
        String command = "SELECT * FROM GD_PET_BIO WHERE BIO_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, bioID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBPetBio> list = DBPetBio.wrap(rs);
                bio = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{bioID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return bio;
    }

    private static List<DBPetBio> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBPetBio> list = new LinkedList<DBPetBio>();
        while (rs.next()) {
            DBPetBio bio = new DBPetBio();
            bio.bioID = rs.getString(1);
            bio.formulaLife = rs.getString(2);
            bio.formulaMana = rs.getString(3);
            if (bio.formulaLife != null) {
                bio.formulaLife = bio.formulaLife.toUpperCase(GDConstants.LOCALE_US);
            }
            if (bio.formulaMana != null) {
                bio.formulaMana = bio.formulaMana.toUpperCase(GDConstants.LOCALE_US);
            }
            try {
                bio.setLifeFormula(bio.formulaLife);
            }
            catch (GDParseException ex) {
                GDMsgLogger.addError(ex);
            }
            try {
                bio.setManaFormula(bio.formulaMana);
            }
            catch (GDParseException ex) {
                GDMsgLogger.addError(ex);
            }
            list.add(bio);
        }
        return list;
    }
}

