package com.SXD.imagine_byte_mod_forge.client;

import com.SXD.imagine_byte_mod_forge.Imagine_Byte_Mod_Forge;
import com.SXD.imagine_byte_mod_forge.network.SelfDestructPacket;
import com.SXD.imagine_byte_mod_forge.util.ModConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Imagine_Byte_Mod_Forge.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModKeyBinds {
    public static final String CATEGORY = "key.category." + Imagine_Byte_Mod_Forge.MOD_ID;
    public static final String SELF_DESTRUCT = "key." + Imagine_Byte_Mod_Forge.MOD_ID + ".self_destruct";

    public static KeyMapping selfDestructKey;

    public static void register() {
        selfDestructKey = new KeyMapping(SELF_DESTRUCT, GLFW.GLFW_KEY_M, CATEGORY);
    }

    @SubscribeEvent
    public static void onKeyRegister(RegisterKeyMappingsEvent event) {
        event.register(selfDestructKey);
    }

    @Mod.EventBusSubscriber(modid = Imagine_Byte_Mod_Forge.MOD_ID, value = Dist.CLIENT)
    public static class KeyInputHandler {
        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            if (net.minecraft.client.Minecraft.getInstance().player == null) return;
            if (net.minecraft.client.Minecraft.getInstance().screen != null) return;

            if (selfDestructKey.consumeClick()) {
                var player = net.minecraft.client.Minecraft.getInstance().player;
                var mainHandItem = player.getMainHandItem();
                int enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(
                        Imagine_Byte_Mod_Forge.SELF_DESTRUCT_ENCHANTMENT.get(),
                        mainHandItem
                );

                if (enchantLevel > 0) {
                    Imagine_Byte_Mod_Forge.CHANNEL.sendToServer(new SelfDestructPacket());
                } else {
                    player.sendSystemMessage(ModConstants.getTranslated(ModConstants.MSG_NEED_ENCHANTMENT));
                }
            }
        }
    }
}