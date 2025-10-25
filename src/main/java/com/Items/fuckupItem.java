package com.Items;


import com.main.ModMain;
import net.minecraft.item.Item;

/**
 * fuckupItem 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/25 11:30
 */
public class fuckupItem extends Item {
    public fuckupItem() {
        setUnlocalizedName("fuckupItem");
        setTextureName(ModMain.MODID + ":fuckthisup");
        setMaxStackSize(1);
    }
}
