package com.main;
import com.Items.ThunderboltStickItem;
import com.Items.WaterFloodStickItem;
import cpw.mods.fml.common.registry.GameRegistry;
/**
 * ModItems 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/25 11:30
 */
public class ModItems {
    public static final ThunderboltStickItem thunderbolt_stick = new ThunderboltStickItem();
    public static final WaterFloodStickItem water_flood_stick = new WaterFloodStickItem();
    public static void register() {
        GameRegistry.registerItem(thunderbolt_stick, "thunderbolt_stick");
        GameRegistry.registerItem(water_flood_stick, "water_flood_stick");
    }
}
