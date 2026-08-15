/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

public class ARCHeader {
    public static final int SIZE = 28;
    public int unknown;
    public int version;
    public int numFiles;
    public int numRecords;
    public long sizeRecords;
    public long sizeStrings;
    public long offsetRecords;
}

