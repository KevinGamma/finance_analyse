package com.main;

import com.proxy.CommonProxy;
import cpw.mods.fml.common.SidedProxy;
import net.minecraft.init.Blocks;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * ModMain 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/25 11:11
 */
@Mod(modid = ModMain.MODID, version = ModMain.VERSION)
public class ModMain
{
    public static final String MODID = "fuckthisup";
    public static final String VERSION = "1.0";

    @SidedProxy
            (
                clientSide = "com.proxy.ClientProxy",
                serverSide = "com.proxy.ServerProxy"
            )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        proxy.preInit(event);
        System.out.println("Pre Initialization Complete idiot.");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event)
    {
        proxy.init(event);
        // some example code
        System.out.println("DIRT BLOCK >> "+Blocks.dirt.getUnlocalizedName());
    }
}
