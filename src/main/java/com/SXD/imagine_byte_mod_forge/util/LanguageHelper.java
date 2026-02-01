package com.SXD.imagine_byte_mod_forge.util;

import net.minecraft.network.chat.Component;

/**
 * 语言工具类，用于处理多语言本地化消息
 */
public class LanguageHelper {

    // 消息键常量
    public static final String MSG_WEAPON_DESTROYED = "message.imagine_byte_mod_forge.weapon_destroyed";
    public static final String MSG_DURABILITY_INSUFFICIENT = "message.imagine_byte_mod_forge.durability_insufficient";
    public static final String MSG_SELF_DESTRUCT_SUCCESS = "message.imagine_byte_mod_forge.self_destruct_success";
    public static final String MSG_CREATIVE_NO_DURABILITY = "message.imagine_byte_mod_forge.creative_no_durability";
    public static final String MSG_INDESTRUCTIBLE_NO_DURABILITY = "message.imagine_byte_mod_forge.indestructible_no_durability";
    public static final String MSG_DURABILITY_CONSUMED = "message.imagine_byte_mod_forge.durability_consumed";
    public static final String MSG_NEED_ENCHANTMENT = "message.imagine_byte_mod_forge.need_enchantment";

    /**
     * 获取本地化的消息组件
     * @param key 消息键
     * @param args 参数
     * @return 本地化的消息组件
     */
    public static Component getTranslatedMessage(String key, Object... args) {
        return Component.translatable(key, args);
    }

    /**
     * 获取同归于尽成功消息
     * @param killedCount 消灭的实体数量
     * @param durabilityMessage 耐久度消耗消息
     * @return 本地化的成功消息
     */
    public static Component getSelfDestructSuccessMessage(int killedCount, Component durabilityMessage) {
        return getTranslatedMessage(MSG_SELF_DESTRUCT_SUCCESS, killedCount, durabilityMessage.getString());
    }

    /**
     * 获取同归于尽成功消息（使用字符串参数）
     * @param killedCount 消灭的实体数量
     * @param durabilityMessage 耐久度消耗消息字符串
     * @return 本地化的成功消息
     */
    public static Component getSelfDestructSuccessMessage(int killedCount, String durabilityMessage) {
        return getTranslatedMessage(MSG_SELF_DESTRUCT_SUCCESS, killedCount, durabilityMessage);
    }

    /**
     * 获取耐久度不足消息
     * @param required 需要的耐久度
     * @param remaining 剩余的耐久度
     * @return 本地化的耐久度不足消息
     */
    public static Component getDurabilityInsufficientMessage(int required, int remaining) {
        return getTranslatedMessage(MSG_DURABILITY_INSUFFICIENT, required, remaining);
    }

    /**
     * 获取耐久度消耗消息
     * @param amount 消耗的耐久度数量
     * @return 本地化的耐久度消耗消息
     */
    public static Component getDurabilityConsumedMessage(int amount) {
        return getTranslatedMessage(MSG_DURABILITY_CONSUMED, amount);
    }

    /**
     * 获取创造模式无消耗消息
     * @return 本地化的创造模式无消耗消息
     */
    public static Component getCreativeNoDurabilityMessage() {
        return getTranslatedMessage(MSG_CREATIVE_NO_DURABILITY);
    }

    /**
     * 获取不可损坏物品无消耗消息
     * @return 本地化的不可损坏物品无消耗消息
     */
    public static Component getIndestructibleNoDurabilityMessage() {
        return getTranslatedMessage(MSG_INDESTRUCTIBLE_NO_DURABILITY);
    }

    /**
     * 获取武器被摧毁消息
     * @return 本地化的武器被摧毁消息
     */
    public static Component getWeaponDestroyedMessage() {
        return getTranslatedMessage(MSG_WEAPON_DESTROYED);
    }

    /**
     * 获取需要附魔消息
     * @return 本地化的需要附魔消息
     */
    public static Component getNeedEnchantmentMessage() {
        return getTranslatedMessage(MSG_NEED_ENCHANTMENT);
    }
}