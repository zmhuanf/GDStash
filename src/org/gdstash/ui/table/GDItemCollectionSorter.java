/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import java.util.Comparator;
import javax.swing.table.TableRowSorter;
import org.gdstash.ui.table.GDItemCollectionRow;
import org.gdstash.ui.table.GDItemCollectionTableModel;

public class GDItemCollectionSorter
extends TableRowSorter<GDItemCollectionTableModel> {
    private static final int SORTORDER_DEFAULT = 0;
    private static final int SORTORDER_BASE = 1;
    private static final int SORTORDER_BASE_REV = 2;
    private static final int SORTORDER_NAME = 3;
    private static final int SORTORDER_NAME_REV = 4;
    private static final int SORTORDER_LEVEL = 5;
    private static final int SORTORDER_LEVEL_REV = 6;
    private static final int SORTORDER_SC = 7;
    private static final int SORTORDER_SC_REV = 8;
    private static final int SORTORDER_HC = 9;
    private static final int SORTORDER_HC_REV = 10;
    private static final Comparator<GDItemCollectionRow> COMP_BASE = new BaseComparator();
    private static final Comparator<GDItemCollectionRow> COMP_BASE_REV = new BaseReverseComparator();
    private static final Comparator<GDItemCollectionRow> COMP_NAME = new NameComparator();
    private static final Comparator<GDItemCollectionRow> COMP_NAME_REV = new NameReverseComparator();
    private static final Comparator<GDItemCollectionRow> COMP_LEVEL = new LevelComparator();
    private static final Comparator<GDItemCollectionRow> COMP_LEVEL_REV = new LevelReverseComparator();
    private static final Comparator<GDItemCollectionRow> COMP_SC = new SoftcoreComparator();
    private static final Comparator<GDItemCollectionRow> COMP_SC_REV = new SoftcoreReverseComparator();
    private static final Comparator<GDItemCollectionRow> COMP_HC = new HardcoreComparator();
    private static final Comparator<GDItemCollectionRow> COMP_HC_REV = new HardcoreReverseComparator();
    private int sortOrder;

    public GDItemCollectionSorter() {
        this(null);
    }

    public GDItemCollectionSorter(GDItemCollectionTableModel model) {
        this.setModel(model);
    }

    @Override
    public void setModel(GDItemCollectionTableModel m) {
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
        if (column == 3) {
            this.sortOrder = this.sortOrder == 7 ? 8 : 7;
        }
        if (column == 4) {
            this.sortOrder = this.sortOrder == 9 ? 10 : 9;
        }
    }

    @Override
    public void sort() {
        GDItemCollectionTableModel model = (GDItemCollectionTableModel)this.getModel();
        if (this.sortOrder == 1) {
            model.sort(COMP_BASE);
        }
        if (this.sortOrder == 2) {
            model.sort(COMP_BASE_REV);
        }
        if (this.sortOrder == 3) {
            model.sort(COMP_NAME);
        }
        if (this.sortOrder == 4) {
            model.sort(COMP_NAME_REV);
        }
        if (this.sortOrder == 5) {
            model.sort(COMP_LEVEL);
        }
        if (this.sortOrder == 6) {
            model.sort(COMP_LEVEL_REV);
        }
        if (this.sortOrder == 7) {
            model.sort(COMP_SC);
        }
        if (this.sortOrder == 8) {
            model.sort(COMP_SC_REV);
        }
        if (this.sortOrder == 9) {
            model.sort(COMP_HC);
        }
        if (this.sortOrder == 10) {
            model.sort(COMP_HC_REV);
        }
    }

    private static class HardcoreReverseComparator
    implements Comparator<GDItemCollectionRow> {
        private HardcoreReverseComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iFound = 0;
            if (ir1.hardcore != ir2.hardcore) {
                iFound = ir1.hardcore ? -1 : 1;
            }
            if (iFound != 0) {
                return -iFound;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            return 0;
        }
    }

    private static class HardcoreComparator
    implements Comparator<GDItemCollectionRow> {
        private HardcoreComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iFound = 0;
            if (ir1.hardcore != ir2.hardcore) {
                iFound = ir1.hardcore ? -1 : 1;
            }
            if (iFound != 0) {
                return iFound;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            return 0;
        }
    }

    private static class SoftcoreReverseComparator
    implements Comparator<GDItemCollectionRow> {
        private SoftcoreReverseComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iFound = 0;
            if (ir1.softcore != ir2.softcore) {
                iFound = ir1.softcore ? -1 : 1;
            }
            if (iFound != 0) {
                return -iFound;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            return 0;
        }
    }

    private static class SoftcoreComparator
    implements Comparator<GDItemCollectionRow> {
        private SoftcoreComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iFound = 0;
            if (ir1.softcore != ir2.softcore) {
                iFound = ir1.softcore ? -1 : 1;
            }
            if (iFound != 0) {
                return iFound;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            return 0;
        }
    }

    private static class LevelReverseComparator
    implements Comparator<GDItemCollectionRow> {
        private LevelReverseComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return -iLevel;
            }
            return ir1.name.text.compareTo(ir2.name.text);
        }
    }

    private static class LevelComparator
    implements Comparator<GDItemCollectionRow> {
        private LevelComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            return ir1.name.text.compareTo(ir2.name.text);
        }
    }

    private static class NameReverseComparator
    implements Comparator<GDItemCollectionRow> {
        private NameReverseComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return -iName;
            }
            return ir1.level.text.compareTo(ir2.level.text);
        }
    }

    public static class NameComparator
    implements Comparator<GDItemCollectionRow> {
        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            return ir1.level.text.compareTo(ir2.level.text);
        }
    }

    private static class BaseReverseComparator
    implements Comparator<GDItemCollectionRow> {
        private BaseReverseComparator() {
        }

        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iBase = ir1.baseName.compareTo(ir2.baseName);
            if (iBase != 0) {
                return -iBase;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            return 0;
        }
    }

    public static class BaseComparator
    implements Comparator<GDItemCollectionRow> {
        @Override
        public int compare(GDItemCollectionRow ir1, GDItemCollectionRow ir2) {
            int iLvl2;
            int iBase = ir1.baseName.compareTo(ir2.baseName);
            if (iBase != 0) {
                return iBase;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            return 0;
        }
    }
}

