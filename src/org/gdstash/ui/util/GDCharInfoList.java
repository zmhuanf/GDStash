/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.util;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.character.GDChar;
import org.gdstash.character.GDCharSummary;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDCharInfoList {
    public static List<GDCharFileInfo> gdCharFileInfos;

    public static void findChars(GDStashFrame frame, GDCharFileInfo reloadInfo) {
        List<GDCharFileInfo> infos = gdCharFileInfos;
        gdCharFileInfos = new LinkedList<GDCharFileInfo>();
        if (GDStashFrame.iniConfig == null) {
            return;
        }
        if (GDStashFrame.iniConfig.sectDir.savePath == null) {
            return;
        }
        String mainDir = GDStashFrame.iniConfig.sectDir.savePath + GDConstants.FILE_SEPARATOR + "main";
        GDCharInfoList.findCharsInDir(mainDir);
        String modDir = GDStashFrame.iniConfig.sectDir.savePath + GDConstants.FILE_SEPARATOR + "user";
        GDCharInfoList.findCharsInDir(modDir);
        GDCharInfoList.adjustCharInfos(infos, reloadInfo);
        if (frame != null) {
            if (frame.pnlCharEdit != null) {
                frame.pnlCharEdit.refreshCharSelection();
            }
            if (frame.pnlCharInventory != null) {
                frame.pnlCharInventory.refreshCharSelection();
            }
        }
    }

    private static void findCharsInDir(String charDir) {
        File file = new File(charDir);
        if (file.isDirectory()) {
            GDCharInfoList.processCharDir(file);
        }
        if (file.isFile()) {
            GDCharInfoList.processCharFile(file);
        }
    }

    private static void processCharDir(File dir) {
        if (dir == null) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (int i = 0; i < files.length; ++i) {
            File file = files[i];
            if (file == null) continue;
            if (file.isDirectory()) {
                GDCharInfoList.processCharDir(file);
            }
            if (!file.isFile()) continue;
            GDCharInfoList.processCharFile(file);
        }
    }

    private static void processCharFile(File file) {
        GDCharSummary gdcSum;
        String s = file.getName().toUpperCase(GDConstants.LOCALE_US);
        if (s.equals("PLAYER.GDC") && (gdcSum = GDChar.readCharSummary(file)) != null) {
            File f = file.getParentFile();
            try {
                String dir = f.getCanonicalPath();
                int pos = dir.lastIndexOf(GDConstants.FILE_SEPARATOR);
                if (pos != -1) {
                    dir = dir.substring(pos + 1);
                }
                GDCharFileInfo info = new GDCharFileInfo();
                info.charFile = file;
                info.gdcSummary = gdcSum;
                gdCharFileInfos.add(info);
            }
            catch (IOException ex) {
                GDMsgLogger.addError(ex);
            }
        }
    }

    public static void adjustCharInfo(GDCharFileInfo info) {
        if (info.gdcSummary == null) {
            return;
        }
        String dir = null;
        try {
            info.fileName = info.charFile.getCanonicalPath();
            File parent = info.charFile.getParentFile();
            dir = parent.getCanonicalPath();
        }
        catch (IOException ex) {
            info.fileName = null;
            dir = null;
        }
        String sHC = null;
        String sExp = null;
        sHC = info.gdcSummary.isHardcore() ? GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_CHAR_HARDCORE_SHORT") : GDMsgFormatter.getString(GDMsgFormatter.rbUI, "TXT_CHAR_SOFTCORE_SHORT");
        sExp = info.gdcSummary.getExpansionInfo();
        dir = info.charFile.getParentFile().getParentFile().getName();
        Object[] sArgs = new Object[]{info.gdcSummary.getCharName(), info.gdcSummary.getClassName(), dir, sHC, sExp, info.gdcSummary.getLevel()};
        String s = GDMsgFormatter.format(GDMsgFormatter.rbUI, "TXT_CHAR_SELECT", sArgs);
        info.charInfo = s = "<html>" + s + "</html>";
    }

    public static void adjustCharInfos(List<GDCharFileInfo> infos, GDCharFileInfo reloadInfo) {
        if (gdCharFileInfos == null) {
            return;
        }
        for (GDCharFileInfo info : gdCharFileInfos) {
            GDCharInfoList.adjustCharInfo(info);
            if (infos != null) {
                for (GDCharFileInfo info2 : infos) {
                    if (!info.fileName.equals(info2.fileName) || info2.gdChar == null || info2 == reloadInfo || !info2.gdChar.hasChanged()) continue;
                    info.gdChar = info2.gdChar;
                }
            }
            if (reloadInfo == null || !info.fileName.equals(reloadInfo.fileName)) continue;
            if (info.gdChar == null) {
                info.gdChar = new GDChar(info.charFile);
            }
            info.gdChar.read();
            if (!info.gdChar.hasErrors()) continue;
            info.gdChar = null;
        }
    }

    public static String[] getCharInfos() {
        int size = 1;
        if (gdCharFileInfos != null) {
            size += gdCharFileInfos.size();
        }
        String[] cis = new String[size];
        cis[0] = "";
        if (gdCharFileInfos == null) {
            return cis;
        }
        if (gdCharFileInfos.size() == 0) {
            return cis;
        }
        int i = 1;
        for (GDCharFileInfo info : gdCharFileInfos) {
            cis[i] = info.charInfo;
            ++i;
        }
        return cis;
    }

    public static void updateCharSummary() {
        if (gdCharFileInfos == null) {
            return;
        }
        for (GDCharFileInfo info : gdCharFileInfos) {
            if (info.gdcSummary == null) continue;
            info.gdcSummary.updateClassName();
            GDCharInfoList.adjustCharInfo(info);
        }
    }

    public static class GDCharFileInfo {
        public File charFile;
        public String fileName;
        public GDCharSummary gdcSummary;
        public String charInfo;
        public GDChar gdChar;
    }
}

