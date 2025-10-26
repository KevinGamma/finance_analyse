package com.util.Handler;

import com.util.ServerBroadcastHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KillStreakHandler {

    // 运行时记录（线程安全）
    private final Map<String, Integer> killstreaks = new ConcurrentHashMap<>();
    private final static KillStreakHandler INSTANCE = new KillStreakHandler();

    // NBT key 存储名
    private static final String NBT_TAG = "modidKillstreak";

    private KillStreakHandler() {
    }

    public static KillStreakHandler getInstance() {
        return INSTANCE;
    }

    // 处理实体死亡事件 —— 判断攻击者并更新连杀
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.entityLiving == null || event.source == null) return;
        // 只在服务器端处理
        if (event.entityLiving.worldObj.isRemote) return;

        Entity victim = event.entityLiving;
        Entity attackerEntity = event.source.getEntity();

        // 如果攻击者是玩家（直接攻击）或持箭/投掷物的源实体是玩家
        if (attackerEntity instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) attackerEntity;
            // 增加攻击者连杀
            String attackerName = attacker.getCommandSenderName();
            int newStreak = killstreaks.containsKey(attackerName) ? killstreaks.get(attackerName) + 1 : 1;
            killstreaks.put(attackerName, newStreak);
            // 广播/里程碑示例
            if (newStreak % 5 == 0) { // 每 5 连杀广播一次
                ServerBroadcastHelper.broadcastMessage("§6[KillStreak] §e" + attackerName + " §a达成了 §c" + newStreak + " §a连杀!");
            }
            // 如果被击杀的是玩家，则 Reset 被击杀者连杀
            if (victim instanceof EntityPlayer) {
                EntityPlayer deadPlayer = (EntityPlayer) victim;
                String deadName = deadPlayer.getCommandSenderName();
                killstreaks.put(deadName, 0);
            }
        } else {
            // 如果你也想让宠物或怪物被判定为“攻击者”的玩家（比如由箭或召唤实体造成），
            // 则需要追溯 owner/ownerEntity（视情况实现），或者通过 event.source 的其他信息判断。
        }
    }

    // 玩家登录时，从 NBT 恢复连杀值（FML PlayerLoggedInEvent）
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player.worldObj.isRemote) return;
        EntityPlayer player = event.player;
        NBTTagCompound data = player.getEntityData();
        if (data.hasKey(NBT_TAG)) {
            int stored = data.getInteger(NBT_TAG);
            killstreaks.put(player.getCommandSenderName(), stored);
        } else {
            killstreaks.put(player.getCommandSenderName(), 0);
        }
    }

    // 玩家登出/退出时，把连杀存回 NBT（PlayerLoggedOutEvent）
    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player.worldObj.isRemote) return;
        EntityPlayer player = event.player;
        String name = player.getCommandSenderName();
        int streak = killstreaks.containsKey(name) ? killstreaks.get(name) : 0;

        NBTTagCompound data = player.getEntityData();
        data.setInteger(NBT_TAG, streak);

        // 可选：移除 map 条目以节省内存（取决于你是否想保留在线玩家的记录）
        killstreaks.remove(name);
    }

    // 工具：服务器广播消息
    private void broadcastServer(String message) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            server.getConfigurationManager().sendChatMsg(new ChatComponentText(message));
        }
    }

    // 可选：外部接口读取 / 重置 连杀
    public int getKillstreak(String playerName) {
        return killstreaks.containsKey(playerName) ? killstreaks.get(playerName) : 0;
    }

    public void resetKillstreak(String playerName) {
        killstreaks.put(playerName, 0);
    }

    public void addKillstreak(String playerName, int amount) {
        int newStreak = killstreaks.containsKey(playerName) ? killstreaks.get(playerName) + amount : amount;
        killstreaks.put(playerName, newStreak);
    }
}

