package com.SXD.imagine_byte_mod_forge.network;

import com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge;
import com.SXD.imagine_byte_mod_forge.util.LanguageHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SelfDestructPacket {

    public SelfDestructPacket() {
        // 空构造器
    }

    public SelfDestructPacket(FriendlyByteBuf buf) {
        // 从缓冲区读取
    }

    public void encode(FriendlyByteBuf buf) {
        // 写入缓冲区（没有数据需要发送）
    }

    public static SelfDestructPacket decode(FriendlyByteBuf buf) {
        return new SelfDestructPacket(buf);
    }

    public static void handle(SelfDestructPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                // 检查主手物品是否有同归于尽附魔
                ItemStack mainHandItem = player.getMainHandItem();
                int enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(
                        Imagine_Byte_Mod_Forge.SELF_DESTRUCT_ENCHANTMENT.get(),
                        mainHandItem
                );

                if (enchantLevel > 0) {
                    // 计算耐久消耗：1级3点，2级4点，3级5点，4级6点，5级7点
                    int durabilityCost = enchantLevel + 2; // 1级->3，2级->4，...，5级->7

                    // 检查玩家是否为创造模式
                    boolean isCreativeMode = player.isCreative();

                    // 如果玩家不是创造模式，检查耐久度
                    boolean canProceed = false;
                    net.minecraft.network.chat.Component durabilityMessage;

                    if (isCreativeMode) {
                        // 创造模式，直接执行
                        canProceed = true;
                        durabilityMessage = LanguageHelper.getCreativeNoDurabilityMessage();
                    } else if (mainHandItem.isDamageableItem()) {
                        // 生存模式，检查耐久度
                        if (mainHandItem.getDamageValue() + durabilityCost <= mainHandItem.getMaxDamage()) {
                            canProceed = true;
                            durabilityMessage = LanguageHelper.getDurabilityConsumedMessage(durabilityCost);

                            // 消耗耐久度
                            mainHandItem.setDamageValue(mainHandItem.getDamageValue() + durabilityCost);

                            // 如果物品耐久度耗尽，则销毁
                            if (mainHandItem.getDamageValue() >= mainHandItem.getMaxDamage()) {
                                mainHandItem.shrink(1); // 减少物品数量
                                player.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND);

                                player.sendSystemMessage(
                                        LanguageHelper.getWeaponDestroyedMessage()
                                );
                            }
                        } else {
                            // 耐久度不足，无法发动
                            player.sendSystemMessage(
                                    LanguageHelper.getDurabilityInsufficientMessage(
                                            durabilityCost,
                                            mainHandItem.getMaxDamage() - mainHandItem.getDamageValue()
                                    )
                            );
                            return; // 直接返回，不执行后续代码
                        }
                    } else {
                        // 物品不可损坏，直接执行
                        canProceed = true;
                        durabilityMessage = LanguageHelper.getIndestructibleNoDurabilityMessage();
                    }

                    if (canProceed) {
                        // 计算半径：基础2格 + 每级1格
                        float radius = 2.0f + (enchantLevel - 1);

                        // 计算区域
                        AABB area = new AABB(
                                player.getX() - radius,
                                player.getY() - radius,
                                player.getZ() - radius,
                                player.getX() + radius,
                                player.getY() + radius,
                                player.getZ() + radius
                        );

                        // 找到区域内的所有实体
                        var entities = player.level().getEntitiesOfClass(
                                LivingEntity.class,
                                area,
                                entity -> entity != player // 排除玩家自己
                        );

                        // 杀死所有实体
                        int killedCount = 0;
                        for (var entity : entities) {
                            if (entity.isAlive()) {
                                entity.kill();
                                killedCount++;
                            }
                        }

                        // 发送消息给玩家
                        player.sendSystemMessage(
                                LanguageHelper.getSelfDestructSuccessMessage(killedCount, durabilityMessage)
                        );
                    }
                }
            }
        });
        context.setPacketHandled(true);
    }
}