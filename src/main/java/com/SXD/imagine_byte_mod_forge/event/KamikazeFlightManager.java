package com.SXD.imagine_byte_mod_forge.event;

import com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge;
import com.SXD.imagine_byte_mod_forge.client.KamikazeMusicManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Imagine_Byte_Mod_Forge.MOD_ID)
public class KamikazeFlightManager {
    private static final UUID KAMIKAZE_HEALTH_MODIFIER_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    private static final Set<UUID> playerKamikazeState = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Float> playerOriginalMaxHealth = new ConcurrentHashMap<>();
    private static final Map<UUID, Float> playerOriginalHealth = new ConcurrentHashMap<>();
    private static final Set<UUID> explodingPlayers = ConcurrentHashMap.newKeySet();

    private static final Map<UUID, Integer> enchantmentCache = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> cacheTimestamp = new ConcurrentHashMap<>();
    private static final long CACHE_DURATION = 2000L;

    private static final Map<UUID, Integer> tickCounter = new ConcurrentHashMap<>();
    private static final int TICK_INTERVAL = 3;

    private static final Map<UUID, Map<Integer, ItemStack>> playerOriginalItems = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> currentFireworkSlot = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> lastSelectedSlot = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Player player = event.player;
        if (player.level().isClientSide()) return;

        ServerPlayer serverPlayer = (ServerPlayer) player;
        UUID playerId = player.getUUID();

        int counter = tickCounter.getOrDefault(playerId, 0);
        tickCounter.put(playerId, counter + 1);
        if (counter % TICK_INTERVAL != 0) {
            if (playerKamikazeState.contains(playerId)) {
                if (player.getFoodData().getFoodLevel() < 20) {
                    player.getFoodData().setFoodLevel(20);
                    player.getFoodData().setSaturation(5.0F);
                }
            }
            return;
        }

        int enchantLevel = getCachedEnchantmentLevel(player);

        boolean isFlying = player.isFallFlying();
        boolean hasKamikazeEnchantment = enchantLevel > 0;
        boolean isInWater = player.isInWater();

        int currentSlot = player.getInventory().selected;
        Integer lastSlot = lastSelectedSlot.get(playerId);

        if (playerKamikazeState.contains(playerId) && lastSlot != null && lastSlot != currentSlot) {
            handleSlotChange(serverPlayer, lastSlot, currentSlot);
        }

        lastSelectedSlot.put(playerId, currentSlot);

