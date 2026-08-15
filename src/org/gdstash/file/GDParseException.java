/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

public class GDParseException
extends Exception {
    private long offset;

    public GDParseException(String s) {
        this(s, -1L);
    }

    public GDParseException(String s, long offset) {
        super(s);
        this.offset = offset;
    }

    public long getOffset() {
        return this.offset;
    }
}

