/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.character;

public interface GDUIMasterySupport {
    public int getSkillPoints();

    public void setSkillPoints(int var1);

    public void setMasteryPoints(String var1, int var2);

    public int getPointsForSkill(String var1);

    public int getCharLevel();

    public void resetMastery(String var1);
}

