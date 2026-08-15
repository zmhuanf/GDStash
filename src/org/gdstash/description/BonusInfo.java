/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.description;

import org.gdstash.description.TagInfo;

public class BonusInfo {
    public static final int INFOTYPE_UNKNOWN = 0;
    public static final int INFOTYPE_DEFENSE = 1;
    public static final int INFOTYPE_OFFENSE = 2;
    public static final int INFOTYPE_RETALIATION = 3;
    public static final int INFOTYPE_CHARSTAT = 4;
    public static final int INFOTYPE_SKILLBONUS = 5;
    public static final int INFOTYPE_SKILL = 6;
    public String statDesc;
    public String text = null;
    public String tag = null;
    public String prefix = null;
    public boolean baseStat = false;
    public int prio = 0;
    public int infoType = 0;
    public boolean dmgFlat = false;
    public boolean dmgPerc = false;
    public boolean dmgChance = false;
    public boolean dmgDuration = false;
    public boolean dmgMaxResist = false;
    public boolean dmgGlobal = false;
    public boolean dmgXOR = false;
    public boolean bonusPerc = false;
    public boolean sbMastery = false;
    public int sbPlus = 0;

    public BonusInfo() {
    }

    public BonusInfo(TagInfo info) {
        this();
        if (info == null) {
            return;
        }
        this.tag = info.getTag();
        this.infoType = info.getInfoType();
        this.baseStat = info.isBaseStat();
        this.prio = info.getPriority();
    }
}

