package com.Items;


import com.main.ModMain;
import com.util.CustomStringGenerator;
import com.util.ServerBroadcastHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ThunderboltStickItem 类说明
 *
 * @author 刘陈文君
 */
public class WaterFloodStickItem extends Item {

    private static int cnt = 0;
    private static int total =0;
    private final Map<String, Integer> killstreaks = new ConcurrentHashMap<>();

    public WaterFloodStickItem() {
        setUnlocalizedName("WaterFloodStickItem");
        setTextureName(ModMain.MODID + ":water_flood_stick");
        setMaxStackSize(1);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.tabMisc);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        // Build localization key and get the localized name from the lang files
        String key = this.getUnlocalizedName() + ".name"; // e.g. "item.ThunderboltStickItem.name"
        String localized = StatCollector.translateToLocal(key);
        // Prepend formatting codes: green, bold and italic


        return CustomStringGenerator.genFancyString(localized);
    }

    // 让物品始终显示为“附魔发光”效果
    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    // 当用该物品攻击到实体时触发（客户端与服务端都会调用，若需只在服务端执行请判断 world.isRemote）
    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        // 执行你的自定义逻辑
        onAttackEntity(stack, attacker, target);
        // 返回父类逻辑（默认不消耗耐久）。如果你希望消耗耐久，可以在这里调用 stack.damageItem(1, attacker);
        return super.hitEntity(stack, target, attacker);
    }

    private void onAttackEntity(ItemStack stack, EntityLivingBase attacker, EntityLivingBase target) {
        if (!attacker.worldObj.isRemote) {
            // 给目标施加短暂的缓慢效果
            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 3));
            //对目标造成一点额外的魔法伤害
            target.attackEntityFrom(DamageSource.drown, 40.0F);
            //EntityLightningBolt bolt = new EntityLightningBolt(attacker.worldObj, target.posX, target.posY, target.posZ);
            //attacker.worldObj.spawnEntityInWorld(bolt);
            if(attacker.worldObj.isAirBlock((int)target.posX, (int)target.posY, (int)target.posZ)){
                attacker.worldObj.setBlock((int)target.posX, (int)target.posY, (int)target.posZ, net.minecraft.init.Blocks.water);
            }
            attacker.heal(40.0F);
            attacker.addPotionEffect(new PotionEffect(Potion.regeneration.id, 90, 5));
            attacker.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 75, 3));
            total++;
            //String dbgMsg = EnumChatFormatting.GREEN + "[DEBUG] " + EnumChatFormatting.RESET +
            //        "ThunderboltStickItem used on entity. Total uses: " + total;;
            //ServerBroadcastHelper.broadcastMessage(dbgMsg);
            if(cnt++/19>=1)
            {
                String tmp = "❤哎呀哥哥怎么搞出来这么多水呀❤(✿◡‿◡).";
                String broadcast1 = EnumChatFormatting.GREEN + "[SERVER BROADCAST] " + EnumChatFormatting.RESET + CustomStringGenerator.genFancyString(tmp);
                ServerBroadcastHelper.broadcastMessage(broadcast1);
                String broadcast2 = EnumChatFormatting.GREEN + "[SERVER BROADCAST] " + EnumChatFormatting.RED + "本服务器已喷水 " +EnumChatFormatting.BLUE+ total +EnumChatFormatting.RED + " 次了，继续加油."+EnumChatFormatting.RESET;
                ServerBroadcastHelper.broadcastMessage(broadcast2);
                cnt =0;
            }
            String attackerName = attacker.getCommandSenderName();
            int newStreak = killstreaks.containsKey(attackerName) ? killstreaks.get(attackerName) + 1 : 1;
            killstreaks.put(attackerName, newStreak);
            // 广播/里程碑示例
            if (newStreak % 5 == 0)  // 每 5 连杀广播一次
                ServerBroadcastHelper.broadcastMessage("§6[KillStreak] §e" + attackerName + " §a使用 "+CustomStringGenerator.genFancyString("❤湿漉漉骚货❤")+" §a完成了 §c" + newStreak + " §a次攻击!");
        }
    }
}
