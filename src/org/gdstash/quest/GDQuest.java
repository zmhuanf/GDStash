/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.quest;

import java.io.IOException;
import org.gdstash.character.GDCharUID;
import org.gdstash.file.GDReader;
import org.gdstash.quest.GDQuestTaskList;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDQuest {
    private static final int BLOCK = 0;
    private int id1;
    private GDCharUID id2 = new GDCharUID();
    private GDQuestTaskList tasks = new GDQuestTaskList();

    public void read() throws IOException {
        int val = 0;
        this.id1 = GDReader.readEncInt(true);
        this.id2.read();
        GDReader.Block block = new GDReader.Block();
        val = GDReader.readBlockStart(block);
        if (val != 0) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.tasks.read();
        GDReader.readBlockEnd(block);
    }
}

