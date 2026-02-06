package com.SXD.imagine_byte_mod_forge.network;

import com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge;
import com.SXD.imagine_byte_mod_forge.util.ModConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SelfDestructPacket {
    public SelfDestructPacket() {}

    public SelfDestructPacket(FriendlyByteBuf buf) {}

    public void encode(FriendlyByteBuf buf) {}

    public static SelfDestructPacket decode(FriendlyByteBuf buf) {
        return new SelfDestructPacket();
    }

    public static void handle(SelfDestructPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            ItemStack mainHandItem = player.getMainHandItem();
            int enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(
                    Imagine_Byte_Mod_Forge.SELF_DESTRUCT_ENCHANTMENT.get(),
                    mainHandItem
            );

            if (enchantLevel <= 0) return;

            int durabilityCost = enchantLevel + 2;
            boolean canProceed = false;

            if (player.isCreative()) {
                canProceed = true;
                player.sendSystemMessage(ModConstants.getTranslated(ModConstants.MSG_CREATIVE_NO_DURABILITY));
            } else if (mainHandItem.isDamageableItem()) {
                int currentDamage = mainHandItem.getDamageValue();
                int maxDamage = mainHandItem.getMaxDamage();

                if (currentDamage + durabilityCost <= maxDamage) {
                    canProceed = true;
                    mainHandItem.setDamageValue(currentDamage + durabilityCost);
                    player.sendSystemMessage(ModConstants.getTranslated(ModConstants.MSG_DURABILITY_CONSUMED, durabilityCost));

                    if (mainHandItem.getDamageValue() >= maxDamage) {
                        mainHandItem.shrink(1);
                        player.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                        player.sendSystemMessage(ModConstants.getTranslated(ModConstants.MSG_WEAPON_DESTROYED));
                    }
                } else {
                    player.sendSystemMessage(ModConstants.getTranslated(
                            ModConstants.MSG_DURABILITY_INSUFFICIENT,
                            durabilityCost, maxDamage - currentDamage
                    ));
                    return;
                }
            } else {
                canProceed = true;
                player.sendSystemMessage(ModConstants.getTranslated(ModConstants.MSG_INDESTRUCTIBLE_NO_DURABILITY));
            }

            if (canProceed) {
                float radius = 2.0f + (enchantLevel - 1);
                AABB area = new AABB(
                        player.getX() - radius, player.getY() - radius, player.getZ() - radius,
                        player.getX() + radius, player.getY() + radius, player.getZ() + radius
                );

                var entities = player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        area,
                        entity -> entity != player
                );

                int killedCount = 0;
                for (var entity : entities) {
                    if (entity.isAlive()) {
                        entity.hurt(player.damageSources().playerAttack(player), Float.MAX_VALUE);
                        killedCount++;
                    }
                }

                player.sendSystemMessage(ModConstants.getTranslated(
                        ModConstants.MSG_SELF_DESTRUCT_SUCCESS, killedCount, ""
                ));
            }
        });
        context.setPacketHandled(true);
    }
}