/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgLogger;

public class GDMsgFormatter {
    private static String resLanguage;
    private static String language;
    private static String country;
    public static Locale locale;
    private static MessageFormat msgFormatter;
    public static ResourceBundle rbGD;
    public static ResourceBundle rbMsg;
    public static ResourceBundle rbUI;
    public static ResourceBundle rbHTML;

    public static void readHTMLResourceBundle() throws IOException {
        if (rbHTML != null) {
            return;
        }
        String fnHTML = GDConstants.USER_DIR + GDConstants.FILE_SEPARATOR + "HTMLTags.properties";
        try (InputStreamReader reader = new InputStreamReader((InputStream)new FileInputStream(new File(fnHTML)), GDConstants.CHARSET_PROPERTIES);){
            rbHTML = new PropertyResourceBundle(reader);
        }
    }

    public static void setGDLocale(String language) throws IOException {
        if (language == null) {
            return;
        }
        if (resLanguage != null && resLanguage.equals(language)) {
            return;
        }
        resLanguage = language;
        String fnGD = GDConstants.USER_DIR + GDConstants.FILE_SEPARATOR + "GrimDawn_" + language + ".properties";
        String fnUI = GDConstants.USER_DIR + GDConstants.FILE_SEPARATOR + "UI_" + language + ".properties";
        String fnMsg = GDConstants.USER_DIR + GDConstants.FILE_SEPARATOR + "Messages_" + language + ".properties";
        try (InputStreamReader reader = new InputStreamReader((InputStream)new FileInputStream(new File(fnGD)), GDConstants.CHARSET_PROPERTIES);){
            rbGD = new PropertyResourceBundle(reader);
        }
        try (InputStreamReader reader = new InputStreamReader((InputStream)new FileInputStream(new File(fnUI)), GDConstants.CHARSET_PROPERTIES);){
            rbUI = new PropertyResourceBundle(reader);
        }
        try (InputStreamReader reader = new InputStreamReader((InputStream)new FileInputStream(new File(fnMsg)), GDConstants.CHARSET_PROPERTIES);){
            rbMsg = new PropertyResourceBundle(reader);
        }
        GDMsgFormatter.language = GDMsgFormatter.getString(rbUI, "LANGUAGE");
        country = GDMsgFormatter.getString(rbUI, "COUNTRY");
        locale = new Locale(GDMsgFormatter.language, country);
        msgFormatter = new MessageFormat("", locale);
        Locale.setDefault(Locale.Category.DISPLAY, locale);
    }

    public static String format_alt(ResourceBundle bundle, String tag, Object[] args) {
        String s = bundle.getString(tag);
        return GDMsgFormatter.format(s, args);
    }

    public static String format(String text, Object[] args) {
        String s = text;
        if (s == null) {
            return s;
        }
        if (args == null) {
            return s;
        }
        if (args.length == 0) {
            return s;
        }
        int pos1 = 0;
        int pos2 = 0;
        pos1 = s.indexOf("{");
        if (pos1 == -1) {
            return s;
        }
        String start = "";
        String rest = s;
        String pattern = null;
        String format1 = null;
        String format2 = null;
        String index = null;
        String value = null;
        while (pos1 != -1) {
            pos2 = rest.indexOf("}");
            if (pos2 == -1) {
                start = start + rest;
                rest = "";
            } else {
                start = start + rest.substring(0, pos1);
                pattern = rest.substring(pos1 + 1, pos2);
                rest = rest.substring(pos2 + 1);
                pos1 = pattern.indexOf(",");
                if (pos1 == -1) {
                    index = pattern;
                    format1 = null;
                } else {
                    index = pattern.substring(0, pos1).trim();
                    format1 = pattern.substring(pos1 + 1).trim();
                }
                int idx = -1;
                try {
                    idx = Integer.parseInt(index);
                }
                catch (NumberFormatException ex) {
                    idx = -1;
                }
                if (idx == -1) {
                    value = index;
                } else if (format1 == null) {
                    try {
                        value = (String)args[idx];
                    }
                    catch (ArrayIndexOutOfBoundsException ex) {
                        value = index;
                    }
                } else {
                    pos1 = format1.indexOf(",");
                    if (pos1 == -1) {
                        format2 = null;
                    } else {
                        format2 = format1.substring(pos1 + 1).trim();
                        format1 = format1.substring(0, pos1).trim();
                    }
                    if (format1.equals("number")) {
                        if (format2 == null) {
                            value = (String)args[idx];
                        } else {
                            double d = 0.0;
                            boolean found = false;
                            if (args[idx].getClass().equals(Double.class)) {
                                d = (Double)args[idx];
                                found = true;
                            }
                            if (args[idx].getClass().equals(Float.class)) {
                                float f = ((Float)args[idx]).floatValue();
                                d = f;
                                found = true;
                            }
                            if (args[idx].getClass().equals(Integer.class)) {
                                int i = (Integer)args[idx];
                                d = i;
                                found = true;
                            }
                            if (!found) {
                                value = (String)args[idx];
                            } else if (format2.equals("integer")) {
                                value = Integer.toString((int)d);
                            } else {
                                try {
                                    DecimalFormat df = new DecimalFormat(format2);
                                    value = df.format(d);
                                }
                                catch (IllegalArgumentException ex) {
                                    value = index;
                                }
                            }
                        }
                    } else {
                        value = index;
                    }
                }
                start = start + value;
            }
            pos1 = rest.indexOf("{");
        }
        s = start;
        if (s != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
            s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return s;
    }

    public static String format(ResourceBundle bundle, String tag, Object[] args) {
        String s = null;
        try {
            msgFormatter.applyPattern(bundle.getString(tag));
            s = msgFormatter.format(args);
            if (s != null) {
                String utf8;
                ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
                s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
        }
        catch (MissingResourceException ex) {
            Object[] errargs = new Object[]{tag};
            String msg = GDMsgFormatter.format(rbMsg, "ERR_TAG_UNKNOWN", errargs);
            GDMsgLogger.addError(msg);
            return "";
        }
        catch (IllegalArgumentException ex) {
            Object[] errargs = new Object[]{tag};
            String msg = GDMsgFormatter.format(rbMsg, "ERR_PATTERN_WRONG", errargs);
            GDMsgLogger.addError(msg);
            return "";
        }
        catch (StringIndexOutOfBoundsException ex) {
            Object[] errargs = new Object[]{tag};
            String msg = GDMsgFormatter.format(rbMsg, "ERR_PATTERN_WRONG", errargs);
            GDMsgLogger.addError(msg);
            return "";
        }
        return s;
    }

    public static String getString(ResourceBundle bundle, String tag) {
        String s = null;
        try {
            s = bundle.getString(tag);
            if (s != null) {
                String utf8;
                ByteBuffer buffer = StandardCharsets.UTF_8.encode(s);
                s = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
            }
        }
        catch (MissingResourceException ex) {
            Object[] errargs = new Object[]{tag};
            String msg = GDMsgFormatter.format(rbMsg, "ERR_TAG_UNKNOWN", errargs);
            GDMsgLogger.addError(msg);
            return "";
        }
        return s;
    }
}

