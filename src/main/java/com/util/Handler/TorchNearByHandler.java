package com.util.Handler;


import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import com.Block.SpeedUpTorch;

/**
 * TorchNearByHandler 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/26 17:08
 */
public class TorchNearByHandler {

    private static final TorchNearByHandler instance = new TorchNearByHandler();
    private TorchNearByHandler() {
    }

    public static TorchNearByHandler getInstance() {
        return instance;
    }

    @SubscribeEvent
    public void onPlayerNearBy(TickEvent.PlayerTickEvent event)
    {
        EntityPlayer player = event.player;
        World world = player.worldObj;

        // 只在服务器执行
        if (world.isRemote) return;

        // 每20tick检查一次（1秒）
        if (player.ticksExisted % 20 != 0) return;

        // 搜索半径，比如5格
        int radius = 5;
        int px = (int) player.posX;
        int py = (int) player.posY;
        int pz = (int) player.posZ;

        // 遍历一个小立方体范围
        for (int x = px - radius; x <= px + radius; x++) {
            for (int y = py - radius; y <= py + radius; y++) {
                for (int z = pz - radius; z <= pz + radius; z++) {
                    Block block = world.getBlock(x, y, z);
                    if (block instanceof SpeedUpTorch) {
                        // 玩家靠近你的火把了
                        ((com.Block.SpeedUpTorch) block).onPlayerNearBy(player);
                    }
                }
            }
        }
    }
}
