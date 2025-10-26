package com.main;


import com.Block.SpeedUpTorch;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * ModBlocks 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/26 17:16
 */
public class ModBlocks {
    public static final SpeedUpTorch speedUpTorch = new SpeedUpTorch();

    public static void register() {
        GameRegistry.registerBlock(speedUpTorch, "SpeedUpTorch");
    }
}
