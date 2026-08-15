/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

import java.io.IOException;
import org.gdstash.file.ARZString;

public interface GDBuffer
extends AutoCloseable {
    public static final int SIZE_1KB = 1024;
    public static final int SIZE_1MB = 0x100000;
    public static final int SIZE_10MB = 0xA00000;
    public static final int SIZE_100MB = 0x6400000;

    public byte[] getByteArray(int var1) throws IOException;

    public byte[] getByteArray(long var1, int var3) throws IOException;

    public byte getByte() throws IOException;

    public byte[] getBytes8() throws IOException;

    public int getInt() throws IOException;

    public long getUnsignedInt() throws IOException;

    public long getLong() throws IOException;

    public short getShort() throws IOException;

    public String getString(int var1) throws IOException;

    public String getStringLB() throws IOException;

    public String getStringNT() throws IOException;

    public ARZString getARZString() throws IOException;

    public long getPosition() throws IOException;

    public void setPosition(long var1) throws IOException;

    @Override
    public void close() throws IOException;
}

