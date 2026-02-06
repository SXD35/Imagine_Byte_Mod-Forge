package com.SXD.imagine_byte_mod_forge;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Imagine_Byte_Mod_Forge.MOD_ID)
public class Config {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // 可配置参数示例
    public static final ForgeConfigSpec.ConfigValue<Integer> SELF_DESTRUCT_RADIUS;
    public static final ForgeConfigSpec.ConfigValue<Double> KAMIKAZE_EXPLOSION_MULTIPLIER;

    static {
        BUILDER.push("Imagine Byte Mod 配置");

        BUILDER.push("同归于尽附魔");
        SELF_DESTRUCT_RADIUS = BUILDER
                .comment("同归于尽的爆炸半径 (默认: 3)")
                .defineInRange("selfDestructRadius", 3, 1, 10);
        BUILDER.pop();

        BUILDER.push("神风敢死队附魔");
        KAMIKAZE_EXPLOSION_MULTIPLIER = BUILDER
                .comment("爆炸威力乘数 (默认: 1.0)")
                .defineInRange("kamikazeExplosionMultiplier", 1.0, 0.1, 5.0);
        BUILDER.pop();

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}