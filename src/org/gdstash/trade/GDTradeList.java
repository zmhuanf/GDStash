/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.trade;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBItem;
import org.gdstash.db.DBStashItem;
import org.gdstash.item.GDItem;
import org.gdstash.util.GDConstants;
import org.gdstash.util.GDMsgFormatter;

public class GDTradeList {
    private static int getRarityInt(String rarity) {
        int val = 0;
        if (rarity.equals("Epic")) {
            val = 1;
        }
        if (rarity.equals("Legendary")) {
            val = 2;
        }
        return val;
    }

    private static int getItemClassInt(String itemClass) {
        if (itemClass == null) {
            return 0;
        }
        int val = 0;
        if (itemClass.equals("ArmorProtective_Head")) {
            val = 1;
        }
        if (itemClass.equals("ArmorProtective_Shoulders")) {
            val = 2;
        }
        if (itemClass.equals("ArmorProtective_Chest")) {
            val = 3;
        }
        if (itemClass.equals("ArmorProtective_Hands")) {
            val = 4;
        }
        if (itemClass.equals("ArmorProtective_Legs")) {
            val = 5;
        }
        if (itemClass.equals("ArmorProtective_Feet")) {
            val = 6;
        }
        if (itemClass.equals("ArmorProtective_Waist")) {
            val = 11;
        }
        if (itemClass.equals("ArmorJewelry_Amulet")) {
            val = 12;
        }
        if (itemClass.equals("ArmorJewelry_Medal")) {
            val = 13;
        }
        if (itemClass.equals("ArmorJewelry_Ring")) {
            val = 14;
        }
        if (itemClass.equals("WeaponMelee_Axe")) {
            val = 21;
        }
        if (itemClass.equals("WeaponMelee_Dagger")) {
            val = 22;
        }
        if (itemClass.equals("WeaponMelee_Mace")) {
            val = 23;
        }
        if (itemClass.equals("WeaponMelee_Scepter")) {
            val = 24;
        }
        if (itemClass.equals("WeaponHunting_Spear")) {
            val = 25;
        }
        if (itemClass.equals("WeaponMelee_Sword")) {
            val = 26;
        }
        if (itemClass.equals("WeaponArmor_Shield")) {
            val = 31;
        }
        if (itemClass.equals("WeaponArmor_Offhand")) {
            val = 32;
        }
        if (itemClass.equals("WeaponMelee_Axe2h")) {
            val = 41;
        }
        if (itemClass.equals("WeaponMelee_Mace2h")) {
            val = 42;
        }
        if (itemClass.equals("WeaponMelee_Spear2h")) {
            val = 43;
        }
        if (itemClass.equals("WeaponMagical_Staff")) {
            val = 44;
        }
        if (itemClass.equals("WeaponMelee_Sword2h")) {
            val = 45;
        }
        if (itemClass.equals("WeaponHunting_Ranged1h")) {
            val = 51;
        }
        if (itemClass.equals("WeaponHunting_Ranged2h")) {
            val = 52;
        }
        if (itemClass.equals("ItemArtifactFormula")) {
            val = 61;
        }
        return val;
    }

    private static List<ItemCount> getUniques() {
        List<DBItem> list = DBItem.getAllUniques();
        List<DBItem> bp = DBItem.getAllBlueprints();
        list.addAll(bp);
        return GDTradeList.filterItems(list);
    }

    private static List<ItemCount> getGDStashItemListUniques(List<GDItem> list) {
        if (list == null) {
            return null;
        }
        LinkedList<GDItem> uniques = new LinkedList<GDItem>();
        for (GDItem gdi : list) {
            if (!gdi.isUnique()) continue;
            uniques.add(gdi);
        }
        return GDTradeList.buildItemCount(uniques);
    }

    private static List<ItemCount> getLegendaries() {
        List<DBItem> list = DBItem.getAllLegendaries();
        List<DBItem> bp = DBItem.getAllLegendaryBlueprints();
        list.addAll(bp);
        return GDTradeList.filterItems(list);
    }

    private static List<ItemCount> getGDStashItemListLegendaries(List<GDItem> list) {
        if (list == null) {
            return null;
        }
        LinkedList<GDItem> legendaries = new LinkedList<GDItem>();
        for (GDItem gdi : list) {
            if (!gdi.isLegendary()) continue;
            legendaries.add(gdi);
        }
        return GDTradeList.buildItemCount(legendaries);
    }

