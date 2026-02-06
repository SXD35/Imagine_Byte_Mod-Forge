package com.SXD.imagine_byte_mod_forge;

import com.SXD.imagine_byte_mod_forge.enchantment.KamikazeEnchantment;
import com.SXD.imagine_byte_mod_forge.enchantment.SelfDestructEnchantment;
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

    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MOD_ID);

    public static final RegistryObject<Enchantment> SELF_DESTRUCT_ENCHANTMENT =
            ENCHANTMENTS.register("self_destruct",
                    () -> new SelfDestructEnchantment(Enchantment.Rarity.RARE));

    public static final RegistryObject<Enchantment> KAMIKAZE_ENCHANTMENT =
            ENCHANTMENTS.register("kamikaze",
                    () -> new KamikazeEnchantment(Enchantment.Rarity.UNCOMMON));

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    @SuppressWarnings("removal")
    public Imagine_Byte_Mod_Forge() {
        final IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        final IEventBus forgeEventBus = MinecraftForge.EVENT_BUS;

        ENCHANTMENTS.register(modEventBus);
        forgeEventBus.register(this);

        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::commonSetup);

        LOGGER.info("Imagine Byte Mod v{} 初始化完成！", "1.2.0");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            int packetId = 0;
            CHANNEL.registerMessage(
                    packetId++,
                    SelfDestructPacket.class,
                    SelfDestructPacket::encode,
                    SelfDestructPacket::decode,
                    SelfDestructPacket::handle,
                    Optional.of(NetworkDirection.PLAY_TO_SERVER)
            );
            LOGGER.info("网络通道注册成功。");
        });
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            com.SXD.imagine_byte_mod_forge.client.ModKeyBinds.register();
            com.SXD.imagine_byte_mod_forge.client.KamikazeMusicManager.registerMusic();
            LOGGER.info("客户端设置完成。");
        });
    }
}