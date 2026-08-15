/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.util;

import java.awt.Component;
import java.awt.Frame;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.LinkedList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.gdstash.ui.GDDialog;
import org.gdstash.ui.GDLogDialog;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;

public class GDLog {
    private List<LogEntry> list = new LinkedList<LogEntry>();
    private boolean error = false;
    private int errorLow = 0;
    private int errorMedium = 0;
    private int errorHigh = 0;

    public static String getStackTrace(Throwable ex) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw, true);
        ex.printStackTrace(pw);
        return sw.getBuffer().toString();
    }

    private void addException(Throwable ex, MessageType type, Severity severity) {
        this.list.add(new LogEntry(ex, type, severity));
        if (type == MessageType.Error) {
            this.error = true;
            if (severity == Severity.Low) {
                ++this.errorLow;
            }
            if (severity == Severity.Medium) {
                ++this.errorMedium;
            }
            if (severity == Severity.High) {
                ++this.errorHigh;
            }
        }
    }

    private void addMessage(String s, MessageType type, Severity severity) {
        this.list.add(new LogEntry(s, type, severity));
        if (type == MessageType.Error) {
            this.error = true;
            if (severity == Severity.Low) {
                ++this.errorLow;
            }
            if (severity == Severity.Medium) {
                ++this.errorMedium;
            }
            if (severity == Severity.High) {
                ++this.errorHigh;
            }
        }
    }

    public void addMessage(String s, MessageType type) {
        this.addMessage(s, type, Severity.Medium);
    }

    public void addMessage(String s) {
        this.addMessage(s, MessageType.Success);
    }

    public void addSuccess(String s) {
        this.addMessage(s, MessageType.Success);
    }

    public void addInfo(String s) {
        this.addMessage(s, MessageType.Info);
    }

    public void addWarning(String s) {
        this.addMessage(s, MessageType.Warning);
    }

    public void addError(String s) {
        this.addMessage(s, MessageType.Error, Severity.Medium);
    }

    public void addLowError(String s) {
        this.addMessage(s, MessageType.Error, Severity.Low);
    }

    public void addHighError(String s) {
        this.addMessage(s, MessageType.Error, Severity.High);
    }

    public void addWarning(Throwable ex) {
        this.addException(ex, MessageType.Warning, Severity.Medium);
    }

    public void addError(Throwable ex) {
        this.addException(ex, MessageType.Error, Severity.Medium);
    }

    public void addLowError(Throwable ex) {
        this.addException(ex, MessageType.Error, Severity.Low);
    }

    public void addHighError(Throwable ex) {
        this.addException(ex, MessageType.Error, Severity.High);
    }

    public void addLog(GDLog log) {
        this.list.addAll(log.list);
        if (log.containsErrors()) {
            this.error = true;
            this.errorLow += log.getNumberLowErrors();
            this.errorMedium += log.getNumberMediumErrors();
            this.errorHigh += log.getNumberHighErrors();
        }
    }

    public boolean containsErrors() {
        return this.error;
    }

    public boolean containSevereErrors() {
        return this.getNumberLowErrors() > 10 || this.getNumberMediumErrors() > 0 || this.getNumberHighErrors() > 0;
    }

    public boolean containsMessages() {
        return !this.list.isEmpty();
    }

    public List<LogEntry> getLog() {
        return this.list;
    }

    public int getNumberLowErrors() {
        return this.errorLow;
    }

    public int getNumberMediumErrors() {
        return this.errorMedium;
    }

    public int getNumberHighErrors() {
        return this.errorHigh;
    }

    public void clear() {
        this.list.clear();
        this.error = false;
        this.errorLow = 0;
        this.errorMedium = 0;
        this.errorHigh = 0;
    }

    public void showLog(Component owner, String message, MessageType type) {
        JFrame frame = (JFrame)SwingUtilities.getWindowAncestor(owner);
        GDLogDialog dlg = new GDLogDialog((Frame)frame, message, type, this);
        this.clear();
    }

    public void showLog(Component owner, String error) {
        this.showLog(owner, "", MessageType.Error, error, false, true);
    }

    public void showLog(Component owner, String success, MessageType type, String error) {
        this.showLog(owner, success, type, error, false, false);
    }

    public void showLog(Component owner, String success, MessageType type, String error, boolean showEmpty) {
        this.showLog(owner, success, type, error, showEmpty, false);
    }

    public void showLog(Component owner, String success, MessageType type, String error, boolean showEmpty, boolean errorOnly) {
        JFrame frame = (JFrame)SwingUtilities.getWindowAncestor(owner);
        if (this.containsErrors()) {
            GDLogDialog gDLogDialog = new GDLogDialog((Frame)frame, error, MessageType.Error, this);
        } else if (this.containsMessages()) {
            if (!errorOnly) {
                GDLogDialog gDLogDialog = new GDLogDialog((Frame)frame, success, type, this);
            }
        } else if (showEmpty) {
            GDDialog dialog = new GDDialog(success, 1, frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCCESS"), true);
            dialog.setVisible(true);
        }
        this.clear();
    }

    public void showSevereLog(Component owner, String success, MessageType type, String error, boolean showEmpty, boolean errorOnly) {
        JFrame frame = (JFrame)SwingUtilities.getWindowAncestor(owner);
        if (this.containSevereErrors()) {
            GDLogDialog gDLogDialog = new GDLogDialog((Frame)frame, error, MessageType.Error, this);
        } else if (this.containsMessages()) {
            if (!errorOnly) {
                GDLogDialog gDLogDialog = new GDLogDialog((Frame)frame, success, type, this);
            }
        } else if (showEmpty) {
            GDDialog dialog = new GDDialog(success, 1, frame, GDMsgFormatter.getString(GDMsgFormatter.rbUI, "SUCCESS"), true);
            dialog.setVisible(true);
        }
        this.clear();
    }

    public static class LogEntry {
        public MessageType type;
        public Severity severity;
        public Throwable ex;
        public String str;

        public LogEntry(String s) {
            this(s, MessageType.Success, Severity.Medium);
        }

        public LogEntry(String s, MessageType type, Severity severity) {
            this.type = type;
            this.severity = severity;
            this.str = s;
            this.ex = null;
        }

        public LogEntry(Exception ex) {
            this(ex, MessageType.Error, Severity.Medium);
        }

        public LogEntry(Throwable ex, MessageType type, Severity severity) {
            this.type = type;
            this.severity = severity;
            this.ex = ex;
            this.str = ex.getMessage() == null || ex.getMessage().isEmpty() ? ex.toString() : ex.getMessage();
            this.str = this.str + GDConstants.LINE_SEPARATOR + GDLog.getStackTrace(ex);
        }
    }

    public static enum Severity {
        Low,
        Medium,
        High;

    }

    public static enum MessageType {
        Success,
        Info,
        Warning,
        Error;

    }
}