    private static List<ItemCount> filterItems(List<DBItem> list) {
        LinkedList<ItemCount> allItems = new LinkedList<ItemCount>();
        if (list == null) {
            return allItems;
        }
        for (DBItem dbi : list) {
            String id = dbi.getItemID();
            List<GDItem> items = DBStashItem.getGDItemsByItemID(id);
            Iterator<GDItem> iterator = items.iterator();
            if (!iterator.hasNext()) continue;
            GDItem gdi = iterator.next();
            allItems.add(new ItemCount(gdi, items.size()));
        }
        return allItems;
    }

    private static List<ItemCount> buildItemCount(List<GDItem> list) {
        LinkedList<ItemCount> allItems = new LinkedList<ItemCount>();
        if (list == null) {
            return allItems;
        }
        for (GDItem gdi : list) {
            String id = gdi.getItemID();
            boolean found = false;
            for (ItemCount ic : allItems) {
                if (!id.equals(ic.getItemID())) continue;
                found = true;
                ic.incrementCount();
                break;
            }
            if (found) continue;
            allItems.add(new ItemCount(gdi));
        }
        return allItems;
    }

    private static String buildText(List<ItemCount> items) {
        String s;
        Collections.sort(items, new Sorter());
        String text = "";
        String rarity = null;
        String itemClass = null;
        Object set = null;
        boolean firstList = true;
        for (ItemCount gdi : items) {
            Object[] args;
            String s2;
            String iRare = gdi.getRarity();
            String iClass = gdi.getItemClass();
            boolean newRarity = false;
            boolean newClass = false;
            boolean newList = false;
            if (rarity == null) {
                newRarity = true;
            } else {
                boolean bl = newRarity = !rarity.equals(iRare);
            }
            newClass = itemClass == null ? true : !itemClass.equals(iClass);
            rarity = iRare;
            itemClass = iClass;
            String preList = "";
            if (newRarity) {
                s2 = null;
                if (rarity.equals("Epic")) {
                    s2 = GDMsgFormatter.getString(GDMsgFormatter.rbHTML, "TXT_EPIC_ITEMS");
                    args = new Object[]{s2};
                    s2 = GDMsgFormatter.format(GDMsgFormatter.rbHTML, "TAG_EPIC_HEADER", args);
                }
                if (rarity.equals("Legendary")) {
                    s2 = GDMsgFormatter.getString(GDMsgFormatter.rbHTML, "TXT_LEGENDARY_ITEMS");
                    args = new Object[]{s2};
                    s2 = GDMsgFormatter.format(GDMsgFormatter.rbHTML, "TAG_LEGENDARY_HEADER", args);
                }
                if (s2 != null) {
                    preList = preList + s2 + GDConstants.LINE_SEPARATOR;
                }
                newList = true;
            }
            if (newClass) {
                s2 = null;
                if (rarity.equals("Epic")) {
                    s2 = GDMsgFormatter.getString(GDMsgFormatter.rbHTML, itemClass);
                    args = new Object[]{s2};
                    s2 = GDMsgFormatter.format(GDMsgFormatter.rbHTML, "TAG_EPIC_ITEMTYPE", args);
                }
                if (rarity.equals("Legendary")) {
                    s2 = GDMsgFormatter.getString(GDMsgFormatter.rbHTML, itemClass);
                    args = new Object[]{s2};
                    s2 = GDMsgFormatter.format(GDMsgFormatter.rbHTML, "TAG_LEGENDARY_ITEMTYPE", args);
                }
                if (s2 != null) {
                    preList = preList + s2 + GDConstants.LINE_SEPARATOR;
                }
                newList = true;
            }
            if (newList) {
                if (firstList) {
                    firstList = false;
                } else {
                    s2 = GDMsgFormatter.getString(GDMsgFormatter.rbHTML, "TAG_LIST_END");
                    if (s2 != null) {
                        text = text + s2 + GDConstants.LINE_SEPARATOR;
                    }
                }
                if (preList.length() > 0) {
                    text = text + preList;
                }
                s2 = null;
                s2 = GDMsgFormatter.getString(GDMsgFormatter.rbHTML, "TAG_LIST_BEGIN");
                if (s2 != null) {
                    text = text + s2 + GDConstants.LINE_SEPARATOR;
                }
            }
            if ((s2 = gdi.getDescription()) == null) continue;
            text = text + s2 + GDConstants.LINE_SEPARATOR;
        }
        if (!firstList && (s = GDMsgFormatter.getString(GDMsgFormatter.rbHTML, "TAG_LIST_END")) != null) {
            text = text + s + GDConstants.LINE_SEPARATOR;
        }
        return text;
    }

