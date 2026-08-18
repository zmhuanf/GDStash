/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.character;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;
import javax.swing.JPanel;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharSkill;
import org.gdstash.db.DBBitmap;
import org.gdstash.db.DBClassTable;
import org.gdstash.db.DBClassTableButton;
import org.gdstash.db.DBEngineGame;
import org.gdstash.db.DBEngineMasteryTier;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillButton;
import org.gdstash.db.DBSkillConnector;
import org.gdstash.db.DBSkillDependency;
import org.gdstash.db.DBSkillTree;
import org.gdstash.db.DBSkillTreeAlloc;
import org.gdstash.file.DDSLoader;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.character.GDUIMasterySupport;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.util.GDImagePool;

public class GDCharMasteryImagePane
extends AdjustablePanel {
    private static final String STR_BACKGROUND = "records/ui/skills/class01/classpanelbackgroundimage.dbr";
    private static final String STR_SQUARE_GOLD = "records/ui/skills/classcommon/skillbuttons_goldbitmap.dbr";
    private static final String STR_ROUND_GOLD = "records/ui/skills/classcommon/skillbuttons_goldroundbitmap.dbr";
    private static int[] LEVEL_TIER = new int[]{0, 1, 1, 1, 1, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7, 7, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 9};
    private static int[] LEVEL_BAR = new int[]{0, 80, 100, 120, 140, 160, 176, 192, 208, 224, 240, 256, 272, 288, 304, 320, 336, 352, 368, 384, 400, 416, 432, 448, 464, 480, 491, 503, 514, 526, 537, 549, 560, 570, 580, 590, 600, 610, 620, 630, 640, 648, 656, 664, 672, 680, 688, 696, 704, 712, 720};
    private static BufferedImage IMG_BACKGROUND;
    private static BufferedImage BORDER_SQUARE_GOLD;
    private static BufferedImage BORDER_ROUND_GOLD;
    private static DBBitmap BORDER_SQUARE_BITMAP;
    private static DBBitmap BORDER_ROUND_BITMAP;
    private static Font SKILL_FONT;
    private GDChar gdc;
    private DBClassTable classTable;
    private DBSkillTree skillTree;
    private Skill mastery;
    private List<Skill> skills;
    private JPanel pnlMastery;
    private BufferedImage bgImage;
    private GDUIMasterySupport masterySupport;
    private boolean selMastery;
    private int pointsSpent;

    public static void initStats() {
        DBEngineGame game;
        DBBitmap bmp = null;
        bmp = DBBitmap.get(STR_BACKGROUND);
        if (bmp != null) {
            IMG_BACKGROUND = bmp.getImage();
        }
        if ((bmp = DBBitmap.get(STR_SQUARE_GOLD)) != null) {
            BORDER_SQUARE_GOLD = bmp.getImage();
            BORDER_SQUARE_BITMAP = bmp;
        }
        if ((bmp = DBBitmap.get(STR_ROUND_GOLD)) != null) {
            BORDER_ROUND_GOLD = bmp.getImage();
            BORDER_ROUND_BITMAP = bmp;
        }
        if ((game = DBEngineGame.get()) == null) {
            return;
        }
        int levels = game.getMaxMasteryLevel();
        int numTiers = game.getNumSkillTiers();
        DBEngineMasteryTier[] tiers = game.getSkillTierArray();
        if (tiers == null) {
            return;
        }
        LEVEL_TIER = new int[levels + 1];
        LEVEL_BAR = new int[levels + 1];
        GDCharMasteryImagePane.LEVEL_TIER[0] = 0;
        for (int i = 0; i < tiers.length - 1; ++i) {
            int j;
            for (j = tiers[i].getMasteryLevel(); j < tiers[i + 1].getMasteryLevel(); ++j) {
                GDCharMasteryImagePane.LEVEL_TIER[j] = tiers[i].getMasteryTier();
            }
            for (j = tiers[i + 1].getMasteryLevel(); j < LEVEL_TIER.length; ++j) {
                GDCharMasteryImagePane.LEVEL_TIER[j] = tiers[i + 1].getMasteryTier();
            }
        }
        GDCharMasteryImagePane.LEVEL_BAR[0] = 0;
        int lastLevel = 0;
        float total = 0.0f;
        for (int i = 0; i < tiers.length; ++i) {
            float step = 720.0f / (float)numTiers / (float)(tiers[i].getMasteryLevel() - lastLevel);
            for (int j = lastLevel + 1; j <= tiers[i].getMasteryLevel(); ++j) {
                GDCharMasteryImagePane.LEVEL_BAR[j] = Math.round(total += step);
            }
            lastLevel = tiers[i].getMasteryLevel();
        }
    }

    public GDCharMasteryImagePane(GDUIMasterySupport masterySupport, boolean selMastery) {
        this.masterySupport = masterySupport;
        this.selMastery = selMastery;
        this.skills = new LinkedList<Skill>();
        this.bgImage = IMG_BACKGROUND;
    }

    @Override
    public void adjustUI() {
        this.createImage();
        this.repaint();
    }

    public void updateConfig() {
    }

    private Skill getSkill(int x, int y) {
        int cX = this.getX();
        int cY = this.getY();
        Skill sk = null;
        for (Skill mps : this.skills) {
            int imgX = mps.button.getPosX();
            int imgY = mps.button.getPosY();
            int imgH = mps.skill.getImageUp().getHeight() + 2 * mps.button.getOffsetX();
            int imgW = mps.skill.getImageUp().getWidth() + 2 * mps.button.getOffsetY();
            if (imgX > x || imgX + imgW < x || imgY > y || imgY + imgH < y) continue;
            sk = mps;
            break;
        }
        return sk;
    }

    public String getSkillDescription(int x, int y) {
        int xPos = x;
        int yPos = y;
        if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
            xPos = xPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
            yPos = yPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
        }
        Skill mps = this.getSkill(xPos, yPos);
        String s = null;
        if (mps != null) {
            s = mps.skill.getSkillNextLevelDescription(mps.skillLevel, this.masterySupport.getCharLevel());
        }
        return s;
    }

    public int getSkillLevelAt(int x, int y) {
        if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
            x = x * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
            y = y * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
        }
        Skill mps = this.getSkill(x, y);
        return mps == null ? -1 : mps.skillLevel;
    }

    public String decSkill(int x, int y) {
        String s;
        block8: {
            boolean dec;
            Skill mps;
            block11: {
                block9: {
                    int maxTier;
                    block10: {
                        int xPos = x;
                        int yPos = y;
                        if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
                            xPos = xPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
                            yPos = yPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
                        }
                        mps = this.getSkill(xPos, yPos);
                        s = null;
                        if (mps == null) break block8;
                        dec = true;
                        if (!mps.mastery) break block9;
                        maxTier = 0;
                        for (Skill sk : this.skills) {
                            int tier;
                            if (sk.skillLevel <= 0 || maxTier >= (tier = sk.skill.getSkillTier())) continue;
                            maxTier = tier;
                        }
                        if (mps.skillLevel > 0) break block10;
                        dec = false;
                        break block11;
                    }
                    int idx = mps.skillLevel - 1;
                    if (idx > LEVEL_TIER.length - 1) {
                        idx = LEVEL_TIER.length - 1;
                    }
                    if (maxTier <= LEVEL_TIER[idx]) break block11;
                    dec = false;
                    break block11;
                }
                if (mps.skillLevel <= 0) {
                    dec = false;
                }
                if (mps.skill.isBaseSkill() && mps.skillLevel == 1) {
                    boolean check = false;
                    for (Skill sk : this.skills) {
                        if (sk.skill.isBaseSkill()) {
                            if (check) break;
                            if (!mps.button.getButtonID().equals(sk.button.getButtonID())) continue;
                            check = true;
                            continue;
                        }
                        if (!check || sk.skillLevel <= 0) continue;
                        dec = false;
                        break;
                    }
                }
            }
            if (dec) {
                // 超出上限的部分不返还技能点
                boolean refund = mps.mastery || mps.skillLevel <= mps.skill.getMaxLevel();
                --mps.skillLevel;
                if (refund) {
                    --this.pointsSpent;
                    this.masterySupport.setSkillPoints(this.masterySupport.getSkillPoints() + 1);
                }
                this.masterySupport.setMasteryPoints(mps.getSkillID(), mps.skillLevel);
                this.createImage();
                this.repaint();
            }
            s = mps.skill.getSkillNextLevelDescription(mps.skillLevel, this.masterySupport.getCharLevel());
        }
        return s;
    }

    public String incSkill(int x, int y) {
        int xPos = x;
        int yPos = y;
        if (GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
            xPos = xPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
            yPos = yPos * 100 / GDStashFrame.iniConfig.sectUI.graphicScale;
        }
        Skill mps = this.getSkill(xPos, yPos);
        String s = null;
        if (mps != null) {
            boolean inc = true;
            boolean consumePoints = true;
            if (mps.mastery) {
                // 专精条保留等级上限
                if (mps.skillLevel >= mps.skill.getMaxLevel()) {
                    inc = false;
                }
            } else {
                // 普通技能允许超过上限 超出部分不再扣技能点
                if (mps.skillLevel >= mps.skill.getMaxLevel()) {
                    consumePoints = false;
                }
                int idx = this.mastery.skillLevel;
                if (idx > LEVEL_TIER.length - 1) {
                    idx = LEVEL_TIER.length - 1;
                }
                if (mps.skill.getSkillTier() > LEVEL_TIER[idx]) {
                    inc = false;
                }
                if (mps.skill.getSkillDependencyList() != null && !mps.skill.getSkillDependencyList().isEmpty()) {
                    int count = 0;
                    for (DBSkillDependency dep : mps.skill.getSkillDependencyList()) {
                        if (this.masterySupport.getPointsForSkill(dep.getDependentSkillID()) <= 0) continue;
                        ++count;
                    }
                    if (mps.skill.isDependencyAll()) {
                        if (count < mps.skill.getSkillDependencyList().size()) {
                            inc = false;
                        }
                    } else if (count == 0) {
                        inc = false;
                    }
                }
                if (!mps.skill.isBaseSkill() && mps.base.skillLevel <= 0) {
                    inc = false;
                }
            }
            int points = 0;
            if (inc && consumePoints) {
                points = this.masterySupport.getSkillPoints();
                if (points <= 0) {
                    inc = false;
                }
            }
            if (inc) {
                ++mps.skillLevel;
                ++this.pointsSpent;
                if (consumePoints) {
                    this.masterySupport.setSkillPoints(points - 1);
                }
                this.masterySupport.setMasteryPoints(mps.getSkillID(), mps.skillLevel);
                this.createImage();
                this.repaint();
            }
            s = mps.skill.getSkillNextLevelDescription(mps.skillLevel, this.masterySupport.getCharLevel());
        }
        return s;
    }

    public int getPointsSpent() {
        return this.pointsSpent;
    }

    public int getPointsForSkill(String skillID) {
        int points = 0;
        for (Skill sk : this.skills) {
            if (!sk.skill.getSkillID().equals(skillID)) continue;
            points = sk.skillLevel;
            break;
        }
        return points;
    }

    public void setChar(GDChar gdc) {
        this.gdc = gdc;
    }

    public void updateChar(GDChar gdc) {
        if (gdc == null) {
            return;
        }
        if (this.mastery == null) {
            return;
        }
        gdc.setMasterySkills(this.mastery.getSkillID(), this.skills);
    }

    private void determineMasterySkills(String masteryID) {
        String treeID;
        DBSkillButton sb;
        this.classTable = null;
        this.skillTree = null;
        this.mastery = null;
        this.skills.clear();
        this.pointsSpent = 0;
        if (masteryID == null) {
            return;
        }
        if (!this.selMastery) {
            GDChar.SkillInfo[] infos;
            boolean found = false;
            if (this.gdc != null && (infos = this.gdc.getMasteryInfo()) != null) {
                for (int i = 0; i < infos.length; ++i) {
                    if (!infos[i].id.equals(masteryID)) continue;
                    found = true;
                    break;
                }
            }
            if (!found) {
                return;
            }
        }
        if ((sb = DBSkillButton.getBySkillID(masteryID)) == null) {
            return;
        }
        this.classTable = DBClassTable.getByMasteryID(sb.getButtonID());
        if (this.classTable == null) {
            return;
        }
        List<DBClassTableButton> buttons = this.classTable.getButtonList();
        if (masteryID != null && (treeID = DBSkillTreeAlloc.getTreeIDBySkillID(masteryID)) != null) {
            this.skillTree = DBSkillTree.get(treeID);
        }
        int index = 1;
        for (String skillID : this.skillTree.getSkillIDList()) {
            for (DBClassTableButton button : buttons) {
                if (button.getSkill() == null || !skillID.equals(button.getSkill().getSkillID())) continue;
                Skill temp = new Skill();
                temp.button = button.getButton();
                temp.skill = button.getSkill();
                temp.base = null;
                temp.index = index;
                temp.skillLevel = 0;
                temp.mastery = false;
                if (temp.skill.isMastery() && !temp.skill.getSkillID().equals("records/skills/playerclassrunewords/_classtraining_runewords.dbr") && this.mastery == null) {
                    temp.mastery = true;
                    this.mastery = temp;
                }
                if (!this.selMastery) {
                    List<GDCharSkill> charSkills = this.gdc.getSkillsByMastery(masteryID);
                    for (GDCharSkill cs : charSkills) {
                        if (!cs.getID().equals(temp.skill.getSkillID())) continue;
                        temp.skillLevel = cs.getLevel();
                        this.pointsSpent += temp.skillLevel;
                        break;
                    }
                }
                this.skills.add(temp);
                break;
            }
            ++index;
        }
        Skill base = null;
        for (Skill mps : this.skills) {
            if (mps.skill.isBaseSkill()) {
                base = mps;
                continue;
            }
            mps.base = base;
        }
    }

    public void setMasteryPoints(String skillID, int points) {
        if (skillID == null) {
            return;
        }
        if (this.mastery == null) {
            return;
        }
        if (skillID.equals(this.mastery.getSkillID())) {
            this.mastery.skillLevel = points;
            this.createImage();
            this.repaint();
        }
    }

    private void createImage() {
        BufferedImage image = null;
        if (this.classTable != null) {
            DBBitmap bar = this.classTable.getMasteryBarDB();
            DBBitmap img = this.classTable.getMasteryBitmapDB();
            DBBitmap bg = this.classTable.getSkillPaneDB();
            BufferedImage bi = null;
            bi = bg == null ? IMG_BACKGROUND : bg.getImage();
            Graphics2D g = null;
            image = new BufferedImage(bi.getWidth(), bi.getHeight(), bi.getType());
            g = image.createGraphics();
            g.drawImage((Image)bi, 0, 0, null);
            if (img != null) {
                g.drawImage((Image)img.getImage(), img.getPosX(), img.getPosY(), null);
            }
            if (this.mastery != null) {
                int barLevel = Math.min(this.mastery.skillLevel, LEVEL_BAR.length - 1);
                g.drawImage(bar.getImage(), bar.getPosX(), bar.getPosY(), LEVEL_BAR[barLevel], bar.getImage().getHeight(), null);
            }
            List<DBClassTableButton> btns = this.classTable.getButtonList();
            for (Skill mps : this.skills) {
                List<DBSkillConnector> connections = mps.skill.getSkillConnectionList();
                int imgX = mps.button.getPosX() + mps.button.getOffsetX();
                int imgY = mps.button.getPosY() + mps.button.getOffsetY();
                if (connections == null || connections.isEmpty()) continue;
                int x = imgX + 32;
                int y = imgY - 24;
                for (DBSkillConnector connection : connections) {
                    if (connection == null) continue;
                    BufferedImage coff = connection.getConnectionOff();
                    BufferedImage con = connection.getConnectionOn();
                    String coffID = connection.getConnectionOffID();
                    String conID = connection.getConnectionOnID();
                    if (con == null || coff == null) continue;
                    BufferedImage ci = connection.getConnectionOn();
                    if (ci == null) {
                        ci = connection.getConnectionOff();
                    }
                    if (conID != null && coffID != null && conID.contains("stub.tex")) {
                        x -= ci.getWidth();
                    }
                    if (mps.skillLevel == 0) {
                        g.drawImage((Image)connection.getConnectionOff(), x, y, null);
                    } else {
                        g.drawImage((Image)connection.getConnectionOn(), x, y, null);
                    }
                    x += ci.getWidth();
                }
            }
            for (Skill mps : this.skills) {
                int imgX = mps.button.getPosX() + mps.button.getOffsetX();
                int imgY = mps.button.getPosY() + mps.button.getOffsetY();
                int brdX = mps.button.getPosX();
                int brdY = mps.button.getPosY();
                if (mps.mastery) {
                    g.drawImage((Image)mps.skill.getImageUp(), imgX, imgY, null);
                    continue;
                }
                int idx = this.mastery.skillLevel;
                if (idx > LEVEL_TIER.length - 1) {
                    idx = LEVEL_TIER.length - 1;
                }
                if (mps.skill.getSkillTier() <= LEVEL_TIER[idx]) {
                    if (mps.skill.isBaseSkill()) {
                        if (mps.button.isCircularButton()) {
                            brdX += BORDER_ROUND_BITMAP.getPosX();
                            brdY += BORDER_ROUND_BITMAP.getPosY();
                        } else {
                            brdX += BORDER_SQUARE_BITMAP.getPosX();
                            brdY += BORDER_SQUARE_BITMAP.getPosY();
                        }
                        if (mps.button.isCircularButton()) {
                            g.drawImage((Image)BORDER_ROUND_GOLD, brdX, brdY, null);
                        } else {
                            g.drawImage((Image)BORDER_SQUARE_GOLD, brdX, brdY, null);
                        }
                    } else if (mps.base.skillLevel > 0) {
                        if (mps.button.isCircularButton()) {
                            brdX += BORDER_ROUND_BITMAP.getPosX();
                            brdY += BORDER_ROUND_BITMAP.getPosY();
                        } else {
                            brdX += BORDER_SQUARE_BITMAP.getPosX();
                            brdY += BORDER_SQUARE_BITMAP.getPosY();
                        }
                        if (mps.button.isCircularButton()) {
                            g.drawImage((Image)BORDER_ROUND_GOLD, brdX, brdY, null);
                        } else {
                            g.drawImage((Image)BORDER_SQUARE_GOLD, brdX, brdY, null);
                        }
                    } else if (mps.button.isCircularButton()) {
                        g.drawImage((Image)GDImagePool.imgBorderRound, brdX, brdY, null);
                    } else {
                        g.drawImage((Image)GDImagePool.imgBorderSquare, brdX, brdY, null);
                    }
                } else if (mps.button.isCircularButton()) {
                    g.drawImage((Image)GDImagePool.imgBorderRound, brdX, brdY, null);
                } else {
                    g.drawImage((Image)GDImagePool.imgBorderSquare, brdX, brdY, null);
                }
                if (mps.skillLevel == 0) {
                    BufferedImage si = mps.skill.getImageDown();
                    if (si == null) {
                        si = mps.skill.getImageUp();
                    }
                    g.drawImage((Image)si, imgX, imgY, null);
                    continue;
                }
                g.drawImage((Image)mps.skill.getImageUp(), imgX, imgY, null);
                g.setColor(Color.CYAN);
                g.setFont(SKILL_FONT);
                if (mps.skillLevel < 10) {
                    ((Graphics)g).drawString(Integer.toString(mps.skillLevel) + " / " + Integer.toString(mps.skill.getMaxLevel()), imgX - 2, imgY + 52);
                    continue;
                }
                ((Graphics)g).drawString(Integer.toString(mps.skillLevel) + " / " + Integer.toString(mps.skill.getMaxLevel()), imgX - 6, imgY + 52);
            }
        }
        this.bgImage = image == null ? IMG_BACKGROUND : image;
        if (this.bgImage != null && GDStashFrame.iniConfig.sectUI.graphicScale != 100) {
            int w = this.bgImage.getWidth() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            int h = this.bgImage.getHeight() * GDStashFrame.iniConfig.sectUI.graphicScale / 100;
            this.bgImage = DDSLoader.getScaledImage(this.bgImage, w, h);
        }
    }

    public void setMastery(String masteryID) {
        this.determineMasterySkills(masteryID);
        this.createImage();
        this.repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this.bgImage == null) {
            return;
        }
        g.drawImage(this.drawGraphics(), 0, 0, null);
    }

    @Override
    public Dimension getPreferredSize() {
        if (this.bgImage == null) {
            return super.getPreferredSize();
        }
        int w = this.bgImage.getWidth();
        int h = this.bgImage.getHeight();
        return new Dimension(w, h);
    }

    @Override
    public Dimension getMaximumSize() {
        return this.getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        return this.getPreferredSize();
    }

    public int getPreferredWidth() {
        return (int)this.getPreferredSize().getWidth();
    }

    public int getPreferredHeight() {
        return (int)this.getPreferredSize().getHeight();
    }

    private BufferedImage drawGraphics() {
        if (this.bgImage == null) {
            return null;
        }
        Graphics2D g = null;
        BufferedImage image = null;
        image = new BufferedImage(this.bgImage.getWidth(), this.bgImage.getHeight(), this.bgImage.getType());
        g = image.createGraphics();
        g.drawImage((Image)this.bgImage, 0, 0, null);
        return image;
    }

    static {
        SKILL_FONT = new Font("Serif", 1, 16);
    }

    public static class Skill {
        public DBSkillButton button;
        public DBSkill skill;
        public Skill base;
        public int index;
        public int skillLevel;
        public boolean mastery;

        public String getSkillID() {
            if (this.skill == null) {
                return null;
            }
            return this.skill.getSkillID();
        }
    }
}

