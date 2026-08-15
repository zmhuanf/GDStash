/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.util;

import java.io.IOException;

public class FileVersionException
extends IOException {
    public FileVersionException() {
    }

    public FileVersionException(String message) {
        super(message);
    }

    public FileVersionException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileVersionException(Throwable cause) {
        super(cause);
    }
}

