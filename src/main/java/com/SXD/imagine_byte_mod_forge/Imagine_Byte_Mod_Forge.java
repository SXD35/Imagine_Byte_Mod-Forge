package com.SXD.imagine_byte_mod_forge;

import com.SXD.imagine_byte_mod_forge.enchantment.SelfDestructEnchantment;
import com.SXD.imagine_byte_mod_forge.config.ModKeyBindings;
import com.SXD.imagine_byte_mod_forge.network.SelfDestructPacket;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

@Mod(Imagine_Byte_Mod_Forge.MOD_ID)
public class Imagine_Byte_Mod_Forge {
    public static final String MOD_ID = "imagine_byte_mod_forge";
    public static final Logger LOGGER = LogManager.getLogger();

    // 注册附魔
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MOD_ID);

    public static final RegistryObject<Enchantment> SELF_DESTRUCT_ENCHANTMENT =
            ENCHANTMENTS.register("self_destruct",
                    () -> new SelfDestructEnchantment(Enchantment.Rarity.RARE));

    // 网络通信通道
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Imagine_Byte_Mod_Forge.rl("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static net.minecraft.resources.ResourceLocation rl(String path) {
        return new net.minecraft.resources.ResourceLocation(MOD_ID, path);
    }

    public Imagine_Byte_Mod_Forge() {
        final IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        final IEventBus forgeEventBus = MinecraftForge.EVENT_BUS;

        // 注册附魔
        ENCHANTMENTS.register(modEventBus);

        // 注册事件监听器
        forgeEventBus.register(this);

        // 注册客户端事件
        modEventBus.addListener(this::clientSetup);

        // 注册通用设置事件
        modEventBus.addListener(this::commonSetup);

        LOGGER.info("{} mod construction is starting!", MOD_ID);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // 注册网络包
            int packetId = 0;
            CHANNEL.registerMessage(
                    packetId++,
                    SelfDestructPacket.class,
                    SelfDestructPacket::encode,
                    SelfDestructPacket::decode,
                    SelfDestructPacket::handle,
                    Optional.of(NetworkDirection.PLAY_TO_SERVER)
            );

            LOGGER.info("Common setup completed for {}", MOD_ID);
        });
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ModKeyBindings.register();
            LOGGER.info("Client setup completed for {}", MOD_ID);
        });
    }
}