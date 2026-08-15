/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.character;

import java.io.IOException;
import org.gdstash.file.GDReader;
import org.gdstash.file.GDWriter;

public class GDCharSkillMap {
    private String skill = null;
    private int active = 0;

    public void read() throws IOException {
        this.skill = GDReader.readEncString();
        this.active = GDReader.readEncInt(true);
    }

    public void write() throws IOException {
        GDWriter.writeString(this.skill);
        GDWriter.writeInt(this.active);
    }

    public int getByteSize() {
        int size = 0;
        size += 4;
        if (this.skill != null) {
            size += this.skill.length();
        }
        return size += 4;
    }
}

