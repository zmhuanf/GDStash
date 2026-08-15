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
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.gdstash.db.DBPetBio;
import org.gdstash.db.DBPetSkill;
import org.gdstash.db.DBSkill;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.description.DetailComposer;
import org.gdstash.file.ARZRecord;
import org.gdstash.file.GDParseException;
import org.gdstash.util.GDColor;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class DBPet {
    public static final String TABLE_NAME = "GD_PET";
    public static final String FIELD_ID = "PET_ID";
    private static final int ROW_PET_ID = 1;
    private static final int ROW_NAME = 2;
    private static final int ROW_FORMULA_LEVEL = 3;
    private static final int ROW_BIO_ID = 4;
    private static final int ROW_SKILL_DIE = 5;
    private static ConcurrentHashMap<String, DBPet> hashBuffer = new ConcurrentHashMap();
    private String petID;
    private String name;
    private String formulaLevel;
    private String bioID;
    private String dieSkillID;
    private List<DBPetSkill> skills;
    private DBPetBio dbBio;
    private Expression expressionLevel;
    private int petLevel;

    private DBPet() {
    }

    private DBPet(ARZRecord record) {
        this.petID = record.getFileName();
        this.name = record.getPetName();
        this.formulaLevel = record.getPetFormulaLevel();
        this.bioID = record.getPetBioID();
        this.dieSkillID = record.getPetDieSkillID();
        this.skills = record.getPetSkillList();
    }

    public String getName() {
        return this.name;
    }

    private int getPetLevelByPlayerLevel(int level) {
        int lvl = 1;
        if (level > lvl) {
            lvl = level;
        }
        this.setCharLevel(lvl);
        return (int)((double)this.getPetCharLevel() + 0.1);
    }

    private void setCharLevel(int level) {
        if (this.expressionLevel == null) {
            return;
        }
        this.expressionLevel.setVariable("CHARLEVEL", level);
    }

    private int getPetCharLevel() {
        if (this.expressionLevel == null) {
            return 1;
        }
        double value = this.expressionLevel.evaluate();
        return (int)(value + 0.1);
    }

    public int getHealth() {
        if (this.dbBio == null) {
            return 0;
        }
        return this.dbBio.getLifeByPetLevel(this.getPetCharLevel());
    }

    public int getMana() {
        if (this.dbBio == null) {
            return 0;
        }
        return this.dbBio.getManaByPetLevel(this.getPetCharLevel());
    }

    public String getPetSkillDescriptions() {
        String s = "";
        for (DBPetSkill psk : this.skills) {
            DBSkill sk;
            int lvl = psk.getSkillLevelByPetLevel(this.petLevel);
            if (lvl <= 0 || (sk = psk.getDBSkill()) == null || sk.getName() == null) continue;
            if (!s.isEmpty()) {
                s = s + "<br>";
            }
            if (sk.getSkillID().equals(this.dieSkillID)) {
                s = s + GDColor.HTML_COLOR_COMPONENT + GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_PET_ON_DEATH") + "</font>" + " ";
            }
            s = s + sk.getSkillDescription(lvl, 100, false);
        }
        return s;
    }

    public void setPlayerLevel(int level) {
        this.petLevel = this.getPetLevelByPlayerLevel(level);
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

    public static void clearBuffer() {
        hashBuffer.clear();
    }

    public static void createTables() throws SQLException {
        String dropTable = "DROP TABLE GD_PET";
        String createTable = "CREATE TABLE GD_PET (PET_ID  VARCHAR(256) NOT NULL, NAME              VARCHAR(256), FORMULA_LEVEL     VARCHAR(256), BIO_ID            VARCHAR(256), DIE_SKILL_ID      VARCHAR(256), PRIMARY KEY (PET_ID))";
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
                DBPetSkill.createTable(conn);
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
        DBPet entry = DBPet.get(record.getFileName());
        if (entry != null) {
            return;
        }
        DBPet pet = new DBPet(record);
        if (pet.formulaLevel == null) {
            return;
        }
        try {
            String formula = pet.formulaLevel.toUpperCase(GDConstants.LOCALE_US);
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
            Object[] args = new Object[]{record.getFileName()};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FORMULA_BY_ID", args);
            GDMsgLogger.addWarning(msg);
            GDMsgLogger.addWarning(ex);
            return;
        }
        String insert = "INSERT INTO GD_PET VALUES (?,?,?,?,?)";
        try (Connection conn = GDDBData.getConnection();){
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert);){
                ps.setString(1, pet.petID);
                ps.setString(2, pet.name);
                ps.setString(3, pet.formulaLevel);
                ps.setString(4, pet.bioID);
                ps.setString(5, pet.dieSkillID);
                ps.executeUpdate();
                ps.close();
                DBPetSkill.insert(conn, pet.petID, pet.skills);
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

    public static DBPet get(String petID) {
        if (petID == null) {
            return null;
        }
        DBPet pet = null;
        pet = hashBuffer.get(petID);
        if (pet == null && (pet = DBPet.getDB(petID)) != null) {
            hashBuffer.put(pet.petID, pet);
        }
        return pet;
    }

    private static DBPet getDB(String petID) {
        DBPet pet = null;
        String command = "SELECT * FROM GD_PET WHERE PET_ID = ?";
        try (Connection conn = GDDBData.getConnection();
             PreparedStatement ps = conn.prepareStatement(command);){
            ps.setString(1, petID);
            try (ResultSet rs = ps.executeQuery();){
                List<DBPet> list = DBPet.wrap(rs);
                pet = list.isEmpty() ? null : list.get(0);
                conn.commit();
            }
        }
        catch (SQLException ex) {
            Object[] args = new Object[]{petID, TABLE_NAME};
            String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_READ_TABLE_BY_ID", args);
            GDMsgLogger.addError(msg);
            GDMsgLogger.addError(ex);
        }
        return pet;
    }

    private static List<DBPet> wrap(ResultSet rs) throws SQLException {
        LinkedList<DBPet> list = new LinkedList<DBPet>();
        while (rs.next()) {
            DBPet pet = new DBPet();
            pet.petID = rs.getString(1);
            pet.name = rs.getString(2);
            pet.formulaLevel = rs.getString(3);
            pet.bioID = rs.getString(4);
            pet.dieSkillID = rs.getString(5);
            pet.skills = DBPetSkill.getByPetID(pet.petID);
            if (pet.formulaLevel != null) {
                pet.formulaLevel = pet.formulaLevel.toUpperCase(GDConstants.LOCALE_US);
            }
            try {
                pet.setLevelFormula(pet.formulaLevel);
            }
            catch (GDParseException gDParseException) {
                // empty catch block
            }
            if (pet.bioID != null) {
                pet.dbBio = DBPetBio.get(pet.bioID);
            }
            pet.setPlayerLevel(1);
            if (pet.name != null) {
                String utf8;
                ByteBuffer buffer = StandardCharsets.UTF_8.encode(pet.name);
                pet.name = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            list.add(pet);
        }
        return list;
    }

    public String getPetDescription(boolean fullHTML) {
        return DetailComposer.getPetDescription(this, fullHTML);
    }
}

