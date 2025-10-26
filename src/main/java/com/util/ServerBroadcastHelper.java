package com.util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

/**
 * ServerBroadcastHelper 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/25 14:05
 */
public class ServerBroadcastHelper {
    public static void broadcastMessage(String message) {
        MinecraftServer.getServer().getConfigurationManager().sendChatMsg(new ChatComponentText(message));
    }
}
