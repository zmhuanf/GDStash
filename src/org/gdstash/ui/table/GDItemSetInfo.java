/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.db.DBItem;
import org.gdstash.db.DBItemCraft;
import org.gdstash.db.DBItemSet;
import org.gdstash.db.DBItemSetAlloc;
import org.gdstash.db.DBStashItem;
import org.gdstash.db.ItemClass;
import org.gdstash.item.GDItem;
import org.gdstash.ui.table.GDItemInfo;
import org.gdstash.util.GDMsgFormatter;

public class GDItemSetInfo
implements Comparable<GDItemSetInfo> {
    private DBItemSet dbItemSet;
    private int itemSetLevel;
    private String itemSetRarity;
    private List<GDItemInfo> itemInfos;
    private List<DBItemCraft> dbItemCrafts;
    private List<GDItemInfo> bpInfos;
    private boolean scComplete;
    private boolean hcComplete;

    public static List<GDItemSetInfo> buildSetInfo() {
        LinkedList<GDItemSetInfo> list = new LinkedList<GDItemSetInfo>();
        List<DBItemSet> sets = DBItemSet.getAll();
        for (DBItemSet set : sets) {
            GDItemSetInfo setInfo = new GDItemSetInfo(set);
            list.add(setInfo);
        }
        Collections.sort(list, new ItemSetInfoComparator());
        return list;
    }

    private GDItemSetInfo(DBItemSet set) {
        this.dbItemSet = set;
        List<String> itemIDs = DBItemSetAlloc.getByItemSetID(set.getItemSetID());
        List<GDItem> setItems = DBItem.getGDItemsByItemIDs(itemIDs);
        this.dbItemCrafts = new LinkedList<DBItemCraft>();
        LinkedList<GDItem> blueprints = new LinkedList<GDItem>();
        LinkedList<GDItem> uniqueBPs = new LinkedList<GDItem>();
        for (String itemID : itemIDs) {
            DBItemCraft ic = DBItemCraft.getByCraftID(itemID);
            if (ic == null) continue;
            this.dbItemCrafts.add(ic);
            List<GDItem> bps = DBStashItem.getGDItemsByItemID(ic.getItemID());
            if (bps == null || bps.isEmpty()) continue;
            blueprints.addAll(bps);
            uniqueBPs.add(bps.get(0));
        }
        if (!setItems.isEmpty()) {
            GDItem gdi = setItems.get(0);
            this.itemSetLevel = gdi.getRequiredLevel();
            this.itemSetRarity = gdi.getRarity();
        }
        List<GDItem> items = DBStashItem.getGDItemsByItemIDs(itemIDs);
        this.itemInfos = GDItemInfo.buildItemInfo(setItems, items);
        this.bpInfos = GDItemInfo.buildItemInfo(uniqueBPs, blueprints);
        Collections.sort(this.itemInfos, new ItemInfoComparator());
        this.assignBlueprints();
    }

    private void assignBlueprints() {
        if (this.bpInfos == null) {
            return;
        }
        block0: for (GDItemInfo bpInfo : this.bpInfos) {
            for (DBItemCraft dbItemCraft : this.dbItemCrafts) {
                if (!dbItemCraft.getItemID().equals(bpInfo.gdItem.getItemID())) continue;
                for (GDItemInfo itemInfo : this.itemInfos) {
                    if (!dbItemCraft.getCraftID().equals(itemInfo.gdItem.getItemID())) continue;
                    if (bpInfo.scCount > 0) {
                        itemInfo.scBlueprint = bpInfo.gdItem;
                    }
                    if (bpInfo.hcCount <= 0) continue block0;
                    itemInfo.hcBlueprint = bpInfo.gdItem;
                    continue block0;
                }
                continue block0;
            }
        }
    }

    private void determineCompleteness() {
        this.scComplete = true;
        this.hcComplete = true;
        for (GDItemInfo itemInfo : this.itemInfos) {
            if (itemInfo.scCount <= 0 && itemInfo.scBlueprint == null) {
                this.scComplete = false;
            }
            if (itemInfo.hcCount <= 0 && itemInfo.hcBlueprint == null) {
                this.hcComplete = false;
            }
            if (this.scComplete || this.hcComplete) continue;
            break;
        }
    }

    public String getItemSetID() {
        return this.dbItemSet.getItemSetID();
    }

    public String getItemSetName() {
        return this.dbItemSet.getName();
    }

    public GDItem.LabelInfo getItemSetNameLabel() {
        GDItem.LabelInfo label = new GDItem.LabelInfo();
        label.text = this.getItemSetName();
        label.foreground = ItemClass.getRarityColor(this.itemSetRarity);
        return label;
    }

    public int getItemSetLevel() {
        return this.itemSetLevel;
    }

    public GDItem.LabelInfo getItemSetLevelLabel() {
        GDItem.LabelInfo label = new GDItem.LabelInfo();
        label.text = Integer.toString(this.getItemSetLevel());
        label.foreground = ItemClass.getRarityColor(this.itemSetRarity);
        return label;
    }

    public String getItemSetRarity() {
        return this.itemSetRarity;
    }

    public GDItem.LabelInfo getItemSetRarityLabel() {
        GDItem.LabelInfo label = new GDItem.LabelInfo();
        label.text = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "RARITY_ITEM_COMMON");
        if (this.itemSetRarity.equals("Magical")) {
            label.text = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "RARITY_ITEM_MAGICAL");
        }
        if (this.itemSetRarity.equals("Rare")) {
            label.text = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "RARITY_ITEM_RARE");
        }
        if (this.itemSetRarity.equals("Epic")) {
            label.text = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "RARITY_ITEM_EPIC");
        }
        if (this.itemSetRarity.equals("Legendary")) {
            label.text = GDMsgFormatter.getString(GDMsgFormatter.rbGD, "RARITY_ITEM_LEGENDARY");
        }
        label.foreground = ItemClass.getRarityColor(this.itemSetRarity);
        return label;
    }

    public int getItemSetRarityInt() {
        return ItemClass.getRarityInt(this.itemSetRarity);
    }

    public List<GDItemInfo> getItemInfoList() {
        return this.itemInfos;
    }

    public int getMaxImageHeight() {
        int height = 0;
        for (GDItemInfo info : this.itemInfos) {
            BufferedImage img = info.getFullImage();
            if (img == null || height >= img.getHeight()) continue;
            height = img.getHeight();
        }
        return height;
    }

    @Override
    public int compareTo(GDItemSetInfo info) {
        if (!this.itemSetRarity.equals(info.itemSetRarity)) {
            if (this.itemSetRarity.equals("Legendary")) {
                return 1;
            }
            return -1;
        }
        int i = 0;
        i = this.getItemSetName().compareTo(info.getItemSetName());
        if (i != 0) {
            return i;
        }
        i = this.itemSetLevel - info.itemSetLevel;
        if (i != 0) {
            return i;
        }
        return 0;
    }

    private static class ItemSetInfoComparator
    implements Comparator<GDItemSetInfo> {
        private ItemSetInfoComparator() {
        }

        @Override
        public int compare(GDItemSetInfo is1, GDItemSetInfo is2) {
            int iRarity = is1.getItemSetRarityInt() - is2.getItemSetRarityInt();
            if (iRarity != 0) {
                return iRarity;
            }
            int iName = is1.dbItemSet.getName().compareTo(is2.dbItemSet.getName());
            if (iName != 0) {
                return iName;
            }
            return is1.getItemSetLevel() - is2.getItemSetLevel();
        }
    }

    private static class ItemInfoComparator
    implements Comparator<GDItemInfo> {
        private ItemInfoComparator() {
        }

        @Override
        public int compare(GDItemInfo ii1, GDItemInfo ii2) {
            int i1 = ItemClass.getClassInt(ii1.gdItem.getItemClass());
            int i2 = ItemClass.getClassInt(ii2.gdItem.getItemClass());
            return i1 - i2;
        }
    }
}

