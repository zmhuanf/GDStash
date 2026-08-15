/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.Toolkit;
import java.awt.TrayIcon;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowStateListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.gdstash.db.DBAffix;
import org.gdstash.db.DBAffixSet;
import org.gdstash.db.DBConfig;
import org.gdstash.db.DBEngineGame;
import org.gdstash.db.DBEngineLevel;
import org.gdstash.db.DBEnginePlayer;
import org.gdstash.db.DBEngineSkillMaster;
import org.gdstash.db.GDDBData;
import org.gdstash.db.GDDBUtil;
import org.gdstash.file.ARCList;
import org.gdstash.file.ARZDecompress;
import org.gdstash.file.IniConfig;
import org.gdstash.item.GDReagent;
import org.gdstash.ui.GDCollectionTabbedPane;
import org.gdstash.ui.GDConfigPane;
import org.gdstash.ui.GDCraftPane;
import org.gdstash.ui.GDFlexDialog;
import org.gdstash.ui.GDItemCraftPane;
import org.gdstash.ui.GDLogoDialog;
import org.gdstash.ui.GDMassImportPane;
import org.gdstash.ui.GDMasteryInfoPane;
import org.gdstash.ui.GDSplashScreen;
import org.gdstash.ui.GDTabbedPane;
import org.gdstash.ui.GDTransferPane;
import org.gdstash.ui.character.GDCharEditPane;
import org.gdstash.ui.character.GDCharInventoryPane;
import org.gdstash.ui.character.GDCharMasteryImagePane;
import org.gdstash.ui.character.GDCharMasteryPane;
import org.gdstash.ui.util.GDCharInfoList;
import org.gdstash.ui.util.GDStashInfoList;
import org.gdstash.util.GDColor;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDImagePool;
import org.gdstash.util.GDLog;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDStashFrame
extends JFrame {
    public static final boolean canSave = true;
    public static final boolean showRNGNumbers = false;
    public static final boolean showARZExport = false;
    public static final boolean compressedExport = true;
    public static final boolean importModItemsOnly = false;
    public static final boolean extraItemTypes = false;
    public static final boolean sqlDebug = false;
    public static final boolean suppressTagWarnings = true;
    private static final boolean logInfo = false;
    public static final boolean logDetail = false;
    private static List<String> logList;
    public static final String PROGRAM_VERSION = "v1.8.2g";
    public static final String CONFIG_VERSION = "1.0.8";
    public static final String GDDB_VERSION = "1.8.2g";
    public static DBConfig dbConfig;
    public static IniConfig iniConfig;
    public static DBEngineGame engineGame;
    public static DBEnginePlayer enginePlayer;
    public static DBEngineLevel engineLevel;
    public static ARZDecompress arz;
    public static ARCList arcList;
    public static boolean expansionAshesOfMalmouth;
    public static boolean expansionForgottenGods;
    public static boolean expansionFangsOfAsterkarn;
    private static DefaultComboBoxModel<DBAffix> dmCompletion;
    private static DefaultComboBoxModel<DBAffix> dmModifier;
    private static DefaultComboBoxModel<DBAffix> dmModifierCelestial;
    public static GDSplashScreen splash;
    public GDTabbedPane pnlTabbed;
    public GDTransferPane pnlTransfer = new GDTransferPane(GDStashInfoList.defaultStash, this);
    public GDCharInventoryPane pnlCharInventory = new GDCharInventoryPane(this);
    public GDCraftPane pnlCraft = new GDCraftPane(GDStashInfoList.defaultStash, this);
    public GDCharEditPane pnlCharEdit = new GDCharEditPane(this);
    public GDMasteryInfoPane pnlMasteryInfo = new GDMasteryInfoPane(this);
    public GDCollectionTabbedPane pnlCollection = new GDCollectionTabbedPane(this);
    public GDMassImportPane pnlMassImport = new GDMassImportPane(this);
    public GDConfigPane pnlConfig = new GDConfigPane(this);
    public SystemTray tray;
    private PopupMenu trayMenu;
    public TrayIcon trayIcon;

    public static boolean isGrimDawnRunning() {
        boolean found = false;
        try {
            Process p = Runtime.getRuntime().exec(System.getenv("windir") + "\\system32\\tasklist.exe");
            try (BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));){
                String line = input.readLine();
                while (line != null) {
                    if (line.toUpperCase(GDConstants.LOCALE_US).contains("GRIM DAWN.EXE")) {
                        found = true;
                        break;
                    }
                    line = input.readLine();
                }
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
        return found;
    }

    public static void initCraftingAffixes() {
        if (iniConfig == null) {
            return;
        }
        if (GDStashFrame.iniConfig.sectHistory == null) {
            return;
        }
        if (GDDBData.doesExist(GDStashFrame.iniConfig.sectHistory.lastMod)) {
            boolean exists = false;
            try {
                if (GDDBUtil.tableExists("GD_AFFIXSET")) {
                    exists = true;
                }
            }
            catch (SQLException ex) {
                exists = false;
            }
            if (exists) {
                List<DBAffixSet> craftSets = DBAffixSet.getCraftingAffixes();
                List<DBAffix> craftAffixes = GDItemCraftPane.extractAffixes(null, craftSets, 3);
                if (craftAffixes == null) {
                    craftAffixes = new LinkedList<DBAffix>();
                }
                Collections.sort(craftAffixes, new DBAffix.AffixComparator());
                List<DBAffixSet> compSets = DBAffixSet.getCompletionAffixes();
                List<DBAffix> compAffixes = GDItemCraftPane.extractAffixes(null, compSets, 4);
                if (compAffixes == null) {
                    compAffixes = new LinkedList<DBAffix>();
                }
                Collections.sort(compAffixes, new DBAffix.AffixComparator());
                dmCompletion = new DefaultComboBoxModel();
                dmModifier = new DefaultComboBoxModel();
                dmModifierCelestial = new DefaultComboBoxModel();
                dmCompletion.addElement(null);
                dmModifier.addElement(null);
                dmModifierCelestial.addElement(null);
                for (DBAffix affix : compAffixes) {
                    if (affix == null || affix.getAffixType() != 4) continue;
                    dmCompletion.addElement(affix);
                }
                for (DBAffix affix : craftAffixes) {
                    if (affix == null || affix.getAffixType() != 3) continue;
                    dmModifier.addElement(affix);
                    if (!affix.getAffixID().equals("records/items/lootaffixes/crafting/ac02_healthregen.dbr") && !affix.getAffixID().equals("records/items/lootaffixes/crafting/ad08_da.dbr") && !affix.getAffixID().equals("records/items/lootaffixes/crafting/ao14_oa.dbr")) continue;
                    dmModifierCelestial.addElement(affix);
                }
            }
        }
    }

    public static void readDBConfig(Frame frame) {
        GDLogoDialog dialog;
        boolean exists = false;
        try {
            exists = GDDBUtil.tableExists("INFO_CONFIG");
        }
        catch (SQLException ex) {
            exists = false;
            GDMsgLogger.clear();
        }
        if (!exists) {
            try {
                GDDBData.createConfigTables();
            }
            catch (SQLException ex) {
                GDMsgLogger.addError(ex);
                while (ex.getNextException() != null) {
                    ex = ex.getNextException();
                    GDMsgLogger.addError(ex);
                }
                return;
            }
        }
        DBConfig.reset();
        DBEngineGame.reset();
        DBEnginePlayer.reset();
        DBEngineLevel.reset();
        DBEngineSkillMaster.reset();
        DBConfig config = DBConfig.get();
        if (config == null) {
            dbConfig = new DBConfig();
        } else {
            dbConfig = config;
            if (!CONFIG_VERSION.equals(config.configVer)) {
                GDStashFrame.dbConfig.configInit = false;
                GDStashFrame.dbConfig.configVer = CONFIG_VERSION;
            }
            if (!GDDB_VERSION.equals(config.gddbVer)) {
                GDStashFrame.dbConfig.gddbInit = false;
                GDStashFrame.dbConfig.gddbVer = GDDB_VERSION;
            }
        }
        if (!GDStashFrame.dbConfig.configInit && !GDStashFrame.dbConfig.gddbInit) {
            dialog = new GDLogoDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_CONFIG_IMPORT"), 2, frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "INFORMATION"), true);
            dialog.setVisible(true);
        } else {
            if (!GDStashFrame.dbConfig.configInit) {
                dialog = new GDLogoDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_CONFIGURE_PROG"), 2, frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "INFORMATION"), true);
                dialog.setVisible(true);
            }
            if (!GDStashFrame.dbConfig.gddbInit) {
                dialog = new GDLogoDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_IMPORT_DB"), 2, frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "INFORMATION"), true);
                dialog.setVisible(true);
            }
        }
        if (!GDStashFrame.dbConfig.gddbInit) {
            return;
        }
        DBEngineGame game = DBEngineGame.get();
        engineGame = game == null ? new DBEngineGame() : game;
        DBEnginePlayer player = DBEnginePlayer.get();
        enginePlayer = player == null ? new DBEnginePlayer() : player;
        DBEngineLevel level = DBEngineLevel.get();
        engineLevel = level == null ? new DBEngineLevel() : level;
        GDMasteryInfoPane.initStats();
        GDCharMasteryPane.loadMasteries();
        GDCharMasteryImagePane.initStats();
    }

    private static DefaultComboBoxModel<DBAffix> cloneComboBoxModel(DefaultComboBoxModel<DBAffix> model) {
        DefaultComboBoxModel<DBAffix> clone = new DefaultComboBoxModel<DBAffix>();
        for (int i = 0; i < model.getSize(); ++i) {
            DBAffix affix = model.getElementAt(i);
            clone.addElement(affix);
        }
        return clone;
    }

    public static DefaultComboBoxModel<DBAffix> getCompletion() {
        return GDStashFrame.cloneComboBoxModel(dmCompletion);
    }

    public static DefaultComboBoxModel<DBAffix> getModifier() {
        return GDStashFrame.cloneComboBoxModel(dmModifier);
    }

    public static DefaultComboBoxModel<DBAffix> getCelestialModifier() {
        return GDStashFrame.cloneComboBoxModel(dmModifierCelestial);
    }

    public static void setGDLocale(String language, GDStashFrame frame) throws IOException {
        GDMsgFormatter.setGDLocale(language);
        GDStashFrame.adjustUI(frame);
    }

    private static void changeFontRecursive(Container root, int fontSize) {
        for (Component c : root.getComponents()) {
            Font font = c.getFont();
            font = font.deriveFont((float)fontSize);
            c.setFont(font);
            if (!(c instanceof Container)) continue;
            GDStashFrame.changeFontRecursive((Container)c, fontSize);
        }
    }

    public static void adjustUI(GDStashFrame frame) {
        if (frame != null) {
            frame.adjustUI();
        }
    }

    public static void setMnemonic(AbstractButton ab, String tag) {
        String s = GDMsgFormatter.getString(GDMsgFormatter.rbUI, tag);
        if (s == null) {
            return;
        }
        if (s.isEmpty()) {
            return;
        }
        char c = s.charAt(0);
        switch (c) {
            case 'A': {
                ab.setMnemonic(65);
                break;
            }
            case 'B': {
                ab.setMnemonic(66);
                break;
            }
            case 'C': {
                ab.setMnemonic(67);
                break;
            }
            case 'D': {
                ab.setMnemonic(68);
                break;
            }
            case 'E': {
                ab.setMnemonic(69);
                break;
            }
            case 'F': {
                ab.setMnemonic(70);
                break;
            }
            case 'G': {
                ab.setMnemonic(71);
                break;
            }
            case 'H': {
                ab.setMnemonic(72);
                break;
            }
            case 'I': {
                ab.setMnemonic(73);
                break;
            }
            case 'J': {
                ab.setMnemonic(74);
                break;
            }
            case 'K': {
                ab.setMnemonic(75);
                break;
            }
            case 'L': {
                ab.setMnemonic(76);
                break;
            }
            case 'M': {
                ab.setMnemonic(77);
                break;
            }
            case 'N': {
                ab.setMnemonic(78);
                break;
            }
            case 'O': {
                ab.setMnemonic(79);
                break;
            }
            case 'P': {
                ab.setMnemonic(80);
                break;
            }
            case 'Q': {
                ab.setMnemonic(81);
                break;
            }
            case 'R': {
                ab.setMnemonic(82);
                break;
            }
            case 'S': {
                ab.setMnemonic(83);
                break;
            }
            case 'T': {
                ab.setMnemonic(84);
                break;
            }
            case 'U': {
                ab.setMnemonic(85);
                break;
            }
            case 'V': {
                ab.setMnemonic(86);
                break;
            }
            case 'W': {
                ab.setMnemonic(87);
                break;
            }
            case 'X': {
                ab.setMnemonic(88);
                break;
            }
            case 'Y': {
                ab.setMnemonic(89);
                break;
            }
            case 'Z': {
                ab.setMnemonic(90);
            }
        }
    }

    public static void messageToList(String str) {
    }

    public static void listToLog() {
    }

    public static void setApplicationFont(float size) {
        Enumeration enumer = UIManager.getDefaults().keys();
        while (enumer.hasMoreElements()) {
            Object key = enumer.nextElement();
            Object value = UIManager.get(key);
            if (!(value instanceof Font)) continue;
            Font font = (Font)value;
            font = font.deriveFont(size);
            UIManager.put(key, font);
        }
    }

    public static void renameCharDir(File fDirOld, File fDirNew, GDStashFrame frame) {
        if (GDCharInfoList.gdCharFileInfos == null) {
            return;
        }
        for (GDCharInfoList.GDCharFileInfo info : GDCharInfoList.gdCharFileInfos) {
            File fDir;
            if (info.charFile == null || (fDir = info.charFile.getParentFile()) == null || !fDir.equals(fDirOld)) continue;
            try {
                File f;
                String name = info.charFile.getName();
                String s = fDirNew.getCanonicalPath() + GDConstants.FILE_SEPARATOR + name;
                info.charFile = f = new File(s);
                if (info.gdChar != null) {
                    info.gdChar.setFileDir(fDirNew);
                }
                GDCharInfoList.adjustCharInfo(info);
            }
            catch (IOException ex) {
                GDMsgLogger.addError(ex);
            }
        }
    }

    public GDStashFrame() {
        super("Grim Dawn Stash v1.8.2g - " + System.getProperty("java.vm.name") + " " + System.getProperty("java.version"));
        this.pnlTabbed = new GDTabbedPane(this);
        this.setDefaultCloseOperation(0);
        if (SystemTray.isSupported()) {
            this.tray = SystemTray.getSystemTray();
            this.trayMenu = new PopupMenu();
            MenuItem itemShow = new MenuItem(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "MENU_SHOW"));
            MenuItem itemExit = new MenuItem(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "MENU_EXIT"));
            this.trayMenu.add(itemShow);
            itemShow.addActionListener(new ActionListener(){

                @Override
                public void actionPerformed(ActionEvent e) {
                    GDStashFrame.this.setVisible(true);
                }
            });
            this.trayMenu.add(itemExit);
            itemExit.addActionListener(new ActionListener(){

                @Override
                public void actionPerformed(ActionEvent e) {
                    boolean close = GDStashFrame.this.closeFrame();
                    if (close) {
                        System.exit(0);
                    }
                }
            });
            Image image = Toolkit.getDefaultToolkit().getImage("image" + GDConstants.FILE_SEPARATOR + "GDS_TrayIcon.png");
            this.trayIcon = new TrayIcon(image, "GD Stash", this.trayMenu);
            if (GDStashFrame.iniConfig.sectUI.minimizeToTray) {
                try {
                    this.tray.add(this.trayIcon);
                }
                catch (Exception ex) {
                    this.tray = null;
                }
            }
        }
        this.addWindowListener(new GDCloseWindowListener());
        this.addWindowStateListener(new GDWindowListener());
        this.addComponentListener(new GDResizeListener());
        if (splash != null) {
            splash.setVisible(false);
            splash.dispose();
            splash = null;
        }
        this.setIconImage(GDImagePool.iconLogo64x64.getImage());
        this.add(this.pnlTabbed);
    }

    private void adjustUI() {
        if (this.pnlTransfer != null) {
            this.pnlTransfer.adjustUI();
        }
        if (this.pnlCharInventory != null) {
            this.pnlCharInventory.adjustUI();
        }
        if (this.pnlCraft != null) {
            this.pnlCraft.adjustUI();
        }
        if (this.pnlCharEdit != null) {
            this.pnlCharEdit.adjustUI();
        }
        if (this.pnlMasteryInfo != null) {
            this.pnlMasteryInfo.adjustUI();
        }
        if (this.pnlMassImport != null) {
            this.pnlMassImport.adjustUI();
        }
        if (this.pnlCollection != null) {
            this.pnlCollection.adjustUI();
        }
        if (this.pnlConfig != null) {
            this.pnlConfig.adjustUI();
        }
        if (this.pnlTabbed != null) {
            this.pnlTabbed.adjustUI();
        }
    }

    public void checkTabs() {
        if (this.pnlTabbed != null) {
            this.pnlTabbed.checkTabs();
        }
    }

    public void refresh() {
        GDDBData.clearBuffers();
        GDCharInfoList.updateCharSummary();
        if (this.pnlTransfer != null) {
            this.pnlTransfer.refresh();
        }
        if (this.pnlCharInventory != null) {
            this.pnlCharInventory.refresh();
        }
        if (this.pnlCraft != null) {
            this.pnlCraft.refresh();
        }
        if (this.pnlCharEdit != null) {
            this.pnlCharEdit.refresh();
        }
    }

    public boolean closeFrame() {
        boolean stashChanges = false;
        boolean charChanges = false;
        if (GDStashInfoList.gdStashFileInfos != null) {
            for (GDStashInfoList.GDStashFileInfo gDStashFileInfo : GDStashInfoList.gdStashFileInfos) {
                if (gDStashFileInfo.gdStash == null || !gDStashFileInfo.gdStash.hasChanged()) continue;
                stashChanges = true;
                break;
            }
        }
        if (GDCharInfoList.gdCharFileInfos != null) {
            for (GDCharInfoList.GDCharFileInfo gDCharFileInfo : GDCharInfoList.gdCharFileInfos) {
                if (gDCharFileInfo.gdChar == null || !gDCharFileInfo.gdChar.hasChanged()) continue;
                charChanges = true;
                break;
            }
        }
        if (stashChanges || charChanges) {
            int i = 0;
            JButton[] jButtonArray = new JButton[]{new JButton(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_SAVE"), GDImagePool.iconBtnSave24), new JButton(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "BTN_QUIT"), GDImagePool.iconBtnCancel24)};
            String tag = null;
            tag = stashChanges && charChanges ? "TXT_SAVE_CHANGES_ALL" : (stashChanges ? "TXT_SAVE_CHANGES_STASH" : "TXT_SAVE_CHANGES_CHAR");
            i = GDFlexDialog.showDialog(GDMsgFormatter.getString(GDMsgFormatter.rbUI, tag), jButtonArray, 2, null, true);
            if (i == -1) {
                return false;
            }
            if (i == 0) {
                if (this.isCloudSaveDir() && GDStashFrame.isGrimDawnRunning()) {
                    GDMsgLogger.addInfo(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "INFO_GD_CLOUD_SAVE"));
                    GDMsgLogger.addInfo(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "INFO_GD_CLOSE"));
                    GDMsgLogger.showLog(this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "INFO_GD_RUNNING"), GDLog.MessageType.Info, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "INFO_GD_RUNNING"));
                    return false;
                }
                boolean success = true;
                if (stashChanges && GDStashInfoList.gdStashFileInfos != null) {
                    for (GDStashInfoList.GDStashFileInfo gDStashFileInfo : GDStashInfoList.gdStashFileInfos) {
                        if (gDStashFileInfo.gdStash == null || !gDStashFileInfo.gdStash.hasChanged()) continue;
                        try {
                            gDStashFileInfo.gdStash.write();
                        }
                        catch (Exception ex) {
                            GDMsgLogger.addError(ex);
                            success = false;
                        }
                    }
                }
                if (charChanges && GDCharInfoList.gdCharFileInfos != null) {
                    for (GDCharInfoList.GDCharFileInfo gDCharFileInfo : GDCharInfoList.gdCharFileInfos) {
                        if (gDCharFileInfo.gdChar == null || !gDCharFileInfo.gdChar.hasChanged()) continue;
                        try {
                            gDCharFileInfo.gdChar.write();
                        }
                        catch (Exception ex) {
                            GDMsgLogger.addError(ex);
                            success = false;
                        }
                    }
                }
                if (!success) {
                    GDMsgLogger.showLog(this, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCCESS"), GDLog.MessageType.Error, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"));
                    return false;
                }
            }
        }
        boolean bl = GDStashFrame.iniConfig.sectWindow.maximized = (this.getExtendedState() & 6) == 6;
        if (!GDStashFrame.iniConfig.sectWindow.maximized) {
            GDStashFrame.iniConfig.sectWindow.x = this.getX();
            GDStashFrame.iniConfig.sectWindow.y = this.getY();
            GDStashFrame.iniConfig.sectWindow.w = this.getWidth();
            GDStashFrame.iniConfig.sectWindow.h = this.getHeight();
        }
        iniConfig.writeWindowSection();
        GDDBData.closeConnections();
        return true;
    }

    public String getSaveDir() {
        if (this.pnlConfig == null) {
            return null;
        }
        return this.pnlConfig.getSaveDir();
    }

    public boolean isCloudSaveDir() {
        String dir = this.getSaveDir();
        if (dir == null) {
            return false;
        }
        return dir.contains("219990");
    }

    public String getSelectedMod() {
        if (this.pnlConfig == null) {
            return null;
        }
        return this.pnlConfig.getSelectedMod();
    }

    private static void test() {
        File file = new File("D:" + GDConstants.FILE_SEPARATOR + "reagents.gst");
        GDReagent r = new GDReagent(file, null);
        r.read(null);
        try {
            r.write();
        }
        catch (IOException ex) {
            System.out.println(ex);
        }
        System.exit(0);
    }

    public static void main(String[] args) {
        try {
            UIManager.LookAndFeelInfo[] info = UIManager.getInstalledLookAndFeels();
            for (int i = 0; i < info.length; ++i) {
                if (!info[i].getName().equals(GDStashFrame.iniConfig.sectUI.lookNFeel)) continue;
                UIManager.setLookAndFeel(info[i].getClassName());
                GDColor.setLookAndFeelUI(info[i].getClassName());
                break;
            }
        }
        catch (Exception info) {
            // empty catch block
        }
        DBAffix.fillBuffer();
        Starter starter = new Starter();
        SwingUtilities.invokeLater(starter);
    }

    static {
        dbConfig = null;
        iniConfig = null;
        engineGame = null;
        enginePlayer = null;
        engineLevel = null;
        expansionAshesOfMalmouth = false;
        expansionForgottenGods = false;
        expansionFangsOfAsterkarn = false;
        try {
            GDStashFrame.setGDLocale("English", null);
            GDMsgFormatter.readHTMLResourceBundle();
        }
        catch (IOException ex) {
            System.out.println(ex.getMessage());
            GDMsgLogger.printStackTrace(ex);
            System.exit(1);
        }
        iniConfig = IniConfig.get();
        if (GDStashFrame.iniConfig.sectDir.gdPath != null && !GDStashFrame.iniConfig.sectDir.gdPath.isEmpty()) {
            String s = GDStashFrame.iniConfig.sectDir.gdPath + GDConstants.FILE_SEPARATOR + "gdx1" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX1.arz";
            File fGDX1 = new File(s);
            expansionAshesOfMalmouth = fGDX1.exists();
            s = GDStashFrame.iniConfig.sectDir.gdPath + GDConstants.FILE_SEPARATOR + "gdx2" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX2.arz";
            File fGDX2 = new File(s);
            expansionForgottenGods = fGDX2.exists();
            s = GDStashFrame.iniConfig.sectDir.gdPath + GDConstants.FILE_SEPARATOR + "gdx3" + GDConstants.FILE_SEPARATOR + "database" + GDConstants.FILE_SEPARATOR + "GDX3.arz";
            File fGDX3 = new File(s);
            expansionFangsOfAsterkarn = fGDX3.exists();
        }
        GDImagePool.loadLogos();
        GDImagePool.loadImages();
        try {
            GDDBData.createConfigTables();
        }
        catch (SQLException ex) {
            System.out.println(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_INIT_DB"));
            System.out.println(ex.getMessage());
            while (ex.getNextException() != null) {
                ex = ex.getNextException();
                System.out.println(ex.getMessage());
            }
            GDMsgLogger.printStackTrace(ex);
            System.exit(1);
        }
        GDStashFrame.readDBConfig(null);
        try {
            GDStashFrame.setGDLocale(GDStashFrame.iniConfig.sectUI.language, null);
        }
        catch (IOException ex) {
            System.out.println(ex.getMessage());
            GDMsgLogger.printStackTrace(ex);
            System.exit(1);
        }
        GDLog logStash = new GDLog();
        GDStashInfoList.findStashes(null, null, logStash);
        GDCharInfoList.findChars(null, null);
        if (GDStashFrame.dbConfig.configInit && GDStashFrame.dbConfig.gddbInit) {
            splash = new GDSplashScreen();
        } else {
            splash = null;
            logStash.clear();
        }
        GDImagePool.loadTiles();
        try {
            Class.forName("com.jtattoo.plaf.acryl.AcrylLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Acryl", "com.jtattoo.plaf.acryl.AcrylLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.aero.AeroLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Aero", "com.jtattoo.plaf.aero.AeroLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.aluminum.AluminumLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Aluminum", "com.jtattoo.plaf.aluminum.AluminumLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.fast.FastLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Fast", "com.jtattoo.plaf.fast.FastLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.graphite.GraphiteLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Graphite", "com.jtattoo.plaf.graphite.GraphiteLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.luna.LunaLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Luna", "com.jtattoo.plaf.luna.LunaLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.mcwin.McWinLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - McWin", "com.jtattoo.plaf.mcwin.McWinLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.mint.MintLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Mint", "com.jtattoo.plaf.mint.MintLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.smart.SmartLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Smart", "com.jtattoo.plaf.smart.SmartLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.hifi.HiFiLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - HiFi (dark)", "com.jtattoo.plaf.hifi.HiFiLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.jtattoo.plaf.noire.NoireLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("JTattoo - Noire (dark)", "com.jtattoo.plaf.noire.NoireLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("de.javasoft.plaf.synthetica.SyntheticaStandardLookAndFeel", false, ClassLoader.getSystemClassLoader());
            UIManager.installLookAndFeel("Synthetica", "de.javasoft.plaf.synthetica.SyntheticaStandardLookAndFeel");
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        GDStashFrame.initCraftingAffixes();
        GDMsgLogger.clear();
        if (logStash.containsMessages()) {
            logStash.addWarning(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_STASH_ITEMS_REMOVED"));
            GDMsgLogger.addLog(logStash);
        }
    }

    private class GDResizeListener
    extends ComponentAdapter {
        private GDResizeListener() {
        }

        @Override
        public void componentResized(ComponentEvent e) {
            boolean maximized;
            JFrame frame = (JFrame)e.getComponent();
            boolean bl = maximized = (frame.getExtendedState() & 6) == 6;
            if (!maximized) {
                GDStashFrame.iniConfig.sectWindow.x = frame.getX();
                GDStashFrame.iniConfig.sectWindow.y = frame.getY();
                GDStashFrame.iniConfig.sectWindow.w = frame.getWidth();
                GDStashFrame.iniConfig.sectWindow.h = frame.getHeight();
            }
        }
    }

    private class GDWindowListener
    implements WindowStateListener {
        private GDWindowListener() {
        }

        @Override
        public void windowStateChanged(WindowEvent e) {
            if (e.getNewState() == 0) {
                Window w = e.getWindow();
                w.setLocation(GDStashFrame.iniConfig.sectWindow.x, GDStashFrame.iniConfig.sectWindow.y);
                w.setSize(GDStashFrame.iniConfig.sectWindow.w, GDStashFrame.iniConfig.sectWindow.h);
            }
        }
    }

    private class GDCloseWindowListener
    extends WindowAdapter {
        private GDCloseWindowListener() {
        }

        @Override
        public void windowClosing(WindowEvent e) {
            if (GDStashFrame.iniConfig.sectUI.minimizeToTray && GDStashFrame.this.tray != null) {
                GDStashFrame.this.setDefaultCloseOperation(1);
                return;
            }
            boolean close = GDStashFrame.this.closeFrame();
            if (close) {
                GDStashFrame frame = (GDStashFrame)e.getSource();
                frame.setDefaultCloseOperation(3);
            }
        }
    }

    private static class Starter
    extends Thread {
        private Starter() {
        }

        @Override
        public void run() {
            GDStashFrame frame = null;
            try {
                frame = new GDStashFrame();
                if (!GDStashFrame.dbConfig.configInit || !GDStashFrame.dbConfig.gddbInit) {
                    GDMsgLogger.clear();
                }
                frame.setLocation(GDStashFrame.iniConfig.sectWindow.x, GDStashFrame.iniConfig.sectWindow.y);
                if (GDStashFrame.iniConfig.sectWindow.maximized) {
                    frame.setExtendedState(frame.getExtendedState() | 6);
                } else {
                    frame.setSize(GDStashFrame.iniConfig.sectWindow.w, GDStashFrame.iniConfig.sectWindow.h);
                }
                frame.setVisible(true);
                GDMsgLogger.showLog(frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "MESSAGES"), GDLog.MessageType.Info, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERRORS"), false, false);
            }
            catch (Exception ex) {
                if (frame == null) {
                    String s = null;
                    s = ex.getMessage() == null || ex.getMessage().isEmpty() ? ex.toString() : ex.getMessage();
                    if (s == null) {
                        s = GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_UNEXPECTED");
                    }
                    s = s + GDConstants.LINE_SEPARATOR + GDLog.getStackTrace(ex);
                    JOptionPane.showMessageDialog(null, s, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"), 0);
                    System.exit(1);
                }
                GDMsgLogger.addError(GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERR_EXCEPTION"));
                GDMsgLogger.addError(ex);
                String s = GDLog.getStackTrace(ex);
                GDMsgLogger.addError(s);
                GDMsgLogger.showLog(frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCCESS"), GDLog.MessageType.Error, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "ERROR"));
                System.exit(1);
            }
        }
    }
}

