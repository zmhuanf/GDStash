/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.db.criteria;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import org.gdstash.db.SelectionCriteria;

public interface CriteriaCombination
extends Cloneable {
    public SelectionCriteria getCriteria();

    public String determineLevel1Statement(Soulbound var1, SC_HC var2, boolean var3, String var4);

    public List<CriteriaCombination> createLevel1Combinations(CriteriaCombination var1);

    public int fillLevel1Statement(PreparedStatement var1) throws SQLException;

    public String determineLevel1Parameters();

    public String determineLevel2Statement(String var1, SelectionCriteria.StatInfo var2);

    public int fillLevel2Statement(PreparedStatement var1, String var2, int var3) throws SQLException;

    public void addSingleIntCombo(List<Integer> var1, PreparedStatement var2, String var3, String var4) throws SQLException, UnsupportedOperationException;

    public void addSingleStringCombo(List<String> var1, PreparedStatement var2, String var3, String var4) throws SQLException, UnsupportedOperationException;

    public CriteriaCombination clone();

    public void setItemClass(String var1);

    public void setArmorClass(String var1);

    public void setArtifactClass(String var1);

    public void setItemRarity(String var1);

    public void setItemName(String var1);

    public boolean usesArmorClass();

    public boolean usesArtifactClass();

    public boolean usesItemRarity();

    public boolean usesItemName();

    public static enum SC_HC {
        SOFTCORE,
        HARDCORE,
        ALL,
        SETTING;

    }

    public static enum Soulbound {
        INCLUDED,
        EXCLUDED,
        SETTING;

    }
}

