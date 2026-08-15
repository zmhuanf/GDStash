/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.Font;
import javax.swing.UIManager;
import org.gdstash.db.DBEngineLevel;
import org.gdstash.db.DBEnginePlayer;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.character.GDCharMasteryPane;
import org.gdstash.ui.character.GDUIMasterySupport;
import org.gdstash.ui.util.AdjustableTabbedPane;
import org.gdstash.util.GDMsgFormatter;

public class GDMasteryInfoPane
extends AdjustableTabbedPane
implements GDUIMasterySupport {
    private static int MAX_POINTS;
    private static int MAX_LEVEL;
    private static final int QUEST_POINTS = 11;
    private GDCharMasteryPane pnlMastery1;
    private GDCharMasteryPane pnlMastery2;
    private int points = MAX_POINTS;

    public static void initStats() {
        MAX_LEVEL = 100;
        MAX_POINTS = 248;
        DBEnginePlayer ep = DBEnginePlayer.get();
        if (ep != null) {
            MAX_LEVEL = ep.getMaxLevel();
            DBEngineLevel el = DBEngineLevel.get();
            if (el != null) {
                MAX_POINTS = el.getSkillPointsForRange(1, MAX_LEVEL) + 11;
            }
        }
    }

    public GDMasteryInfoPane(GDStashFrame frame) {
        this.adjustUI();
    }

    @Override
    public void adjustUI() {
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntTabbed = UIManager.getDefaults().getFont("TabbedPane.font");
        fntTabbed = fntTabbed.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        this.setFont(fntTabbed);
        if (this.pnlMastery1 == null) {
            this.pnlMastery1 = new GDCharMasteryPane(this, true);
            this.pnlMastery1.setSkillPoints(this.points);
            this.add(this.pnlMastery1);
        } else {
            this.pnlMastery1.adjustUI();
        }
        if (this.pnlMastery2 == null) {
            this.pnlMastery2 = new GDCharMasteryPane(this, true);
            this.pnlMastery2.setSkillPoints(this.points);
            this.add(this.pnlMastery2);
        } else {
            this.pnlMastery2.adjustUI();
        }
        int index = 0;
        this.setTitleAt(index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_1"));
        this.setTitleAt(++index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_2"));
        ++index;
    }

    public void updateConfig() {
        this.setSkillPoints(MAX_POINTS);
        if (this.pnlMastery1 != null) {
            this.pnlMastery1.updateConfig();
        }
        if (this.pnlMastery2 != null) {
            this.pnlMastery2.updateConfig();
        }
    }

    @Override
    public int getSkillPoints() {
        return this.points;
    }

    @Override
    public void setSkillPoints(int points) {
        this.points = points;
        this.pnlMastery1.setSkillPoints(points);
        this.pnlMastery2.setSkillPoints(points);
    }

    @Override
    public void setMasteryPoints(String skillID, int points) {
    }

    @Override
    public int getPointsForSkill(String skillID) {
        int points = this.pnlMastery1.getPointsForSkill(skillID);
        if (points > 0) {
            return points;
        }
        points = this.pnlMastery2.getPointsForSkill(skillID);
        return points;
    }

    @Override
    public int getCharLevel() {
        return MAX_LEVEL;
    }

    @Override
    public void resetMastery(String masteryID) {
    }
}

