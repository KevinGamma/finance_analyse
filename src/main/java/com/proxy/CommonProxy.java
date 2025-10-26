package com.proxy;

import com.main.ModBlocks;
import com.main.ModItems;
import com.main.ModRecipes;
import com.util.ModHandlers;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event) {
        ModItems.register();
        ModBlocks.register();
        return;
    }
    public void init(FMLInitializationEvent event){
        ModRecipes.register();
        ModHandlers.register();
        return;
    }
    public void postInit(FMLPostInitializationEvent event){
        return;
    }
}
