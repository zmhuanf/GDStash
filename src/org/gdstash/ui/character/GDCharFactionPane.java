/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.character;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GroupLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharFaction;
import org.gdstash.db.DBEngineGame;
import org.gdstash.db.DBFactionReputation;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.ui.util.SearchableComboBox;
import org.gdstash.util.GDMsgFormatter;

public class GDCharFactionPane
extends AdjustablePanel {
    private static final int FACTION_NONE = -1;
    private static final int FACTION_DEVILS_CROSSING = 1;
    private static final int FACTION_AETHERIALS = 2;
    private static final int FACTION_CHTHONIANS = 3;
    private static final int FACTION_CRONLEYS_GANG = 4;
    private static final int FACTION_BEASTS = 5;
    private static final int FACTION_ROVERS = 6;
    private static final int FACTION_NEUTRAL = 7;
    private static final int FACTION_HOMESTEAD = 8;
    private static final int FACTION_CORRIGAN_MINE = 9;
    private static final int FACTION_THE_OUTCAST = 10;
    private static final int FACTION_DEATHS_VIGIL = 11;
    private static final int FACTION_UNDEAD_ARKOVIA = 12;
    private static final int FACTION_BLACK_LEGION = 13;
    private static final int FACTION_KYMONS_CHOSEN = 14;
    private static final int FACTION_COVEN_UGDENBOG = 15;
    private static final int FACTION_BARROWHOLM = 16;
    private static final int FACTION_MALMOUTH_RESISTANCE = 17;
    private static final int FACTION_AETHERIAL_VANGUARD = 18;
    private static final int FACTION_CULT_BYSMIEL = 19;
    private static final int FACTION_CULT_DREEG = 20;
    private static final int FACTION_CULT_SOLAEL = 21;
    private static final int FACTION_ELDRITCH_HORRORS = 22;
    private static final int FACTION_KURN = 23;
    private static final int FACTION_BLOODHOUND = 24;
    private static final int FACTION_TRAPS = 25;
    private static final int FACTION_DREAD = 26;
    private static final int FACTION_NOKTUKARI = 27;
    private static final int FACTION_UNDEAD_ASTERKARN = 28;
    public static final int[] FACTIONS_VANILLA = new int[]{1, 6, 8, 13, 11, 14, 10, -1, -1, -1, -1, -1, -1, -1, -1, 12, -1, 2, 3, 4, -1, -1, -1, -1, -1, -1};
    public static final int[] FACTIONS_MALMOUTH = new int[]{1, 6, 8, 13, 11, 14, 10, 15, 16, 17, -1, -1, -1, -1, -1, 12, 5, 2, 3, 4, 18, -1, -1, -1, -1, -1};
    public static final int[] FACTIONS_GODS = new int[]{1, 6, 8, 13, 11, 14, 10, 15, 16, 17, 19, 20, 21, -1, -1, 12, 5, 2, 3, 4, 18, 22, -1, -1, -1, -1};
    public static final int[] FACTIONS_ASTERKARN = new int[]{1, 6, 8, 13, 11, 14, 10, 15, 16, 17, 19, 20, 21, 23, 27, 12, 5, 2, 3, 4, 18, 22, 24, 28, 25, 26};
    public static int[] FACTIONS = null;
    private static final int TYPE_REPUTATION_ALL = 1;
    private static final int TYPE_REPUTATION_POSITIVE = 2;
    private static final int TYPE_REPUTATION_NEGATIVE = 3;
    private static int[] minReputationLevels;
    private static String[] factionNegative;
    private static String[] factionPositive;
    private static String[] factionAll;
    private JLabel lblSurvivors;
    private JLabel lblRovers;
    private JLabel lblHomestead;
    private JLabel lblBlackLegion;
    private JLabel lblDeathsVigil;
    private JLabel lblKymonsChosen;
    private JLabel lblOutcast;
    private JLabel lblCovenUgdenbog;
    private JLabel lblBarrowholm;
    private JLabel lblMalmouth;
    private JLabel lblCultBysmiel;
    private JLabel lblCultDreeg;
    private JLabel lblCultSolael;
    private JLabel lblKurn;
    private JLabel lblNoktukari;
    private JLabel lblUndeadArkovia;
    private JLabel lblBeasts;
    private JLabel lblAetherials;
    private JLabel lblChthonians;
    private JLabel lblOutlaws;
    private JLabel lblAetherialVanguard;
    private JLabel lblEldritchHorrors;
    private JLabel lblBloodhound;
    private JLabel lblUndeadAsterkarn;
    private JLabel lblTraps;
    private JLabel lblDread;
    private JComboBox<String> cbSurvivors;
    private JComboBox<String> cbRovers;
    private JComboBox<String> cbHomestead;
    private JComboBox<String> cbBlackLegion;
    private JComboBox<String> cbDeathsVigil;
    private JComboBox<String> cbKymonsChosen;
    private JComboBox<String> cbOutcast;
    private JComboBox<String> cbCovenUgdenbog;
    private JComboBox<String> cbBarrowholm;
    private JComboBox<String> cbMalmouth;
    private JComboBox<String> cbCultBysmiel;
    private JComboBox<String> cbCultDreeg;
    private JComboBox<String> cbCultSolael;
    private JComboBox<String> cbKurn;
    private JComboBox<String> cbNoktukari;
    private JComboBox<String> cbUndeadArkovia;
    private JComboBox<String> cbBeasts;
    private JComboBox<String> cbAetherials;
    private JComboBox<String> cbChthonians;
    private JComboBox<String> cbOutlaws;
    private JComboBox<String> cbAetherialVanguard;
    private JComboBox<String> cbEldritchHorrors;
    private JComboBox<String> cbBloodhound;
    private JComboBox<String> cbUndeadAsterkarn;
    private JComboBox<String> cbTraps;
    private JComboBox<String> cbDread;
    private GDCharFaction.ReputationInfo[] reputations = new GDCharFaction.ReputationInfo[FACTIONS.length];
    private int[] reputationTypes;
    private JComboBox[] cbReputations;
    private boolean skipListener;

    private static void initReputationLevels() {
        List<DBFactionReputation> values;
        boolean defaultRep = true;
        DBEngineGame game = DBEngineGame.get();
        if (game != null && (values = game.getReputationList()).size() >= 8) {
            defaultRep = false;
            GDCharFactionPane.minReputationLevels[0] = values.get(0).getValue();
            GDCharFactionPane.minReputationLevels[1] = values.get(1).getValue();
            GDCharFactionPane.minReputationLevels[2] = values.get(2).getValue();
            GDCharFactionPane.minReputationLevels[3] = -1;
            GDCharFactionPane.minReputationLevels[4] = 0;
            GDCharFactionPane.minReputationLevels[5] = 1;
            GDCharFactionPane.minReputationLevels[6] = values.get(4).getValue();
            GDCharFactionPane.minReputationLevels[7] = values.get(5).getValue();
            GDCharFactionPane.minReputationLevels[8] = values.get(6).getValue();
            GDCharFactionPane.minReputationLevels[9] = values.get(7).getValue();
        }
        if (defaultRep) {
            GDCharFactionPane.minReputationLevels[0] = -20000;
            GDCharFactionPane.minReputationLevels[1] = -8000;
            GDCharFactionPane.minReputationLevels[2] = -1500;
            GDCharFactionPane.minReputationLevels[3] = -1;
            GDCharFactionPane.minReputationLevels[4] = 0;
            GDCharFactionPane.minReputationLevels[5] = 1;
            GDCharFactionPane.minReputationLevels[6] = 1500;
            GDCharFactionPane.minReputationLevels[7] = 5000;
            GDCharFactionPane.minReputationLevels[8] = 10000;
            GDCharFactionPane.minReputationLevels[9] = 25000;
        }
    }

    private static void loadCBText() {
        GDCharFactionPane.factionAll[0] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_NEMESIS");
        GDCharFactionPane.factionAll[1] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_HATED");
        GDCharFactionPane.factionAll[2] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_DESPISED");
        GDCharFactionPane.factionAll[3] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_HOSTILE");
        GDCharFactionPane.factionAll[4] = "";
        GDCharFactionPane.factionAll[5] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_TOLERATED");
        GDCharFactionPane.factionAll[6] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_FRIENDLY");
        GDCharFactionPane.factionAll[7] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_RESPECTED");
        GDCharFactionPane.factionAll[8] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_HONORED");
        GDCharFactionPane.factionAll[9] = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_STATUS_REVERED");
        GDCharFactionPane.factionNegative[0] = factionAll[4];
        GDCharFactionPane.factionNegative[1] = factionAll[3];
        GDCharFactionPane.factionNegative[2] = factionAll[2];
        GDCharFactionPane.factionNegative[3] = factionAll[1];
        GDCharFactionPane.factionNegative[4] = factionAll[0];
        GDCharFactionPane.factionPositive[0] = factionAll[4];
        GDCharFactionPane.factionPositive[1] = factionAll[5];
        GDCharFactionPane.factionPositive[2] = factionAll[6];
        GDCharFactionPane.factionPositive[3] = factionAll[7];
        GDCharFactionPane.factionPositive[4] = factionAll[8];
        GDCharFactionPane.factionPositive[5] = factionAll[9];
    }

    public GDCharFactionPane() {
        for (int i = 0; i < this.reputations.length; ++i) {
            this.reputations[i] = new GDCharFaction.ReputationInfo();
        }
        this.adjustUI();
        this.cbReputations = new SearchableComboBox[FACTIONS.length];
        this.cbReputations[0] = this.cbSurvivors;
        this.cbReputations[1] = this.cbRovers;
        this.cbReputations[2] = this.cbHomestead;
        this.cbReputations[3] = this.cbBlackLegion;
        this.cbReputations[4] = this.cbDeathsVigil;
        this.cbReputations[5] = this.cbKymonsChosen;
        this.cbReputations[6] = this.cbOutcast;
        this.cbReputations[7] = this.cbCovenUgdenbog;
        this.cbReputations[8] = this.cbBarrowholm;
        this.cbReputations[9] = this.cbMalmouth;
        this.cbReputations[10] = this.cbCultBysmiel;
        this.cbReputations[11] = this.cbCultDreeg;
        this.cbReputations[12] = this.cbCultSolael;
        this.cbReputations[13] = this.cbKurn;
        this.cbReputations[14] = this.cbNoktukari;
        this.cbReputations[15] = this.cbUndeadArkovia;
        this.cbReputations[16] = this.cbBeasts;
        this.cbReputations[17] = this.cbAetherials;
        this.cbReputations[18] = this.cbChthonians;
        this.cbReputations[19] = this.cbOutlaws;
        this.cbReputations[20] = this.cbAetherialVanguard;
        this.cbReputations[21] = this.cbEldritchHorrors;
        this.cbReputations[22] = this.cbBloodhound;
        this.cbReputations[23] = this.cbUndeadAsterkarn;
        this.cbReputations[24] = this.cbTraps;
        this.cbReputations[25] = this.cbDread;
        this.reputationTypes = new int[FACTIONS.length];
        this.reputationTypes[0] = 2;
        this.reputationTypes[1] = 2;
        this.reputationTypes[2] = 2;
        this.reputationTypes[3] = 2;
        this.reputationTypes[4] = 1;
        this.reputationTypes[5] = 1;
        this.reputationTypes[6] = 1;
        this.reputationTypes[7] = 2;
        this.reputationTypes[8] = 1;
        this.reputationTypes[9] = 2;
        this.reputationTypes[10] = 2;
        this.reputationTypes[11] = 2;
        this.reputationTypes[12] = 2;
        this.reputationTypes[13] = 2;
        this.reputationTypes[14] = 2;
        this.reputationTypes[15] = 3;
        this.reputationTypes[16] = 3;
        this.reputationTypes[17] = 3;
        this.reputationTypes[18] = 3;
        this.reputationTypes[19] = 3;
        this.reputationTypes[20] = 3;
        this.reputationTypes[21] = 3;
        this.reputationTypes[22] = 3;
        this.reputationTypes[23] = 3;
        this.reputationTypes[24] = 3;
        this.reputationTypes[25] = 3;
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.lblSurvivors).addComponent(this.lblRovers).addComponent(this.lblHomestead).addComponent(this.lblBlackLegion).addComponent(this.lblDeathsVigil).addComponent(this.lblKymonsChosen).addComponent(this.lblOutcast).addComponent(this.lblCovenUgdenbog).addComponent(this.lblBarrowholm).addComponent(this.lblMalmouth).addComponent(this.lblCultBysmiel).addComponent(this.lblCultDreeg).addComponent(this.lblCultSolael).addComponent(this.lblKurn).addComponent(this.lblNoktukari).addComponent(this.lblUndeadArkovia).addComponent(this.lblBeasts).addComponent(this.lblAetherials).addComponent(this.lblChthonians).addComponent(this.lblOutlaws).addComponent(this.lblAetherialVanguard).addComponent(this.lblEldritchHorrors).addComponent(this.lblBloodhound).addComponent(this.lblUndeadAsterkarn).addComponent(this.lblTraps).addComponent(this.lblDread)).addGroup(layout.createParallelGroup().addComponent(this.cbSurvivors).addComponent(this.cbRovers).addComponent(this.cbHomestead).addComponent(this.cbBlackLegion).addComponent(this.cbDeathsVigil).addComponent(this.cbKymonsChosen).addComponent(this.cbOutcast).addComponent(this.cbCovenUgdenbog).addComponent(this.cbBarrowholm).addComponent(this.cbMalmouth).addComponent(this.cbCultBysmiel).addComponent(this.cbCultDreeg).addComponent(this.cbCultSolael).addComponent(this.cbKurn).addComponent(this.cbNoktukari).addComponent(this.cbUndeadArkovia).addComponent(this.cbBeasts).addComponent(this.cbAetherials).addComponent(this.cbChthonians).addComponent(this.cbOutlaws).addComponent(this.cbAetherialVanguard).addComponent(this.cbEldritchHorrors).addComponent(this.cbBloodhound).addComponent(this.cbUndeadAsterkarn).addComponent(this.cbTraps).addComponent(this.cbDread));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.lblSurvivors).addComponent(this.cbSurvivors)).addGroup(layout.createParallelGroup().addComponent(this.lblRovers).addComponent(this.cbRovers)).addGroup(layout.createParallelGroup().addComponent(this.lblHomestead).addComponent(this.cbHomestead)).addGroup(layout.createParallelGroup().addComponent(this.lblBlackLegion).addComponent(this.cbBlackLegion)).addGroup(layout.createParallelGroup().addComponent(this.lblDeathsVigil).addComponent(this.cbDeathsVigil)).addGroup(layout.createParallelGroup().addComponent(this.lblKymonsChosen).addComponent(this.cbKymonsChosen)).addGroup(layout.createParallelGroup().addComponent(this.lblOutcast).addComponent(this.cbOutcast)).addGroup(layout.createParallelGroup().addComponent(this.lblCovenUgdenbog).addComponent(this.cbCovenUgdenbog)).addGroup(layout.createParallelGroup().addComponent(this.lblBarrowholm).addComponent(this.cbBarrowholm)).addGroup(layout.createParallelGroup().addComponent(this.lblMalmouth).addComponent(this.cbMalmouth)).addGroup(layout.createParallelGroup().addComponent(this.lblCultBysmiel).addComponent(this.cbCultBysmiel)).addGroup(layout.createParallelGroup().addComponent(this.lblCultDreeg).addComponent(this.cbCultDreeg)).addGroup(layout.createParallelGroup().addComponent(this.lblCultSolael).addComponent(this.cbCultSolael)).addGroup(layout.createParallelGroup().addComponent(this.lblKurn).addComponent(this.cbKurn)).addGroup(layout.createParallelGroup().addComponent(this.lblNoktukari).addComponent(this.cbNoktukari)).addGroup(layout.createParallelGroup().addComponent(this.lblUndeadArkovia).addComponent(this.cbUndeadArkovia)).addGroup(layout.createParallelGroup().addComponent(this.lblBeasts).addComponent(this.cbBeasts)).addGroup(layout.createParallelGroup().addComponent(this.lblAetherials).addComponent(this.cbAetherials)).addGroup(layout.createParallelGroup().addComponent(this.lblChthonians).addComponent(this.cbChthonians)).addGroup(layout.createParallelGroup().addComponent(this.lblOutlaws).addComponent(this.cbOutlaws)).addGroup(layout.createParallelGroup().addComponent(this.lblAetherialVanguard).addComponent(this.cbAetherialVanguard)).addGroup(layout.createParallelGroup().addComponent(this.lblEldritchHorrors).addComponent(this.cbEldritchHorrors)).addGroup(layout.createParallelGroup().addComponent(this.lblBloodhound).addComponent(this.cbBloodhound)).addGroup(layout.createParallelGroup().addComponent(this.lblUndeadAsterkarn).addComponent(this.cbUndeadAsterkarn)).addGroup(layout.createParallelGroup().addComponent(this.lblTraps).addComponent(this.cbTraps)).addGroup(layout.createParallelGroup().addComponent(this.lblDread).addComponent(this.cbDread));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.lblSurvivors, this.lblRovers);
        layout.linkSize(0, this.lblSurvivors, this.lblHomestead);
        layout.linkSize(0, this.lblSurvivors, this.lblBlackLegion);
        layout.linkSize(0, this.lblSurvivors, this.lblDeathsVigil);
        layout.linkSize(0, this.lblSurvivors, this.lblKymonsChosen);
        layout.linkSize(0, this.lblSurvivors, this.lblOutcast);
        layout.linkSize(0, this.lblSurvivors, this.lblCovenUgdenbog);
        layout.linkSize(0, this.lblSurvivors, this.lblBarrowholm);
        layout.linkSize(0, this.lblSurvivors, this.lblMalmouth);
        layout.linkSize(0, this.lblSurvivors, this.lblCultBysmiel);
        layout.linkSize(0, this.lblSurvivors, this.lblCultDreeg);
        layout.linkSize(0, this.lblSurvivors, this.lblCultSolael);
        layout.linkSize(0, this.lblSurvivors, this.lblKurn);
        layout.linkSize(0, this.lblSurvivors, this.lblNoktukari);
        layout.linkSize(0, this.lblSurvivors, this.lblUndeadArkovia);
        layout.linkSize(0, this.lblSurvivors, this.lblBeasts);
        layout.linkSize(0, this.lblSurvivors, this.lblAetherials);
        layout.linkSize(0, this.lblSurvivors, this.lblChthonians);
        layout.linkSize(0, this.lblSurvivors, this.lblOutlaws);
        layout.linkSize(0, this.lblSurvivors, this.lblAetherialVanguard);
        layout.linkSize(0, this.lblSurvivors, this.lblEldritchHorrors);
        layout.linkSize(0, this.lblSurvivors, this.lblBloodhound);
        layout.linkSize(0, this.lblSurvivors, this.lblUndeadAsterkarn);
        layout.linkSize(0, this.lblSurvivors, this.lblTraps);
        layout.linkSize(0, this.lblSurvivors, this.lblDread);
        layout.linkSize(0, this.lblSurvivors, this.cbSurvivors);
        layout.linkSize(0, this.lblSurvivors, this.cbRovers);
        layout.linkSize(0, this.lblSurvivors, this.cbHomestead);
        layout.linkSize(0, this.lblSurvivors, this.cbBlackLegion);
        layout.linkSize(0, this.lblSurvivors, this.cbDeathsVigil);
        layout.linkSize(0, this.lblSurvivors, this.cbKymonsChosen);
        layout.linkSize(0, this.lblSurvivors, this.cbOutcast);
        layout.linkSize(0, this.lblSurvivors, this.cbCovenUgdenbog);
        layout.linkSize(0, this.lblSurvivors, this.cbBarrowholm);
        layout.linkSize(0, this.lblSurvivors, this.cbMalmouth);
        layout.linkSize(0, this.lblSurvivors, this.cbCultBysmiel);
        layout.linkSize(0, this.lblSurvivors, this.cbCultDreeg);
        layout.linkSize(0, this.lblSurvivors, this.cbCultSolael);
        layout.linkSize(0, this.lblSurvivors, this.cbKurn);
        layout.linkSize(0, this.lblSurvivors, this.cbNoktukari);
        layout.linkSize(0, this.lblSurvivors, this.cbUndeadArkovia);
        layout.linkSize(0, this.lblSurvivors, this.cbBeasts);
        layout.linkSize(0, this.lblSurvivors, this.cbAetherials);
        layout.linkSize(0, this.lblSurvivors, this.cbChthonians);
        layout.linkSize(0, this.lblSurvivors, this.cbOutlaws);
        layout.linkSize(0, this.lblSurvivors, this.cbAetherialVanguard);
        layout.linkSize(0, this.lblSurvivors, this.cbEldritchHorrors);
        layout.linkSize(0, this.lblSurvivors, this.cbBloodhound);
        layout.linkSize(0, this.lblSurvivors, this.cbUndeadAsterkarn);
        layout.linkSize(0, this.lblSurvivors, this.cbTraps);
        layout.linkSize(0, this.lblSurvivors, this.cbDread);
        layout.linkSize(1, this.lblSurvivors, this.lblRovers);
        layout.linkSize(1, this.lblSurvivors, this.lblHomestead);
        layout.linkSize(1, this.lblSurvivors, this.lblBlackLegion);
        layout.linkSize(1, this.lblSurvivors, this.lblDeathsVigil);
        layout.linkSize(1, this.lblSurvivors, this.lblKymonsChosen);
        layout.linkSize(1, this.lblSurvivors, this.lblOutcast);
        layout.linkSize(1, this.lblSurvivors, this.lblCovenUgdenbog);
        layout.linkSize(1, this.lblSurvivors, this.lblBarrowholm);
        layout.linkSize(1, this.lblSurvivors, this.lblMalmouth);
        layout.linkSize(1, this.lblSurvivors, this.lblCultBysmiel);
        layout.linkSize(1, this.lblSurvivors, this.lblCultDreeg);
        layout.linkSize(1, this.lblSurvivors, this.lblCultSolael);
        layout.linkSize(1, this.lblSurvivors, this.lblKurn);
        layout.linkSize(1, this.lblSurvivors, this.lblNoktukari);
        layout.linkSize(1, this.lblSurvivors, this.lblUndeadArkovia);
        layout.linkSize(1, this.lblSurvivors, this.lblBeasts);
        layout.linkSize(1, this.lblSurvivors, this.lblAetherials);
        layout.linkSize(1, this.lblSurvivors, this.lblChthonians);
        layout.linkSize(1, this.lblSurvivors, this.lblOutlaws);
        layout.linkSize(1, this.lblSurvivors, this.lblAetherialVanguard);
        layout.linkSize(1, this.lblSurvivors, this.lblEldritchHorrors);
        layout.linkSize(1, this.lblSurvivors, this.lblBloodhound);
        layout.linkSize(1, this.lblSurvivors, this.lblUndeadAsterkarn);
        layout.linkSize(1, this.lblSurvivors, this.lblTraps);
        layout.linkSize(1, this.lblSurvivors, this.lblDread);
        layout.linkSize(1, this.lblSurvivors, this.cbSurvivors);
        layout.linkSize(1, this.lblSurvivors, this.cbRovers);
        layout.linkSize(1, this.lblSurvivors, this.cbHomestead);
        layout.linkSize(1, this.lblSurvivors, this.cbBlackLegion);
        layout.linkSize(1, this.lblSurvivors, this.cbDeathsVigil);
        layout.linkSize(1, this.lblSurvivors, this.cbKymonsChosen);
        layout.linkSize(1, this.lblSurvivors, this.cbOutcast);
        layout.linkSize(1, this.lblSurvivors, this.cbCovenUgdenbog);
        layout.linkSize(1, this.lblSurvivors, this.cbBarrowholm);
        layout.linkSize(1, this.lblSurvivors, this.cbMalmouth);
        layout.linkSize(1, this.lblSurvivors, this.cbCultBysmiel);
        layout.linkSize(1, this.lblSurvivors, this.cbCultDreeg);
        layout.linkSize(1, this.lblSurvivors, this.cbCultSolael);
        layout.linkSize(1, this.lblSurvivors, this.cbKurn);
        layout.linkSize(1, this.lblSurvivors, this.cbNoktukari);
        layout.linkSize(1, this.lblSurvivors, this.cbUndeadArkovia);
        layout.linkSize(1, this.lblSurvivors, this.cbBeasts);
        layout.linkSize(1, this.lblSurvivors, this.cbAetherials);
        layout.linkSize(1, this.lblSurvivors, this.cbChthonians);
        layout.linkSize(1, this.lblSurvivors, this.cbOutlaws);
        layout.linkSize(1, this.lblSurvivors, this.cbAetherialVanguard);
        layout.linkSize(1, this.lblSurvivors, this.cbEldritchHorrors);
        layout.linkSize(1, this.lblSurvivors, this.cbBloodhound);
        layout.linkSize(1, this.lblSurvivors, this.cbUndeadAsterkarn);
        layout.linkSize(1, this.lblSurvivors, this.cbTraps);
        layout.linkSize(1, this.lblSurvivors, this.cbDread);
    }

    @Override
    public void adjustUI() {
        Font fntBorder;
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntCombo = UIManager.getDefaults().getFont("ComboBox.font");
        if (fntCombo == null) {
            fntCombo = fntLabel;
        }
        if ((fntBorder = UIManager.getDefaults().getFont("TitledBorder.font")) == null) {
            fntBorder = fntLabel;
        }
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntCombo = fntCombo.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntBorder = fntBorder.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        Border lowered = BorderFactory.createEtchedBorder(1);
        Border raised = BorderFactory.createEtchedBorder(0);
        CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
        TitledBorder text = BorderFactory.createTitledBorder(compound, GDMsgFormatter.getString(GDMsgFormatter.rbGD, "TXT_FACTIONS"));
        text.setTitleFont(fntBorder);
        this.setBorder(text);
        GDCharFactionPane.loadCBText();
        if (this.lblSurvivors == null) {
            this.lblSurvivors = new JLabel();
        }
        this.lblSurvivors.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_DEVILS_CROSSING"));
        this.lblSurvivors.setFont(fntLabel);
        if (this.lblRovers == null) {
            this.lblRovers = new JLabel();
        }
        this.lblRovers.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_ROVERS"));
        this.lblRovers.setFont(fntLabel);
        if (this.lblHomestead == null) {
            this.lblHomestead = new JLabel();
        }
        this.lblHomestead.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_HOMESTEAD"));
        this.lblHomestead.setFont(fntLabel);
        if (this.lblBlackLegion == null) {
            this.lblBlackLegion = new JLabel();
        }
        this.lblBlackLegion.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_BLACK_LEGION"));
        this.lblBlackLegion.setFont(fntLabel);
        if (this.lblDeathsVigil == null) {
            this.lblDeathsVigil = new JLabel();
        }
        this.lblDeathsVigil.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_DEATHS_VIGIL"));
        this.lblDeathsVigil.setFont(fntLabel);
        if (this.lblKymonsChosen == null) {
            this.lblKymonsChosen = new JLabel();
        }
        this.lblKymonsChosen.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_KYMONS_CHOSEN"));
        this.lblKymonsChosen.setFont(fntLabel);
        if (this.lblOutcast == null) {
            this.lblOutcast = new JLabel();
        }
        this.lblOutcast.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_OUTCAST"));
        this.lblOutcast.setFont(fntLabel);
        if (this.lblCovenUgdenbog == null) {
            this.lblCovenUgdenbog = new JLabel();
        }
        this.lblCovenUgdenbog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_COVEN_UGDENBOG"));
        this.lblCovenUgdenbog.setFont(fntLabel);
        this.lblCovenUgdenbog.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.lblBarrowholm == null) {
            this.lblBarrowholm = new JLabel();
        }
        this.lblBarrowholm.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_BARROWHOLM"));
        this.lblBarrowholm.setFont(fntLabel);
        this.lblBarrowholm.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.lblMalmouth == null) {
            this.lblMalmouth = new JLabel();
        }
        this.lblMalmouth.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_MALMOUTH_RESISTANCE"));
        this.lblMalmouth.setFont(fntLabel);
        this.lblMalmouth.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.lblCultBysmiel == null) {
            this.lblCultBysmiel = new JLabel();
        }
        this.lblCultBysmiel.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_CULT_BYSMIEL"));
        this.lblCultBysmiel.setFont(fntLabel);
        this.lblCultBysmiel.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.lblCultDreeg == null) {
            this.lblCultDreeg = new JLabel();
        }
        this.lblCultDreeg.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_CULT_DREEG"));
        this.lblCultDreeg.setFont(fntLabel);
        this.lblCultDreeg.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.lblCultSolael == null) {
            this.lblCultSolael = new JLabel();
        }
        this.lblCultSolael.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_CULT_SOLAEL"));
        this.lblCultSolael.setFont(fntLabel);
        this.lblCultSolael.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.lblKurn == null) {
            this.lblKurn = new JLabel();
        }
        this.lblKurn.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_KURN"));
        this.lblKurn.setFont(fntLabel);
        this.lblKurn.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.lblNoktukari == null) {
            this.lblNoktukari = new JLabel();
        }
        this.lblNoktukari.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_NOKTUKARI"));
        this.lblNoktukari.setFont(fntLabel);
        this.lblNoktukari.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.lblUndeadArkovia == null) {
            this.lblUndeadArkovia = new JLabel();
        }
        this.lblUndeadArkovia.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_UNDEAD_ARKOVIA"));
        this.lblUndeadArkovia.setFont(fntLabel);
        if (this.lblBeasts == null) {
            this.lblBeasts = new JLabel();
        }
        this.lblBeasts.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_BEASTS"));
        this.lblBeasts.setFont(fntLabel);
        this.lblBeasts.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.lblAetherials == null) {
            this.lblAetherials = new JLabel();
        }
        this.lblAetherials.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_AETHERIALS"));
        this.lblAetherials.setFont(fntLabel);
        if (this.lblChthonians == null) {
            this.lblChthonians = new JLabel();
        }
        this.lblChthonians.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_CHTHONIANS"));
        this.lblChthonians.setFont(fntLabel);
        if (this.lblOutlaws == null) {
            this.lblOutlaws = new JLabel();
        }
        this.lblOutlaws.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_CRONLEYS_GANG"));
        this.lblOutlaws.setFont(fntLabel);
        if (this.lblAetherialVanguard == null) {
            this.lblAetherialVanguard = new JLabel();
        }
        this.lblAetherialVanguard.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_AETHERIAL_VANGUARD"));
        this.lblAetherialVanguard.setFont(fntLabel);
        this.lblAetherialVanguard.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.lblEldritchHorrors == null) {
            this.lblEldritchHorrors = new JLabel();
        }
        this.lblEldritchHorrors.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_ELDRITCH_HORRORS"));
        this.lblEldritchHorrors.setFont(fntLabel);
        this.lblEldritchHorrors.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.lblBloodhound == null) {
            this.lblBloodhound = new JLabel();
        }
        this.lblBloodhound.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_BLOODHOUND"));
        this.lblBloodhound.setFont(fntLabel);
        this.lblBloodhound.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.lblUndeadAsterkarn == null) {
            this.lblUndeadAsterkarn = new JLabel();
        }
        this.lblUndeadAsterkarn.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_UNDEAD_ASTERKARN"));
        this.lblUndeadAsterkarn.setFont(fntLabel);
        if (this.lblTraps == null) {
            this.lblTraps = new JLabel();
        }
        this.lblTraps.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_TRAPS"));
        this.lblTraps.setFont(fntLabel);
        this.lblTraps.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.lblDread == null) {
            this.lblDread = new JLabel();
        }
        this.lblDread.setText(GDMsgFormatter.getString(GDMsgFormatter.rbGD, "FACTION_DREAD"));
        this.lblDread.setFont(fntLabel);
        this.lblDread.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.cbSurvivors == null) {
            this.cbSurvivors = new SearchableComboBox<String>(factionPositive);
            this.cbSurvivors.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbSurvivors);
        }
        this.cbSurvivors.setFont(fntCombo);
        if (this.cbRovers == null) {
            this.cbRovers = new SearchableComboBox<String>(factionPositive);
            this.cbRovers.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbRovers);
        }
        this.cbRovers.setFont(fntCombo);
        if (this.cbHomestead == null) {
            this.cbHomestead = new SearchableComboBox<String>(factionPositive);
            this.cbHomestead.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbHomestead);
        }
        this.cbHomestead.setFont(fntCombo);
        if (this.cbBlackLegion == null) {
            this.cbBlackLegion = new SearchableComboBox<String>(factionPositive);
            this.cbBlackLegion.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbBlackLegion);
        }
        this.cbBlackLegion.setFont(fntCombo);
        if (this.cbDeathsVigil == null) {
            this.cbDeathsVigil = new SearchableComboBox<String>(factionAll);
            this.cbDeathsVigil.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbDeathsVigil);
        }
        this.cbDeathsVigil.setFont(fntCombo);
        if (this.cbKymonsChosen == null) {
            this.cbKymonsChosen = new SearchableComboBox<String>(factionAll);
            this.cbKymonsChosen.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbKymonsChosen);
        }
        this.cbKymonsChosen.setFont(fntCombo);
        if (this.cbOutcast == null) {
            this.cbOutcast = new SearchableComboBox<String>(factionAll);
            this.cbOutcast.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbOutcast);
        }
        this.cbOutcast.setFont(fntCombo);
        if (this.cbCovenUgdenbog == null) {
            this.cbCovenUgdenbog = new SearchableComboBox<String>(factionAll);
            this.cbCovenUgdenbog.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbCovenUgdenbog);
        }
        this.cbCovenUgdenbog.setFont(fntCombo);
        this.cbCovenUgdenbog.setEnabled(GDStashFrame.expansionAshesOfMalmouth);
        this.cbCovenUgdenbog.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.cbBarrowholm == null) {
            this.cbBarrowholm = new SearchableComboBox<String>(factionAll);
            this.cbBarrowholm.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbBarrowholm);
        }
        this.cbBarrowholm.setFont(fntCombo);
        this.cbBarrowholm.setEnabled(GDStashFrame.expansionAshesOfMalmouth);
        this.cbBarrowholm.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.cbMalmouth == null) {
            this.cbMalmouth = new SearchableComboBox<String>(factionAll);
            this.cbMalmouth.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbMalmouth);
        }
        this.cbMalmouth.setFont(fntCombo);
        this.cbMalmouth.setEnabled(GDStashFrame.expansionAshesOfMalmouth);
        this.cbMalmouth.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.cbCultBysmiel == null) {
            this.cbCultBysmiel = new SearchableComboBox<String>(factionPositive);
            this.cbCultBysmiel.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbCultBysmiel);
        }
        this.cbCultBysmiel.setFont(fntCombo);
        this.cbCultBysmiel.setEnabled(GDStashFrame.expansionForgottenGods);
        this.cbCultBysmiel.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.cbCultDreeg == null) {
            this.cbCultDreeg = new SearchableComboBox<String>(factionPositive);
            this.cbCultDreeg.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbCultDreeg);
        }
        this.cbCultDreeg.setFont(fntCombo);
        this.cbCultDreeg.setEnabled(GDStashFrame.expansionForgottenGods);
        this.cbCultDreeg.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.cbCultSolael == null) {
            this.cbCultSolael = new SearchableComboBox<String>(factionPositive);
            this.cbCultSolael.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbCultSolael);
        }
        this.cbCultSolael.setFont(fntCombo);
        this.cbCultSolael.setEnabled(GDStashFrame.expansionForgottenGods);
        this.cbCultSolael.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.cbKurn == null) {
            this.cbKurn = new SearchableComboBox<String>(factionPositive);
            this.cbKurn.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbKurn);
        }
        this.cbKurn.setFont(fntCombo);
        this.cbKurn.setEnabled(GDStashFrame.expansionFangsOfAsterkarn);
        this.cbKurn.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.cbNoktukari == null) {
            this.cbNoktukari = new SearchableComboBox<String>(factionPositive);
            this.cbNoktukari.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbNoktukari);
        }
        this.cbNoktukari.setFont(fntCombo);
        this.cbNoktukari.setEnabled(GDStashFrame.expansionFangsOfAsterkarn);
        this.cbNoktukari.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.cbUndeadArkovia == null) {
            this.cbUndeadArkovia = new SearchableComboBox<String>(factionNegative);
            this.cbUndeadArkovia.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbUndeadArkovia);
        }
        this.cbUndeadArkovia.setFont(fntCombo);
        if (this.cbBeasts == null) {
            this.cbBeasts = new SearchableComboBox<String>(factionNegative);
            this.cbBeasts.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbBeasts);
        }
        this.cbBeasts.setFont(fntCombo);
        this.cbBeasts.setEnabled(GDStashFrame.expansionAshesOfMalmouth);
        this.cbBeasts.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.cbAetherials == null) {
            this.cbAetherials = new SearchableComboBox<String>(factionNegative);
            this.cbAetherials.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbAetherials);
        }
        this.cbAetherials.setFont(fntCombo);
        if (this.cbChthonians == null) {
            this.cbChthonians = new SearchableComboBox<String>(factionNegative);
            this.cbChthonians.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbChthonians);
        }
        this.cbChthonians.setFont(fntCombo);
        if (this.cbOutlaws == null) {
            this.cbOutlaws = new SearchableComboBox<String>(factionNegative);
            this.cbOutlaws.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbOutlaws);
        }
        this.cbOutlaws.setFont(fntCombo);
        if (this.cbAetherialVanguard == null) {
            this.cbAetherialVanguard = new SearchableComboBox<String>(factionNegative);
            this.cbAetherialVanguard.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbAetherialVanguard);
        }
        this.cbAetherialVanguard.setFont(fntCombo);
        this.cbAetherialVanguard.setEnabled(GDStashFrame.expansionAshesOfMalmouth);
        this.cbAetherialVanguard.setVisible(GDStashFrame.expansionAshesOfMalmouth);
        if (this.cbEldritchHorrors == null) {
            this.cbEldritchHorrors = new SearchableComboBox<String>(factionNegative);
            this.cbEldritchHorrors.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbEldritchHorrors);
        }
        this.cbEldritchHorrors.setFont(fntCombo);
        this.cbEldritchHorrors.setEnabled(GDStashFrame.expansionForgottenGods);
        this.cbEldritchHorrors.setVisible(GDStashFrame.expansionForgottenGods);
        if (this.cbBloodhound == null) {
            this.cbBloodhound = new SearchableComboBox<String>(factionNegative);
            this.cbBloodhound.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbBloodhound);
        }
        this.cbBloodhound.setFont(fntCombo);
        this.cbBloodhound.setEnabled(GDStashFrame.expansionFangsOfAsterkarn);
        this.cbBloodhound.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.cbUndeadAsterkarn == null) {
            this.cbUndeadAsterkarn = new SearchableComboBox<String>(factionNegative);
            this.cbUndeadAsterkarn.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbUndeadAsterkarn);
        }
        this.cbUndeadAsterkarn.setFont(fntCombo);
        if (this.cbTraps == null) {
            this.cbTraps = new SearchableComboBox<String>(factionNegative);
            this.cbTraps.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbTraps);
        }
        this.cbTraps.setFont(fntCombo);
        this.cbTraps.setEnabled(GDStashFrame.expansionFangsOfAsterkarn);
        this.cbTraps.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
        if (this.cbDread == null) {
            this.cbDread = new SearchableComboBox<String>(factionNegative);
            this.cbDread.addActionListener(new ReputationListener());
        } else {
            this.updateLanguage(this.cbDread);
        }
        this.cbDread.setFont(fntCombo);
        this.cbDread.setEnabled(GDStashFrame.expansionFangsOfAsterkarn);
        this.cbDread.setVisible(GDStashFrame.expansionFangsOfAsterkarn);
    }

    private void updateLanguage(JComboBox<String> cb) {
        this.skipListener = true;
        for (int i = 0; i < this.cbReputations.length; ++i) {
            if (cb != this.cbReputations[i]) continue;
            int index = cb.getSelectedIndex();
            cb.removeAllItems();
            String[] factions = factionAll;
            switch (this.reputationTypes[i]) {
                case 2: {
                    factions = factionPositive;
                    break;
                }
                case 3: {
                    factions = factionNegative;
                }
            }
            for (int j = 0; j < factions.length; ++j) {
                cb.addItem(factions[j]);
            }
            cb.setSelectedIndex(index);
        }
        this.skipListener = false;
    }

    private void fillReputation(JComboBox cb) {
        int index = cb.getSelectedIndex();
        for (int i = 0; i < this.cbReputations.length; ++i) {
            if (cb != this.cbReputations[i]) continue;
            switch (this.reputationTypes[i]) {
                case 1: {
                    this.reputations[i].value = this.getReputationAll(index);
                    break;
                }
                case 2: {
                    this.reputations[i].value = this.getReputationPositive(index);
                    break;
                }
                case 3: {
                    this.reputations[i].value = this.getReputationNegative(index);
                }
            }
            this.reputations[i].changed = true;
            return;
        }
    }

    private int getReputationAll(int index) {
        return minReputationLevels[index];
    }

    private int getReputationNegative(int index) {
        return minReputationLevels[4 - index];
    }

    private int getReputationPositive(int index) {
        return minReputationLevels[index + 4];
    }

    private void setReputationAll(JComboBox cb, int reputation) {
        int i;
        for (i = 0; i < 4; ++i) {
            if (reputation > minReputationLevels[i]) continue;
            cb.setSelectedIndex(i);
            return;
        }
        for (i = 9; i > 4; --i) {
            if (reputation < minReputationLevels[i]) continue;
            cb.setSelectedIndex(i);
            return;
        }
        cb.setSelectedIndex(4);
    }

    private void setReputationNegative(JComboBox cb, int reputation) {
        for (int i = 0; i < 4; ++i) {
            if (reputation > minReputationLevels[i]) continue;
            cb.setSelectedIndex(4 - i);
            return;
        }
        cb.setSelectedIndex(0);
    }

    private void setReputationPositive(JComboBox cb, int reputation) {
        for (int i = 9; i > 4; --i) {
            if (reputation < minReputationLevels[i]) continue;
            cb.setSelectedIndex(i - 4);
            return;
        }
        cb.setSelectedIndex(0);
    }

    private void adjustReputationValues(int faction, JComboBox<String> jcb) {
        this.reputationTypes[faction] = 1;
        if (this.reputations[faction].value < 0) {
            this.reputationTypes[faction] = 3;
        }
        if (this.reputations[faction].value > 0) {
            this.reputationTypes[faction] = 2;
        }
        DefaultComboBoxModel<String> model = null;
        switch (this.reputationTypes[faction]) {
            case 3: {
                model = new DefaultComboBoxModel<String>(factionNegative);
                break;
            }
            case 2: {
                model = new DefaultComboBoxModel<String>(factionPositive);
                break;
            }
            default: {
                model = new DefaultComboBoxModel<String>(factionAll);
            }
        }
        jcb.setModel(model);
        switch (this.reputationTypes[faction]) {
            case 3: {
                this.setReputationNegative(jcb, this.reputations[faction].value);
                break;
            }
            case 2: {
                this.setReputationPositive(jcb, this.reputations[faction].value);
                break;
            }
            default: {
                this.setReputationAll(jcb, this.reputations[faction].value);
            }
        }
    }

    public void setChar(GDChar gdc) {
        this.skipListener = true;
        boolean expAoM = GDStashFrame.expansionAshesOfMalmouth;
        boolean expFG = GDStashFrame.expansionForgottenGods;
        boolean expFoA = GDStashFrame.expansionFangsOfAsterkarn;
        if (gdc == null) {
            for (int i = 0; i < this.reputations.length; ++i) {
                this.reputations[i].value = 0;
                this.reputations[i].changed = false;
            }
        } else {
            int[] reps = gdc.getFactionReputations();
            for (int i = 0; i < this.reputations.length; ++i) {
                this.reputations[i].value = i < reps.length ? reps[i] : 0;
                this.reputations[i].changed = false;
            }
            expFoA = gdc.isFangsOfAsterkarnChar();
            expFG = expFoA || gdc.isForgottenGodsChar();
            boolean bl = expAoM = expFG || gdc.isAsheshOfMalmouthChar();
        }
        FACTIONS = expFoA ? FACTIONS_ASTERKARN : (expFG ? FACTIONS_GODS : (expAoM ? FACTIONS_MALMOUTH : FACTIONS_VANILLA));
        this.lblCovenUgdenbog.setVisible(expAoM);
        this.cbCovenUgdenbog.setEnabled(expAoM);
        this.cbCovenUgdenbog.setVisible(expAoM);
        this.lblBarrowholm.setVisible(expAoM);
        this.cbBarrowholm.setEnabled(expAoM);
        this.cbBarrowholm.setVisible(expAoM);
        this.lblMalmouth.setVisible(expAoM);
        this.cbMalmouth.setEnabled(expAoM);
        this.cbMalmouth.setVisible(expAoM);
        this.lblBeasts.setVisible(expAoM);
        this.cbBeasts.setEnabled(expAoM);
        this.cbBeasts.setVisible(expAoM);
        this.lblAetherialVanguard.setVisible(expAoM);
        this.cbAetherialVanguard.setEnabled(expAoM);
        this.cbAetherialVanguard.setVisible(expAoM);
        this.lblCultBysmiel.setVisible(expFG);
        this.cbCultBysmiel.setEnabled(expFG);
        this.cbCultBysmiel.setVisible(expFG);
        this.lblCultDreeg.setVisible(expFG);
        this.cbCultDreeg.setEnabled(expFG);
        this.cbCultDreeg.setVisible(expFG);
        this.lblCultSolael.setVisible(expFG);
        this.cbCultSolael.setEnabled(expFG);
        this.cbCultSolael.setVisible(expFG);
        this.lblEldritchHorrors.setVisible(expFG);
        this.cbEldritchHorrors.setEnabled(expFG);
        this.cbEldritchHorrors.setVisible(expFG);
        this.lblKurn.setVisible(expFoA);
        this.cbKurn.setEnabled(expFoA);
        this.cbKurn.setVisible(expFoA);
        this.lblNoktukari.setVisible(expFoA);
        this.cbNoktukari.setEnabled(expFoA);
        this.cbNoktukari.setVisible(expFoA);
        this.lblUndeadAsterkarn.setVisible(expFoA);
        this.cbUndeadAsterkarn.setEnabled(expFoA);
        this.cbUndeadAsterkarn.setVisible(expFoA);
        this.lblBloodhound.setVisible(expFoA);
        this.cbBloodhound.setEnabled(expFoA);
        this.cbBloodhound.setVisible(expFoA);
        this.lblTraps.setVisible(expFoA);
        this.cbTraps.setEnabled(expFoA);
        this.cbTraps.setVisible(expFoA);
        this.lblDread.setVisible(expFoA);
        this.cbDread.setEnabled(expFoA);
        this.cbDread.setVisible(expFoA);
        Object model = null;
        this.setReputationPositive(this.cbSurvivors, this.reputations[0].value);
        this.setReputationPositive(this.cbRovers, this.reputations[1].value);
        this.setReputationPositive(this.cbHomestead, this.reputations[2].value);
        this.setReputationPositive(this.cbBlackLegion, this.reputations[3].value);
        this.setReputationAll(this.cbDeathsVigil, this.reputations[4].value);
        this.setReputationAll(this.cbKymonsChosen, this.reputations[5].value);
        this.setReputationAll(this.cbOutcast, this.reputations[6].value);
        this.setReputationPositive(this.cbCovenUgdenbog, this.reputations[7].value);
        this.setReputationAll(this.cbBarrowholm, this.reputations[8].value);
        this.setReputationPositive(this.cbMalmouth, this.reputations[9].value);
        this.setReputationPositive(this.cbCultBysmiel, this.reputations[10].value);
        this.setReputationPositive(this.cbCultDreeg, this.reputations[11].value);
        this.setReputationPositive(this.cbCultSolael, this.reputations[12].value);
        this.setReputationPositive(this.cbKurn, this.reputations[13].value);
        this.setReputationPositive(this.cbNoktukari, this.reputations[14].value);
        this.setReputationNegative(this.cbUndeadArkovia, this.reputations[15].value);
        this.setReputationNegative(this.cbBeasts, this.reputations[16].value);
        this.setReputationNegative(this.cbAetherials, this.reputations[17].value);
        this.setReputationNegative(this.cbChthonians, this.reputations[18].value);
        this.setReputationNegative(this.cbOutlaws, this.reputations[19].value);
        this.setReputationNegative(this.cbAetherialVanguard, this.reputations[20].value);
        this.setReputationNegative(this.cbEldritchHorrors, this.reputations[21].value);
        this.setReputationNegative(this.cbBloodhound, this.reputations[22].value);
        this.setReputationNegative(this.cbTraps, this.reputations[23].value);
        this.setReputationNegative(this.cbDread, this.reputations[24].value);
        this.skipListener = false;
    }

    public void updateChar(GDChar gdc) {
        if (gdc == null) {
            return;
        }
        gdc.setFactionReputations(this.reputations);
        for (int i = 0; i < this.reputations.length; ++i) {
            this.reputations[i].changed = false;
        }
    }

    public void updateConfig() {
        GDCharFactionPane.initReputationLevels();
        GDCharFactionPane.loadCBText();
    }

    static {
        FACTIONS = GDStashFrame.expansionFangsOfAsterkarn ? FACTIONS_ASTERKARN : (GDStashFrame.expansionForgottenGods ? FACTIONS_GODS : (GDStashFrame.expansionAshesOfMalmouth ? FACTIONS_MALMOUTH : FACTIONS_VANILLA));
        minReputationLevels = new int[10];
        factionAll = new String[10];
        factionNegative = new String[5];
        factionPositive = new String[6];
        GDCharFactionPane.initReputationLevels();
        GDCharFactionPane.loadCBText();
    }

    private class ReputationListener
    implements ActionListener {
        private ReputationListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (GDCharFactionPane.this.skipListener) {
                return;
            }
            JComboBox source = (JComboBox)e.getSource();
            GDCharFactionPane.this.fillReputation(source);
        }
    }
}

