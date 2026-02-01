package com.SXD.imagine_byte_mod_forge.client;

import com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge;
import com.SXD.imagine_byte_mod_forge.config.ModKeyBindings;
import com.SXD.imagine_byte_mod_forge.network.SelfDestructPacket;
import com.SXD.imagine_byte_mod_forge.util.LanguageHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Imagine_Byte_Mod_Forge.MOD_ID, value = Dist.CLIENT)
public class KeyInputHandler {

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.screen != null) {
            return;
        }

        if (ModKeyBindings.selfDestructKey.consumeClick()) {
            // 检查玩家是否手持带有同归于尽附魔的物品
            var mainHandItem = mc.player.getMainHandItem();
            int enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(
                    Imagine_Byte_Mod_Forge.SELF_DESTRUCT_ENCHANTMENT.get(),
                    mainHandItem
            );

            if (enchantLevel > 0) {
                // 计算耐久消耗
                int durabilityCost = enchantLevel + 2;
                int currentDamage = mainHandItem.getDamageValue();
                int maxDamage = mainHandItem.getMaxDamage();
                int remainingDurability = maxDamage - currentDamage;

                // 检查玩家是否为创造模式
                boolean isCreativeMode = mc.player.isCreative();

                // 客户端检查耐久度（仅生存模式检查，服务端会再次检查）
                if (isCreativeMode || !mainHandItem.isDamageableItem() ||
                        remainingDurability >= durabilityCost) {
                    // 发送网络包到服务端
                    Imagine_Byte_Mod_Forge.CHANNEL.sendToServer(new SelfDestructPacket());
                } else {
                    // 客户端提示耐久度不足
                    mc.player.sendSystemMessage(
                            LanguageHelper.getDurabilityInsufficientMessage(durabilityCost, remainingDurability)
                    );
                }
            } else {
                // 如果没有附魔，显示提示消息
                mc.player.sendSystemMessage(
                        LanguageHelper.getNeedEnchantmentMessage()
                );
            }
        }
    }
}