    public static void extractUniques() {
        List<ItemCount> items = GDTradeList.getUniques();
        GDTradeList.exportItems(items);
    }

    public static void extractUniques(List<GDItem> list) {
        List<ItemCount> items = GDTradeList.getGDStashItemListUniques(list);
        if (list == null || list.isEmpty()) {
            items = GDTradeList.getUniques();
        }
        GDTradeList.exportItems(items);
    }

    public static void extractLegendaries() {
        List<ItemCount> items = GDTradeList.getLegendaries();
        GDTradeList.exportItems(items);
    }

    public static void extractLegendaries(List<GDItem> list) {
        List<ItemCount> items = GDTradeList.getGDStashItemListLegendaries(list);
        if (list == null || list.isEmpty()) {
            items = GDTradeList.getLegendaries();
        }
        GDTradeList.exportItems(items);
    }

    public static void exportItems(List<ItemCount> items) {
        String text = GDTradeList.buildText(items);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        StringSelection strSel = new StringSelection(text);
        clipboard.setContents(strSel, null);
    }

    private static class ItemCount {
        private GDItem item;
        private int count;

        public ItemCount(GDItem item) {
            this(item, 1);
        }

        public ItemCount(GDItem item, int count) {
            this.item = item;
            this.count = count;
            if (item.getStackCount() > 1) {
                this.count = item.getStackCount();
            }
        }

        public String getDescription() {
            String name = this.item.getLongItemName();
            if (this.item.getItemSetName() != null) {
                name = name + " [" + this.item.getItemSetName() + "]";
            }
            String tagItem = "TAG_LIST_ITEM";
            if (this.item.getRarity().equals("Epic")) {
                tagItem = "TAG_LIST_ITEM_EPIC";
            }
            if (this.item.getRarity().equals("Legendary")) {
                tagItem = "TAG_LIST_ITEM_LEGENDARY";
            }
            String text = null;
            if (this.count > 1) {
                tagItem = tagItem + "_MULTI";
                Object[] args = new Object[]{name, this.count};
                text = GDMsgFormatter.format(GDMsgFormatter.rbHTML, tagItem, args);
            } else {
                Object[] args = new Object[]{name};
                text = GDMsgFormatter.format(GDMsgFormatter.rbHTML, tagItem, args);
            }
            return text;
        }

        public String getItemID() {
            return this.item.getItemID();
        }

        public void incrementCount() {
            ++this.count;
        }

        public String getRarity() {
            return this.item.getRarity();
        }

        public String getItemClass() {
            return this.item.getItemClass();
        }

        public String getLongItemName() {
            return this.item.getLongItemName();
        }
    }

    private static class Sorter
    implements Comparator<ItemCount> {
        private Sorter() {
        }

        @Override
        public int compare(ItemCount i1, ItemCount i2) {
            int ic2;
            int ir2;
            if (i1 == null) {
                if (i2 == null) {
                    return 0;
                }
                return -1;
            }
            if (i2 == null) {
                return 1;
            }
            int ir1 = GDTradeList.getRarityInt(i1.getRarity());
            if (ir1 > (ir2 = GDTradeList.getRarityInt(i2.getRarity()))) {
                return 1;
            }
            if (ir1 < ir2) {
                return -1;
            }
            int ic1 = GDTradeList.getItemClassInt(i1.getItemClass());
            if (ic1 > (ic2 = GDTradeList.getItemClassInt(i2.getItemClass()))) {
                return 1;
            }
            if (ic1 < ic2) {
                return -1;
            }
            String in1 = i1.getLongItemName();
            String in2 = i2.getLongItemName();
            if (in1 == null) {
                if (in2 == null) {
                    return 0;
                }
                return -1;
            }
            if (in2 == null) {
                return 1;
            }
            return in1.compareTo(in2);
        }
    }
}

