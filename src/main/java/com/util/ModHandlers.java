package com.util;


import com.util.Handler.KillStreakHandler;
import com.util.Handler.TorchNearByHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraftforge.common.MinecraftForge;

/**
 * ModHandlers 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/25 19:54
 */
public class ModHandlers {
    public static void register() {
        KillStreakHandler killStreakHandler = KillStreakHandler.getInstance();
        MinecraftForge.EVENT_BUS.register(killStreakHandler);
        FMLCommonHandler.instance().bus().register(TorchNearByHandler.getInstance());
    }
}