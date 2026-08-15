/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import java.util.Comparator;
import javax.swing.table.TableRowSorter;
import org.gdstash.ui.table.GDItemSetCollectionRow;
import org.gdstash.ui.table.GDItemSetCollectionTableModel;

public class GDItemSetCollectionSorter
extends TableRowSorter<GDItemSetCollectionTableModel> {
    private static final int SORTORDER_DEFAULT = 0;
    private static final int SORTORDER_NAME = 1;
    private static final int SORTORDER_NAME_REV = 2;
    private static final int SORTORDER_LEVEL = 3;
    private static final int SORTORDER_LEVEL_REV = 4;
    private static final int SORTORDER_RARITY = 5;
    private static final int SORTORDER_RARITY_REV = 6;
    private static final Comparator<GDItemSetCollectionRow> COMP_NAME = new NameComparator();
    private static final Comparator<GDItemSetCollectionRow> COMP_NAME_REV = new NameReverseComparator();
    private static final Comparator<GDItemSetCollectionRow> COMP_LEVEL = new LevelComparator();
    private static final Comparator<GDItemSetCollectionRow> COMP_LEVEL_REV = new LevelReverseComparator();
    private static final Comparator<GDItemSetCollectionRow> COMP_RARITY = new RarityComparator();
    private static final Comparator<GDItemSetCollectionRow> COMP_RARITY_REV = new RarityReverseComparator();
    private int sortOrder;

    public GDItemSetCollectionSorter() {
        this(null);
    }

    public GDItemSetCollectionSorter(GDItemSetCollectionTableModel model) {
        this.setModel(model);
    }

    @Override
    public void setModel(GDItemSetCollectionTableModel m) {
        super.setModel(m);
        if (m != null) {
            this.setSortable(0, false);
            this.sortOrder = 0;
        }
    }

    @Override
    public void toggleSortOrder(int column) {
        if (column == 0) {
            this.sortOrder = this.sortOrder == 1 ? 2 : 1;
        }
        if (column == 1) {
            this.sortOrder = this.sortOrder == 3 ? 4 : 3;
        }
        if (column == 2) {
            this.sortOrder = this.sortOrder == 5 ? 6 : 5;
        }
    }

    @Override
    public void sort() {
        GDItemSetCollectionTableModel model = (GDItemSetCollectionTableModel)this.getModel();
        if (this.sortOrder == 1) {
            model.sort(COMP_NAME);
        }
        if (this.sortOrder == 2) {
            model.sort(COMP_NAME_REV);
        }
        if (this.sortOrder == 3) {
            model.sort(COMP_LEVEL);
        }
        if (this.sortOrder == 4) {
            model.sort(COMP_LEVEL_REV);
        }
        if (this.sortOrder == 5) {
            model.sort(COMP_RARITY);
        }
        if (this.sortOrder == 6) {
            model.sort(COMP_RARITY_REV);
        }
    }

    private static class RarityReverseComparator
    implements Comparator<GDItemSetCollectionRow> {
        private RarityReverseComparator() {
        }

        @Override
        public int compare(GDItemSetCollectionRow ir1, GDItemSetCollectionRow ir2) {
            int iRarity = ir1.rarity - ir2.rarity;
            if (iRarity != 0) {
                return -iRarity;
            }
            int iName = ir1.setName.text.compareTo(ir2.setName.text);
            if (iName != 0) {
                return iName;
            }
            return ir1.level - ir2.level;
        }
    }

    public static class RarityComparator
    implements Comparator<GDItemSetCollectionRow> {
        @Override
        public int compare(GDItemSetCollectionRow ir1, GDItemSetCollectionRow ir2) {
            int iRarity = ir1.rarity - ir2.rarity;
            if (iRarity != 0) {
                return iRarity;
            }
            int iName = ir1.setName.text.compareTo(ir2.setName.text);
            if (iName != 0) {
                return iName;
            }
            return ir1.level - ir2.level;
        }
    }

    private static class LevelReverseComparator
    implements Comparator<GDItemSetCollectionRow> {
        private LevelReverseComparator() {
        }

        @Override
        public int compare(GDItemSetCollectionRow ir1, GDItemSetCollectionRow ir2) {
            int iLevel = ir1.level - ir2.level;
            if (iLevel != 0) {
                return -iLevel;
            }
            return ir1.setName.text.compareTo(ir2.setName.text);
        }
    }

    public static class LevelComparator
    implements Comparator<GDItemSetCollectionRow> {
        @Override
        public int compare(GDItemSetCollectionRow ir1, GDItemSetCollectionRow ir2) {
            int iLevel = ir1.level - ir2.level;
            if (iLevel != 0) {
                return iLevel;
            }
            return ir1.setName.text.compareTo(ir2.setName.text);
        }
    }

    private static class NameReverseComparator
    implements Comparator<GDItemSetCollectionRow> {
        private NameReverseComparator() {
        }

        @Override
        public int compare(GDItemSetCollectionRow ir1, GDItemSetCollectionRow ir2) {
            int iName = ir1.setName.text.compareTo(ir2.setName.text);
            if (iName != 0) {
                return -iName;
            }
            return ir1.level - ir2.level;
        }
    }

    public static class NameComparator
    implements Comparator<GDItemSetCollectionRow> {
        @Override
        public int compare(GDItemSetCollectionRow ir1, GDItemSetCollectionRow ir2) {
            int iName = ir1.setName.text.compareTo(ir2.setName.text);
            if (iName != 0) {
                return iName;
            }
            return ir1.level - ir2.level;
        }
    }
}

