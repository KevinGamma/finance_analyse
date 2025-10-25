package com.main;
import com.Items.fuckupItem;
import cpw.mods.fml.common.registry.GameRegistry;
/**
 * ModItems 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/25 11:30
 */
public class ModItems {
    public static final fuckupItem fuckup = new fuckupItem();

    public static void init() {
        GameRegistry.registerItem(fuckup, "fuckup");
    }
}
