/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.ui.table;

import java.util.Comparator;
import javax.swing.table.TableRowSorter;
import org.gdstash.ui.table.GDMassImportRow;
import org.gdstash.ui.table.GDMassImportTableModel;

public class GDMassImportSorter
extends TableRowSorter<GDMassImportTableModel> {
    private static final int SORTORDER_DEFAULT = 0;
    private static final int SORTORDER_BASE = 1;
    private static final int SORTORDER_BASE_REV = 2;
    private static final int SORTORDER_SELECT = 3;
    private static final int SORTORDER_SELECT_REV = 4;
    private static final int SORTORDER_VALID = 5;
    private static final int SORTORDER_VALID_REV = 6;
    private static final int SORTORDER_ITEMNAME = 7;
    private static final int SORTORDER_ITEMNAME_REV = 8;
    private static final int SORTORDER_LEVEL = 9;
    private static final int SORTORDER_LEVEL_REV = 10;
    private static final int SORTORDER_CHARNAME = 11;
    private static final int SORTORDER_CHARNAME_REV = 12;
    private static final int SORTORDER_SC_HC = 13;
    private static final int SORTORDER_SC_HC_REV = 14;
    private static final Comparator<GDMassImportRow> COMP_BASE = new BaseComparator();
    private static final Comparator<GDMassImportRow> COMP_BASE_REV = new BaseReverseComparator();
    private static final Comparator<GDMassImportRow> COMP_SELECT = new SelectComparator();
    private static final Comparator<GDMassImportRow> COMP_SELECT_REV = new SelectReverseComparator();
    private static final Comparator<GDMassImportRow> COMP_VALID = new ValidComparator();
    private static final Comparator<GDMassImportRow> COMP_VALID_REV = new ValidReverseComparator();
    private static final Comparator<GDMassImportRow> COMP_ITEMNAME = new ItemNameComparator();
    private static final Comparator<GDMassImportRow> COMP_ITEMNAME_REV = new ItemNameReverseComparator();
    private static final Comparator<GDMassImportRow> COMP_LEVEL = new LevelComparator();
    private static final Comparator<GDMassImportRow> COMP_LEVEL_REV = new LevelReverseComparator();
    private static final Comparator<GDMassImportRow> COMP_CHARNAME = new CharNameComparator();
    private static final Comparator<GDMassImportRow> COMP_CHARNAME_REV = new CharNameReverseComparator();
    private static final Comparator<GDMassImportRow> COMP_SC_HC = new SCHCComparator();
    private static final Comparator<GDMassImportRow> COMP_SC_HC_REV = new SCHCReverseComparator();
    private int sortOrder;

    public GDMassImportSorter() {
        this(null);
    }

    public GDMassImportSorter(GDMassImportTableModel model) {
        this.setModel(model);
    }

    @Override
    public void setModel(GDMassImportTableModel m) {
        super.setModel(m);
        if (m != null) {
            this.setSortable(0, false);
            this.sortOrder = 0;
        }
    }

    @Override
    public void toggleSortOrder(int column) {
        if (column == 0) {
            this.sortOrder = this.sortOrder == 3 ? 4 : 3;
        }
        if (column == 1) {
            this.sortOrder = this.sortOrder == 5 ? 6 : 5;
        }
        if (column == 2) {
            this.sortOrder = this.sortOrder == 1 ? 2 : 1;
        }
        if (column == 3) {
            this.sortOrder = this.sortOrder == 7 ? 8 : 7;
        }
        if (column == 4) {
            this.sortOrder = this.sortOrder == 9 ? 10 : 9;
        }
        if (column == 12) {
            this.sortOrder = this.sortOrder == 11 ? 12 : 11;
        }
        if (column == 13) {
            this.sortOrder = this.sortOrder == 13 ? 14 : 13;
        }
    }

    @Override
    public void sort() {
        GDMassImportTableModel model = (GDMassImportTableModel)this.getModel();
        if (this.sortOrder == 1) {
            model.sort(COMP_BASE);
        }
        if (this.sortOrder == 2) {
            model.sort(COMP_BASE_REV);
        }
        if (this.sortOrder == 3) {
            model.sort(COMP_SELECT);
        }
        if (this.sortOrder == 4) {
            model.sort(COMP_SELECT_REV);
        }
        if (this.sortOrder == 5) {
            model.sort(COMP_VALID);
        }
        if (this.sortOrder == 6) {
            model.sort(COMP_VALID_REV);
        }
        if (this.sortOrder == 7) {
            model.sort(COMP_ITEMNAME);
        }
        if (this.sortOrder == 8) {
            model.sort(COMP_ITEMNAME_REV);
        }
        if (this.sortOrder == 9) {
            model.sort(COMP_LEVEL);
        }
        if (this.sortOrder == 10) {
            model.sort(COMP_LEVEL_REV);
        }
        if (this.sortOrder == 11) {
            model.sort(COMP_CHARNAME);
        }
        if (this.sortOrder == 12) {
            model.sort(COMP_CHARNAME_REV);
        }
        if (this.sortOrder == 13) {
            model.sort(COMP_SC_HC);
        }
        if (this.sortOrder == 14) {
            model.sort(COMP_SC_HC_REV);
        }
    }

    private static class SCHCReverseComparator
    implements Comparator<GDMassImportRow> {
        private SCHCReverseComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iSCHC = 0;
            if (ir1.hardcore != ir2.hardcore) {
                iSCHC = ir1.hardcore ? 1 : -1;
            }
            if (iSCHC != 0) {
                return -iSCHC;
            }
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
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
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    public static class SCHCComparator
    implements Comparator<GDMassImportRow> {
        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iSCHC = 0;
            if (ir1.hardcore != ir2.hardcore) {
                iSCHC = ir1.hardcore ? 1 : -1;
            }
            if (iSCHC != 0) {
                return iSCHC;
            }
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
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
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    private static class CharNameReverseComparator
    implements Comparator<GDMassImportRow> {
        private CharNameReverseComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return -iCharName;
            }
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
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    public static class CharNameComparator
    implements Comparator<GDMassImportRow> {
        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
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
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    private static class LevelReverseComparator
    implements Comparator<GDMassImportRow> {
        private LevelReverseComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return -iLevel;
            }
            int iBase = ir1.baseName.compareTo(ir2.baseName);
            if (iBase != 0) {
                return iBase;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    private static class LevelComparator
    implements Comparator<GDMassImportRow> {
        private LevelComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            int iBase = ir1.baseName.compareTo(ir2.baseName);
            if (iBase != 0) {
                return iBase;
            }
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    private static class ItemNameReverseComparator
    implements Comparator<GDMassImportRow> {
        private ItemNameReverseComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return -iName;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    public static class ItemNameComparator
    implements Comparator<GDMassImportRow> {
        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iName = ir1.name.text.compareTo(ir2.name.text);
            if (iName != 0) {
                return iName;
            }
            int iLvl1 = Integer.parseInt(ir1.level.text);
            int iLevel = iLvl1 - (iLvl2 = Integer.parseInt(ir2.level.text));
            if (iLevel != 0) {
                return iLevel;
            }
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    private static class ValidReverseComparator
    implements Comparator<GDMassImportRow> {
        private ValidReverseComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iValid = 0;
            if (ir1.valid != ir2.valid) {
                iValid = ir1.valid ? -1 : 1;
            }
            if (iValid != 0) {
                return -iValid;
            }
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
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    public static class ValidComparator
    implements Comparator<GDMassImportRow> {
        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iValid = 0;
            if (ir1.valid != ir2.valid) {
                iValid = ir1.valid ? -1 : 1;
            }
            if (iValid != 0) {
                return iValid;
            }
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
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    private static class SelectReverseComparator
    implements Comparator<GDMassImportRow> {
        private SelectReverseComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iSelected = 0;
            if (ir1.selected != ir2.selected) {
                iSelected = ir1.selected ? -1 : 1;
            }
            if (iSelected != 0) {
                return -iSelected;
            }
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
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    public static class SelectComparator
    implements Comparator<GDMassImportRow> {
        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
            int iLvl2;
            int iSelected = 0;
            if (ir1.selected != ir2.selected) {
                iSelected = ir1.selected ? -1 : 1;
            }
            if (iSelected != 0) {
                return iSelected;
            }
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
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    private static class BaseReverseComparator
    implements Comparator<GDMassImportRow> {
        private BaseReverseComparator() {
        }

        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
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
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }

    public static class BaseComparator
    implements Comparator<GDMassImportRow> {
        @Override
        public int compare(GDMassImportRow ir1, GDMassImportRow ir2) {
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
            int iCharName = ir1.charName.text.compareTo(ir2.charName.text);
            if (iCharName != 0) {
                return iCharName;
            }
            if (ir1.item.getStashID() < ir2.item.getStashID()) {
                return -1;
            }
            if (ir1.item.getStashID() > ir2.item.getStashID()) {
                return 1;
            }
            return 0;
        }
    }
}

