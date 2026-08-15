/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.character.GDCharFaction;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;
import org.gdstash.ui.character.GDCharFactionPane;
import org.gdstash.util.FileVersionException;
import org.gdstash.util.GDMsgFormatter;

public class GDCharFactionList {
    private static final int VERSION = 5;
    private static final int BLOCK = 13;
    private int version;
    private List<GDCharFaction> factions = new LinkedList<GDCharFaction>();
    private int faction;
    protected boolean changed = false;

    public int[] getFactionReputations() {
        int[] reputations = new int[GDCharFactionPane.FACTIONS.length];
        int pos = 0;
        for (GDCharFaction faction : this.factions) {
            for (int i = 0; i < GDCharFactionPane.FACTIONS.length; ++i) {
                if (GDCharFactionPane.FACTIONS[i] != pos) continue;
                reputations[i] = faction.getFactionReputation();
                break;
            }
            ++pos;
        }
        return reputations;
    }

    public boolean hasChanged() {
        return this.changed;
    }

    public void setFactionReputations(GDCharFaction.ReputationInfo[] reputations) {
        int pos = 0;
        for (GDCharFaction faction : this.factions) {
            for (int i = 0; i < GDCharFactionPane.FACTIONS.length; ++i) {
                if (GDCharFactionPane.FACTIONS[i] != pos) continue;
                if (!reputations[i].changed) break;
                faction.setFactionReputation(reputations[i].value);
                this.changed = true;
                break;
            }
            ++pos;
        }
    }

    public void read() throws IOException {
        int val = 0;
        GDReader.Block block = new GDReader.Block();
        val = GDReader.readBlockStart(block);
        if (val != 13) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.version = GDReader.readEncInt(true);
        if (this.version != 5) {
            throw new FileVersionException(GDMsgFormatter.getString(GDMsgFormatter.rbMsg, "ERR_UNSUPPORTED_VERSION"));
        }
        this.faction = GDReader.readEncInt(true);
        this.factions.clear();
        val = GDReader.readEncInt(true);
        for (int i = 0; i < val; ++i) {
            GDCharFaction f = new GDCharFaction();
            f.read();
            this.factions.add(f);
        }
        GDReader.readBlockEnd(block);
        this.changed = false;
    }

    public void write() throws IOException {
        GDReader.Block block = new GDReader.Block();
        GDWriter.writeBlockStart(block, 13);
        GDWriter.writeInt(5);
        GDWriter.writeInt(this.faction);
        int val = this.factions.size();
        GDWriter.writeInt(val);
        for (GDCharFaction faction : this.factions) {
            if (faction == null) continue;
            faction.write();
        }
        GDWriter.writeBlockEnd(block);
        this.changed = false;
    }

    public int getByteSize() {
        int size = 0;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        size += 4;
        size += this.factions.size() * GDCharFaction.getByteSize();
        return size += 4;
    }
}

