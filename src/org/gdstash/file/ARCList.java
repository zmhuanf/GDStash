/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBBitmap;
import org.gdstash.db.DBItem;
import org.gdstash.file.ARCDecompress;
import org.gdstash.ui.GDStashFrame;
import org.gdstash.util.GDConstants;

public class ARCList {
    private ListType listType = ListType.Mixed;
    private List<ARCDecompress> list;

    public ARCList(String dirMod, List<ARCFile> arcs, ListType listType) {
        File file;
        if (listType == ListType.Text) {
            this.listType = ListType.Text;
        }
        if (listType == ListType.Image) {
            this.listType = ListType.Image;
        }
        this.list = new LinkedList<ARCDecompress>();
        if (dirMod != null && !dirMod.isEmpty() && (file = new File(dirMod)).exists()) {
            File[] files = null;
            if (file.isDirectory()) {
                files = file.listFiles();
            }
            if (file.isFile()) {
                files = new File[]{file};
            }
            String modEN = null;
            String modLoc = null;
            ARCDecompress arc = null;
            for (int i = 0; i < files.length; ++i) {
                try {
                    String s = files[i].getCanonicalPath();
                    String t = s.toUpperCase(GDConstants.LOCALE_US);
                    boolean isText = false;
                    boolean doAdd = false;
                    if (t.endsWith(".ZIP")) {
                        isText = true;
                        doAdd = true;
                    }
                    if (t.contains("TEXT_") && t.endsWith(".ARC")) {
                        isText = true;
                        if (t.endsWith("TEXT_EN.ARC")) {
                            modEN = s;
                        }
                        if (GDStashFrame.dbConfig.gdLocal != null && !GDStashFrame.dbConfig.gdLocal.equals("") && t.endsWith(GDStashFrame.dbConfig.gdLocal.toUpperCase(GDConstants.LOCALE_US))) {
                            modLoc = s;
                        }
                    }
                    if (isText) {
                        if (this.listType == ListType.Image || !doAdd) continue;
                        arc = new ARCDecompress(ARCDecompress.FileModule.Mod, s);
                        this.list.add(arc);
                        continue;
                    }
                    if (!t.endsWith(".ARC") || this.listType == ListType.Text) continue;
                    arc = new ARCDecompress(ARCDecompress.FileModule.Mod, s);
                    this.list.add(arc);
                    continue;
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
            if (modLoc == null) {
                modLoc = modEN;
            }
            if (modLoc != null) {
                arc = new ARCDecompress(ARCDecompress.FileModule.Mod, modLoc);
                this.list.add(arc);
            }
        }
        if (arcs != null) {
            for (ARCFile arcFile : arcs) {
                ARCDecompress arc;
                if (arcFile == null || arcFile.filename == null) continue;
                String t = arcFile.filename.toUpperCase(GDConstants.LOCALE_US);
                if (t.endsWith(".ZIP") || t.contains("TEXT_") && t.endsWith(".ARC")) {
                    if (this.listType == ListType.Image) continue;
                    arc = new ARCDecompress(arcFile.module, arcFile.filename);
                    this.list.add(arc);
                    continue;
                }
                if (!t.endsWith(".ARC") || this.listType == ListType.Text) continue;
                arc = new ARCDecompress(arcFile.module, arcFile.filename);
                this.list.add(arc);
            }
        }
    }

    public void decompress() {
        for (ARCDecompress arc : this.list) {
            arc.decompress(null);
        }
    }

    public void writeFiles(String dir, boolean writeVanilla) {
        for (ARCDecompress arc : this.list) {
            String fn = arc.getFileName();
            int pos = fn.indexOf(GDConstants.FILE_SEPARATOR + "mods" + GDConstants.FILE_SEPARATOR);
            if (pos == -1 && !writeVanilla) continue;
            pos = fn.lastIndexOf(GDConstants.FILE_SEPARATOR);
            if (pos == -1) {
                pos = 0;
            }
            String subdir = fn.substring(pos);
            subdir = subdir.substring(0, subdir.length() - 4).toLowerCase();
            arc.writeFiles(dir, subdir);
        }
    }

    public void updateImageData() {
        for (ARCDecompress arc : this.list) {
            arc.updateImageData(null);
        }
        DBBitmap.deleteNoImageBitmaps();
        DBItem.deleteNoImageItems();
    }

    public String getTag(ARCDecompress.FileModule module, String filename, String tag, boolean insertColor) {
        String[] filenames = new String[]{filename};
        return this.getTag(module, filenames, tag, insertColor);
    }

    public String getTag(ARCDecompress.FileModule module, String[] filenames, String tag, boolean insertColor) {
        if (tag == null) {
            return null;
        }
        LinkedList<String> listFN = new LinkedList<String>();
        for (int i = 0; i < filenames.length; ++i) {
            listFN.add(filenames[i]);
        }
        String result = null;
        if (module == ARCDecompress.FileModule.All) {
            ARCDecompress arc;
            Iterator<ARCDecompress> iterator = this.list.iterator();
            while (iterator.hasNext() && (result = (arc = iterator.next()).getTag(listFN, tag, insertColor)) == null) {
            }
        } else {
            for (ARCDecompress arc : this.list) {
                if (module == arc.getModule() && (result = arc.getTag(listFN, tag, insertColor)) != null) break;
            }
            if (result == null) {
                for (ARCDecompress arc : this.list) {
                    if (module != arc.getModule() && (result = arc.getTag(listFN, tag, insertColor)) != null) break;
                }
            }
        }
        if (result != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(result);
            result = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return result;
    }

    public static class ARCFile {
        public ARCDecompress.FileModule module;
        public String filename;

        public ARCFile(ARCDecompress.FileModule module, String filename) {
            this.module = module;
            this.filename = filename;
        }
    }

    public static enum ListType {
        Image,
        Text,
        Mixed;

    }
}

