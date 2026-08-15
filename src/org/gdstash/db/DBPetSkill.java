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
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.gdstash.db.DBSkill;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.GDParseException;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBPetSkill {
    public static final String TABLE_NAME = "GD_PET_SKILL";
    public static final String FIELD_ID = "PET_ID";
    private static final int ROW_PET_ID = 1;
    private static final int ROW_INDEX = 2;
    private static final int ROW_SKILL_ID = 3;
    private static final int ROW_FORMULA_LEVEL = 4;
    private String petID;
    private int index;
    private String skillID;
    private String formulaLevel;
    private DBSkill dbSkill;
    private Expression expressionLevel;

    public String getSkillID() {
        return this.skillID;
    }

    public int getIndex() {
        return this.index;
    }

    public DBSkill getDBSkill() {
        return this.dbSkill;
    }

    public int getSkillLevelByPetLevel(int level) {
        int lvl = 1;
        if (level > lvl) {
            lvl = level;
        }
        this.setCharLevel(lvl);
        return (int)(this.getSkillLevel() + 0.1);
    }

    private void setCharLevel(int level) {
        if (this.expressionLevel == null) {
            return;
        }
        this.expressionLevel.setVariable("CHARLEVEL", level);
    }

    private double getSkillLevel() {
        if (this.expressionLevel == null) {
            return 1.0;
        }
        double value = this.expressionLevel.evaluate();
        return value;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setSkillID(String skillID) {
        this.skillID = skillID;
    }

    public void setFormulaLevel(String formulaLevel) {
        this.formulaLevel = formulaLevel;
    }

    private void setLevelFormula(String formulaLevel) throws GDParseException {
        this.formulaLevel = formulaLevel;
        if (formulaLevel == null) {
            this.expressionLevel = null;
        } else {
            ExpressionBuilder builder = new ExpressionBuilder(formulaLevel);
            if (formulaLevel.contains("CHARLEVEL")) {
                builder = builder.variables("CHARLEVEL");
            }
            try {
                this.expressionLevel = builder.build();
            }
            catch (Throwable ex) {
                this.expressionLevel = null;
                throw new GDParseException(ex.getMessage());
            }
        }
    }

    public static void createTable(Connection conn) throws SQLException {
        String dropTable = "DROP TABLE GD_PET_SKILL";
        String createTable = "CREATE TABLE GD_PET_SKILL (PET_ID  VARCHAR(256) NOT NULL, INDEX             INTEGER, SKILL_ID          VARCHAR(256), FORMULA_LEVEL     VARCHAR(256), PRIMARY KEY (PET_ID, INDEX))";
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

    public static void insert(Connection conn, String petID, List<DBPetSkill> skills) throws SQLException {
        String insert = "INSERT INTO GD_PET_SKILL VALUES (?,?,?,?)";
        if (skills == null) {
            return;
        }
        if (skills.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(insert);){
            for (DBPetSkill psk : skills) {
                if (psk.skillID == null || psk.formulaLevel == null || psk.formulaLevel.equals("0")) continue;
                try {
                    String formula = psk.formulaLevel.toUpperCase(GDConstants.LOCALE_US);
                    ExpressionBuilder builder = new ExpressionBuilder(formula);
                    if (formula.contains("CHARLEVEL")) {
                        builder = builder.variables("CHARLEVEL");
                    }
                    Expression expression = builder.build();
                    if (formula.contains("CHARLEVEL")) {
                        expression.setVariable("CHARLEVEL", 1.0);
                    }
                    double d = expression.evaluate();
                }
                catch (Throwable ex) {
                    Object[] args = new Object[]{petID};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FORMULA_BY_ID", args);
                    GDMsgLogger.addWarning(msg);
                    GDMsgLogger.addWarning(ex);
                    continue;
                }
                ps.setString(1, petID);
                ps.setInt(2, psk.index);
                ps.setString(3, psk.skillID);
                ps.setString(4, psk.formulaLevel);
                ps.executeUpdate();
                ps.clearParameters();
            }
            ps.close();
        }
    }

    public static List<DBPetSkill> getByPetID(String petID) {
        List<DBPetSkill> list = new LinkedList<DBPetSkill>();
        String command = "SELECT * FROM GD_PET_SKILL WHERE PET_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, petID);
            try (ResultSet rs = ps.executeQuery();){
                list = DBPetSkill.wrap(rs);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{petID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return list;
    }

    private static List<DBPetSkill> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBPetSkill> list = new LinkedList<DBPetSkill>();
        while (rs.next()) {
            DBPetSkill psk = new DBPetSkill();
            psk.petID = rs.getString(1);
            psk.index = rs.getInt(2);
            psk.skillID = rs.getString(3);
            psk.formulaLevel = rs.getString(4);
            if (psk.formulaLevel != null) {
                psk.formulaLevel = psk.formulaLevel.toUpperCase(GDConstants.LOCALE_US);
            }
            try {
                psk.setLevelFormula(psk.formulaLevel);
            }
            catch (GDParseException gDParseException) {
                // empty catch block
            }
            if (psk.skillID != null) {
                psk.dbSkill = DBSkill.get(psk.skillID);
            }
            list.add(psk);
        }
        return list;
    }
}

