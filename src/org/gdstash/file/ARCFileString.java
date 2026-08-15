/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

public class ARCFileString {
    private String fileName;
    private int tocIndex;
    private byte[] data;
    private String text;

    public ARCFileString(String fileName) {
        this.fileName = fileName;
        this.tocIndex = -1;
    }

    public String toString() {
        return this.fileName;
    }

    public String getFileName() {
        return this.fileName;
    }

    public int getToCIndex() {
        return this.tocIndex;
    }

    public void setToCIndex(int index) {
        this.tocIndex = index;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getText() {
        return this.text;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public byte[] getData() {
        return this.data;
    }
}

