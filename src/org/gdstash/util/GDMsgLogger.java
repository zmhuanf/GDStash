/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.util;

import java.awt.Component;
import org.gdstash.util.GDLog;

public class GDMsgLogger {
    private static GDLog log = new GDLog();

    public static void clear() {
        log.clear();
    }

    public static void addMessage(String s, GDLog.MessageType type) {
        log.addMessage(s, type);
    }

    public static void addMessage(String s) {
        log.addMessage(s);
    }

    public static void addSuccess(String s) {
        log.addSuccess(s);
    }

    public static void addInfo(String s) {
        log.addInfo(s);
    }

    public static void addWarning(String s) {
        log.addWarning(s);
    }

    public static void addError(String s) {
        log.addError(s);
    }

    public static void addLowError(String s) {
        log.addLowError(s);
    }

    public static void addHighError(String s) {
        log.addHighError(s);
    }

    public static void addWarning(Throwable ex) {
        log.addWarning(ex);
    }

    public static void addError(Throwable ex) {
        log.addError(ex);
    }

    public static void addLowError(Throwable ex) {
        log.addLowError(ex);
    }

    public static void addHighError(Throwable ex) {
        log.addHighError(ex);
    }

    public static void addLog(GDLog log) {
        GDMsgLogger.log.addLog(log);
    }

    public static boolean errorsInLog() {
        return log.containsErrors();
    }

    public static boolean severeErrorsInLog() {
        return log.containSevereErrors();
    }

    public static int getNumberLowErrors() {
        return log.getNumberLowErrors();
    }

    public static int getNumberMediumErrors() {
        return log.getNumberMediumErrors();
    }

    public static int getNumberHighErrors() {
        return log.getNumberHighErrors();
    }

    public static void showLog(Component owner, String message, GDLog.MessageType type) {
        log.showLog(owner, message, type);
    }

    public static void showLog(Component owner, String error) {
        log.showLog(owner, error);
    }

    public static void showLog(Component owner, String success, GDLog.MessageType type, String error) {
        log.showLog(owner, success, type, error);
    }

    public static void showLog(Component owner, String success, GDLog.MessageType type, String error, boolean showEmpty) {
        log.showLog(owner, success, type, error, showEmpty);
    }

    public static void showLog(Component owner, String success, GDLog.MessageType type, String error, boolean showEmpty, boolean errorOnly) {
        log.showLog(owner, success, type, error, showEmpty, errorOnly);
    }

    public static void showSevereLog(Component owner, String success, GDLog.MessageType type, String error, boolean showEmpty, boolean errorOnly) {
        log.showSevereLog(owner, success, type, error, showEmpty, errorOnly);
    }

    public static void printStackTrace(Exception ex) {
        StringBuffer sb = new StringBuffer(500);
        StackTraceElement[] st = ex.getStackTrace();
        sb.append(ex.getClass().getName() + ": " + ex.getMessage() + "\n");
        for (int i = 0; i < st.length; ++i) {
            sb.append("\t at " + st[i].toString() + "\n");
        }
        System.out.println(sb.toString());
    }
}

