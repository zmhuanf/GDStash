/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.Cursor;
import java.awt.Font;
import java.awt.Frame;
import java.awt.SystemTray;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import org.gdstash.db.DBConfig;
import org.gdstash.db.DBConstellation;
import org.gdstash.db.DBEngineGame;
import org.gdstash.db.DBEngineLevel;
import org.gdstash.db.DBEnginePlayer;
import org.gdstash.db.DBEngineSkillMaster;
import org.gdstash.db.DBEngineTagText;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARCDecompress;
import org.gdstash.file.ARCList;
import org.gdstash.file.ARZDecompress;
import org.gdstash.ui.GDDialog;
import org.gdstash.ui.GDHelpActionListener;
import org.gdstash.ui.GDMasteryInfoPane;
import org.gdstash.ui.GDProgressDialog;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.ui.character.GDCharMasteryImagePane;
import org.gdstash.ui.character.GDCharMasteryPane;
import org.gdstash.ui.select.ItemSetPane;
import org.gdstash.ui.select.ItemSkillPane;
import org.gdstash.ui.select.SkillBonusPane;
import org.gdstash.ui.select.SkillModifierPane;
import org.gdstash.ui.select.StrLenDocFilter;
import org.gdstash.ui.util.AdjustablePanel;
import org.gdstash.ui.util.GDCharInfoList;
import org.gdstash.ui.util.GDStashInfoList;
import org.gdstash.ui.util.SearchableComboBox;
import org.gdstash.util.GDColor;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDImagePool;
import org.gdstash.util.GDLog;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDConfigPane
extends AdjustablePanel {
    private GDStashFrame frame;
    private TitledBorder brdGeneral;
    private JButton btnHelp;
    private File dirGD;
    private String strGD;
    private JButton btnGD;
    private JLabel lblGD;
    private File dirSave;
    private String strSave;
    private JButton btnSave;
    private JLabel lblSave;
    private File dirExport;
    private String strExport;
    private JButton btnExport;
    private JLabel lblExport;
    private JLabel lblGDLocal;
    private JComboBox<String> cbGDLocal;
    private JLabel lblMod;
    private JComboBox<String> cbMod;
    private JLabel lblModStandalone;
    private JCheckBox cbModStandalone;
    private JLabel lblLanguage;
    private JComboBox<String> cbLanguage;
    private JLabel lblLookNFeel;
    private JComboBox<String> cbLookNFeel;
    private JLabel lblFontSize;
    private JComboBox<String> cbFontSize;
    private JLabel lblGraphicScale;
    private JComboBox<String> cbGraphicScale;
    private JLabel lblMinimizeTray;
    private JCheckBox cbMinimizeTray;
    private TitledBorder brdRestrict;
    private JCheckBox cbAllowEdit;
    private JCheckBox cbTransSCHC;
    private JCheckBox cbTransSoul;
    private JCheckBox cbCompletionAll;
    private JCheckBox cbBlacksmithAll;
    private JLabel lblDBStashMove;
    private JComboBox<String> cbDBStashMove;
    private TitledBorder brdCombi;
    private ButtonGroup bgCombi;
    private JRadioButton rbCombiValid;
    private JRadioButton rbCombiAllCombos;
    private JRadioButton rbCombiAllAffixes;
    private JButton btnConfig;
    private JButton btnDBImport;
    private JButton btnARZExport;
    private JButton btnDevotion;
    private JButton btnTexConvert;
    private JPanel pnlMain;

    public GDConfigPane(GDStashFrame frame) {
        this.frame = frame;
        this.strGD = GDStashFrame.iniConfig.sectDir.gdPath;
        this.strSave = GDStashFrame.iniConfig.sectDir.savePath;
        this.adjustUI();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        this.pnlMain = this.buildMainPanel();
        JScrollPane scroll = new JScrollPane(this.pnlMain);
        scroll.getVerticalScrollBar().setUnitIncrement(2 * GDStashFrame.iniConfig.sectUI.fontSize);
        layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(scroll));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(scroll));
        layout.setVerticalGroup(vGroup);
    }

    @Override
    public void adjustUI() {
        Font fntBorder;
        Font fntTip;
        Font fntCombo;
        Font fntRadio;
        Font fntCheck;
        Font fntLabel = UIManager.getDefaults().getFont("Label.font");
        Font fntButton = UIManager.getDefaults().getFont("Button.font");
        if (fntButton == null) {
            fntButton = fntLabel;
        }
        if ((fntCheck = UIManager.getDefaults().getFont("CheckBox.font")) == null) {
            fntCheck = fntLabel;
        }
        if ((fntRadio = UIManager.getDefaults().getFont("RadioButton.font")) == null) {
            fntRadio = fntLabel;
        }
        if ((fntCombo = UIManager.getDefaults().getFont("ComboBox.font")) == null) {
            fntCombo = fntLabel;
        }
        if ((fntTip = UIManager.getDefaults().getFont("ToolTip.font")) == null) {
            fntTip = fntLabel;
        }
        if ((fntBorder = UIManager.getDefaults().getFont("TitledBorder.font")) == null) {
            fntBorder = fntLabel;
        }
        fntLabel = fntLabel.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntButton = fntButton.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntCheck = fntCheck.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntRadio = fntRadio.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntCombo = fntCombo.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntTip = fntTip.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        fntBorder = fntBorder.deriveFont((float)GDStashFrame.iniConfig.sectUI.fontSize);
        if (this.brdGeneral == null || this.brdRestrict == null || this.brdCombi == null) {
            Border lowered = BorderFactory.createEtchedBorder(1);
            Border raised = BorderFactory.createEtchedBorder(0);
            CompoundBorder compound = BorderFactory.createCompoundBorder(raised, lowered);
            if (this.brdGeneral == null) {
                this.brdGeneral = BorderFactory.createTitledBorder(compound);
            }
            if (this.brdRestrict == null) {
                this.brdRestrict = BorderFactory.createTitledBorder(compound);
            }
            if (this.brdCombi == null) {
                this.brdCombi = BorderFactory.createTitledBorder(compound);
            }
        }
        this.brdGeneral.setTitle(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BRD_GENERAL"));
        this.brdGeneral.setTitleFont(fntBorder);
        this.brdRestrict.setTitle(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BRD_RESTRICT"));
        this.brdRestrict.setTitleFont(fntBorder);
        this.brdCombi.setTitle(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BRD_AFFIX_COMBI"));
        this.brdCombi.setTitleFont(fntBorder);
        if (this.btnConfig == null) {
            this.btnConfig = new JButton();
            this.btnConfig.addActionListener(new ConfigListener());
        }
        this.btnConfig.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_SAVE_SETTINGS"));
        this.btnConfig.setIcon(GDImagePool.iconConfigSettingSave24);
        this.btnConfig.setFont(fntButton);
        if (this.btnDBImport == null) {
            this.btnDBImport = new JButton();
            this.btnDBImport.addActionListener(new DBImportListener());
        }
        this.btnDBImport.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_DB_IMPORT"));
        this.btnDBImport.setIcon(GDImagePool.iconConfigDBImport24);
        this.btnDBImport.setFont(fntButton);
        if (this.btnARZExport == null) {
            this.btnARZExport = new JButton();
            this.btnARZExport.addActionListener(new ARZExportListener());
        }
        this.btnARZExport.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_DB_EXPORT"));
        this.btnARZExport.setIcon(GDImagePool.iconConfigARZExport24);
        this.btnARZExport.setFont(fntButton);
        if (this.btnTexConvert == null) {
            this.btnTexConvert = new JButton();
            this.btnTexConvert.addActionListener(new TextureConversionListener());
        }
        this.btnTexConvert.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_TEXTURE_CONVERT"));
        this.btnTexConvert.setIcon(GDImagePool.iconConfigTextureConvert24);
        this.btnTexConvert.setFont(fntButton);
        if (this.btnDevotion == null) {
            this.btnDevotion = new JButton();
            this.btnDevotion.addActionListener(new DevotionListener());
        }
        this.btnDevotion.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_DEVOTION_LIST"));
        this.btnDevotion.setIcon(GDImagePool.iconConfigDevotionList24);
        this.btnDevotion.setFont(fntButton);
        if (this.btnHelp == null) {
            this.btnHelp = new JButton();
            this.btnHelp.addActionListener(new GDHelpActionListener("01_config.html"));
        }
        this.btnHelp.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_HELP"));
        this.btnHelp.setIcon(GDImagePool.iconBtnQuestion24);
        this.btnHelp.setFont(fntButton);
        GDStashFrame.setMnemonic(this.btnHelp, "MNC_HELP");
        if (this.btnGD == null) {
            this.btnGD = new JButton();
            this.btnGD.addActionListener(new GDDirListener());
        }
        this.btnGD.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_GD_INSTALL_DIR"));
        this.btnGD.setIcon(GDImagePool.iconBtnDir24);
        this.btnGD.setFont(fntButton);
        if (this.lblGD == null) {
            this.lblGD = new JLabel();
        }
        this.lblGD.setFont(fntLabel);
        if (this.btnSave == null) {
            this.btnSave = new JButton();
            this.btnSave.addActionListener(new SaveDirListener());
        }
        this.btnSave.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_GD_SAVE_DIR"));
        this.btnSave.setIcon(GDImagePool.iconBtnDir24);
        this.btnSave.setFont(fntButton);
        if (this.lblSave == null) {
            this.lblSave = new JLabel();
        }
        this.lblSave.setFont(fntLabel);
        if (this.btnExport == null) {
            this.btnExport = new JButton();
            this.btnExport.addActionListener(new ExportDirListener());
        }
        this.btnExport.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_DB_EXPORT_DIR"));
        this.btnExport.setIcon(GDImagePool.iconBtnDir24);
        this.btnExport.setFont(fntButton);
        if (this.lblExport == null) {
            this.lblExport = new JLabel();
        }
        this.lblExport.setFont(fntLabel);
        if (this.lblMod == null) {
            this.lblMod = new JLabel();
        }
        this.lblMod.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_MOD_SEL"));
        this.lblMod.setFont(fntLabel);
        if (this.cbMod == null) {
            this.cbMod = new SearchableComboBox();
            this.cbMod.setModel(this.buildModModel());
            this.cbMod.addActionListener(new ModListener());
        }
        this.cbMod.setFont(fntCombo);
        if (this.lblModStandalone == null) {
            this.lblModStandalone = new JLabel();
        }
        this.lblModStandalone.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_MOD_STANDALONE"));
        this.lblModStandalone.setFont(fntLabel);
        if (this.cbModStandalone == null) {
            this.cbModStandalone = new JCheckBox();
            this.cbModStandalone.setSelected(GDStashFrame.dbConfig.modStandalone);
        }
        this.cbModStandalone.setFont(fntCheck);
        if (this.lblGDLocal == null) {
            this.lblGDLocal = new JLabel();
        }
        this.lblGDLocal.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_LOCALIZATION"));
        this.lblGDLocal.setFont(fntLabel);
        if (this.cbGDLocal == null) {
            this.cbGDLocal = new SearchableComboBox();
            this.cbGDLocal.setModel(this.buildGDLanguageModel());
            this.cbGDLocal.addActionListener(new LocalizationListener());
        }
        this.cbGDLocal.setFont(fntCombo);
        if (this.lblLanguage == null) {
            this.lblLanguage = new JLabel();
        }
        this.lblLanguage.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_LANG_COUNTRY"));
        this.lblLanguage.setFont(fntLabel);
        if (this.cbLanguage == null) {
            this.cbLanguage = new SearchableComboBox();
            this.cbLanguage.setModel(this.buildLanguageModel());
            this.cbLanguage.addActionListener(new LanguageListener());
        }
        this.cbLanguage.setFont(fntCombo);
        if (this.lblFontSize == null) {
            this.lblFontSize = new JLabel();
        }
        this.lblFontSize.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_FONT_SIZE"));
        this.lblFontSize.setFont(fntLabel);
        if (this.cbFontSize == null) {
            this.cbFontSize = new SearchableComboBox();
            this.cbFontSize.setModel(this.buildFontSizeModel());
            this.cbFontSize.addActionListener(new FontSizeListener());
        }
        this.cbFontSize.setFont(fntCombo);
        if (this.lblGraphicScale == null) {
            this.lblGraphicScale = new JLabel();
        }
        this.lblGraphicScale.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_GRAPHIC_SCALE"));
        this.lblGraphicScale.setFont(fntLabel);
        if (this.cbGraphicScale == null) {
            this.cbGraphicScale = new SearchableComboBox();
            this.cbGraphicScale.setModel(this.buildGraphicScaleModel());
            this.cbGraphicScale.addActionListener(new GraphicScaleListener());
        }
        this.cbGraphicScale.setFont(fntCombo);
        if (this.lblLookNFeel == null) {
            this.lblLookNFeel = new JLabel();
        }
        this.lblLookNFeel.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_LOOK_FEEL"));
        this.lblLookNFeel.setFont(fntLabel);
        if (this.cbLookNFeel == null) {
            this.cbLookNFeel = new SearchableComboBox();
            this.cbLookNFeel.setModel(this.buildLnFModel());
            this.cbLookNFeel.addActionListener(new LookNFeelListener());
        }
        this.cbLookNFeel.setFont(fntCombo);
        if (this.lblMinimizeTray == null) {
            this.lblMinimizeTray = new JLabel();
        }
        this.lblMinimizeTray.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_MINIMIZE_TRAY"));
        this.lblMinimizeTray.setFont(fntLabel);
        if (this.cbMinimizeTray == null) {
            this.cbMinimizeTray = new JCheckBox();
            this.cbMinimizeTray.setSelected(GDStashFrame.iniConfig.sectUI.minimizeToTray);
            this.cbMinimizeTray.addActionListener(new MinimizeTrayListener());
        }
        this.cbMinimizeTray.setFont(fntCheck);
        if (this.cbAllowEdit == null) {
            this.cbAllowEdit = new JCheckBox();
            this.cbAllowEdit.setSelected(GDStashFrame.iniConfig.sectRestrict.allowEdit);
            this.cbAllowEdit.addActionListener(new EditListener());
        }
        this.cbAllowEdit.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_ALLOW_EDIT"));
        this.cbAllowEdit.setFont(fntCheck);
        if (this.cbTransSCHC == null) {
            this.cbTransSCHC = new JCheckBox();
            this.cbTransSCHC.setSelected(GDStashFrame.iniConfig.sectRestrict.transferSCHC);
            this.cbTransSCHC.addActionListener(new HCSCListener());
        }
        this.cbTransSCHC.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_TRANSFER_SC_HC"));
        this.cbTransSCHC.setFont(fntCheck);
        if (this.cbTransSoul == null) {
            this.cbTransSoul = new JCheckBox();
            this.cbTransSoul.setSelected(GDStashFrame.iniConfig.sectRestrict.transferSoulbound);
            this.cbTransSoul.addActionListener(new SoulboundListener());
        }
        this.cbTransSoul.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_TRANSFER_SOUL"));
        this.cbTransSoul.setFont(fntCheck);
        if (this.cbCompletionAll == null) {
            this.cbCompletionAll = new JCheckBox();
            this.cbCompletionAll.setSelected(GDStashFrame.iniConfig.sectRestrict.completionAll);
            this.cbCompletionAll.addActionListener(new CompletionListener());
        }
        this.cbCompletionAll.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_COMPLETE_ALL"));
        this.cbCompletionAll.setToolTipText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_COMPLETE_ALL"));
        this.cbCompletionAll.setFont(fntCheck);
        if (this.cbBlacksmithAll == null) {
            this.cbBlacksmithAll = new JCheckBox();
            this.cbBlacksmithAll.setSelected(GDStashFrame.iniConfig.sectRestrict.blacksmithAll);
            this.cbBlacksmithAll.addActionListener(new BlacksmithListener());
        }
        this.cbBlacksmithAll.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_BLACKSMITH_ALL"));
        this.cbBlacksmithAll.setFont(fntCheck);
        if (this.rbCombiValid == null) {
            this.rbCombiValid = new JRadioButton();
            this.rbCombiValid.setSelected(GDStashFrame.iniConfig.sectRestrict.affixCombi == 1);
            this.rbCombiValid.addActionListener(new AffixComboListener());
        }
        this.rbCombiValid.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_AFFIX_VALID"));
        this.rbCombiValid.setToolTipText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_AFFIX_VALID"));
        this.rbCombiValid.setFont(fntRadio);
        if (this.rbCombiAllCombos == null) {
            this.rbCombiAllCombos = new JRadioButton();
            this.rbCombiAllCombos.setSelected(GDStashFrame.iniConfig.sectRestrict.affixCombi == 2);
            this.rbCombiAllCombos.addActionListener(new AffixComboListener());
        }
        this.rbCombiAllCombos.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_AFFIX_ALL_COMB"));
        this.rbCombiAllCombos.setToolTipText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_AFFIX_ALL_COMB"));
        this.rbCombiAllCombos.setFont(fntRadio);
        if (this.rbCombiAllAffixes == null) {
            this.rbCombiAllAffixes = new JRadioButton();
            this.rbCombiAllAffixes.setSelected(GDStashFrame.iniConfig.sectRestrict.affixCombi == 3);
            this.rbCombiAllAffixes.addActionListener(new AffixComboListener());
        }
        this.rbCombiAllAffixes.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_AFFIX_ALL_AFFIX"));
        this.rbCombiAllAffixes.setToolTipText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TIP_AFFIX_ALL_AFFIX"));
        this.rbCombiAllAffixes.setFont(fntRadio);
        if (this.lblDBStashMove == null) {
            this.lblDBStashMove = new JLabel();
        }
        this.lblDBStashMove.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_DB_STASH_TRANS"));
        this.lblDBStashMove.setFont(fntLabel);
        if (this.cbDBStashMove == null) {
            this.cbDBStashMove = new SearchableComboBox();
            this.cbDBStashMove.addActionListener(new DBStashMoveListener());
        }
        this.cbDBStashMove.setModel(this.buildDBStashMoveModel());
        this.cbDBStashMove.setFont(fntCombo);
    }

    private void initData() {
        DBConfig.reset();
        DBEngineGame.reset();
        DBEnginePlayer.reset();
        DBEngineLevel.reset();
        DBEngineSkillMaster.reset();
        GDStashFrame.readDBConfig(this.frame);
        if (GDStashFrame.dbConfig == null) {
            this.cbModStandalone.setSelected(false);
        } else {
            if (GDStashFrame.iniConfig.sectHistory.lastMod == null || GDStashFrame.iniConfig.sectHistory.lastMod.isEmpty()) {
                GDStashFrame.dbConfig.modStandalone = false;
            }
            this.cbModStandalone.setSelected(GDStashFrame.dbConfig.modStandalone);
            if (GDStashFrame.dbConfig.gddbInit) {
                ItemSetPane.loadSets();
                SkillModifierPane.loadSkills();
                SkillBonusPane.loadSkills();
                ItemSkillPane.loadSkills();
                GDMasteryInfoPane.initStats();
                GDCharMasteryPane.loadMasteries();
                GDCharMasteryImagePane.initStats();
                GDStashFrame.initCraftingAffixes();
                if (this.frame.pnlTransfer != null) {
                    this.frame.pnlTransfer.updateConfig();
                }
                if (this.frame.pnlCharInventory != null) {
                    this.frame.pnlCharInventory.updateConfig();
                }
                if (this.frame.pnlCraft != null) {
                    this.frame.pnlCraft.updateConfig();
                }
                if (this.frame.pnlCharEdit != null) {
                    this.frame.pnlCharEdit.updateConfig();
                }
                if (this.frame.pnlMasteryInfo != null) {
                    this.frame.pnlMasteryInfo.updateConfig();
                }
                if (this.frame.pnlCollection != null) {
                    this.frame.pnlCollection.updateConfig();
                }
            }
        }
        boolean exists = false;
        try {
            exists = GDDBUtil.tableExists("GD_ITEM");
        }
        catch (SQLException ex) {
            exists = false;
        }
        if (!exists) {
            GDMsgLogger.clear();
            return;
        }
        this.frame.refresh();
        this.frame.checkTabs();
    }

    private JPanel buildMainPanel() {
        JPanel panel = new JPanel();
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel pnlConfig = this.buildConfigPanel();
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(pnlConfig).addComponent(this.btnConfig).addComponent(this.btnDBImport));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(pnlConfig)).addGroup(layout.createParallelGroup().addComponent(this.btnConfig)).addGroup(layout.createParallelGroup().addComponent(this.btnDBImport));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, pnlConfig, this.btnConfig);
        layout.linkSize(0, pnlConfig, this.btnDBImport);
        layout.linkSize(1, this.btnConfig, this.btnDBImport);
        return panel;
    }

    private JPanel buildConfigPanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel panel = new JPanel();
        JPanel pnlGeneral = this.buildGeneralPanel();
        JPanel pnlRestrict = this.buildRestrictPanel();
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(pnlGeneral).addComponent(pnlRestrict));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(pnlGeneral)).addGroup(layout.createParallelGroup().addComponent(pnlRestrict));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, pnlGeneral, pnlRestrict);
        return panel;
    }

    private JPanel buildGeneralPanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel panel = new JPanel();
        this.strGD = GDStashFrame.iniConfig.sectDir.gdPath;
        if (this.strGD == null) {
            this.lblGD.setText("");
        } else {
            this.lblGD.setText(this.strGD);
            this.dirGD = new File(this.strGD);
        }
        this.strSave = GDStashFrame.iniConfig.sectDir.savePath;
        if (this.strSave == null) {
            this.lblSave.setText("");
        } else {
            this.lblSave.setText(this.strSave);
            this.dirSave = new File(this.strSave);
        }
        this.strExport = GDStashFrame.iniConfig.sectDir.exportPath;
        if (this.strExport == null || this.strExport.equals("")) {
            this.strExport = GDConstants.USER_DIR;
        }
        this.lblExport.setText(this.strExport);
        this.dirExport = new File(this.strExport);
        StrLenDocFilter filter = new StrLenDocFilter(2);
        Object doc = null;
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.btnHelp).addComponent(this.btnGD).addComponent(this.btnSave).addComponent(this.lblGDLocal).addComponent(this.lblMod).addComponent(this.lblModStandalone).addComponent(this.lblLanguage).addComponent(this.lblLookNFeel).addComponent(this.lblMinimizeTray).addComponent(this.lblFontSize).addComponent(this.lblGraphicScale)).addGroup(layout.createParallelGroup().addComponent(this.lblGD).addComponent(this.lblSave).addComponent(this.cbGDLocal).addComponent(this.cbMod).addComponent(this.cbModStandalone).addComponent(this.cbLanguage).addComponent(this.cbLookNFeel).addComponent(this.cbMinimizeTray).addComponent(this.cbFontSize).addComponent(this.cbGraphicScale));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.btnHelp)).addGroup(layout.createParallelGroup().addComponent(this.btnGD).addComponent(this.lblGD)).addGroup(layout.createParallelGroup().addComponent(this.btnSave).addComponent(this.lblSave)).addGroup(layout.createParallelGroup().addComponent(this.lblGDLocal).addComponent(this.cbGDLocal)).addGroup(layout.createParallelGroup().addComponent(this.lblMod).addComponent(this.cbMod)).addGroup(layout.createParallelGroup().addComponent(this.lblModStandalone).addComponent(this.cbModStandalone)).addGroup(layout.createParallelGroup().addComponent(this.lblLanguage).addComponent(this.cbLanguage)).addGroup(layout.createParallelGroup().addComponent(this.lblLookNFeel).addComponent(this.cbLookNFeel)).addGroup(layout.createParallelGroup().addComponent(this.lblMinimizeTray).addComponent(this.cbMinimizeTray)).addGroup(layout.createParallelGroup().addComponent(this.lblFontSize).addComponent(this.cbFontSize)).addGroup(layout.createParallelGroup().addComponent(this.lblGraphicScale).addComponent(this.cbGraphicScale));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.btnGD, this.btnHelp);
        layout.linkSize(0, this.btnGD, this.btnSave);
        layout.linkSize(0, this.btnGD, this.lblGDLocal);
        layout.linkSize(0, this.btnGD, this.lblMod);
        layout.linkSize(0, this.btnGD, this.lblModStandalone);
        layout.linkSize(0, this.btnGD, this.lblLanguage);
        layout.linkSize(0, this.btnGD, this.lblLookNFeel);
        layout.linkSize(0, this.btnGD, this.lblMinimizeTray);
        layout.linkSize(0, this.btnGD, this.lblFontSize);
        layout.linkSize(0, this.btnGD, this.lblGraphicScale);
        layout.linkSize(0, this.btnGD, this.lblGD);
        layout.linkSize(0, this.btnGD, this.lblSave);
        layout.linkSize(0, this.btnGD, this.cbGDLocal);
        layout.linkSize(0, this.btnGD, this.cbMod);
        layout.linkSize(0, this.btnGD, this.cbModStandalone);
        layout.linkSize(0, this.btnGD, this.cbLanguage);
        layout.linkSize(0, this.btnGD, this.cbLookNFeel);
        layout.linkSize(0, this.btnGD, this.cbMinimizeTray);
        layout.linkSize(0, this.btnGD, this.cbFontSize);
        layout.linkSize(0, this.btnGD, this.cbGraphicScale);
        layout.linkSize(1, this.btnGD, this.btnHelp);
        layout.linkSize(1, this.btnGD, this.btnSave);
        layout.linkSize(1, this.btnGD, this.lblGDLocal);
        layout.linkSize(1, this.btnGD, this.lblMod);
        layout.linkSize(1, this.btnGD, this.lblModStandalone);
        layout.linkSize(1, this.btnGD, this.lblLanguage);
        layout.linkSize(1, this.btnGD, this.lblLookNFeel);
        layout.linkSize(1, this.btnGD, this.lblMinimizeTray);
        layout.linkSize(1, this.btnGD, this.lblFontSize);
        layout.linkSize(1, this.btnGD, this.lblGraphicScale);
        layout.linkSize(1, this.btnGD, this.lblGD);
        layout.linkSize(1, this.btnGD, this.lblSave);
        layout.linkSize(1, this.btnGD, this.cbGDLocal);
        layout.linkSize(1, this.btnGD, this.cbMod);
        layout.linkSize(1, this.btnGD, this.cbModStandalone);
        layout.linkSize(1, this.btnGD, this.cbLanguage);
        layout.linkSize(1, this.btnGD, this.cbLookNFeel);
        layout.linkSize(1, this.btnGD, this.cbMinimizeTray);
        layout.linkSize(1, this.btnGD, this.cbFontSize);
        layout.linkSize(1, this.btnGD, this.cbGraphicScale);
        panel.setBorder(this.brdGeneral);
        return panel;
    }

    private JPanel buildRestrictPanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel panel = new JPanel();
        JPanel pnlMisc = this.buildMiscRestrictPanel();
        JPanel pnlAffixCombi = this.buildAffixCombiPanel();
        JPanel pnlDBStashMove = this.buildDBStashMovePanel();
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(pnlMisc).addComponent(pnlAffixCombi).addComponent(pnlDBStashMove));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addComponent(pnlMisc).addComponent(pnlAffixCombi).addComponent(pnlDBStashMove);
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, pnlMisc, pnlAffixCombi);
        layout.linkSize(0, pnlMisc, pnlDBStashMove);
        panel.setBorder(this.brdRestrict);
        return panel;
    }

    private JPanel buildMiscRestrictPanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel panel = new JPanel();
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.cbAllowEdit).addComponent(this.cbTransSCHC).addComponent(this.cbTransSoul).addComponent(this.cbCompletionAll).addComponent(this.cbBlacksmithAll));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.cbAllowEdit)).addGroup(layout.createParallelGroup().addComponent(this.cbTransSCHC)).addGroup(layout.createParallelGroup().addComponent(this.cbTransSoul)).addGroup(layout.createParallelGroup().addComponent(this.cbCompletionAll)).addGroup(layout.createParallelGroup().addComponent(this.cbBlacksmithAll));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.cbAllowEdit, this.cbTransSCHC);
        layout.linkSize(0, this.cbAllowEdit, this.cbTransSoul);
        layout.linkSize(0, this.cbAllowEdit, this.cbCompletionAll);
        layout.linkSize(0, this.cbAllowEdit, this.cbBlacksmithAll);
        layout.linkSize(1, this.cbAllowEdit, this.cbTransSCHC);
        layout.linkSize(1, this.cbAllowEdit, this.cbTransSoul);
        layout.linkSize(1, this.cbAllowEdit, this.cbCompletionAll);
        layout.linkSize(1, this.cbAllowEdit, this.cbBlacksmithAll);
        return panel;
    }

    private JPanel buildAffixCombiPanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel panel = new JPanel();
        this.bgCombi = new ButtonGroup();
        this.bgCombi.add(this.rbCombiValid);
        this.bgCombi.add(this.rbCombiAllCombos);
        this.bgCombi.add(this.rbCombiAllAffixes);
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.rbCombiValid).addComponent(this.rbCombiAllCombos).addComponent(this.rbCombiAllAffixes));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.rbCombiValid)).addGroup(layout.createParallelGroup().addComponent(this.rbCombiAllCombos)).addGroup(layout.createParallelGroup().addComponent(this.rbCombiAllAffixes));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.rbCombiValid, this.rbCombiAllCombos);
        layout.linkSize(0, this.rbCombiValid, this.rbCombiAllAffixes);
        layout.linkSize(1, this.rbCombiValid, this.rbCombiAllCombos);
        layout.linkSize(1, this.rbCombiValid, this.rbCombiAllAffixes);
        panel.setBorder(this.brdCombi);
        return panel;
    }

    private JPanel buildDBStashMovePanel() {
        GroupLayout layout = null;
        GroupLayout.SequentialGroup hGroup = null;
        GroupLayout.SequentialGroup vGroup = null;
        JPanel panel = new JPanel();
        layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        hGroup = layout.createSequentialGroup();
        hGroup.addGroup(layout.createParallelGroup().addComponent(this.lblDBStashMove)).addGroup(layout.createParallelGroup().addComponent(this.cbDBStashMove));
        layout.setHorizontalGroup(hGroup);
        vGroup = layout.createSequentialGroup();
        vGroup.addGroup(layout.createParallelGroup().addComponent(this.lblDBStashMove).addComponent(this.cbDBStashMove));
        layout.setVerticalGroup(vGroup);
        layout.linkSize(0, this.lblDBStashMove, this.cbDBStashMove);
        layout.linkSize(1, this.lblDBStashMove, this.cbDBStashMove);
        return panel;
    }

    private ComboBoxModel<String> buildLnFModel() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        UIManager.LookAndFeelInfo[] info = UIManager.getInstalledLookAndFeels();
        for (int i = 0; i < info.length; ++i) {
            String s = info[i].getName();
            model.addElement(s);
        }
        model.setSelectedItem(GDStashFrame.iniConfig.sectUI.lookNFeel);
        return model;
    }

    private ComboBoxModel<String> buildFontSizeModel() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        model.addElement("8");
        model.addElement("10");
        model.addElement("12");
        model.addElement("14");
        model.addElement("16");
        model.addElement("18");
        model.addElement("20");
        model.addElement("24");
        model.setSelectedItem(Integer.toString(GDStashFrame.iniConfig.sectUI.fontSize));
        return model;
    }

    private ComboBoxModel<String> buildGraphicScaleModel() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        model.addElement("50%");
        model.addElement("75%");
        model.addElement("100%");
        model.addElement("125%");
        model.addElement("150%");
        model.addElement("175%");
        model.addElement("200%");
        String s = Integer.toString(GDStashFrame.iniConfig.sectUI.graphicScale) + "%";
        model.setSelectedItem(s);
        return model;
    }

    private ComboBoxModel<String> buildDBStashMoveModel() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        String sCopy = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_DB_TRANS_COPY");
        String sMove = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_DB_TRANS_MOVE");
        model.addElement(sCopy);
        model.addElement(sMove);
        if (GDStashFrame.iniConfig.sectRestrict.dbStashMove) {
            model.setSelectedItem(sMove);
        } else {
            model.setSelectedItem(sCopy);
        }
        return model;
    }

    private ComboBoxModel<String> buildModModel() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        model.addElement("");
        if (this.strGD == null || this.strGD.equals("")) {
            return model;
        }
        File dir = new File(this.strGD + GDConstants.FILE_SEPARATOR + "mods");
        if (!dir.exists()) {
            return model;
        }
        if (!dir.isDirectory()) {
            return model;
        }
        int len = this.strGD.length() + 6;
        File[] files = dir.listFiles();
        for (int i = 0; i < files.length; ++i) {
            if (!files[i].isDirectory()) continue;
            try {
                String s = files[i].getCanonicalPath();
                if (s.length() > len) {
                    s = s.substring(len);
                }
                model.addElement(s);
                continue;
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
        if (GDStashFrame.iniConfig.sectHistory.lastMod != null) {
            model.setSelectedItem(GDStashFrame.iniConfig.sectHistory.lastMod);
        }
        return model;
    }

    private ComboBoxModel<String> buildGDLanguageModel() {
        int i;
        String[] files;
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        model.addElement("");
        if (this.strGD == null || this.strGD.equals("")) {
            return model;
        }
        File locDir = new File(this.strGD + GDConstants.FILE_SEPARATOR + "localization");
        File arcDir = new File(this.strGD + GDConstants.FILE_SEPARATOR + "resources");
        if (arcDir.exists() && arcDir.isDirectory()) {
            files = arcDir.list();
            for (i = 0; i < files.length; ++i) {
                if (!files[i].endsWith(".arc") || !files[i].startsWith("Text_")) continue;
                model.addElement(files[i]);
            }
        }
        if (locDir.exists() && locDir.isDirectory()) {
            files = locDir.list();
            for (i = 0; i < files.length; ++i) {
                if (!files[i].endsWith(".zip")) continue;
                model.addElement(files[i]);
            }
        }
        if (GDStashFrame.dbConfig.gdLocal != null) {
            model.setSelectedItem(GDStashFrame.dbConfig.gdLocal);
        }
        return model;
    }

    private ComboBoxModel<String> buildLanguageModel() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        String defLang = "English";
        model.addElement(defLang);
        File dir = new File(GDConstants.USER_DIR);
        if (!dir.exists()) {
            return model;
        }
        if (!dir.isDirectory()) {
            return model;
        }
        String[] files = dir.list();
        for (int i = 0; i < files.length; ++i) {
            String lang;
            int pos2;
            int pos1;
            if (!files[i].startsWith("UI") || !files[i].endsWith(".properties") || (pos1 = files[i].indexOf("_")) == -1 || (pos2 = files[i].indexOf(".properties")) == -1 || (lang = files[i].substring(pos1 + 1, pos2)).equals(defLang)) continue;
            model.addElement(lang);
        }
        if (GDStashFrame.iniConfig.sectUI.language != null) {
            String locale = GDStashFrame.iniConfig.sectUI.language;
            model.setSelectedItem(locale);
        } else {
            model.setSelectedItem(defLang);
        }
        return model;
    }

    private boolean isCorrectDirs() {
        return this.isCorrectInstallDir(this.strGD) && this.isCorrectSaveDir(this.strSave);
    }

    private boolean isCorrectInstallDir(String dir) {
        String s = dir + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "database.arz";
        File f = new File(s);
        return f.exists();
    }

    private boolean isCorrectSaveDir(String dir) {
        String s1 = dir + GDConstants.FILE_SEPARATOR + "transfer.gst";
        String s2 = dir + GDConstants.FILE_SEPARATOR + "transfer.gsh";
        File f1 = new File(s1);
        File f2 = new File(s2);
        if (f1.exists() || f2.exists()) {
            return true;
        }
        String s = dir.substring(dir.length() - 4);
        if (!s.equals("save")) {
            return false;
        }
        String s3 = dir + GDConstants.FILE_SEPARATOR + "main";
        String s4 = dir + GDConstants.FILE_SEPARATOR + "user";
        File f3 = new File(s3);
        File f4 = new File(s4);
        if (f3.exists() && f3.isDirectory()) {
            return true;
        }
        return f4.exists() && f4.isDirectory();
    }

    public String getSaveDir() {
        if (!this.isCorrectSaveDir(this.strSave)) {
            return null;
        }
        return this.strSave;
    }

    public String getSelectedMod() {
        String mod = (String)this.cbMod.getSelectedItem();
        if (mod == null) {
            return null;
        }
        if (mod.length() == 0) {
            return null;
        }
        return mod;
    }

    private String getModDatabase() {
        String mod = (String)this.cbMod.getSelectedItem();
        if (mod == null) {
            return null;
        }
        if (mod.length() == 0) {
            return null;
        }
        String db = null;
        String dbName = mod + ".arz";
        dbName = dbName.toUpperCase(GDConstants.LOCALE_US);
        String dir = this.strGD + GDConstants.FILE_SEPARATOR + "mods" + GDConstants.FILE_SEPARATOR + mod + GDConstants.FILE_SEPARATOR + "database";
        File file = new File(dir);
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            for (int i = 0; i < files.length; ++i) {
                try {
                    String s = files[i].getCanonicalPath();
                    if (!s.toUpperCase(GDConstants.LOCALE_US).endsWith(dbName)) continue;
                    db = s;
                    break;
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
        }
        return db;
    }

    private List<ARCList.ARCFile> getImportARCFileList() {
        LinkedList<ARCList.ARCFile> arcs = new LinkedList<ARCList.ARCFile>();
        ARCList.ARCFile arcFile = null;
        String fn = null;
        if (GDStashFrame.expansionFangsOfAsterkarn) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx3" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Items.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
            arcs.add(arcFile);
        }
        if (GDStashFrame.expansionForgottenGods) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Items.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
            arcs.add(arcFile);
        }
        if (GDStashFrame.expansionAshesOfMalmouth) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Items.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
            arcs.add(arcFile);
        }
        fn = this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Items.arc";
        arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
        arcs.add(arcFile);
        if (GDStashFrame.expansionFangsOfAsterkarn) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx3" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "UI.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
            arcs.add(arcFile);
        }
        if (GDStashFrame.expansionForgottenGods) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "UI.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
            arcs.add(arcFile);
        }
        if (GDStashFrame.expansionAshesOfMalmouth) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "UI.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
            arcs.add(arcFile);
        }
        fn = this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "UI.arc";
        arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
        arcs.add(arcFile);
        if (GDStashFrame.expansionForgottenGods) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "System.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
            arcs.add(arcFile);
        }
        if (GDStashFrame.expansionAshesOfMalmouth) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Level Art.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
            arcs.add(arcFile);
        }
        if (GDStashFrame.dbConfig.gdLocal != null && !GDStashFrame.dbConfig.gdLocal.equals("") && !GDStashFrame.dbConfig.gdLocal.toUpperCase(GDConstants.LOCALE_US).equals("TEXT_EN.ARC")) {
            fn = GDStashFrame.dbConfig.gdLocal.toUpperCase(GDConstants.LOCALE_US).endsWith(".ARC") ? this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + GDStashFrame.dbConfig.gdLocal : this.strGD + GDConstants.FILE_SEPARATOR + "localization" + GDConstants.FILE_SEPARATOR + GDStashFrame.dbConfig.gdLocal;
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
            arcs.add(arcFile);
        } else {
            if (GDStashFrame.expansionFangsOfAsterkarn) {
                fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx3" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Text_EN.arc";
                arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
                arcs.add(arcFile);
            }
            if (GDStashFrame.expansionForgottenGods) {
                fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Text_EN.arc";
                arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
                arcs.add(arcFile);
            }
            if (GDStashFrame.expansionAshesOfMalmouth) {
                fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Text_EN.arc";
                arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
                arcs.add(arcFile);
            }
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Text_EN.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
            arcs.add(arcFile);
        }
        return arcs;
    }

    private ARCList getImportTextARCList() {
        String mod = (String)this.cbMod.getSelectedItem();
        String dirMod = null;
        if (mod != null && !mod.isEmpty()) {
            dirMod = this.strGD + GDConstants.FILE_SEPARATOR + "mods" + GDConstants.FILE_SEPARATOR + mod + GDConstants.FILE_SEPARATOR + "resources";
        }
        List<ARCList.ARCFile> arcs = this.getImportARCFileList();
        ARCList list = new ARCList(dirMod, arcs, ARCList.ListType.Text);
        return list;
    }

    private ARCList getImportImageARCList() {
        String mod = (String)this.cbMod.getSelectedItem();
        String dirMod = null;
        if (mod != null && !mod.isEmpty()) {
            dirMod = this.strGD + GDConstants.FILE_SEPARATOR + "mods" + GDConstants.FILE_SEPARATOR + mod + GDConstants.FILE_SEPARATOR + "resources";
        }
        List<ARCList.ARCFile> arcs = this.getImportARCFileList();
        ARCList list = new ARCList(dirMod, arcs, ARCList.ListType.Image);
        return list;
    }

    private ARCList getExportARCList() {
        String mod = (String)this.cbMod.getSelectedItem();
        String dirMod = null;
        if (mod != null && !mod.isEmpty()) {
            dirMod = this.strGD + GDConstants.FILE_SEPARATOR + "mods" + GDConstants.FILE_SEPARATOR + mod + GDConstants.FILE_SEPARATOR + "resources";
        }
        LinkedList<ARCList.ARCFile> arcs = new LinkedList<ARCList.ARCFile>();
        ARCList.ARCFile arcFile = null;
        String fn = null;
        if (GDStashFrame.expansionForgottenGods) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Items.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
            arcs.add(arcFile);
        }
        if (GDStashFrame.expansionAshesOfMalmouth) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Items.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
            arcs.add(arcFile);
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "UI.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
            arcs.add(arcFile);
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Scripts.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
            arcs.add(arcFile);
        }
        fn = this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Items.arc";
        arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
        arcs.add(arcFile);
        fn = this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "UI.arc";
        arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
        arcs.add(arcFile);
        fn = this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Scripts.arc";
        arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
        arcs.add(arcFile);
        if (GDStashFrame.dbConfig.gdLocal != null && !GDStashFrame.dbConfig.gdLocal.equals("")) {
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "localization" + GDConstants.FILE_SEPARATOR + GDStashFrame.dbConfig.gdLocal;
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
            arcs.add(arcFile);
        } else {
            if (GDStashFrame.expansionForgottenGods) {
                fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Text_EN.arc";
                arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.FG, fn);
                arcs.add(arcFile);
            }
            if (GDStashFrame.expansionAshesOfMalmouth) {
                fn = this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Text_EN.arc";
                arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.AoM, fn);
                arcs.add(arcFile);
            }
            fn = this.strGD + GDConstants.FILE_SEPARATOR + "resources" + GDConstants.FILE_SEPARATOR + "Text_EN.arc";
            arcFile = new ARCList.ARCFile(ARCDecompress.FileModule.GD, fn);
            arcs.add(arcFile);
        }
        ARCList list = new ARCList(dirMod, arcs, ARCList.ListType.Mixed);
        return list;
    }

    private class TextureConversionListener
    implements ActionListener {
        private TextureConversionListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (GDConfigPane.this.isCorrectDirs()) {
                TextureConvertWorker worker = new TextureConvertWorker();
                worker.execute();
            } else {
                GDDialog dialog = new GDDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_WRONG_DIR"), 4, GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"), true);
                dialog.setVisible(true);
            }
        }
    }

    private class DevotionListener
    implements ActionListener {
        private DevotionListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String fn = GDConfigPane.this.strExport + GDConstants.FILE_SEPARATOR + "devotions.txt";
            DBConstellation.createFile(fn);
        }
    }

    private class ARZExportListener
    implements ActionListener {
        private ARZExportListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (GDConfigPane.this.isCorrectDirs()) {
                ARZExportWorker worker = new ARZExportWorker();
                worker.execute();
            } else {
                GDDialog dialog = new GDDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_WRONG_DIR"), 4, GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"), true);
                dialog.setVisible(true);
            }
        }
    }

    private class DBImportListener
    implements ActionListener {
        private DBImportListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (GDConfigPane.this.isCorrectDirs()) {
                DBImportWorker worker = new DBImportWorker();
                worker.execute();
                GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "MESSAGES"), GDLog.MessageType.Info, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"), false, false);
            } else {
                GDDialog dialog = new GDDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_WRONG_DIR"), 4, GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"), true);
                dialog.setVisible(true);
            }
        }
    }

    private class ConfigListener
    implements ActionListener {
        private ConfigListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (GDConfigPane.this.isCorrectDirs()) {
                boolean success = true;
                DBConfig dbConfig = (DBConfig)GDStashFrame.dbConfig.clone();
                dbConfig.gdLocal = (String)GDConfigPane.this.cbGDLocal.getSelectedItem();
                dbConfig.modStandalone = GDConfigPane.this.cbModStandalone.isSelected();
                success = DBConfig.setConfigData("1.0.8", "1.8.2g", dbConfig);
                if (success) {
                    GDStashFrame.dbConfig = dbConfig;
                    success = success && DBConfig.setConfigInit("1.0.8", "1.8.2g", success);
                    success = success && DBConfig.setVersions("1.0.8", "1.8.2g");
                }
                GDStashFrame.iniConfig.sectDir.gdPath = GDConfigPane.this.strGD;
                GDStashFrame.iniConfig.sectDir.savePath = GDConfigPane.this.strSave;
                GDStashFrame.iniConfig.sectDir.exportPath = GDConfigPane.this.strExport;
                GDStashFrame.iniConfig.sectUI.language = (String)GDConfigPane.this.cbLanguage.getSelectedItem();
                GDStashFrame.iniConfig.sectRestrict.transferSCHC = GDConfigPane.this.cbTransSCHC.isSelected();
                GDStashFrame.iniConfig.sectRestrict.transferSoulbound = GDConfigPane.this.cbTransSoul.isSelected();
                GDStashFrame.iniConfig.sectRestrict.completionAll = GDConfigPane.this.cbCompletionAll.isSelected();
                GDStashFrame.iniConfig.sectRestrict.blacksmithAll = GDConfigPane.this.cbBlacksmithAll.isSelected();
                GDStashFrame.iniConfig.sectRestrict.affixCombi = 1;
                if (GDConfigPane.this.rbCombiAllCombos.isSelected()) {
                    GDStashFrame.iniConfig.sectRestrict.affixCombi = 2;
                }
                if (GDConfigPane.this.rbCombiAllAffixes.isSelected()) {
                    GDStashFrame.iniConfig.sectRestrict.affixCombi = 3;
                }
                GDStashFrame.iniConfig.sectRestrict.dbStashMove = GDConfigPane.this.cbDBStashMove.getSelectedIndex() == 1;
                GDStashFrame.dbConfig.configInit = GDStashFrame.iniConfig.write();
                GDConfigPane.this.frame.checkTabs();
                GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCC_SETTINGS_SAVE"), GDLog.MessageType.Success, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_SETTINGS_SAVE"), true, false);
            } else {
                GDDialog dialog = new GDDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_SPEC_DIRS"), 4, GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"), true);
                dialog.setVisible(true);
            }
        }
    }

    private class DBStashMoveListener
    implements ActionListener {
        private DBStashMoveListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            int i = GDConfigPane.this.cbDBStashMove.getSelectedIndex();
            GDStashFrame.iniConfig.sectRestrict.dbStashMove = i == 1;
        }
    }

    private class AffixComboListener
    implements ActionListener {
        private AffixComboListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (GDConfigPane.this.rbCombiValid.isSelected()) {
                GDStashFrame.iniConfig.sectRestrict.affixCombi = 1;
            }
            if (GDConfigPane.this.rbCombiAllCombos.isSelected()) {
                GDStashFrame.iniConfig.sectRestrict.affixCombi = 2;
            }
            if (GDConfigPane.this.rbCombiAllAffixes.isSelected()) {
                GDStashFrame.iniConfig.sectRestrict.affixCombi = 3;
            }
        }
    }

    private class BlacksmithListener
    implements ActionListener {
        private BlacksmithListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectRestrict.blacksmithAll = GDConfigPane.this.cbBlacksmithAll.isSelected();
        }
    }

    private class CompletionListener
    implements ActionListener {
        private CompletionListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectRestrict.completionAll = GDConfigPane.this.cbCompletionAll.isSelected();
        }
    }

    private class SoulboundListener
    implements ActionListener {
        private SoulboundListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectRestrict.transferSoulbound = GDConfigPane.this.cbTransSoul.isSelected();
            if (!GDStashFrame.iniConfig.sectRestrict.transferSoulbound) {
                ((GDConfigPane)GDConfigPane.this).frame.pnlTransfer.clearSelItems();
            }
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class HCSCListener
    implements ActionListener {
        private HCSCListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectRestrict.transferSCHC = GDConfigPane.this.cbTransSCHC.isSelected();
            if (!GDStashFrame.iniConfig.sectRestrict.transferSCHC) {
                ((GDConfigPane)GDConfigPane.this).frame.pnlTransfer.clearSelItems();
            }
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class EditListener
    implements ActionListener {
        private EditListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectRestrict.allowEdit = GDConfigPane.this.cbAllowEdit.isSelected();
            ((GDConfigPane)GDConfigPane.this).frame.pnlTabbed.setEdit(GDStashFrame.iniConfig.sectRestrict.allowEdit);
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class MinimizeTrayListener
    implements ActionListener {
        private MinimizeTrayListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectUI.minimizeToTray = GDConfigPane.this.cbMinimizeTray.isSelected();
            if (((GDConfigPane)GDConfigPane.this).frame.trayIcon != null && SystemTray.isSupported()) {
                ((GDConfigPane)GDConfigPane.this).frame.tray = SystemTray.getSystemTray();
                if (GDStashFrame.iniConfig.sectUI.minimizeToTray) {
                    try {
                        ((GDConfigPane)GDConfigPane.this).frame.tray.add(((GDConfigPane)GDConfigPane.this).frame.trayIcon);
                    }
                    catch (Exception ex) {
                        ((GDConfigPane)GDConfigPane.this).frame.tray = null;
                    }
                } else {
                    ((GDConfigPane)GDConfigPane.this).frame.tray.remove(((GDConfigPane)GDConfigPane.this).frame.trayIcon);
                }
            }
        }
    }

    private class GraphicScaleListener
    implements ActionListener {
        private GraphicScaleListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String s = (String)GDConfigPane.this.cbGraphicScale.getSelectedItem();
            int pos = s.indexOf("%");
            if (pos != -1) {
                s = s.substring(0, pos);
            }
            GDStashFrame.iniConfig.sectUI.graphicScale = Integer.parseInt(s);
            GDStashFrame.adjustUI(GDConfigPane.this.frame);
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class FontSizeListener
    implements ActionListener {
        private FontSizeListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectUI.fontSize = Integer.parseInt((String)GDConfigPane.this.cbFontSize.getSelectedItem());
            GDImagePool.loadImages();
            GDStashFrame.adjustUI(GDConfigPane.this.frame);
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class LookNFeelListener
    implements ActionListener {
        private LookNFeelListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String sLnF = (String)GDConfigPane.this.cbLookNFeel.getSelectedItem();
            try {
                UIManager.LookAndFeelInfo[] info = UIManager.getInstalledLookAndFeels();
                for (int i = 0; i < info.length; ++i) {
                    Font fntLabel;
                    if (!info[i].getName().equals(sLnF)) continue;
                    GDColor.setLookAndFeelUI(info[i].getClassName());
                    UIManager.setLookAndFeel(info[i].getClassName());
                    if (info[i].getClassName().equals("com.seaglasslookandfeel.SeaGlassLookAndFeel") && (fntLabel = UIManager.getDefaults().getFont("Label.font")) == null) {
                        UIManager.put("Label.font", new Font("Consolas", 0, 12));
                    }
                    SwingUtilities.updateComponentTreeUI(GDConfigPane.this.frame);
                    GDStashFrame.iniConfig.sectUI.lookNFeel = info[i].getName();
                    GDStashFrame.adjustUI(GDConfigPane.this.frame);
                    break;
                }
            }
            catch (Exception ex) {
                JComboBox jComboBox = GDConfigPane.this.cbLookNFeel;
                jComboBox.setSelectedItem(GDStashFrame.iniConfig.sectUI.lookNFeel);
            }
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class LanguageListener
    implements ActionListener {
        private LanguageListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectUI.language = (String)GDConfigPane.this.cbLanguage.getSelectedItem();
            try {
                GDStashFrame.setGDLocale(GDStashFrame.iniConfig.sectUI.language, GDConfigPane.this.frame);
            }
            catch (IOException ex) {
                GDMsgLogger.addError(ex);
            }
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class LocalizationListener
    implements ActionListener {
        private LocalizationListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.dbConfig.gdLocal = (String)GDConfigPane.this.cbGDLocal.getSelectedItem();
        }
    }

    private class ModListener
    implements ActionListener {
        private ModListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            GDStashFrame.iniConfig.sectHistory.lastMod = (String)GDConfigPane.this.cbMod.getSelectedItem();
            GDConfigPane.this.initData();
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "MESSAGES"), GDLog.MessageType.Info, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"), false, false);
        }
    }

    private class ExportDirListener
    implements ActionListener {
        private ExportDirListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser chooser = new JFileChooser(GDConfigPane.this.dirExport);
            chooser.setFileSelectionMode(1);
            chooser.setAcceptAllFileFilterUsed(false);
            if (chooser.showOpenDialog(GDConfigPane.this) == 0) {
                GDConfigPane.this.dirExport = chooser.getSelectedFile();
                try {
                    String s = GDConfigPane.this.dirExport.getCanonicalPath();
                    GDConfigPane.this.strExport = s;
                    GDConfigPane.this.lblExport.setText(GDConfigPane.this.strExport);
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class SaveDirListener
    implements ActionListener {
        private SaveDirListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser chooser = new JFileChooser(GDConfigPane.this.dirSave);
            chooser.setFileSelectionMode(1);
            chooser.setAcceptAllFileFilterUsed(false);
            if (chooser.showOpenDialog(GDConfigPane.this) == 0) {
                GDConfigPane.this.dirSave = chooser.getSelectedFile();
                try {
                    String s = GDConfigPane.this.dirSave.getCanonicalPath();
                    if (GDConfigPane.this.isCorrectSaveDir(s)) {
                        GDConfigPane.this.strSave = s;
                        GDConfigPane.this.lblSave.setText(GDConfigPane.this.strSave);
                        if (GDStashFrame.dbConfig.gddbInit) {
                            GDStashFrame.iniConfig.sectDir.savePath = GDConfigPane.this.strSave;
                            GDStashInfoList.findStashes(GDConfigPane.this.frame, null, null);
                            GDCharInfoList.findChars(GDConfigPane.this.frame, null);
                            ((GDConfigPane)GDConfigPane.this).frame.pnlTransfer.setStashInfo(GDStashInfoList.defaultStash);
                            ((GDConfigPane)GDConfigPane.this).frame.pnlCraft.setStashInfo(GDStashInfoList.defaultStash);
                        }
                    } else {
                        GDDialog dialog = new GDDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_WRONG_DIR"), 4, GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"), true);
                        dialog.setVisible(true);
                    }
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class GDDirListener
    implements ActionListener {
        private GDDirListener() {
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser chooser = new JFileChooser(GDConfigPane.this.dirGD);
            chooser.setFileSelectionMode(1);
            chooser.setAcceptAllFileFilterUsed(false);
            if (chooser.showOpenDialog(GDConfigPane.this) == 0) {
                GDConfigPane.this.dirGD = chooser.getSelectedFile();
                try {
                    String s = GDConfigPane.this.dirGD.getCanonicalPath();
                    if (GDConfigPane.this.isCorrectInstallDir(s)) {
                        GDConfigPane.this.strGD = s;
                        GDConfigPane.this.lblGD.setText(GDConfigPane.this.strGD);
                        GDConfigPane.this.cbMod.setModel(GDConfigPane.this.buildModModel());
                        GDConfigPane.this.cbGDLocal.setModel(GDConfigPane.this.buildGDLanguageModel());
                        s = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX1.arz";
                        File fGDX1 = new File(s);
                        GDStashFrame.expansionAshesOfMalmouth = fGDX1.exists();
                        s = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX2.arz";
                        File fGDX2 = new File(s);
                        GDStashFrame.expansionForgottenGods = fGDX2.exists();
                        s = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "gdx3" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX3.arz";
                        File fGDX3 = new File(s);
                        GDStashFrame.expansionFangsOfAsterkarn = fGDX3.exists();
                    } else {
                        GDDialog dialog = new GDDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_WRONG_DIR"), 4, GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"), true);
                        dialog.setVisible(true);
                    }
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"));
        }
    }

    private class TextureConvertWorker
    extends SwingWorker<Void, Void> {
        private GDProgressDialog prog;
        private boolean completed;

        public TextureConvertWorker() {
            GDConfigPane.this.setCursor(Cursor.getPredefinedCursor(3));
            this.prog = new GDProgressDialog((Frame)GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_CONVERT_TEX"));
            this.completed = false;
            this.prog.setVisible(true);
        }

        @Override
        public Void doInBackground() {
            GDMsgLogger.clear();
            this.completed = false;
            boolean success = true;
            ARZDecompress.convertTextures(GDConfigPane.this.strExport);
            if (GDMsgLogger.errorsInLog()) {
                success = false;
            }
            if (success) {
                this.completed = true;
            }
            return null;
        }

        @Override
        public void done() {
            this.prog.setVisible(false);
            this.prog.dispose();
            if (!this.completed && !GDMsgLogger.errorsInLog()) {
                GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_TEX_CONVERT"));
            }
            GDConfigPane.this.setCursor(Cursor.getDefaultCursor());
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCC_TEX_CONVERT"), GDLog.MessageType.Success, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_TEX_CONVERT"), true, false);
        }
    }

    private class ARZExportWorker
    extends SwingWorker<Void, Void> {
        private GDProgressDialog prog;
        private boolean completed;

        public ARZExportWorker() {
            GDConfigPane.this.setCursor(Cursor.getPredefinedCursor(3));
            this.prog = new GDProgressDialog((Frame)GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_EXP_ARCS"));
            this.completed = false;
            this.addPropertyChangeListener(new PropertyChangeListener(){

                @Override
                public void propertyChange(PropertyChangeEvent e) {
                    if (e.getPropertyName().equals("progress")) {
                        int i = (Integer)e.getNewValue();
                        if (i < 30) {
                            ARZExportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_EXP_ARCS"));
                        }
                        if (i >= 30 && i < 70) {
                            ARZExportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_DEC_DB_ARZ"));
                        }
                        if (i >= 70) {
                            ARZExportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_EXP_DB_ARZ"));
                        }
                    }
                }
            });
            this.prog.setVisible(true);
        }

        @Override
        public Void doInBackground() {
            boolean isMod;
            GDMsgLogger.clear();
            this.setProgress(0);
            this.completed = false;
            boolean success = true;
            String db = GDConfigPane.this.getModDatabase();
            boolean bl = isMod = db != null;
            if (!isMod) {
                db = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "database.arz";
            }
            GDStashFrame.arcList = GDConfigPane.this.getExportARCList();
            GDStashFrame.arcList.writeFiles(GDConfigPane.this.strExport, !isMod);
            this.setProgress(30);
            GDStashFrame.arz = new ARZDecompress(db);
            GDStashFrame.arz.decompress();
            GDStashFrame.arz.extractRecords(GDConfigPane.this.strExport);
            this.setProgress(90);
            if (GDMsgLogger.errorsInLog()) {
                success = false;
            }
            if (success) {
                this.completed = true;
            }
            return null;
        }

        @Override
        public void done() {
            this.prog.setVisible(false);
            this.prog.dispose();
            if (!this.completed && !GDMsgLogger.errorsInLog()) {
                GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_DB_EXPORT"));
            }
            GDStashFrame.arcList = null;
            if (GDStashFrame.arz != null) {
                GDStashFrame.arz.clear();
                GDStashFrame.arz = null;
            }
            GDConfigPane.this.setCursor(Cursor.getDefaultCursor());
            GDMsgLogger.showLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCC_DB_EXPORT"), GDLog.MessageType.Success, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_DB_EXPORT"), true, false);
        }
    }

    private class DBImportWorker
    extends SwingWorker<Void, Void> {
        private GDProgressDialog prog;
        private boolean completed;

        public DBImportWorker() {
            GDConfigPane.this.setCursor(Cursor.getPredefinedCursor(3));
            this.prog = new GDProgressDialog((Frame)GDConfigPane.this.frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_LOAD_ARCS"));
            this.completed = false;
            this.addPropertyChangeListener(new PropertyChangeListener(){

                @Override
                public void propertyChange(PropertyChangeEvent e) {
                    if (e.getPropertyName().equals("progress")) {
                        int i = (Integer)e.getNewValue();
                        if (i < 10) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_LOAD_ARCS"));
                        }
                        if (i >= 10 && i < 20) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_IMP_MOD"));
                        }
                        if (i >= 20 && i < 25) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_DEC_GDX3_ARZ"));
                        }
                        if (i >= 25 && i < 30) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_IMP_GDX3_ARZ"));
                        }
                        if (i >= 30 && i < 35) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_DEC_GDX2_ARZ"));
                        }
                        if (i >= 35 && i < 40) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_IMP_GDX2_ARZ"));
                        }
                        if (i >= 40 && i < 50) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_DEC_GDX1_ARZ"));
                        }
                        if (i >= 50 && i < 60) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_IMP_GDX1_ARZ"));
                        }
                        if (i >= 60 && i < 70) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_DEC_DB_ARZ"));
                        }
                        if (i >= 70 && i < 80) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_IMP_DB_ARZ"));
                        }
                        if (i >= 80 && i < 90) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_IMP_IMAGES"));
                        }
                        if (i >= 90 && i < 100) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROC_UPD_STASH"));
                        }
                        if (i >= 100) {
                            DBImportWorker.this.prog.setText(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "PROG_LOAD_STASH"));
                        }
                    }
                }
            });
            this.prog.setVisible(true);
        }

        @Override
        public Void doInBackground() {
            try {
                String db;
                GDMsgLogger.clear();
                GDStashFrame.dbConfig.gddbInit = false;
                this.setProgress(0);
                this.completed = false;
                boolean processVanilla = true;
                String mod = (String)GDConfigPane.this.cbMod.getSelectedItem();
                if (mod != null && !mod.isEmpty()) {
                    processVanilla = !GDConfigPane.this.cbModStandalone.isSelected();
                }
                String s = null;
                String order = null;
                boolean success = true;
                GDStashFrame.arcList = GDConfigPane.this.getImportTextARCList();
                GDStashFrame.arcList.decompress();
                if (GDMsgLogger.severeErrorsInLog()) {
                    success = false;
                }
                if (success && (order = GDStashFrame.arcList.getTag(ARCDecompress.FileModule.GD, "tags_items.txt", "tagItemNameOrder", false)) == null) {
                    Object[] args = new Object[]{"tagItemNameOrder", "tags_items.txt"};
                    String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_TAG_NOT_FOUND", args);
                    GDMsgLogger.addError(msg);
                    success = false;
                }
                if (success) {
                    GDDBData.clearBuffers();
                    success = GDDBData.createDataTables();
                }
                if (success) {
                    DBEngineTagText.collectTags(GDStashFrame.arcList);
                    boolean bl = success = success && DBConfig.setItemNameOrder("1.0.8", "1.8.2g", order);
                    if (success) {
                        success = DBEngineTagText.storeTags();
                    }
                }
                if (success && mod != null && !mod.isEmpty() && (db = GDConfigPane.this.getModDatabase()) != null) {
                    this.setProgress(10);
                    GDStashFrame.arz = new ARZDecompress(db);
                    GDStashFrame.arz.decompress();
                    if (GDMsgLogger.severeErrorsInLog()) {
                        success = false;
                    }
                    if (success) {
                        success = GDStashFrame.arz.insertData(false);
                    }
                }
                if (GDStashFrame.arz != null) {
                    GDStashFrame.arz.clear();
                }
                if (success && processVanilla && GDStashFrame.expansionFangsOfAsterkarn) {
                    this.setProgress(20);
                    s = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "gdx3" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX3.arz";
                    GDStashFrame.arz = new ARZDecompress(s);
                    GDStashFrame.arz.decompress();
                    if (GDMsgLogger.severeErrorsInLog()) {
                        success = false;
                    }
                    this.setProgress(25);
                    if (success) {
                        success = GDStashFrame.arz.insertData(true);
                    }
                }
                if (GDStashFrame.arz != null) {
                    GDStashFrame.arz.clear();
                }
                if (success && processVanilla && GDStashFrame.expansionForgottenGods) {
                    this.setProgress(30);
                    s = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX2.arz";
                    GDStashFrame.arz = new ARZDecompress(s);
                    GDStashFrame.arz.decompress();
                    if (GDMsgLogger.severeErrorsInLog()) {
                        success = false;
                    }
                    this.setProgress(35);
                    if (success) {
                        success = GDStashFrame.arz.insertData(true);
                    }
                }
                if (GDStashFrame.arz != null) {
                    GDStashFrame.arz.clear();
                }
                if (success && processVanilla && GDStashFrame.expansionAshesOfMalmouth) {
                    this.setProgress(40);
                    s = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX1.arz";
                    GDStashFrame.arz = new ARZDecompress(s);
                    GDStashFrame.arz.decompress();
                    if (GDMsgLogger.severeErrorsInLog()) {
                        success = false;
                    }
                    this.setProgress(50);
                    if (success) {
                        success = GDStashFrame.arz.insertData(true);
                    }
                }
                if (GDStashFrame.arz != null) {
                    GDStashFrame.arz.clear();
                }
                if (success && processVanilla) {
                    this.setProgress(60);
                    s = GDConfigPane.this.strGD + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "database.arz";
                    GDStashFrame.arz = new ARZDecompress(s);
                    GDStashFrame.arz.decompress();
                    if (GDMsgLogger.severeErrorsInLog()) {
                        success = false;
                    }
                    this.setProgress(70);
                    if (success) {
                        success = GDStashFrame.arz.insertData(true);
                    }
                }
                if (GDStashFrame.arz != null) {
                    GDStashFrame.arz.clear();
                }
                if (success) {
                    this.setProgress(80);
                    GDStashFrame.arcList = GDConfigPane.this.getImportImageARCList();
                    GDStashFrame.arcList.updateImageData();
                    GDDBData.updateDB();
                }
                if (success && GDMsgLogger.severeErrorsInLog()) {
                    success = false;
                }
                if (success) {
                    this.setProgress(90);
                    success = GDDBData.updateStash();
                    if (GDMsgLogger.severeErrorsInLog()) {
                        success = false;
                    }
                }
                if (success) {
                    success = success && DBConfig.setVersions("1.0.8", "1.8.2g");
                    this.setProgress(100);
                }
                boolean bl = success = success && DBConfig.setGDDBInit("1.0.8", "1.8.2g", success);
                if (success) {
                    String msg = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCC_DB_IMPORT");
                    GDMsgLogger.addSuccess(msg);
                    GDStashFrame.dbConfig.gddbInit = success;
                    GDConfigPane.this.initData();
                }
                if (success) {
                    GDStashInfoList.findStashes(GDConfigPane.this.frame, null, null);
                    if (((GDConfigPane)GDConfigPane.this).frame.pnlTransfer != null) {
                        ((GDConfigPane)GDConfigPane.this).frame.pnlTransfer.setStash(GDStashInfoList.defaultStash);
                    }
                    if (((GDConfigPane)GDConfigPane.this).frame.pnlCraft != null) {
                        ((GDConfigPane)GDConfigPane.this).frame.pnlCraft.setStash(GDStashInfoList.defaultStash);
                    }
                    GDCharInfoList.findChars(GDConfigPane.this.frame, null);
                    if (((GDConfigPane)GDConfigPane.this).frame.pnlCharInventory != null) {
                        ((GDConfigPane)GDConfigPane.this).frame.pnlCharInventory.initCharSelection();
                    }
                    if (((GDConfigPane)GDConfigPane.this).frame.pnlCharEdit != null) {
                        ((GDConfigPane)GDConfigPane.this).frame.pnlCharEdit.initCharSelection();
                    }
                    GDConfigPane.this.frame.refresh();
                    this.completed = true;
                }
            }
            catch (Throwable ex) {
                GDMsgLogger.addError(ex);
                this.completed = false;
            }
            return null;
        }

        @Override
        public void done() {
            this.prog.setVisible(false);
            this.prog.dispose();
            if (!this.completed && !GDMsgLogger.severeErrorsInLog()) {
                GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_DB_IMPORT"));
            }
            GDStashFrame.arcList = null;
            if (GDStashFrame.arz != null) {
                GDStashFrame.arz.clear();
                GDStashFrame.arz = null;
            }
            GDConfigPane.this.setCursor(Cursor.getDefaultCursor());
            GDMsgLogger.showSevereLog(GDConfigPane.this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCC_DB_IMPORT"), GDLog.MessageType.Success, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_DB_IMPORT"), true, false);
        }
    }
}

