/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.quest;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.character.GDCharUID;
import org.gdstash.file.GDReader;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDQuestTask {
    private static final int BLOCK = 0;
    private int id1;
    private GDCharUID id2 = new GDCharUID();
    private int state;
    private byte inProgress;
    List<Integer> objectives = new LinkedList<Integer>();

    public void read() throws IOException {
        int val = 0;
        this.id1 = GDReader.readEncInt(true);
        this.id2.read();
        GDReader.Block block = new GDReader.Block();
        val = GDReader.readBlockStart(block);
        if (val != 0) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.state = GDReader.readEncInt(true);
        this.inProgress = GDReader.readEncByte();
        this.objectives.clear();
        int size = (block.length - 5) / 4;
        for (int i = 0; i < size; ++i) {
            val = GDReader.readEncInt(true);
            this.objectives.add(val);
        }
        GDReader.readBlockEnd(block);
    }
}

