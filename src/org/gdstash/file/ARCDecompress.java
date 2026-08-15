/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import net.jpountz.lz4.LZ4Factory;
import net.jpountz.lz4.LZ4FastDecompressor;
import org.gdstash.db.DBBitmap;
import org.gdstash.db.DBItem;
import org.gdstash.db.DBSkill;
import org.gdstash.db.DBSkillConnector;
import org.gdstash.file.ARCFilePart;
import org.gdstash.file.ARCFileString;
import org.gdstash.file.ARCFileToC;
import org.gdstash.file.ARCHeader;
import org.gdstash.file.ARZDecompress;
import org.gdstash.file.DDSLoader;
import org.gdstash.file.DynamicByteArray;
import org.gdstash.file.GDBuffer;
import org.gdstash.file.GDParseException;
import org.gdstash.file.GDRandomAccessBuffer;
import org.gdstash.file.GDWriter;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDLog;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class ARCDecompress {
    private String fileName;
    private FileModule module;
    private FileType fileType;
    private ARCHeader header;
    private ARCFilePart[] parts;
    private ARCFileString[] strings;
    private ARCFileToC[] tocs;

    public ARCDecompress(FileModule module, String fileName) {
        this.module = module;
        this.fileName = fileName;
        String extension = fileName.substring(fileName.length() - 4).toUpperCase(GDConstants.LOCALE_US);
        this.fileType = extension.equals(".ZIP") ? FileType.ZIP : FileType.ARC;
    }

    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (!o.getClass().equals(ARCDecompress.class)) {
            return false;
        }
        ARCDecompress arc = (ARCDecompress)o;
        return this.fileName.equals(arc.fileName);
    }

    public FileModule getModule() {
        return this.module;
    }

    public String getFileName() {
        return this.fileName;
    }

    private ARCHeader getHeader(GDBuffer buffer) throws IOException, GDParseException {
        ARCHeader header = new ARCHeader();
        long temp = 0L;
        header.unknown = buffer.getInt();
        header.version = buffer.getInt();
        header.numFiles = buffer.getInt();
        header.numRecords = buffer.getInt();
        header.sizeRecords = buffer.getUnsignedInt();
        header.sizeStrings = buffer.getUnsignedInt();
        header.offsetRecords = buffer.getUnsignedInt();
        if (header.version != 3) {
            throw new GDParseException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"), 0L);
        }
        return header;
    }

    private ARCFilePart[] getFileParts(GDBuffer buffer) throws IOException {
        if (this.header.numRecords == 0) {
            return null;
        }
        ARCFilePart[] parts = new ARCFilePart[this.header.numRecords];
        buffer.setPosition(this.header.offsetRecords);
        for (int i = 0; i < parts.length; ++i) {
            ARCFilePart part = new ARCFilePart();
            part.offset = buffer.getInt();
            part.lenCompressed = buffer.getInt();
            part.lenDecomp = buffer.getInt();
            parts[i] = part;
        }
        return parts;
    }

    private ARCFileString[] getStrings(GDBuffer buffer) throws IOException {
        ARCFileString[] strings = new ARCFileString[this.header.numFiles];
        buffer.setPosition(this.header.offsetRecords + this.header.sizeRecords);
        for (int i = 0; i < strings.length; ++i) {
            String s = buffer.getStringNT();
            strings[i] = new ARCFileString(s);
        }
        return strings;
    }

    private ARCFileToC[] getFileToCs(GDBuffer buffer) throws IOException {
        ARCFileToC[] tocs = new ARCFileToC[this.header.numFiles];
        buffer.setPosition(this.header.offsetRecords + this.header.sizeRecords + this.header.sizeStrings);
        for (int i = 0; i < tocs.length; ++i) {
            ARCFileToC toc = new ARCFileToC();
            toc.type = buffer.getInt();
            toc.offset = buffer.getInt();
            toc.lenCompressed = buffer.getInt();
            toc.lenDecomp = buffer.getInt();
            toc.hash = buffer.getInt();
            toc.fileTime = buffer.getLong();
            toc.numParts = buffer.getInt();
            toc.index = buffer.getInt();
            toc.lenString = buffer.getInt();
            toc.offsetString = buffer.getInt();
            tocs[i] = toc;
        }
        return tocs;
    }

    private void close() {
        this.header = null;
        this.parts = null;
        this.strings = null;
        this.tocs = null;
    }

    private void readFileInfo(GDBuffer buffer, GDLog log) {
        String msg;
        GDLog tLog;
        block6: {
            if (this.fileType == FileType.ZIP) {
                this.decompressZIP();
                return;
            }
            tLog = new GDLog();
            try {
                this.header = this.getHeader(buffer);
                this.parts = this.getFileParts(buffer);
                this.strings = this.getStrings(buffer);
                this.tocs = this.getFileToCs(buffer);
                this.determineToCIndexes();
            }
            catch (Error | Exception ex) {
                tLog.addError(ex);
                if (!ex.getClass().equals(OutOfMemoryError.class)) break block6;
                msg = null;
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_64BIT_JAVA");
                tLog.addInfo(msg);
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_BATCH_FILE");
                tLog.addInfo(msg);
            }
        }
        if (tLog.containsErrors()) {
            Object[] args = new Object[]{this.fileName};
            msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_EXTRACT_FAIL", args);
            tLog.addError(msg);
        }
        if (log == null) {
            GDMsgLogger.addLog(tLog);
        } else {
            log.addLog(tLog);
        }
    }

    private void listStrings() {
        String s = null;
        s = "-----" + this.fileName + "-----";
        System.out.println(s);
        s = "-----STRINGS-----";
        System.out.println(s);
        s = "Index,Filename";
        System.out.println(s);
        int i = 0;
        for (ARCFileString str : this.strings) {
            s = Integer.toString(i) + "," + str.getFileName();
            System.out.println(s);
            ++i;
        }
        System.out.println();
    }

    private void listToCs() {
        String s = null;
        s = "-----TOCS-----";
        System.out.println(s);
        s = "Index,Parts,Length (Decomp),Part Index";
        System.out.println(s);
        int i = 0;
        for (ARCFileToC toc : this.tocs) {
            s = Integer.toString(i) + "," + toc.numParts + "," + toc.lenDecomp + "," + toc.index;
            System.out.println(s);
            ++i;
        }
        System.out.println();
    }

    private void listStringToCs() {
        String s = null;
        s = "-----STRING to TOC-----";
        System.out.println(s);
        s = "Index,Filename,ToC Index";
        System.out.println(s);
        int i = 0;
        for (ARCFileString str : this.strings) {
            s = Integer.toString(i) + "," + str.getFileName() + "," + str.getToCIndex();
            System.out.println(s);
            ++i;
        }
        System.out.println();
    }

    private void determineToCIndexes() {
        int i;
        boolean skipToCs = false;
        int numUnused = 0;
        for (i = 0; i < this.tocs.length; ++i) {
            if (this.tocs[i].numParts != 0) continue;
            ++numUnused;
        }
        if (numUnused > 0) {
            for (i = 0; i < numUnused; ++i) {
                String s = this.strings[this.strings.length - i - 1].getFileName();
                int pos1 = s.lastIndexOf("/");
                int pos2 = s.lastIndexOf(".");
                if (pos2 == -1 || pos1 > pos2) continue;
                boolean allowed = true;
                for (int k = 0; k < s.length(); ++k) {
                    char c = s.charAt(k);
                    if (c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c == '_' || c == '-' || c == '/' || c == '\\') continue;
                    allowed = false;
                    break;
                }
                if (!allowed) continue;
                skipToCs = true;
                break;
            }
        }
        if (skipToCs) {
            for (i = 0; i < this.strings.length; ++i) {
                this.strings[i].setToCIndex(i);
            }
            return;
        }
        int tocIndex = -1;
        int fileIndex = -1;
        int tocMax = this.tocs.length - 1;
        int fileMax = this.strings.length - 1;
        while (tocIndex < tocMax && fileIndex < fileMax) {
            if (this.tocs[++tocIndex].lenDecomp == 0 && this.tocs[tocIndex].numParts == 0) continue;
            this.strings[++fileIndex].setToCIndex(tocIndex);
        }
    }

    private int getFileIndex(String fileName) {
        int index = -1;
        for (int i = 0; i < this.strings.length; ++i) {
            if (this.strings[i] == null || !fileName.equalsIgnoreCase(this.strings[i].getFileName())) continue;
            index = i;
            break;
        }
        return index;
    }

    private void decompressIndex(GDBuffer buffer, LZ4FastDecompressor decomp, int index) throws IOException {
        if (this.strings[index].getData() != null) {
            return;
        }
        int tocIndex = this.strings[index].getToCIndex();
        if (tocIndex == -1) {
            return;
        }
        byte[] data = null;
        if (this.tocs[tocIndex].type == 1 && this.tocs[tocIndex].lenCompressed == this.tocs[tocIndex].lenDecomp) {
            data = buffer.getByteArray(this.tocs[tocIndex].offset, this.tocs[tocIndex].lenDecomp);
        } else {
            data = new byte[this.tocs[tocIndex].lenDecomp];
            int offDecomp = 0;
            for (int j = 0; j < this.tocs[tocIndex].numParts; ++j) {
                byte[] bComp;
                ARCFilePart part = this.parts[this.tocs[tocIndex].index + j];
                if (part.lenCompressed == part.lenDecomp) {
                    bComp = buffer.getByteArray(part.offset, part.lenCompressed);
                    for (int k = 0; k < bComp.length; ++k) {
                        data[k + offDecomp] = bComp[k];
                    }
                } else {
                    bComp = buffer.getByteArray(part.offset, part.lenCompressed);
                    decomp.decompress(bComp, 0, data, offDecomp, part.lenDecomp);
                }
                offDecomp += part.lenDecomp;
            }
        }
        this.strings[index].setData(data);
    }

    private File getFile() throws IOException {
        File file = new File(this.fileName);
        if (!file.exists()) {
            Object[] args = new Object[]{file.getCanonicalPath()};
            String s = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_NOT_FOUND", args);
            throw new FileNotFoundException(s);
        }
        if (!file.isFile()) {
            Object[] args = new Object[]{file.getCanonicalPath()};
            String s = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_NOT_FOUND", args);
            throw new FileNotFoundException(s);
        }
        if (!file.canRead()) {
            Object[] args = new Object[]{file.getCanonicalPath()};
            String s = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_CANNOT_READ", args);
            throw new IOException(s);
        }
        return file;
    }

    public void decompress(GDLog log) {
        if (this.fileType == FileType.ARC) {
            this.decompressARC(log);
        }
        if (this.fileType == FileType.ZIP) {
            this.decompressZIP();
        }
    }

    private void decompressARC(GDLog log) {
        String msg;
        GDLog tLog;
        block5: {
            tLog = new GDLog();
            try {
                File file = this.getFile();
                GDBuffer buffer = ARZDecompress.getFileBuffer(file);
                this.decompressARCBuffer(buffer);
            }
            catch (Error | Exception ex) {
                tLog.addError(ex);
                if (!ex.getClass().equals(OutOfMemoryError.class)) break block5;
                msg = null;
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_64BIT_JAVA");
                tLog.addInfo(msg);
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_BATCH_FILE");
                tLog.addInfo(msg);
            }
        }
        if (tLog.containsErrors()) {
            Object[] args = new Object[]{this.fileName};
            msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_EXTRACT_FAIL", args);
            tLog.addError(msg);
        }
        if (log == null) {
            GDMsgLogger.addLog(tLog);
        } else {
            log.addLog(tLog);
        }
    }

    private void decompressARCBuffer(GDBuffer buffer) throws IOException {
        this.readFileInfo(buffer, null);
        this.extractFiles(buffer);
        if (buffer != null) {
            buffer.close();
        }
    }

    private String decompressZipFile(ZipFile file, ZipEntry entry) throws IOException {
        String text = "";
        StringBuffer line = new StringBuffer(128);
        BufferedInputStream is = new BufferedInputStream(file.getInputStream(entry));
        InputStreamReader isr = new InputStreamReader((InputStream)is, GDConstants.CHARSET_PROPERTIES);
        BufferedReader reader = new BufferedReader(isr);
        int len = (int)entry.getSize();
        char[] chars = new char[len];
        reader.read(chars, 0, len);
        int i = 0;
        while (i < chars.length) {
            if (chars[i] == '\r' && chars[i + 1] == '\n') {
                text = text + line.toString() + GDConstants.LINE_SEPARATOR;
                line = new StringBuffer(128);
                i += 2;
                continue;
            }
            line.append(chars[i]);
            ++i;
        }
        if (line.length() > 0) {
            text = text + line.toString() + GDConstants.LINE_SEPARATOR;
        }
        return text;
    }

    private void decompressZIP() {
        try (ZipFile file = new ZipFile(this.fileName);){
            Enumeration<? extends ZipEntry> files = file.entries();
            LinkedList<String> fileNames = new LinkedList<String>();
            while (files.hasMoreElements()) {
                ZipEntry entry = files.nextElement();
                String s = entry.getName();
                if (!s.contains("tags")) continue;
                fileNames.add(s);
            }
            if (fileNames.size() == 0) {
                return;
            }
            this.strings = new ARCFileString[fileNames.size()];
            int i = 0;
            for (String search : fileNames) {
                ZipEntry entry = null;
                entry = file.getEntry(search);
                if (entry != null) {
                    this.strings[i] = new ARCFileString(search);
                    this.strings[i].setToCIndex(i);
                    String text = this.decompressZipFile(file, entry);
                    this.strings[i].setText(text);
                }
                ++i;
            }
        }
        catch (Error | Exception ex) {
            GDMsgLogger.addError(ex);
        }
    }

    private void extractFiles(GDBuffer buffer) {
        LZ4Factory factory = LZ4Factory.fastestInstance();
        LZ4FastDecompressor decomp = factory.fastDecompressor();
        for (int i = 0; i < this.strings.length; ++i) {
            try {
                this.decompressIndex(buffer, decomp, i);
                continue;
            }
            catch (IOException ex) {
                this.strings[i].setData(null);
            }
        }
        this.header = null;
        this.parts = null;
        this.tocs = null;
    }

    public void writeFiles(String dir, String subDir) {
        GDLog log;
        block3: {
            if (dir == null) {
                return;
            }
            LZ4Factory factory = LZ4Factory.fastestInstance();
            LZ4FastDecompressor decomp = factory.fastDecompressor();
            log = new GDLog();
            try {
                File file = this.getFile();
                GDBuffer buffer = ARZDecompress.getFileBuffer(file);
                this.readFileInfo(buffer, log);
                this.writeFileData(dir, subDir, buffer, decomp, log);
            }
            catch (Error | Exception ex) {
                log.addError(ex);
                if (!ex.getClass().equals(OutOfMemoryError.class)) break block3;
                String msg = null;
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_64BIT_JAVA");
                log.addInfo(msg);
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_BATCH_FILE");
                log.addInfo(msg);
            }
        }
        this.close();
        GDMsgLogger.addLog(log);
    }

    private void writeFileData(String dir, String subDir, GDBuffer buffer, LZ4FastDecompressor decomp, GDLog log) {
        for (int i = 0; i < this.strings.length; ++i) {
            String newName = dir + GDConstants.FILE_SEPARATOR + subDir + GDConstants.FILE_SEPARATOR + this.strings[i].getFileName();
            int pos = newName.indexOf("/");
            while (pos != -1) {
                newName = newName.substring(0, pos) + GDConstants.FILE_SEPARATOR + newName.substring(pos + 1);
                pos = newName.indexOf("/");
            }
            try {
                this.decompressIndex(buffer, decomp, i);
                GDWriter.write(newName, this.strings[i].getData());
                if (newName.endsWith(".tex")) {
                    String pngName = newName.substring(0, newName.length() - 4) + ".png";
                    BufferedImage image = ARCDecompress.getImage(this.strings[i].getData());
                    if (image != null) {
                        File fImg = new File(pngName);
                        ImageIO.write((RenderedImage)image, "PNG", fImg);
                    }
                }
                this.strings[i].setData(null);
                continue;
            }
            catch (IOException ex) {
                Object[] args = new Object[]{ex.getMessage(), this.strings[i].getFileName()};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_WRITE_ERROR", args);
                log.addError(msg);
            }
        }
    }

    private byte[] getTexture(GDBuffer buffer, LZ4FastDecompressor decomp, String filename) {
        String fn;
        String arcname = null;
        String id = null;
        int pos = filename.indexOf("/");
        if (pos != -1) {
            arcname = GDConstants.FILE_SEPARATOR + filename.substring(0, pos) + ".ARC";
            arcname = arcname.toUpperCase(GDConstants.LOCALE_US);
            id = filename.substring(pos + 1);
        } else {
            id = filename;
        }
        if (arcname != null && (pos = (fn = this.getFileName().toUpperCase(GDConstants.LOCALE_US)).indexOf(arcname)) == -1) {
            return null;
        }
        int index = this.getFileIndex(id);
        if (index == -1) {
            return null;
        }
        try {
            this.decompressIndex(buffer, decomp, index);
        }
        catch (IOException ex) {
            this.strings[index].setData(null);
        }
        return this.strings[index].getData();
    }

    private BufferedImage getImage(GDBuffer buffer, LZ4FastDecompressor decomp, String filename) {
        byte[] data = this.getTexture(buffer, decomp, filename);
        return ARCDecompress.getImage(data);
    }

    public static BufferedImage getImage(byte[] data) {
        if (data == null) {
            return null;
        }
        BufferedImage image = null;
        try {
            image = DDSLoader.getImage(data);
        }
        catch (Exception ex) {
            image = null;
        }
        return image;
    }

    public void updateImageData(GDLog log) {
        String msg;
        GDLog tLog;
        block5: {
            tLog = new GDLog();
            try {
                File file = this.getFile();
                GDRandomAccessBuffer buffer = new GDRandomAccessBuffer(file);
                this.updateImages(buffer);
            }
            catch (Error | Exception ex) {
                tLog.addError(ex);
                if (!ex.getClass().equals(OutOfMemoryError.class)) break block5;
                msg = null;
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_64BIT_JAVA");
                tLog.addInfo(msg);
                msg = GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_USE_BATCH_FILE");
                tLog.addInfo(msg);
            }
        }
        if (tLog.containsErrors()) {
            Object[] args = new Object[]{this.fileName};
            msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_EXTRACT_FAIL", args);
            tLog.addError(msg);
        }
        if (log == null) {
            GDMsgLogger.addLog(tLog);
        } else {
            log.addLog(tLog);
        }
    }

    private String getArchivePrefix() {
        String fn = this.getFileName().toLowerCase(GDConstants.LOCALE_US);
        int pos = 0;
        pos = fn.lastIndexOf(GDConstants.FILE_SEPARATOR);
        if (pos != -1) {
            fn = fn.substring(pos + 1);
        }
        if ((pos = fn.lastIndexOf(".arc")) != -1) {
            fn = fn.substring(0, pos) + "/";
        }
        return fn;
    }

    private void updateImages(GDBuffer buffer) throws IOException {
        LZ4Factory factory = LZ4Factory.fastestInstance();
        LZ4FastDecompressor decomp = factory.fastDecompressor();
        this.readFileInfo(buffer, null);
        String fn = this.getArchivePrefix();
        List<DBBitmap.ImageInfo> bitmapInfos = DBBitmap.getImageInfos(fn);
        for (DBBitmap.ImageInfo imageInfo : bitmapInfos) {
            if (imageInfo.bitmapID == null || imageInfo.bitmap != null) continue;
            imageInfo.bitmap = this.getTexture(buffer, decomp, imageInfo.bitmapID);
        }
        DBBitmap.updateImageInfo(bitmapInfos);
        List<DBItem.ImageInfo> itemInfos = DBItem.getImageInfos(fn);
        for (DBItem.ImageInfo imageInfo : itemInfos) {
            if (imageInfo.bitmapID != null && imageInfo.bitmap == null) {
                imageInfo.bitmap = this.getTexture(buffer, decomp, imageInfo.bitmapID);
            }
            if (imageInfo.shardBitmapID == null || imageInfo.shardBitmap != null) continue;
            imageInfo.shardBitmap = this.getTexture(buffer, decomp, imageInfo.shardBitmapID);
        }
        DBItem.updateImageInfo(itemInfos);
        List<DBSkill.ImageInfo> list = DBSkill.getImageInfos(fn);
        for (DBSkill.ImageInfo info : list) {
            if (info.bitmapDownID != null && info.bitmapDown == null) {
                info.bitmapDown = this.getTexture(buffer, decomp, info.bitmapDownID);
            }
            if (info.bitmapUpID == null || info.bitmapUp != null) continue;
            info.bitmapUp = this.getTexture(buffer, decomp, info.bitmapUpID);
        }
        DBSkill.updateImageInfo(list);
        List<DBSkillConnector.ImageInfo> list2 = DBSkillConnector.getImageInfos(fn);
        for (DBSkillConnector.ImageInfo info : list2) {
            if (info.connectionOffID != null && info.connectionOff == null) {
                info.connectionOff = this.getTexture(buffer, decomp, info.connectionOffID);
            }
            if (info.connectionOnID == null || info.connectionOn != null) continue;
            info.connectionOn = this.getTexture(buffer, decomp, info.connectionOnID);
        }
        DBSkillConnector.updateImageInfo(list2);
        buffer.close();
        this.close();
    }

    public static String removeComments(String s) {
        String newS = "";
        String rest = s;
        int pos = 0;
        while (pos != -1) {
            pos = rest.indexOf("/*");
            if (pos == -1) {
                newS = newS + rest;
                continue;
            }
            newS = newS + rest.substring(0, pos);
            if ((pos = (rest = rest.substring(pos + 2)).indexOf("*/")) == -1) {
                newS = newS + rest;
                continue;
            }
            rest = rest.substring(pos + 2);
        }
        return newS;
    }

    private static String convertControlChars(String s, boolean insertColor) {
        boolean colortag = false;
        String newS = "";
        String rest = ARCDecompress.removeComments(s);
        String word = null;
        int len = 0;
        int posControl = rest.indexOf("^");
        int posNewLine = rest.indexOf("{^n}");
        int posBlank = rest.indexOf(" ");
        int pos = posBlank;
        if (pos == -1) {
            if (posControl == -1) {
                pos = posNewLine;
            } else {
                pos = posControl;
                if (posNewLine != -1 && pos > posNewLine) {
                    pos = posNewLine;
                }
            }
        } else {
            if (posControl != -1 && pos > posControl) {
                pos = posControl;
            }
            if (posNewLine != -1 && pos > posNewLine) {
                pos = posNewLine;
            }
        }
        while (pos != -1) {
            if (pos == posBlank) {
                word = rest.substring(0, pos);
                rest = rest.substring(pos + 1);
                len += word.length();
                newS = newS + word;
                if (insertColor) {
                    if (len < 80) {
                        newS = newS + " ";
                        ++len;
                    } else {
                        newS = newS + "<br>";
                        len = 0;
                    }
                } else {
                    newS = newS + " ";
                    ++len;
                }
            }
            if (pos == posControl) {
                word = rest.substring(0, pos);
                rest = rest.substring(pos + 1);
                len += word.length();
                newS = newS + word;
                try {
                    char c = Character.toUpperCase(rest.charAt(0));
                    rest = rest.substring(1);
                    if (insertColor) {
                        boolean isColor = false;
                        String htmltag = null;
                        switch (c) {
                            case 'A': {
                                htmltag = "<font color = \"#60BC9C\">";
                                isColor = true;
                                break;
                            }
                            case 'B': {
                                htmltag = "<font color = \"#3298B5\">";
                                isColor = true;
                                break;
                            }
                            case 'C': {
                                htmltag = "<font color = \"#00C6C6\">";
                                isColor = true;
                                break;
                            }
                            case 'D': {
                                htmltag = "<font color = \"#404040\">";
                                isColor = true;
                                break;
                            }
                            case 'F': {
                                htmltag = "<font color = \"#F76782\">";
                                isColor = true;
                                break;
                            }
                            case 'G': {
                                htmltag = "<font color = \"#0DBC47\">";
                                isColor = true;
                                break;
                            }
                            case 'I': {
                                htmltag = "<font color = \"#5A039A\">";
                                isColor = true;
                                break;
                            }
                            case 'K': {
                                htmltag = "<font color = \"#A8A163\">";
                                isColor = true;
                                break;
                            }
                            case 'L': {
                                htmltag = "<font color = \"#7CAD00\">";
                                isColor = true;
                                break;
                            }
                            case 'M': {
                                htmltag = "<font color = \"#800000\">";
                                isColor = true;
                                break;
                            }
                            case 'N': {
                                htmltag = "<br>";
                                isColor = false;
                                len = 0;
                                break;
                            }
                            case 'O': {
                                htmltag = "<font color = \"#D38E43\">";
                                isColor = true;
                                break;
                            }
                            case 'P': {
                                htmltag = "<font color = \"#A767C6\">";
                                isColor = true;
                                break;
                            }
                            case 'R': {
                                htmltag = "<font color = \"#FF2E05\">";
                                isColor = true;
                                break;
                            }
                            case 'S': {
                                htmltag = "<font color = \"#787878\">";
                                isColor = true;
                                break;
                            }
                            case 'T': {
                                htmltag = "<font color = \"#00C6A2\">";
                                isColor = true;
                                break;
                            }
                            case 'W': {
                                htmltag = "<font color = \"#9A9A9A\">";
                                isColor = true;
                                break;
                            }
                            case 'Y': {
                                htmltag = "<font color = \"#B78021\">";
                                isColor = true;
                            }
                        }
                        if (isColor) {
                            if (colortag) {
                                newS = newS + "</font>";
                            }
                            colortag = true;
                        }
                        if (htmltag != null) {
                            newS = newS + htmltag;
                        }
                    }
                }
                catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    // empty catch block
                }
                if (insertColor && len > 80) {
                    newS = newS + "<br>";
                    len = 0;
                }
            }
            if (pos == posNewLine) {
                word = rest.substring(0, pos);
                rest = rest.substring(pos + 4);
                len = 0;
                newS = newS + word + "<br>";
            }
            posControl = rest.indexOf("^");
            posNewLine = rest.indexOf("{^n}");
            posBlank = rest.indexOf(" ");
            pos = posBlank;
            if (pos == -1) {
                if (posControl == -1) {
                    pos = posNewLine;
                    continue;
                }
                pos = posControl;
                if (posNewLine == -1 || pos <= posNewLine) continue;
                pos = posNewLine;
                continue;
            }
            if (posControl != -1 && pos > posControl) {
                pos = posControl;
            }
            if (posNewLine == -1 || pos <= posNewLine) continue;
            pos = posNewLine;
        }
        newS = newS + rest;
        if (colortag) {
            newS = newS + "</font>";
        }
        return newS;
    }

    private void convertText(int index) {
        if (this.strings[index].getText() == null) {
            if (this.strings[index].getData() == null) {
                return;
            }
            String text = "";
            DynamicByteArray line = new DynamicByteArray();
            int j = 0;
            while (j < this.strings[index].getData().length) {
                if (this.strings[index].getData()[j] == 13 && this.strings[index].getData()[j + 1] == 10) {
                    text = text + line.toString() + GDConstants.LINE_SEPARATOR;
                    line.clear();
                    j += 2;
                    continue;
                }
                line.append(this.strings[index].getData()[j]);
                ++j;
            }
            if (line.length() > 0) {
                text = text + line.toString() + GDConstants.LINE_SEPARATOR;
            }
            if (text != null) {
                String utf8;
                ByteBuffer buffer = StandardCharsets.UTF_8.encode(text);
                text = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
            this.strings[index].setText(text);
            this.strings[index].setData(null);
        }
    }

    private String findTag(String text, String tag) {
        int pos1 = text.indexOf(tag + "=");
        if (pos1 == -1) {
            return null;
        }
        String result = null;
        int pos2 = text.indexOf(10, pos1);
        int pos3 = text.indexOf(0, pos1);
        if (pos3 != -1 && pos3 < pos2) {
            pos2 = pos3;
        }
        if (pos2 == -1) {
            pos2 = pos3;
        }
        if ((result = pos2 == -1 ? text.substring(pos1 + tag.length() + 1) : (text.charAt(pos2 - 1) == '\r' ? text.substring(pos1 + tag.length() + 1, pos2 - 1) : text.substring(pos1 + tag.length() + 1, pos2))) != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(result);
            result = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return result;
    }

    public String getTag(List<String> filenames, String tag, boolean insertColor) {
        if (filenames == null) {
            return null;
        }
        if (this.strings == null) {
            return null;
        }
        String result = null;
        for (String fn : filenames) {
            for (int i = 0; i < this.strings.length; ++i) {
                if (!this.strings[i].getFileName().contains(fn)) continue;
                if (this.strings[i].getText() == null) {
                    this.convertText(i);
                }
                if (this.strings[i].getText() == null) continue;
                result = this.findTag(this.strings[i].getText(), tag);
                break;
            }
            if (result == null) continue;
            break;
        }
        if (result == null) {
            for (int i = 0; i < this.strings.length; ++i) {
                if (this.strings[i] == null) continue;
                if (this.strings[i].getText() == null) {
                    this.convertText(i);
                }
                if (this.strings[i].getText() != null && (result = this.findTag(this.strings[i].getText(), tag)) != null) break;
            }
        }
        if (result != null) {
            result = ARCDecompress.convertControlChars(result, insertColor);
        }
        if (result != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(result);
            result = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return result;
    }

    public static enum FileModule {
        GD,
        AoM,
        FG,
        Mod,
        All;

    }

    public static enum FileType {
        ARC,
        ZIP;

    }
}

