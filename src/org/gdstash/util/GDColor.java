/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.util;

import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class GDColor {
    private static UIType uiType = UIType.Light;
    private static final Color COLOR_FG_COMMON_LIGHTUI = Color.BLACK;
    private static final Color COLOR_FG_MAGICAL_LIGHTUI = new Color(200, 145, 0);
    private static final Color COLOR_FG_RARE_LIGHTUI = new Color(0, 85, 15);
    private static final Color COLOR_FG_EPIC_LIGHTUI = new Color(0, 50, 125);
    private static final Color COLOR_FG_LEGENDARY_LIGHTUI = new Color(68, 0, 125);
    private static final Color COLOR_FG_COMPONENT_LIGHTUI = new Color(182, 122, 57);
    private static final Color COLOR_FG_ENCHANTMENT_LIGHTUI = new Color(112, 157, 0);
    private static final Color COLOR_FG_ARTIFACT_LIGHTUI = new Color(0, 120, 200);
    private static final Color COLOR_FG_COMMON_DARKUI = Color.WHITE;
    private static final Color COLOR_FG_MAGICAL_DARKUI = new Color(227, 219, 24);
    private static final Color COLOR_FG_RARE_DARKUI = new Color(60, 227, 71);
    private static final Color COLOR_FG_EPIC_DARKUI = new Color(49, 136, 200);
    private static final Color COLOR_FG_LEGENDARY_DARKUI = new Color(188, 148, 175);
    private static final Color COLOR_FG_COMPONENT_DARKUI = new Color(219, 148, 69);
    private static final Color COLOR_FG_ENCHANTMENT_DARKUI = new Color(140, 193, 0);
    private static final Color COLOR_FG_ARTIFACT_DARKUI = new Color(0, 120, 200);
    private static final Color COLOR_BG_COMMON_LIGHTUI = Color.WHITE;
    private static final Color COLOR_BG_MAGICAL_LIGHTUI = new Color(240, 240, 140);
    private static final Color COLOR_BG_RARE_LIGHTUI = new Color(200, 240, 180);
    private static final Color COLOR_BG_EPIC_LIGHTUI = new Color(200, 230, 250);
    private static final Color COLOR_BG_LEGENDARY_LIGHTUI = new Color(230, 200, 250);
    private static final Color COLOR_BG_COMMON_DARKUI = new Color(16, 16, 16);
    private static final Color COLOR_BG_MAGICAL_DARKUI = new Color(80, 70, 0);
    private static final Color COLOR_BG_RARE_DARKUI = new Color(30, 80, 30);
    private static final Color COLOR_BG_EPIC_DARKUI = new Color(0, 30, 80);
    private static final Color COLOR_BG_LEGENDARY_DARKUI = new Color(50, 10, 80);
    private static final Color COLOR_OVERLAY_COMMON = new Color(204, 204, 204);
    private static final Color COLOR_OVERLAY_MAGICAL = new Color(229, 204, 0);
    private static final Color COLOR_OVERLAY_RARE = new Color(102, 217, 0);
    private static final Color COLOR_OVERLAY_EPIC = new Color(76, 115, 217);
    private static final Color COLOR_OVERLAY_LEGENDARY = new Color(76, 38, 166);
    private static final Color COLOR_OVERLAY_ARTIFACT = new Color(0, 255, 255);
    private static final Color COLOR_OVERLAY_COMPONENT = new Color(255, 178, 51);
    private static final Color COLOR_OVERLAY_ENCHANTMENT = new Color(145, 203, 0);
    private static final Color COLOR_OVERLAY_QUEST = new Color(204, 51, 229);
    private static final Color COLOR_OVERLAY_LORE = new Color(194, 176, 196);
    private static final String HTML_COLOR_MAGIC_LIGHTUI = "<font color = \"#B48200\">";
    private static final String HTML_COLOR_RARE_LIGHTUI = "<font color = \"#00460A\">";
    private static final String HTML_COLOR_EPIC_LIGHTUI = "<font color = \"#002864\">";
    private static final String HTML_COLOR_LEGENDARY_LIGHTUI = "<font color = \"#320064\">";
    private static final String HTML_COLOR_QUEST_LIGHTUI = "<font color = \"#320064\">";
    private static final String HTML_COLOR_COMPONENT_LIGHTUI = "<font color = \"#DA9345\">";
    private static final String HTML_COLOR_ENCHANTMENT_LIGHTUI = "<font color = \"#88BE00\">";
    private static final String HTML_COLOR_SKILL_LIGHTUI = "<font color = \"#598AE5\">";
    private static final String HTML_COLOR_ITEM_TYPE_LIGHTUI = "<font color = \"#C0A560\">";
    private static final String HTML_COLOR_ITEMSET_LIGHTUI = "<font color = \"#4D8489\">";
    private static final String HTML_COLOR_STAT_LIGHTUI = "<font color = \"#404040\">";
    private static final String HTML_COLOR_USED_SLOTS_LIGHTUI = "<font color = \"#000000\">";
    private static final String HTML_COLOR_CHAR_GD_LIGHTUI = "<font color = \"#990000\">";
    private static final String HTML_COLOR_CHAR_AOM_LIGHTUI = "<font color = \"#008800\">";
    private static final String HTML_COLOR_CHAR_FG_LIGHTUI = "<font color = \"#BB4000\">";
    private static final String HTML_COLOR_MAGIC_DARKUI = "<font color = \"#FFF62C\">";
    private static final String HTML_COLOR_RARE_DARKUI = "<font color = \"#10EB5D\">";
    private static final String HTML_COLOR_EPIC_DARKUI = "<font color = \"#39ABCD\">";
    private static final String HTML_COLOR_LEGENDARY_DARKUI = "<font color = \"#BD9AC7\">";
    private static final String HTML_COLOR_QUEST_DARKUI = "<font color = \"#BD9AC7\">";
    private static final String HTML_COLOR_COMPONENT_DARKUI = "<font color = \"#DA9345\">";
    private static final String HTML_COLOR_ENCHANTMENT_DARKUI = "<font color = \"#78AA00\">";
    private static final String HTML_COLOR_SKILL_DARKUI = "<font color = \"#598AE5\">";
    private static final String HTML_COLOR_ITEM_TYPE_DARKUI = "<font color = \"#C0A560\">";
    private static final String HTML_COLOR_ITEMSET_DARKUI = "<font color = \"#4D8489\">";
    private static final String HTML_COLOR_STAT_DARKUI = "<font color = \"#C0C0C0\">";
    private static final String HTML_COLOR_USED_SLOTS_DARKUI = "<font color = \"#FFFFFF\">";
    private static final String HTML_COLOR_CHAR_GD_DARKUI = "<font color = \"#990000\">";
    private static final String HTML_COLOR_CHAR_AOM_DARKUI = "<font color = \"#008800\">";
    private static final String HTML_COLOR_CHAR_FG_DARKUI = "<font color = \"#BB4000\">";
    public static final String HTML_COLOR_GD_A_AQUA_LIGHTUI = "<font color = \"#60BC9C\">";
    public static final String HTML_COLOR_GD_B_BLUE_LIGHTUI = "<font color = \"#3298B5\">";
    public static final String HTML_COLOR_GD_C_CYAN_LIGHTUI = "<font color = \"#00C6C6\">";
    public static final String HTML_COLOR_GD_D_DARKGRAY_LIGHTUI = "<font color = \"#404040\">";
    public static final String HTML_COLOR_GD_F_FUSHIA_LIGHTUI = "<font color = \"#F76782\">";
    public static final String HTML_COLOR_GD_G_GREEN_LIGHTUI = "<font color = \"#0DBC47\">";
    public static final String HTML_COLOR_GD_I_INDIGO_LIGHTUI = "<font color = \"#5A039A\">";
    public static final String HTML_COLOR_GD_K_KHAKI_LIGHTUI = "<font color = \"#A8A163\">";
    public static final String HTML_COLOR_GD_L_OLIVE_LIGHTUI = "<font color = \"#7CAD00\">";
    public static final String HTML_COLOR_GD_M_MAROON_LIGHTUI = "<font color = \"#800000\">";
    public static final String HTML_COLOR_GD_O_ORANGE_LIGHTUI = "<font color = \"#D38E43\">";
    public static final String HTML_COLOR_GD_P_PURPLE_LIGHTUI = "<font color = \"#A767C6\">";
    public static final String HTML_COLOR_GD_R_RED_LIGHTUI = "<font color = \"#FF2E05\">";
    public static final String HTML_COLOR_GD_S_SILVER_LIGHTUI = "<font color = \"#787878\">";
    public static final String HTML_COLOR_GD_T_TEAL_LIGHTUI = "<font color = \"#00C6A2\">";
    public static final String HTML_COLOR_GD_W_WHITE_LIGHTUI = "<font color = \"#9A9A9A\">";
    public static final String HTML_COLOR_GD_Y_YELLOW_LIGHTUI = "<font color = \"#B78021\">";
    private static final String HTML_COLOR_GD_A_AQUA_DARKUI = "<font color = \"#80FFD5\">";
    private static final String HTML_COLOR_GD_B_BLUE_DARKUI = "<font color = \"#39ABCD\">";
    private static final String HTML_COLOR_GD_C_CYAN_DARKUI = "<font color = \"#00FFFF\">";
    private static final String HTML_COLOR_GD_D_DARKGRAY_DARKUI = "<font color = \"#1A1A1A\">";
    private static final String HTML_COLOR_GD_F_FUSHIA_DARKUI = "<font color = \"#FF6984\">";
    private static final String HTML_COLOR_GD_G_GREEN_DARKUI = "<font color = \"#10EB5D\">";
    private static final String HTML_COLOR_GD_I_INDIGO_DARKUI = "<font color = \"#5A039A\">";
    private static final String HTML_COLOR_GD_K_KHAKI_DARKUI = "<font color = \"#F1E78D\">";
    private static final String HTML_COLOR_GD_L_OLIVE_DARKUI = "<font color = \"#92CC00\">";
    private static final String HTML_COLOR_GD_M_MAROON_DARKUI = "<font color = \"#800000\">";
    private static final String HTML_COLOR_GD_O_ORANGE_DARKUI = "<font color = \"#F3A44D\">";
    private static final String HTML_COLOR_GD_P_PURPLE_DARKUI = "<font color = \"#BD9AC7\">";
    private static final String HTML_COLOR_GD_R_RED_DARKUI = "<font color = \"#FF4200\">";
    private static final String HTML_COLOR_GD_S_SILVER_DARKUI = "<font color = \"#9A9A9A\">";
    private static final String HTML_COLOR_GD_T_TEAL_DARKUI = "<font color = \"#00FFD2\">";
    private static final String HTML_COLOR_GD_W_WHITE_DARKUI = "<font color = \"#FFFFFF\">";
    private static final String HTML_COLOR_GD_Y_YELLOW_DARKUI = "<font color = \"#FFF62C\">";
    public static Color COLOR_FG_COMMON = COLOR_FG_COMMON_LIGHTUI;
    public static Color COLOR_FG_MAGICAL = COLOR_FG_MAGICAL_LIGHTUI;
    public static Color COLOR_FG_RARE = COLOR_FG_RARE_LIGHTUI;
    public static Color COLOR_FG_EPIC = COLOR_FG_EPIC_LIGHTUI;
    public static Color COLOR_FG_LEGENDARY = COLOR_FG_LEGENDARY_LIGHTUI;
    public static Color COLOR_FG_COMPONENT = COLOR_FG_COMPONENT_LIGHTUI;
    public static Color COLOR_FG_ENCHANTMENT = COLOR_FG_ENCHANTMENT_LIGHTUI;
    public static Color COLOR_FG_ARTIFACT = COLOR_FG_ARTIFACT_LIGHTUI;
    public static Color COLOR_BG_COMMON = COLOR_BG_COMMON_LIGHTUI;
    public static Color COLOR_BG_MAGICAL = COLOR_BG_MAGICAL_LIGHTUI;
    public static Color COLOR_BG_RARE = COLOR_BG_RARE_LIGHTUI;
    public static Color COLOR_BG_EPIC = COLOR_BG_EPIC_LIGHTUI;
    public static Color COLOR_BG_LEGENDARY = COLOR_BG_LEGENDARY_LIGHTUI;
    public static String HTML_COLOR_MAGIC = "<font color = \"#B48200\">";
    public static String HTML_COLOR_RARE = "<font color = \"#00460A\">";
    public static String HTML_COLOR_EPIC = "<font color = \"#002864\">";
    public static String HTML_COLOR_LEGENDARY = "<font color = \"#320064\">";
    public static String HTML_COLOR_QUEST = "<font color = \"#320064\">";
    public static String HTML_COLOR_COMPONENT = "<font color = \"#DA9345\">";
    public static String HTML_COLOR_ASCENDANT = "<font color = \"#C0A560\">";
    public static String HTML_COLOR_ENCHANTMENT = "<font color = \"#88BE00\">";
    public static String HTML_COLOR_SKILL = "<font color = \"#598AE5\">";
    public static String HTML_COLOR_ITEM_TYPE = "<font color = \"#C0A560\">";
    public static String HTML_COLOR_ITEMSET = "<font color = \"#4D8489\">";
    public static String HTML_COLOR_STAT = "<font color = \"#404040\">";
    public static String HTML_COLOR_USED_SLOTS = "<font color = \"#000000\">";
    public static String HTML_COLOR_CHAR_GD = "<font color = \"#990000\">";
    public static String HTML_COLOR_CHAR_AOM = "<font color = \"#008800\">";
    public static String HTML_COLOR_CHAR_FG = "<font color = \"#BB4000\">";
    public static String HTML_COLOR_GD_A_AQUA = "<font color = \"#60BC9C\">";
    public static String HTML_COLOR_GD_B_BLUE = "<font color = \"#3298B5\">";
    public static String HTML_COLOR_GD_C_CYAN = "<font color = \"#00C6C6\">";
    public static String HTML_COLOR_GD_D_DARKGRAY = "<font color = \"#404040\">";
    public static String HTML_COLOR_GD_F_FUSHIA = "<font color = \"#F76782\">";
    public static String HTML_COLOR_GD_G_GREEN = "<font color = \"#0DBC47\">";
    public static String HTML_COLOR_GD_I_INDIGO = "<font color = \"#5A039A\">";
    public static String HTML_COLOR_GD_K_KHAKI = "<font color = \"#A8A163\">";
    public static String HTML_COLOR_GD_L_OLIVE = "<font color = \"#7CAD00\">";
    public static String HTML_COLOR_GD_M_MAROON = "<font color = \"#800000\">";
    public static String HTML_COLOR_GD_O_ORANGE = "<font color = \"#D38E43\">";
    public static String HTML_COLOR_GD_P_PURPLE = "<font color = \"#A767C6\">";
    public static String HTML_COLOR_GD_R_RED = "<font color = \"#FF2E05\">";
    public static String HTML_COLOR_GD_S_SILVER = "<font color = \"#787878\">";
    public static String HTML_COLOR_GD_T_TEAL = "<font color = \"#00C6A2\">";
    public static String HTML_COLOR_GD_W_WHITE = "<font color = \"#9A9A9A\">";
    public static String HTML_COLOR_GD_Y_YELLOW = "<font color = \"#B78021\">";
    public static final String HTML_COLOR_END = "</font>";

    public static void setLookAndFeelUI(String className) {
        UIType uiType = GDColor.getLookAndFeelUIType(className);
        GDColor.setUI(uiType);
    }

    public static UIType getLookAndFeelUIType(String className) {
        if (className == null) {
            return UIType.Light;
        }
        if (className.equals("com.jtattoo.plaf.hifi.HiFiLookAndFeel")) {
            return UIType.Dark;
        }
        if (className.equals("com.jtattoo.plaf.noire.NoireLookAndFeel")) {
            return UIType.Dark;
        }
        return UIType.Light;
    }

    public static void setUI(UIType uiType) {
        GDColor.uiType = uiType;
        if (uiType == UIType.Dark) {
            COLOR_FG_COMMON = COLOR_FG_COMMON_DARKUI;
            COLOR_FG_MAGICAL = COLOR_FG_MAGICAL_DARKUI;
            COLOR_FG_RARE = COLOR_FG_RARE_DARKUI;
            COLOR_FG_EPIC = COLOR_FG_EPIC_DARKUI;
            COLOR_FG_LEGENDARY = COLOR_FG_LEGENDARY_DARKUI;
            COLOR_FG_COMPONENT = COLOR_FG_COMPONENT_DARKUI;
            COLOR_FG_ENCHANTMENT = COLOR_FG_ENCHANTMENT_DARKUI;
            COLOR_FG_ARTIFACT = COLOR_FG_ARTIFACT_DARKUI;
            COLOR_BG_COMMON = COLOR_BG_COMMON_DARKUI;
            COLOR_BG_MAGICAL = COLOR_BG_MAGICAL_DARKUI;
            COLOR_BG_RARE = COLOR_BG_RARE_DARKUI;
            COLOR_BG_EPIC = COLOR_BG_EPIC_DARKUI;
            COLOR_BG_LEGENDARY = COLOR_BG_LEGENDARY_DARKUI;
            HTML_COLOR_MAGIC = "<font color = \"#FFF62C\">";
            HTML_COLOR_RARE = "<font color = \"#10EB5D\">";
            HTML_COLOR_EPIC = "<font color = \"#39ABCD\">";
            HTML_COLOR_LEGENDARY = "<font color = \"#BD9AC7\">";
            HTML_COLOR_QUEST = "<font color = \"#BD9AC7\">";
            HTML_COLOR_COMPONENT = "<font color = \"#DA9345\">";
            HTML_COLOR_ASCENDANT = "<font color = \"#C0A560\">";
            HTML_COLOR_ENCHANTMENT = HTML_COLOR_ENCHANTMENT_DARKUI;
            HTML_COLOR_SKILL = "<font color = \"#598AE5\">";
            HTML_COLOR_ITEM_TYPE = "<font color = \"#C0A560\">";
            HTML_COLOR_ITEMSET = "<font color = \"#4D8489\">";
            HTML_COLOR_STAT = HTML_COLOR_STAT_DARKUI;
            HTML_COLOR_USED_SLOTS = "<font color = \"#FFFFFF\">";
            HTML_COLOR_CHAR_GD = "<font color = \"#990000\">";
            HTML_COLOR_CHAR_AOM = "<font color = \"#008800\">";
            HTML_COLOR_CHAR_FG = "<font color = \"#BB4000\">";
            HTML_COLOR_GD_A_AQUA = HTML_COLOR_GD_A_AQUA_DARKUI;
            HTML_COLOR_GD_B_BLUE = "<font color = \"#39ABCD\">";
            HTML_COLOR_GD_C_CYAN = HTML_COLOR_GD_C_CYAN_DARKUI;
            HTML_COLOR_GD_D_DARKGRAY = HTML_COLOR_GD_D_DARKGRAY_DARKUI;
            HTML_COLOR_GD_F_FUSHIA = HTML_COLOR_GD_F_FUSHIA_DARKUI;
            HTML_COLOR_GD_G_GREEN = "<font color = \"#10EB5D\">";
            HTML_COLOR_GD_I_INDIGO = "<font color = \"#5A039A\">";
            HTML_COLOR_GD_K_KHAKI = HTML_COLOR_GD_K_KHAKI_DARKUI;
            HTML_COLOR_GD_L_OLIVE = HTML_COLOR_GD_L_OLIVE_DARKUI;
            HTML_COLOR_GD_M_MAROON = "<font color = \"#800000\">";
            HTML_COLOR_GD_O_ORANGE = HTML_COLOR_GD_O_ORANGE_DARKUI;
            HTML_COLOR_GD_P_PURPLE = "<font color = \"#BD9AC7\">";
            HTML_COLOR_GD_R_RED = HTML_COLOR_GD_R_RED_DARKUI;
            HTML_COLOR_GD_S_SILVER = "<font color = \"#9A9A9A\">";
            HTML_COLOR_GD_T_TEAL = HTML_COLOR_GD_T_TEAL_DARKUI;
            HTML_COLOR_GD_W_WHITE = "<font color = \"#FFFFFF\">";
            HTML_COLOR_GD_Y_YELLOW = "<font color = \"#FFF62C\">";
        }
        if (uiType == UIType.Light) {
            COLOR_FG_COMMON = COLOR_FG_COMMON_LIGHTUI;
            COLOR_FG_MAGICAL = COLOR_FG_MAGICAL_LIGHTUI;
            COLOR_FG_RARE = COLOR_FG_RARE_LIGHTUI;
            COLOR_FG_EPIC = COLOR_FG_EPIC_LIGHTUI;
            COLOR_FG_LEGENDARY = COLOR_FG_LEGENDARY_LIGHTUI;
            COLOR_FG_COMPONENT = COLOR_FG_COMPONENT_LIGHTUI;
            COLOR_FG_ENCHANTMENT = COLOR_FG_ENCHANTMENT_LIGHTUI;
            COLOR_FG_ARTIFACT = COLOR_FG_ARTIFACT_LIGHTUI;
            COLOR_BG_COMMON = COLOR_BG_COMMON_LIGHTUI;
            COLOR_BG_MAGICAL = COLOR_BG_MAGICAL_LIGHTUI;
            COLOR_BG_RARE = COLOR_BG_RARE_LIGHTUI;
            COLOR_BG_EPIC = COLOR_BG_EPIC_LIGHTUI;
            COLOR_BG_LEGENDARY = COLOR_BG_LEGENDARY_LIGHTUI;
            HTML_COLOR_MAGIC = HTML_COLOR_MAGIC_LIGHTUI;
            HTML_COLOR_RARE = HTML_COLOR_RARE_LIGHTUI;
            HTML_COLOR_EPIC = HTML_COLOR_EPIC_LIGHTUI;
            HTML_COLOR_LEGENDARY = "<font color = \"#320064\">";
            HTML_COLOR_QUEST = "<font color = \"#320064\">";
            HTML_COLOR_COMPONENT = "<font color = \"#DA9345\">";
            HTML_COLOR_ASCENDANT = "<font color = \"#C0A560\">";
            HTML_COLOR_ENCHANTMENT = HTML_COLOR_ENCHANTMENT_LIGHTUI;
            HTML_COLOR_SKILL = "<font color = \"#598AE5\">";
            HTML_COLOR_ITEM_TYPE = "<font color = \"#C0A560\">";
            HTML_COLOR_ITEMSET = "<font color = \"#4D8489\">";
            HTML_COLOR_STAT = "<font color = \"#404040\">";
            HTML_COLOR_USED_SLOTS = HTML_COLOR_USED_SLOTS_LIGHTUI;
            HTML_COLOR_CHAR_GD = "<font color = \"#990000\">";
            HTML_COLOR_CHAR_AOM = "<font color = \"#008800\">";
            HTML_COLOR_CHAR_FG = "<font color = \"#BB4000\">";
            HTML_COLOR_GD_A_AQUA = HTML_COLOR_GD_A_AQUA_LIGHTUI;
            HTML_COLOR_GD_B_BLUE = HTML_COLOR_GD_B_BLUE_LIGHTUI;
            HTML_COLOR_GD_C_CYAN = HTML_COLOR_GD_C_CYAN_LIGHTUI;
            HTML_COLOR_GD_D_DARKGRAY = "<font color = \"#404040\">";
            HTML_COLOR_GD_F_FUSHIA = HTML_COLOR_GD_F_FUSHIA_LIGHTUI;
            HTML_COLOR_GD_G_GREEN = HTML_COLOR_GD_G_GREEN_LIGHTUI;
            HTML_COLOR_GD_I_INDIGO = "<font color = \"#5A039A\">";
            HTML_COLOR_GD_K_KHAKI = HTML_COLOR_GD_K_KHAKI_LIGHTUI;
            HTML_COLOR_GD_L_OLIVE = HTML_COLOR_GD_L_OLIVE_LIGHTUI;
            HTML_COLOR_GD_M_MAROON = "<font color = \"#800000\">";
            HTML_COLOR_GD_O_ORANGE = HTML_COLOR_GD_O_ORANGE_LIGHTUI;
            HTML_COLOR_GD_P_PURPLE = HTML_COLOR_GD_P_PURPLE_LIGHTUI;
            HTML_COLOR_GD_R_RED = HTML_COLOR_GD_R_RED_LIGHTUI;
            HTML_COLOR_GD_S_SILVER = HTML_COLOR_GD_S_SILVER_LIGHTUI;
            HTML_COLOR_GD_T_TEAL = HTML_COLOR_GD_T_TEAL_LIGHTUI;
            HTML_COLOR_GD_W_WHITE = "<font color = \"#9A9A9A\">";
            HTML_COLOR_GD_Y_YELLOW = HTML_COLOR_GD_Y_YELLOW_LIGHTUI;
        }
    }

    public static String replaceTags(String s) {
        if (uiType == UIType.Light) {
            return s;
        }
        String temp = s;
        temp = temp.replaceAll(HTML_COLOR_GD_A_AQUA_LIGHTUI, HTML_COLOR_GD_A_AQUA_DARKUI);
        temp = temp.replaceAll(HTML_COLOR_GD_B_BLUE_LIGHTUI, "<font color = \"#39ABCD\">");
        temp = temp.replaceAll(HTML_COLOR_GD_C_CYAN_LIGHTUI, HTML_COLOR_GD_C_CYAN_DARKUI);
        temp = temp.replaceAll("<font color = \"#404040\">", HTML_COLOR_GD_D_DARKGRAY_DARKUI);
        temp = temp.replaceAll(HTML_COLOR_GD_F_FUSHIA_LIGHTUI, HTML_COLOR_GD_F_FUSHIA_DARKUI);
        temp = temp.replaceAll(HTML_COLOR_GD_G_GREEN_LIGHTUI, "<font color = \"#10EB5D\">");
        temp = temp.replaceAll("<font color = \"#5A039A\">", "<font color = \"#5A039A\">");
        temp = temp.replaceAll(HTML_COLOR_GD_K_KHAKI_LIGHTUI, HTML_COLOR_GD_K_KHAKI_DARKUI);
        temp = temp.replaceAll(HTML_COLOR_GD_L_OLIVE_LIGHTUI, HTML_COLOR_GD_L_OLIVE_DARKUI);
        temp = temp.replaceAll("<font color = \"#800000\">", "<font color = \"#800000\">");
        temp = temp.replaceAll(HTML_COLOR_GD_O_ORANGE_LIGHTUI, HTML_COLOR_GD_O_ORANGE_DARKUI);
        temp = temp.replaceAll(HTML_COLOR_GD_P_PURPLE_LIGHTUI, "<font color = \"#BD9AC7\">");
        temp = temp.replaceAll(HTML_COLOR_GD_R_RED_LIGHTUI, HTML_COLOR_GD_R_RED_DARKUI);
        temp = temp.replaceAll(HTML_COLOR_GD_S_SILVER_LIGHTUI, "<font color = \"#9A9A9A\">");
        temp = temp.replaceAll(HTML_COLOR_GD_T_TEAL_LIGHTUI, HTML_COLOR_GD_T_TEAL_DARKUI);
        temp = temp.replaceAll("<font color = \"#9A9A9A\">", "<font color = \"#FFFFFF\">");
        if ((temp = temp.replaceAll(HTML_COLOR_GD_Y_YELLOW_LIGHTUI, "<font color = \"#FFF62C\">")) != null) {
            String utf8;
            ByteBuffer buffer = StandardCharsets.UTF_8.encode(temp);
            temp = utf8 = StandardCharsets.UTF_8.decode(buffer).toString();
        }
        return temp;
    }

    public static enum UIType {
        Dark,
        Light;

    }
}

