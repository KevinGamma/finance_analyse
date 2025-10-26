package com.util;
import net.minecraft.util.EnumChatFormatting;
/**
 * CustomStringGenerator 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/25 14:05
 */

enum StringColor {
    RED(EnumChatFormatting.RED),
    GREEN(EnumChatFormatting.GREEN),
    BLUE(EnumChatFormatting.BLUE),
    YELLOW(EnumChatFormatting.YELLOW),
    AQUA(EnumChatFormatting.AQUA),
    LIGHT_PURPLE(EnumChatFormatting.LIGHT_PURPLE),
    WHITE(EnumChatFormatting.WHITE),
    GRAY(EnumChatFormatting.GRAY),
    GOLD(EnumChatFormatting.GOLD);
    private final EnumChatFormatting chatFormatting;
    StringColor(EnumChatFormatting chatFormatting) {
        this.chatFormatting = chatFormatting;
    }
    public EnumChatFormatting getChatFormatting() {
        return chatFormatting;
    }
}

public class CustomStringGenerator {
    public static String genFancyString(String string) {
        int counter = 0;
        String fancyString = "";
        for(int i = 0; i < string.length(); i++) {
            switch(counter++% StringColor.values().length) {
                case 0:
                    fancyString += StringColor.RED.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                case 1:
                    fancyString += StringColor.GREEN.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                case 2:
                    fancyString += StringColor.BLUE.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                case 3:
                    fancyString += StringColor.YELLOW.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                case 4:
                    fancyString += StringColor.AQUA.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                case 5:
                    fancyString += StringColor.LIGHT_PURPLE.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                case 6:
                    fancyString += StringColor.WHITE.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                case 7:
                    fancyString += StringColor.GRAY.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
                default:
                    fancyString += StringColor.RED.getChatFormatting() + "" + EnumChatFormatting.BOLD + EnumChatFormatting.ITALIC + string.charAt(i);
                    break;
            }
        }
        return fancyString+ EnumChatFormatting.RESET;
    }
}
