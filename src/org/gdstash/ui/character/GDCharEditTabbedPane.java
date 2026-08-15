/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.character;

import java.awt.Font;
import javax.swing.UIManager;
import org.gdstash.character.GDChar;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.character.GDCharDataOverviewPane;
import org.gdstash.ui.character.GDCharMasteryPane;
import org.gdstash.ui.character.GDCharRiftNShrineTabbedPane;
import org.gdstash.ui.character.GDUIMasterySupport;
import org.gdstash.ui.util.AdjustableTabbedPane;
import org.gdstash.util.GDImagePool;
import org.gdstash.util.GDMsgFormatter;

public class GDCharEditTabbedPane
extends AdjustableTabbedPane
implements GDUIMasterySupport {
    private GDCharDataOverviewPane pnlCharData = new GDCharDataOverviewPane(this);
    private GDCharRiftNShrineTabbedPane pnlRiftShrine = new GDCharRiftNShrineTabbedPane();
    private GDCharMasteryPane pnlMastery1 = new GDCharMasteryPane(this, false);
    private GDCharMasteryPane pnlMastery2 = new GDCharMasteryPane(this, false);
    private int skillPoints;
    private GDChar gdc;

    public GDCharEditTabbedPane() {
        this.add(this.pnlCharData);
        this.add(this.pnlRiftShrine);
        this.add(this.pnlMastery1);
        this.add(this.pnlMastery2);
        this.adjustUI();
    }

    @Override
    public void adjustUI() {
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntTabbed = UIManager.getDefaults().getFont("TabbedPane.font");
        fntTabbed = fntTabbed.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        this.setFont(fntTabbed);
        int index = 0;
        this.setTitleAt(index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_CHAR_DATA"));
        this.setIconAt(index, GDImagePool.iconTabCharData16);
        this.setTitleAt(++index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_SHRINE_RIFT"));
        this.setIconAt(index, GDImagePool.iconTabCharPortal16);
        this.setTitleAt(++index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_1"));
        this.setTitleAt(++index, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_2"));
        ++index;
        this.pnlCharData.adjustUI();
        this.pnlRiftShrine.adjustUI();
        this.pnlMastery1.adjustUI();
        this.pnlMastery2.adjustUI();
    }

    public void setChar(GDChar gdc) {
        this.gdc = gdc;
        this.skillPoints = gdc == null ? 0 : gdc.getSkillPoints();
        this.pnlCharData.setChar(gdc);
        this.pnlRiftShrine.setChar(gdc);
        this.pnlMastery1.setChar(gdc);
        this.pnlMastery2.setChar(gdc);
        if (gdc == null) {
            this.setTitleAt(2, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_1"));
            this.setTitleAt(3, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_2"));
            this.pnlMastery1.setMastery(null);
            this.pnlMastery2.setMastery(null);
        } else {
            GDChar.SkillInfo[] infos = gdc.getMasteryInfo();
            if (infos == null) {
                this.setTitleAt(2, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_1"));
                this.setTitleAt(3, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_2"));
                this.pnlMastery1.setMastery(null);
                this.pnlMastery2.setMastery(null);
                return;
            }
            if (infos.length == 1) {
                this.setTitleAt(2, infos[0].name);
                this.setTitleAt(3, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "HEADER_MASTERY_2"));
                this.pnlMastery1.setMastery(infos[0].id);
                this.pnlMastery2.setMastery(null);
            }
            if (infos.length == 2) {
                this.setTitleAt(2, infos[0].name);
                this.setTitleAt(3, infos[1].name);
                this.pnlMastery1.setMastery(infos[0].id);
                this.pnlMastery2.setMastery(infos[1].id);
            }
        }
    }

    public void updateChar(GDChar gdc) {
        this.pnlMastery1.updateChar(gdc);
        this.pnlMastery2.updateChar(gdc);
        this.pnlCharData.updateChar(gdc);
        this.pnlRiftShrine.updateChar(gdc);
    }

    public String getCharName() {
        if (this.pnlCharData == null) {
            return null;
        }
        return this.pnlCharData.getCharName();
    }

    public void updateConfig() {
        if (this.pnlCharData != null) {
            this.pnlCharData.updateConfig();
        }
        if (this.pnlMastery1 != null) {
            this.pnlMastery1.updateConfig();
        }
        if (this.pnlMastery2 != null) {
            this.pnlMastery2.updateConfig();
        }
    }

    @Override
    public int getSkillPoints() {
        return this.skillPoints;
    }

    @Override
    public void setSkillPoints(int points) {
        this.skillPoints = points;
        if (this.pnlCharData != null) {
            this.pnlCharData.setSkillPoints(points);
        }
        if (this.pnlMastery1 != null) {
            this.pnlMastery1.setSkillPoints(points);
        }
        if (this.pnlMastery2 != null) {
            this.pnlMastery2.setSkillPoints(points);
        }
    }

    @Override
    public void setMasteryPoints(String skillID, int points) {
        if (this.pnlCharData != null) {
            this.pnlCharData.setMasteryPoints(skillID, points);
        }
        if (this.pnlMastery1 != null) {
            this.pnlMastery1.setMasteryPoints(skillID, points);
        }
        if (this.pnlMastery2 != null) {
            this.pnlMastery2.setMasteryPoints(skillID, points);
        }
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
        if (this.gdc == null) {
            return 0;
        }
        return this.gdc.getLevel();
    }

    @Override
    public void resetMastery(String masteryID) {
        if (masteryID == null) {
            return;
        }
        int points = this.gdc.refundMastery(masteryID);
        if (points > 0) {
            this.setSkillPoints(points += this.getSkillPoints());
            this.pnlCharData.resetMastery(masteryID);
            this.pnlMastery1.resetMastery(masteryID);
            this.pnlMastery2.resetMastery(masteryID);
        }
    }
}

