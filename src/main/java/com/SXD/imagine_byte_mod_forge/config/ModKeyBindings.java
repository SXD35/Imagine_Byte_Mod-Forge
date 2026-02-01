package com.SXD.imagine_byte_mod_forge.config;

import com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge;
import com.SXD.imagine_byte_mod_forge.client.KeyInputHandler;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Imagine_Byte_Mod_Forge.MOD_ID, value = Dist.CLIENT)
public class ModKeyBindings {

    public static final String KEY_CATEGORY = "key.category." + Imagine_Byte_Mod_Forge.MOD_ID;
    public static final String KEY_SELF_DESTRUCT = "key." + Imagine_Byte_Mod_Forge.MOD_ID + ".self_destruct";

    public static KeyMapping selfDestructKey;

    public static void register() {
        selfDestructKey = new KeyMapping(
                KEY_SELF_DESTRUCT,
                GLFW.GLFW_KEY_M,
                KEY_CATEGORY
        );
    }

    @SubscribeEvent
    public static void onKeyRegister(RegisterKeyMappingsEvent event) {
        event.register(selfDestructKey);
    }
}