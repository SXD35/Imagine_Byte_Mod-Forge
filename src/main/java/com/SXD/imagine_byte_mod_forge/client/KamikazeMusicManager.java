package com.SXD.imagine_byte_mod_forge.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge.MOD_ID, value = Dist.CLIENT)
public class KamikazeMusicManager {

    public static void registerMusic() {
        MusicSwitchManager.initialize();
    }

    public static void startMusic(UUID playerId) {
        MusicSwitchManager.startKamikazeMusic(playerId);
    }

    public static void stopMusic(UUID playerId) {
        MusicSwitchManager.stopKamikazeMusic(playerId);
    }

    public static void stopAllMusic() {
        MusicSwitchManager.stopAllMusic();
    }
}