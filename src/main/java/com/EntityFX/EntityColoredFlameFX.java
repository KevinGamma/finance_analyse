package com.EntityFX;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/**
 * EntityColoredFlameFX 类说明
 *
 * @author 刘陈文君
 * @date 2025/10/26 17:40
 */
public class EntityColoredFlameFX extends EntityFX{
    public EntityColoredFlameFX(World world, double x, double y, double z, float r, float g, float b) {
        super(world, x, y, z);
        this.motionX *= 0.01D;
        this.motionY *= 0.01D;
        this.motionZ *= 0.01D;
        this.particleRed = r;
        this.particleGreen = g;
        this.particleBlue = b;
        this.particleScale = 0.5F;
        this.setParticleTextureIndex(80); // 使用火焰纹理
        this.noClip = true;
        this.particleMaxAge = 20 + world.rand.nextInt(10);
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();
        }
        this.motionY += 0.004D; // 上升
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.9D;
        this.motionY *= 0.9D;
        this.motionZ *= 0.9D;
    }
}
