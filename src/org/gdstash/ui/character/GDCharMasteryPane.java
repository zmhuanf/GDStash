/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.character;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import org.gdstash.character.GDChar;
import org.gdstash.db.DBClassTable;
import org.gdstash.db.DBEnginePlayerMasteries;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillButton;
import org.gdstash.db.DBSkillTree;
import org.gdstash.ui.GDHelpActionListener;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.character.GDCharMasteryImagePane;
import org.gdstash.ui.character.GDUIMasterySupport;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.ui.util.SearchableComboBox;
import org.gdstash.util.GDImagePool;
import org.gdstash.util.GDMsgFormatter;

public class GDCharMasteryPane
extends AdjustablePanel {
    private static MasteryInfo[] CLASS_INFOS;
    private GDChar gdc;
    private GDCharMasteryImagePane imgPane;
    private JComboBox<MasteryInfo> cbMastery;
    private JLabel lblSkillDesc;
    private JLabel lblSkillPoints;
    private JTextField ftSkillPoints;
    private JButton btnHelp;
    private GDUIMasterySupport masterySupport;
    private boolean selMastery;
    private String masteryID;

    public static void loadMasteries() {
        List<DBEnginePlayerMasteries> masteryTrees = DBEnginePlayerMasteries.get();
        if (masteryTrees == null) {
            return;
        }
        LinkedList<DBClassTable> cTabs = new LinkedList<DBClassTable>();
        for (DBEnginePlayerMasteries mt : masteryTrees) {
            DBClassTable ct;
            DBSkillButton button;
            DBSkill skill;
            DBSkillTree tree = DBSkillTree.get(mt.getSkillTreeID());
            if (tree == null || (skill = tree.getMasterySkill()) == null || (button = DBSkillButton.getBySkillID(skill.getSkillID())) == null || (ct = DBClassTable.getByMasteryID(button.getButtonID())) == null) continue;
            cTabs.add(ct);
        }
        CLASS_INFOS = new MasteryInfo[cTabs.size() + 1];
        GDCharMasteryPane.CLASS_INFOS[0] = new MasteryInfo();
        GDCharMasteryPane.CLASS_INFOS[0].ct = null;
        GDCharMasteryPane.CLASS_INFOS[0].id = "";
        GDCharMasteryPane.CLASS_INFOS[0].name = "";
        int i = 1;
        for (DBClassTable ct : cTabs) {
            GDCharMasteryPane.CLASS_INFOS[i] = new MasteryInfo();
            GDCharMasteryPane.CLASS_INFOS[i].ct = ct;
            DBSkillButton sb = DBSkillButton.getByButtonID(ct.getMasteryID());
            if (sb == null) {
                GDCharMasteryPane.CLASS_INFOS[i].id = "";
                GDCharMasteryPane.CLASS_INFOS[i].name = "";
            } else {
                DBSkill skill = DBSkill.get(sb.getSkillID());
                if (skill == null) {
                    GDCharMasteryPane.CLASS_INFOS[i].id = "";
                    GDCharMasteryPane.CLASS_INFOS[i].name = "";
                } else {
                    GDCharMasteryPane.CLASS_INFOS[i].id = skill.getSkillID();
                    GDCharMasteryPane.CLASS_INFOS[i].name = ct.getMasteryTitle(0);
                    if (GDCharMasteryPane.CLASS_INFOS[i].name == null) {
                        GDCharMasteryPane.CLASS_INFOS[i].name = skill.getName();
                    }
                    if (GDCharMasteryPane.CLASS_INFOS[i].name == null) {
                        GDCharMasteryPane.CLASS_INFOS[i].name = GDCharMasteryPane.CLASS_INFOS[i].id;
                    }
                }
            }
            ++i;
        }
        GDCharMasteryPane.sortMasteryInfo();
    }

    private static void setClassInfoByGender(int genderCode) {
        for (int i = 0; i < CLASS_INFOS.length; ++i) {
            if (GDCharMasteryPane.CLASS_INFOS[i].ct == null) continue;
            GDCharMasteryPane.CLASS_INFOS[i].name = GDCharMasteryPane.CLASS_INFOS[i].ct.getMasteryTitle(genderCode);
        }
    }

    private static void sortMasteryInfo() {
        Arrays.sort(CLASS_INFOS);
    }

    public GDCharMasteryPane(GDUIMasterySupport masterySupport, boolean selMastery) {
        this.masterySupport = masterySupport;
        this.selMastery = selMastery;
        this.imgPane = new GDCharMasteryImagePane(masterySupport, selMastery);
        this.adjustUI();
        JPanel pnlPoints = this.buildSkillPointPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        Border lowered = BorderFactory.createEtchedBorder(1);
        Border raised = BorderFactory.createEtchedBorder(0);
        CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(pnlPoints).addComponent(this.imgPane)).addGroup(layout.createParallelGroup().addComponent(this.lblSkillDesc));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(pnlPoints)).addGroup(layout.createParallelGroup().addComponent(this.imgPane).addComponent(this.lblSkillDesc));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(1, this.imgPane, this.lblSkillDesc);
        this.addMouseListener(new MouseInfo());
        this.addMouseMotionListener(new MouseInfo());
    }

    @Override
    public void adjustUI() {
        Font fntFText;
        Font fntCombo;
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntButton = UIManager.getDefaults().getFont("Button.font");
        if (fntButton == null) {
            fntButton = fntLabel;
        }
        if ((fntCombo = UIManager.getDefaults().getFont("ComboBox.font")) == null) {
            fntCombo = fntLabel;
        }
        if ((fntFText = UIManager.getDefaults().getFont("FormattedTextField.font")) == null) {
            fntFText = fntLabel;
        }
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntButton = fntButton.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntCombo = fntCombo.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntFText = fntFText.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        if (this.cbMastery == null) {
            this.cbMastery = CLASS_INFOS == null ? new SearchableComboBox() : new SearchableComboBox<MasteryInfo>(CLASS_INFOS);
            this.cbMastery.setEnabled(this.selMastery);
            this.cbMastery.addActionListener(new MasteryListener());
        }
        this.cbMastery.setFont(fntCombo);
        if (this.lblSkillDesc == null) {
            this.lblSkillDesc = new JLabel();
            this.lblSkillDesc.setVerticalTextPosition(1);
            this.lblSkillDesc.setHorizontalAlignment(0);
        }
        this.lblSkillDesc.setFont(fntLabel);
        if (this.lblSkillPoints == null) {
            this.lblSkillPoints = new JLabel();
        }
        this.lblSkillPoints.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_CHAR_POINTS_SKILL"));
        this.lblSkillPoints.setFont(fntLabel);
        if (this.ftSkillPoints == null) {
            this.ftSkillPoints = new JFormattedTextField();
            this.ftSkillPoints.setEditable(false);
        }
        this.ftSkillPoints.setFont(fntFText);
        if (this.btnHelp == null) {
            this.btnHelp = new JButton();
            this.btnHelp.addActionListener(new GDHelpActionListener("08_masteryinfo.html"));
        }
        this.btnHelp.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_HELP"));
        this.btnHelp.setIcon(GDImagePool.iconBtnQuestion24);
        this.btnHelp.setFont(fntButton);
        GDStashFrame.setMnemonic(this.btnHelp, "MNC_HELP");
        if (this.imgPane != null) {
            this.imgPane.adjustUI();
        }
    }

    private JPanel buildSkillPointPanel() {
        JPanel panel = new JPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        if (this.selMastery) {
            hGroup.addGroup(layout.createParallelGroup().addComponent(this.cbMastery)).addGroup(layout.createParallelGroup().addComponent(this.lblSkillPoints)).addGroup(layout.createParallelGroup().addComponent(this.ftSkillPoints)).addGroup(layout.createParallelGroup().addComponent(this.btnHelp));
        } else {
            hGroup.addGroup(layout.createParallelGroup().addComponent(this.cbMastery)).addGroup(layout.createParallelGroup().addComponent(this.lblSkillPoints)).addGroup(layout.createParallelGroup().addComponent(this.ftSkillPoints));
        }
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        if (this.selMastery) {
            vGroup.addGroup(layout.createParallelGroup().addComponent(this.cbMastery).addComponent(this.lblSkillPoints).addComponent(this.ftSkillPoints).addComponent(this.btnHelp));
        } else {
            vGroup.addGroup(layout.createParallelGroup().addComponent(this.cbMastery).addComponent(this.lblSkillPoints).addComponent(this.ftSkillPoints));
        }
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.lblSkillPoints, this.cbMastery);
        layout.linkSize(0, this.lblSkillPoints, this.ftSkillPoints);
        if (this.selMastery) {
            layout.linkSize(0, this.lblSkillPoints, this.btnHelp);
        }
        layout.linkSize(1, this.lblSkillPoints, this.cbMastery);
        layout.linkSize(1, this.lblSkillPoints, this.ftSkillPoints);
        if (this.selMastery) {
            layout.linkSize(1, this.lblSkillPoints, this.btnHelp);
        }
        return panel;
    }

    public void updateConfig() {
        this.setSkillPoints(this.masterySupport.getSkillPoints());
        this.imgPane.updateConfig();
        if (this.selMastery) {
            int p = this.imgPane.getPointsSpent();
            this.masterySupport.setSkillPoints(this.masterySupport.getSkillPoints() + p);
            this.imgPane.setMastery(null);
            if (this.cbMastery != null) {
                DefaultComboBoxModel<MasteryInfo> model = new DefaultComboBoxModel<MasteryInfo>(CLASS_INFOS);
                this.cbMastery.setModel(model);
                this.cbMastery.setSelectedIndex(0);
            }
        } else if (this.cbMastery != null) {
            MasteryInfo info = (MasteryInfo)this.cbMastery.getSelectedItem();
            DefaultComboBoxModel<MasteryInfo> model = new DefaultComboBoxModel<MasteryInfo>(CLASS_INFOS);
            this.cbMastery.setModel(model);
            int index = 0;
            if (info != null) {
                for (int i = 0; i < CLASS_INFOS.length; ++i) {
                    if (!info.id.equals(GDCharMasteryPane.CLASS_INFOS[i].id)) continue;
                    index = i;
                    break;
                }
            }
            this.cbMastery.setSelectedIndex(index);
        }
    }

    public int getPointsForSkill(String skillID) {
        if (this.imgPane == null) {
            return 0;
        }
        return this.imgPane.getPointsForSkill(skillID);
    }

    public void setChar(GDChar gdc) {
        this.gdc = gdc;
        this.imgPane.setChar(gdc);
        this.setSkillPoints(this.masterySupport.getSkillPoints());
    }

    public void setSkillPoints(int points) {
        this.ftSkillPoints.setText(Integer.toString(points));
    }

    public void setMasteryPoints(String skillID, int points) {
        if (this.imgPane == null) {
            return;
        }
        this.imgPane.setMasteryPoints(skillID, points);
    }

    public void updateChar(GDChar gdc) {
        if (gdc == null) {
            return;
        }
        this.imgPane.updateChar(gdc);
    }

    public void setMastery(String masteryID) {
        this.masteryID = masteryID;
        this.imgPane.setMastery(masteryID);
        if (CLASS_INFOS == null) {
            return;
        }
        int index = 0;
        if (masteryID != null) {
            for (int i = 0; i < CLASS_INFOS.length; ++i) {
                if (!GDCharMasteryPane.CLASS_INFOS[i].id.equals(masteryID)) continue;
                index = i;
                break;
            }
        }
        this.cbMastery.setSelectedIndex(index);
    }

    public void resetMastery(String masteryID) {
        if (masteryID == null) {
            return;
        }
        if (!masteryID.equals(this.masteryID)) {
            return;
        }
        this.imgPane.setMastery(null);
    }

    private class MasteryListener
    implements ActionListener {
        private MasteryListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            int i = GDCharMasteryPane.this.cbMastery.getSelectedIndex();
            if (GDCharMasteryPane.this.masteryID != null && !CLASS_INFOS[i].id.equals(GDCharMasteryPane.this.masteryID)) {
                int p = GDCharMasteryPane.this.imgPane.getPointsSpent();
                GDCharMasteryPane.this.masterySupport.setSkillPoints(GDCharMasteryPane.this.masterySupport.getSkillPoints() + p);
            }
            GDCharMasteryPane.this.setMastery(CLASS_INFOS[i].id);
        }
    }

    private class MouseInfo
    extends MouseAdapter {
        private int skillX;
        private int skillY;
        private Timer repeatTimer;
        private boolean repeatFired;
        private boolean suppressClick;

        private MouseInfo() {
        }

        private boolean isInSkillPane(MouseEvent e) {
            int x = e.getX();
            int y = e.getY();
            int cx = GDCharMasteryPane.this.imgPane.getX();
            int cy = GDCharMasteryPane.this.imgPane.getY();
            int cw = GDCharMasteryPane.this.imgPane.getWidth();
            int ch = GDCharMasteryPane.this.imgPane.getHeight();
            return cx <= x && cx + cw >= x && cy <= y && cy + ch >= y;
        }

        private void stopRepeat() {
            if (this.repeatTimer != null) {
                this.repeatTimer.stop();
                this.repeatTimer = null;
            }
        }

        private void repeatStep(boolean isAdd) {
            if (this.repeatTimer == null) {
                return;
            }
            this.repeatFired = true;
            int before = GDCharMasteryPane.this.imgPane.getSkillLevelAt(this.skillX, this.skillY);
            if (before < 0) {
                this.stopRepeat();
                return;
            }
            String s = isAdd ? GDCharMasteryPane.this.imgPane.incSkill(this.skillX, this.skillY) : GDCharMasteryPane.this.imgPane.decSkill(this.skillX, this.skillY);
            if (s == null) {
                s = "";
            }
            GDCharMasteryPane.this.lblSkillDesc.setText(s);
            // 等级无变化说明达到上限或技能点耗尽 停止连点
            if (GDCharMasteryPane.this.imgPane.getSkillLevelAt(this.skillX, this.skillY) == before) {
                this.stopRepeat();
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (!this.isInSkillPane(e)) {
                return;
            }
            this.skillX = e.getX() - GDCharMasteryPane.this.imgPane.getX();
            this.skillY = e.getY() - GDCharMasteryPane.this.imgPane.getY();
            this.repeatFired = false;
            this.suppressClick = false;
            this.stopRepeat();
            boolean isAdd = SwingUtilities.isLeftMouseButton(e);
            this.repeatTimer = new Timer(60, ev -> this.repeatStep(isAdd));
            this.repeatTimer.setInitialDelay(400);
            this.repeatTimer.start();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            // 长按已触发过连点 跳过随后的单击加点
            if (this.repeatFired) {
                this.suppressClick = true;
            }
            this.stopRepeat();
        }

        @Override
        public void mouseExited(MouseEvent e) {
            this.stopRepeat();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            // 拖出技能面板则停止连点
            if (!this.isInSkillPane(e)) {
                this.stopRepeat();
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            int x = e.getX();
            int y = e.getY();
            int cx = GDCharMasteryPane.this.imgPane.getX();
            int cy = GDCharMasteryPane.this.imgPane.getY();
            int cw = GDCharMasteryPane.this.imgPane.getWidth();
            int ch = GDCharMasteryPane.this.imgPane.getHeight();
            if (cx <= x && cx + cw >= x && cy <= y && cy + ch >= y) {
                String s = GDCharMasteryPane.this.imgPane.getSkillDescription(x - cx, y - cy);
                if (s == null) {
                    s = "";
                }
                GDCharMasteryPane.this.lblSkillDesc.setText(s);
                GDCharMasteryPane.this.lblSkillDesc.setVerticalTextPosition(1);
            }
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            // 长按结束后释放产生的单击需要跳过
            if (this.suppressClick) {
                this.suppressClick = false;
                return;
            }
            int x = e.getX();
            int y = e.getY();
            int cx = GDCharMasteryPane.this.imgPane.getX();
            int cy = GDCharMasteryPane.this.imgPane.getY();
            int cw = GDCharMasteryPane.this.imgPane.getWidth();
            int ch = GDCharMasteryPane.this.imgPane.getHeight();
            if (cx <= x && cx + cw >= x && cy <= y && cy + ch >= y) {
                String s = null;
                if (SwingUtilities.isLeftMouseButton(e)) {
                    s = GDCharMasteryPane.this.imgPane.incSkill(x - cx, y - cy);
                }
                if (SwingUtilities.isRightMouseButton(e)) {
                    s = GDCharMasteryPane.this.imgPane.decSkill(x - cx, y - cy);
                }
                if (s == null) {
                    s = "";
                }
                GDCharMasteryPane.this.lblSkillDesc.setText(s);
            }
        }
    }

    public static class MasteryInfo
    implements Comparable<MasteryInfo> {
        public DBClassTable ct;
        public String id;
        public String name;

        public String toString() {
            return this.name;
        }

        public String getID() {
            return this.id;
        }

        public String getMasteryTitle(int genderCode) {
            return this.ct.getMasteryTitle(genderCode);
        }

        @Override
        public int compareTo(MasteryInfo info) {
            if (info == null) {
                return -1;
            }
            return this.name.compareTo(info.name);
        }
    }
}

