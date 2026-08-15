/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.quest;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.file.GDReader;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDQuestTokenList {
    private static final int BLOCK = 10;
    private int version;
    private List<String> tokens = new LinkedList<String>();

    public void read() throws IOException {
        int val = 0;
        GDReader.Block block = new GDReader.Block();
        val = GDReader.readBlockStart(block);
        if (val != 10) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.version = GDReader.readEncInt(true);
        if (this.version != 2) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.tokens.clear();
        val = GDReader.readEncInt(true);
        for (int i = 0; i < val; ++i) {
            String token = GDReader.readEncString();
            this.tokens.add(token);
        }
        GDReader.readBlockEnd(block);
    }

    public void listTokens() {
        for (String s : this.tokens) {
            System.out.println(s);
        }
    }
}

