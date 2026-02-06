package com.SXD.imagine_byte_mod_forge.client;

import com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Imagine_Byte_Mod_Forge.MOD_ID, value = Dist.CLIENT)
public class MusicSwitchManager {
    private static final ResourceLocation KAMIKAZE_MUSIC =
            ResourceLocation.fromNamespaceAndPath(Imagine_Byte_Mod_Forge.MOD_ID, "kamikaze_music");

    private static final Map<UUID, SoundInstance> activeKamikazeMusic = new HashMap<>();
    private static SoundEvent kamikazeSoundEvent = null;

    private static MusicManager musicManager = null;
    private static boolean isOriginalMusicPaused = false;
    private static long originalNextSongDelay = 0;

    private static int tickCounter = 0;
    private static final int CHECK_INTERVAL = 30;

    private static Field nextSongDelayField = null;
    private static boolean reflectionInitialized = false;

    public static void initialize() {
        try {
            musicManager = Minecraft.getInstance().getMusicManager();

            try {
                nextSongDelayField = MusicManager.class.getDeclaredField("nextSongDelay");
                nextSongDelayField.setAccessible(true);
                reflectionInitialized = true;
            } catch (Exception e) {
                reflectionInitialized = false;
            }

        } catch (Exception e) {
        }
    }

    public static void startKamikazeMusic(UUID playerId) {
        if (activeKamikazeMusic.containsKey(playerId)) {
            return;
        }

        pauseOriginalMusic();

        if (kamikazeSoundEvent == null) {
            kamikazeSoundEvent = SoundEvent.createVariableRangeEvent(KAMIKAZE_MUSIC);
        }

        SimpleSoundInstance sound = SimpleSoundInstance.forMusic(kamikazeSoundEvent);
        Minecraft.getInstance().getSoundManager().play(sound);
        activeKamikazeMusic.put(playerId, sound);
    }

    public static void stopKamikazeMusic(UUID playerId) {
        SoundInstance sound = activeKamikazeMusic.get(playerId);
        if (sound != null) {
            Minecraft.getInstance().getSoundManager().stop(sound);
            activeKamikazeMusic.remove(playerId);
        }

        if (activeKamikazeMusic.isEmpty()) {
            resumeOriginalMusic();
        }
    }

    private static void pauseOriginalMusic() {
        if (musicManager == null) return;

        try {
            if (reflectionInitialized && nextSongDelayField != null) {
                originalNextSongDelay = nextSongDelayField.getLong(musicManager);
                nextSongDelayField.setLong(musicManager, 999999);
            }

            Minecraft.getInstance().getSoundManager().stop(null, SoundSource.MUSIC);
            isOriginalMusicPaused = true;

        } catch (Exception e) {
            try {
                Minecraft.getInstance().getMusicManager().stopPlaying();
            } catch (Exception ex) {
                Minecraft.getInstance().getSoundManager().stop();
            }
        }
    }

    private static void resumeOriginalMusic() {
        if (musicManager == null || !isOriginalMusicPaused) return;

        try {
            if (reflectionInitialized && nextSongDelayField != null) {
                nextSongDelayField.setLong(musicManager, originalNextSongDelay);
            }

            isOriginalMusicPaused = false;

        } catch (Exception e) {
            try {
                if (reflectionInitialized && nextSongDelayField != null) {
                    nextSongDelayField.setLong(musicManager, 0);
                }
            } catch (Exception ex) {
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        tickCounter++;
        if (tickCounter < CHECK_INTERVAL) return;
        tickCounter = 0;

        for (Map.Entry<UUID, SoundInstance> entry : activeKamikazeMusic.entrySet().toArray(new Map.Entry[0])) {
            UUID playerId = entry.getKey();
            SoundInstance sound = entry.getValue();

            if (!Minecraft.getInstance().getSoundManager().isActive(sound)) {
                restartKamikazeMusic(playerId);
            }
        }
    }

    private static void restartKamikazeMusic(UUID playerId) {
        SoundInstance oldSound = activeKamikazeMusic.get(playerId);
        if (oldSound != null) {
            Minecraft.getInstance().getSoundManager().stop(oldSound);
        }

        if (!isOriginalMusicPaused) {
            pauseOriginalMusic();
        }

        if (kamikazeSoundEvent == null) {
            kamikazeSoundEvent = SoundEvent.createVariableRangeEvent(KAMIKAZE_MUSIC);
        }

        SimpleSoundInstance newSound = SimpleSoundInstance.forMusic(kamikazeSoundEvent);
        Minecraft.getInstance().getSoundManager().play(newSound);
        activeKamikazeMusic.put(playerId, newSound);
    }

    public static void stopAllMusic() {
        for (SoundInstance sound : activeKamikazeMusic.values()) {
            Minecraft.getInstance().getSoundManager().stop(sound);
        }
        activeKamikazeMusic.clear();

        resumeOriginalMusic();
    }

    public static void cleanupPlayer(UUID playerId) {
        stopKamikazeMusic(playerId);
    }
}