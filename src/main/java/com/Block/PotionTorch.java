package com.Block;


import net.minecraft.block.BlockTorch;

/**
 * PotionTorch 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/26 17:24
 */
public abstract class PotionTorch extends BlockTorch {
    public abstract void onPlayerNearBy(net.minecraft.entity.player.EntityPlayer player);
}