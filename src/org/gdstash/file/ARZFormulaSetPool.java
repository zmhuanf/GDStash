/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.file;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBFormulaSet;
import org.gdstash.file.ARZRecord;

public class ARZFormulaSetPool {
    public static final String TEMPLATE_COSTFORMULA = "database/templates/itemcost.tpl";
    private static List<ARZRecord> records = new LinkedList<ARZRecord>();

    public static boolean isFormula(String template) {
        if (template == null) {
            return false;
        }
        return template.equals(TEMPLATE_COSTFORMULA);
    }

    public static void storeFormulaSet(ARZRecord record) {
        String fn = record.getFileName();
        String tpl = record.getTemplate();
        if (fn == null) {
            return;
        }
        if (tpl == null) {
            return;
        }
        if (!ARZFormulaSetPool.isFormula(tpl)) {
            return;
        }
        Iterator<ARZRecord> iter = records.iterator();
        while (iter.hasNext()) {
            ARZRecord rec = iter.next();
            if (!rec.getFileName().equals(fn)) continue;
            iter.remove();
            break;
        }
        records.add(record);
    }

    public static DBFormulaSet getFormulaSet(String formulaSetID) {
        DBFormulaSet set = null;
        for (ARZRecord rec : records) {
            if (!rec.getFileName().equals(formulaSetID)) continue;
            set = rec.getDBFormulaSet();
            break;
        }
        return set;
    }
}

