package com.Block;


import com.EntityFX.EntityColoredFlameFX;
import com.main.ModMain;
import net.minecraft.block.BlockTorch;
import net.minecraft.client.Minecraft;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.Random;

/**
 * SpeedUpTorch 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/26 17:00
 */
public class SpeedUpTorch extends PotionTorch {
    static final float r = 0.0F, g = 0.2F, b = 1.0F; // 蓝火焰
    public SpeedUpTorch() {
        super();
        this.setBlockName("SpeedUpTorch");
        this.setBlockTextureName(ModMain.MODID + ":torch_on");
        this.setLightLevel(1.0F);
        this.setCreativeTab(CreativeTabs.tabTools);

    }

    public void onPlayerNearBy(EntityPlayer player) {
        // 提升玩家移动速度的逻辑
        player.addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.potion.Potion.moveSpeed.id, 200, 3));
        player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 4));
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {

        if(!world.isRemote) {
            return; // 只在客户端执行粒子效果
        }

        int meta = world.getBlockMetadata(x, y, z);
        double d0 = x + 0.5D;
        double d1 = y + 0.7D;
        double d2 = z + 0.5D;
        double d3 = 0.22D;
        double d4 = 0.27D;

        // 例如显示蓝色火焰
        switch (meta) {
            case 1:
                //world.spawnParticle("flame", d0 - d4, d1 + d3, d2, 0.0D, 0.0D, 0.0D);
                Minecraft.getMinecraft().effectRenderer.addEffect(new EntityColoredFlameFX(world, d0 - d4, d1 + d3, d2, r, g, b));
                break;
            case 2:
                //world.spawnParticle("flame", d0 + d4, d1 + d3, d2, 0.0D, 0.0D, 0.0D);
                Minecraft.getMinecraft().effectRenderer.addEffect(new EntityColoredFlameFX(world, d0 + d4, d1 + d3, d2, r, g, b));
                break;
            case 3:
                //world.spawnParticle("flame", d0, d1 + d3, d2 - d4, 0.0D, 0.0D, 0.0D);
                Minecraft.getMinecraft().effectRenderer.addEffect(new EntityColoredFlameFX(world, d0, d1 + d3, d2 - d4, r, g, b));
                break;
            case 4:
                //world.spawnParticle("flame", d0, d1 + d3, d2 + d4, 0.0D, 0.0D, 0.0D);
                Minecraft.getMinecraft().effectRenderer.addEffect(new EntityColoredFlameFX(world, d0, d1 + d3, d2 + d4, r, g, b));
                break;
            default:
                //world.spawnParticle("flame", d0, d1 + d3, d2, 0.0D, 0.0D, 0.0D); break;
                Minecraft.getMinecraft().effectRenderer.addEffect(new EntityColoredFlameFX(world, d0, d1 + d3, d2, r, g, b));
                break;
        }
        // 还可以添加自定义粒子，例如自定义颜色的烟雾
        world.spawnParticle("magicCrit", d0, d1, d2, 0.0D, 0.2D, 0.4D);
    }
}
