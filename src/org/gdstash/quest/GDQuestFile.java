/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.quest;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import org.gdstash.character.GDCharUID;
import org.gdstash.file.GDReader;
import org.gdstash.quest.GDQuestList;
import org.gdstash.quest.GDQuestTokenList;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;
import org.gdstash.util.GDMsgLogger;

public class GDQuestFile {
    private File file;
    private int key;
    private int version;
    private boolean fileError;
    private GDCharUID id;
    private GDQuestTokenList tokens;
    private GDQuestList quests;

    public GDQuestFile(File file) {
        this.file = file;
        this.fileError = false;
        this.id = new GDCharUID();
        this.tokens = new GDQuestTokenList();
        this.quests = new GDQuestList();
    }

    public void read() {
        String path = null;
        try {
            path = this.file.getCanonicalPath();
        }
        catch (IOException iOException) {
            // empty catch block
        }
        int val = 0;
        try {
            GDReader.readEncFileToBuffer(this.file);
            this.key = GDReader.readKey();
            val = GDReader.readEncInt(true);
            if (val != 1481921361) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            this.version = GDReader.readEncInt(true);
            if (this.version != 0) {
                throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
            }
            this.id.read();
            this.tokens.read();
            this.quests.read();
            this.tokens.listTokens();
        }
        catch (FileNotFoundException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_NOT_FOUND", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addError(ex);
            this.fileError = true;
        }
        catch (FileVersionException ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addInfo(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "INFO_UPDATE_GDSTASH"));
            GDMsgLogger.addError(ex);
            this.fileError = true;
        }
        catch (Exception ex) {
            if (path != null) {
                Object[] args = new Object[]{path};
                String msg = GDMsgFormatter.format(GDMsgFormatter.rbMsg, "ERR_FILE_READ", args);
                GDMsgLogger.addError(msg);
            }
            GDMsgLogger.addError(ex);
            this.fileError = true;
        }
    }
}

