/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.description;

import java.util.Comparator;
import org.gdstash.description.BonusInfoSort;

public class AffixComparator
implements Comparator<BonusInfoSort> {
    @Override
    public int compare(BonusInfoSort bis1, BonusInfoSort bis2) {
        int tag2;
        int type2;
        int it2;
        int it1 = bis1.getInfoTypeInt();
        if (it1 < (it2 = bis1.getInfoTypeInt())) {
            return -1;
        }
        if (it1 > it2) {
            return 1;
        }
        int type1 = bis1.getTypeInt();
        if (type1 < (type2 = bis2.getTypeInt())) {
            return -1;
        }
        if (type1 > type2) {
            return 1;
        }
        int tag1 = bis1.getTagInt();
        if (tag1 < (tag2 = bis2.getTagInt())) {
            return -1;
        }
        if (tag1 > tag2) {
            return 1;
        }
        int prio1 = bis1.prio;
        int prio2 = bis2.prio;
        if (prio1 < prio2) {
            return -1;
        }
        if (prio1 > prio2) {
            return 1;
        }
        return 0;
    }
}