        if (hasKamikazeEnchantment && isFlying && !isInWater) {
            if (!playerKamikazeState.contains(playerId)) {
                enterKamikazeMode(serverPlayer, enchantLevel);
            } else {
                ensureFireworkInSlot(serverPlayer, currentSlot);
            }
        } else if (playerKamikazeState.contains(playerId)) {
            exitKamikazeMode(serverPlayer);
        }
    }

    private static int getCachedEnchantmentLevel(Player player) {
        UUID playerId = player.getUUID();
        long currentTime = System.currentTimeMillis();
        Long lastCacheTime = cacheTimestamp.get(playerId);

        if (lastCacheTime != null && (currentTime - lastCacheTime < CACHE_DURATION)) {
            return enchantmentCache.getOrDefault(playerId, 0);
        }

        ItemStack chestItem = player.getItemBySlot(EquipmentSlot.CHEST);
        int enchantLevel = 0;

        if (!chestItem.isEmpty() && chestItem.getItem() instanceof ElytraItem) {
            enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(
                    Imagine_Byte_Mod_Forge.KAMIKAZE_ENCHANTMENT.get(), chestItem);
        }

        enchantmentCache.put(playerId, enchantLevel);
        cacheTimestamp.put(playerId, currentTime);

        return enchantLevel;
    }

    private static void enterKamikazeMode(ServerPlayer player, int enchantLevel) {
        UUID playerId = player.getUUID();

        playerOriginalMaxHealth.put(playerId, player.getMaxHealth());
        playerOriginalHealth.put(playerId, player.getHealth());

        AttributeInstance maxHealthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.removeModifier(KAMIKAZE_HEALTH_MODIFIER_ID);
            AttributeModifier healthModifier = new AttributeModifier(
                    KAMIKAZE_HEALTH_MODIFIER_ID,
                    "kamikaze_health_limit",
                    2.0 - player.getMaxHealth(),
                    AttributeModifier.Operation.ADDITION
            );
            maxHealthAttr.addPermanentModifier(healthModifier);
        }

        player.setHealth(2.0F);

        int currentSlot = player.getInventory().selected;
        currentFireworkSlot.put(playerId, currentSlot);
        lastSelectedSlot.put(playerId, currentSlot);

        ItemStack currentItem = player.getInventory().getItem(currentSlot).copy();
        Map<Integer, ItemStack> slotMap = playerOriginalItems.computeIfAbsent(playerId, k -> new HashMap<>());

        if (!currentItem.isEmpty() && !currentItem.is(Items.FIREWORK_ROCKET)) {
            slotMap.put(currentSlot, currentItem);
        }

        player.getInventory().setItem(currentSlot, new ItemStack(Items.FIREWORK_ROCKET, 1));

        playerKamikazeState.add(playerId);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            KamikazeMusicManager.startMusic(playerId);
        });
    }

    private static void exitKamikazeMode(ServerPlayer player) {
        UUID playerId = player.getUUID();

        if (!playerKamikazeState.contains(playerId)) return;

        Float originalMaxHealth = playerOriginalMaxHealth.get(playerId);
        if (originalMaxHealth != null) {
            AttributeInstance maxHealthAttr = player.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealthAttr != null) {
                maxHealthAttr.removeModifier(KAMIKAZE_HEALTH_MODIFIER_ID);
                player.setHealth(Math.min(player.getHealth(), originalMaxHealth));
            }
        }

        Map<Integer, ItemStack> slotMap = playerOriginalItems.get(playerId);
        if (slotMap != null) {
            for (Map.Entry<Integer, ItemStack> entry : slotMap.entrySet()) {
                int slot = entry.getKey();
                ItemStack originalItem = entry.getValue();

                ItemStack currentItem = player.getInventory().getItem(slot);
                if (!currentItem.isEmpty() && currentItem.is(Items.FIREWORK_ROCKET)) {
                    player.getInventory().setItem(slot, originalItem.copy());
                }
            }
        }

        playerKamikazeState.remove(playerId);
        playerOriginalMaxHealth.remove(playerId);
        playerOriginalHealth.remove(playerId);
        currentFireworkSlot.remove(playerId);
        lastSelectedSlot.remove(playerId);
        playerOriginalItems.remove(playerId);
        tickCounter.remove(playerId);
        enchantmentCache.remove(playerId);
        cacheTimestamp.remove(playerId);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            KamikazeMusicManager.stopMusic(playerId);
        });
    }

    private static void handleSlotChange(ServerPlayer player, int fromSlot, int toSlot) {
        UUID playerId = player.getUUID();

        Map<Integer, ItemStack> slotMap = playerOriginalItems.get(playerId);
        if (slotMap != null) {
            ItemStack originalItem = slotMap.get(fromSlot);
            if (originalItem != null && !originalItem.isEmpty()) {
                ItemStack currentItem = player.getInventory().getItem(fromSlot);
                if (!currentItem.isEmpty() && currentItem.is(Items.FIREWORK_ROCKET)) {
                    player.getInventory().setItem(fromSlot, originalItem.copy());
                }
            } else {
                ItemStack currentItem = player.getInventory().getItem(fromSlot);
                if (!currentItem.isEmpty() && currentItem.is(Items.FIREWORK_ROCKET)) {
                    player.getInventory().setItem(fromSlot, ItemStack.EMPTY);
                }
            }
        } else {
            ItemStack currentItem = player.getInventory().getItem(fromSlot);
            if (!currentItem.isEmpty() && currentItem.is(Items.FIREWORK_ROCKET)) {
                player.getInventory().setItem(fromSlot, ItemStack.EMPTY);
            }
        }

        ItemStack newSlotItem = player.getInventory().getItem(toSlot).copy();
        if (!newSlotItem.isEmpty() && !newSlotItem.is(Items.FIREWORK_ROCKET)) {
            Map<Integer, ItemStack> slotMap2 = playerOriginalItems.computeIfAbsent(playerId, k -> new HashMap<>());
            slotMap2.put(toSlot, newSlotItem);
        }

        player.getInventory().setItem(toSlot, new ItemStack(Items.FIREWORK_ROCKET, 1));
        currentFireworkSlot.put(playerId, toSlot);
    }

    private static void ensureFireworkInSlot(ServerPlayer player, int slot) {
        UUID playerId = player.getUUID();
        ItemStack currentItem = player.getInventory().getItem(slot);

        boolean hasFirework = !currentItem.isEmpty() &&
                currentItem.is(Items.FIREWORK_ROCKET) &&
                currentItem.getCount() > 0;

        if (!hasFirework) {
            ItemStack originalItem = currentItem.copy();
            if (!originalItem.isEmpty() && !originalItem.is(Items.FIREWORK_ROCKET)) {
                Map<Integer, ItemStack> slotMap = playerOriginalItems.computeIfAbsent(playerId, k -> new HashMap<>());
                slotMap.put(slot, originalItem);
            }

            player.getInventory().setItem(slot, new ItemStack(Items.FIREWORK_ROCKET, 1));
            currentFireworkSlot.put(playerId, slot);
        }
    }

    @SubscribeEvent
    public static void onPlayerDamaged(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) return;

        ServerPlayer player = (ServerPlayer) event.getEntity();
        UUID playerId = player.getUUID();

        if (!playerKamikazeState.contains(playerId)) return;
        if (explodingPlayers.contains(playerId)) return;

        ItemStack chestItem = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chestItem.isEmpty() || !(chestItem.getItem() instanceof ElytraItem)) return;

        int enchantLevel = getCachedEnchantmentLevel(player);

        if (enchantLevel > 0) {
            event.setCanceled(true);
            triggerKamikazeExplosion(player, enchantLevel);
        }
    }

    @SubscribeEvent
    public static void onPlayerFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) return;

        ServerPlayer player = (ServerPlayer) event.getEntity();
        UUID playerId = player.getUUID();

        if (!playerKamikazeState.contains(playerId)) return;
        if (explodingPlayers.contains(playerId)) return;

        ItemStack chestItem = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chestItem.isEmpty() || !(chestItem.getItem() instanceof ElytraItem)) return;

        int enchantLevel = getCachedEnchantmentLevel(player);

        if (enchantLevel > 0 && event.getDistance() > 0.5f) {
            event.setCanceled(true);
            triggerKamikazeExplosion(player, enchantLevel);
        }
    }

    private static void triggerKamikazeExplosion(ServerPlayer player, int enchantLevel) {
        UUID playerId = player.getUUID();
        if (!explodingPlayers.add(playerId)) return;

        try {
            float explosionPower = 4.0f * enchantLevel;

            boolean explosionDestroyBlocks = player.level().getGameRules().getBoolean(
                    net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);

            Level.ExplosionInteraction explosionMode = explosionDestroyBlocks
                    ? Level.ExplosionInteraction.BLOCK
                    : Level.ExplosionInteraction.NONE;

            Explosion explosion = player.level().explode(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    explosionPower,
                    true,
                    explosionMode
            );

            knockbackNearbyEntities(player, explosionPower);

            player.hurt(player.damageSources().explosion(explosion), Float.MAX_VALUE);
            player.kill();

        } finally {
            explodingPlayers.remove(playerId);
        }
    }

    private static void knockbackNearbyEntities(LivingEntity source, float explosionPower) {
        float effectRadius = explosionPower * 2.0f;
        AABB area = new AABB(
                source.getX() - effectRadius, source.getY() - effectRadius, source.getZ() - effectRadius,
                source.getX() + effectRadius, source.getY() + effectRadius, source.getZ() + effectRadius
        );

        var entities = source.level().getEntitiesOfClass(
                LivingEntity.class,
                area,
                entity -> entity != source && entity.isAlive()
        );

        int maxEntities = 12;
        int count = 0;

        for (var entity : entities) {
            if (count >= maxEntities) break;

            double dx = entity.getX() - source.getX();
            double dy = entity.getY() - source.getY();
            double dz = entity.getZ() - source.getZ();
            double distanceSq = dx * dx + dy * dy + dz * dz;
            double radiusSq = effectRadius * effectRadius;

            if (distanceSq < radiusSq) {
                double distance = Math.sqrt(distanceSq);
                dx /= distance; dy /= distance; dz /= distance;

                double forceFactor = (1.0 - distance / effectRadius) * explosionPower * 0.25;
                entity.push(dx * forceFactor, dy * forceFactor + 0.3, dz * forceFactor);

                float damage = (float)((1.0 - distance / effectRadius) * explosionPower * 0.5);
                entity.hurt(entity.damageSources().explosion(null, source), damage);

                count++;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) event.getEntity();
            UUID playerId = player.getUUID();

            if (playerKamikazeState.contains(playerId)) {
                exitKamikazeMode(player);
            }
            explodingPlayers.remove(playerId);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        UUID playerId = player.getUUID();

        playerKamikazeState.remove(playerId);
        playerOriginalMaxHealth.remove(playerId);
        playerOriginalHealth.remove(playerId);
        currentFireworkSlot.remove(playerId);
        lastSelectedSlot.remove(playerId);
        playerOriginalItems.remove(playerId);
        tickCounter.remove(playerId);
        explodingPlayers.remove(playerId);
        enchantmentCache.remove(playerId);
        cacheTimestamp.remove(playerId);

        if (player instanceof ServerPlayer serverPlayer) {
            AttributeInstance maxHealthAttr = serverPlayer.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealthAttr != null) {
                maxHealthAttr.removeModifier(KAMIKAZE_HEALTH_MODIFIER_ID);
            }
        }

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            KamikazeMusicManager.stopMusic(playerId);
        });
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        UUID playerId = player.getUUID();

        playerKamikazeState.remove(playerId);
        playerOriginalMaxHealth.remove(playerId);
        playerOriginalHealth.remove(playerId);
        currentFireworkSlot.remove(playerId);
        lastSelectedSlot.remove(playerId);
        playerOriginalItems.remove(playerId);
        tickCounter.remove(playerId);
        explodingPlayers.remove(playerId);
        enchantmentCache.remove(playerId);
        cacheTimestamp.remove(playerId);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            KamikazeMusicManager.stopMusic(playerId);
        });
    }
}