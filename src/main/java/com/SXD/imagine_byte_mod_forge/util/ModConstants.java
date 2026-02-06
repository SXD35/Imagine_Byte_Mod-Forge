package com.SXD.imagine_byte_mod_forge.util;

import net.minecraft.network.chat.Component;

public class ModConstants {
    public static final String MOD_ID = "imagine_byte_mod_forge";

    // 同归于尽消息键
    public static final String MSG_WEAPON_DESTROYED = "message." + MOD_ID + ".weapon_destroyed";
    public static final String MSG_DURABILITY_INSUFFICIENT = "message." + MOD_ID + ".durability_insufficient";
    public static final String MSG_SELF_DESTRUCT_SUCCESS = "message." + MOD_ID + ".self_destruct_success";
    public static final String MSG_CREATIVE_NO_DURABILITY = "message." + MOD_ID + ".creative_no_durability";
    public static final String MSG_INDESTRUCTIBLE_NO_DURABILITY = "message." + MOD_ID + ".indestructible_no_durability";
    public static final String MSG_DURABILITY_CONSUMED = "message." + MOD_ID + ".durability_consumed";
    public static final String MSG_NEED_ENCHANTMENT = "message." + MOD_ID + ".need_enchantment";

    // 神风敢死队消息键
    public static final String MSG_KAMIKAZE_ACTIVATED = "message." + MOD_ID + ".kamikaze_activated";
    public static final String MSG_KAMIKAZE_DEACTIVATED = "message." + MOD_ID + ".kamikaze_deactivated";

    public static Component getTranslated(String key, Object... args) {
        return Component.translatable(key, args);
    }
}