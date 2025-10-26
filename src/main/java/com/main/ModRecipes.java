package com.main;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Registers crafting recipes for the mod.
 */
public class ModRecipes {
    public static void register() {
        // 一根木棍在任意位置即可合成 ThunderboltStickItem（无序合成）
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.thunderbolt_stick), Items.stick);
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.water_flood_stick), ModItems.thunderbolt_stick);
        GameRegistry.addShapelessRecipe(new ItemStack(Items.stick), ModItems.water_flood_stick);
        GameRegistry.addShapelessRecipe(new ItemStack(ModBlocks.speedUpTorch), Blocks.torch);
    }
}