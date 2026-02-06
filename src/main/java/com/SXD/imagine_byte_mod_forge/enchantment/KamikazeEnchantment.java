package com.SXD.imagine_byte_mod_forge.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class KamikazeEnchantment extends Enchantment {

    public KamikazeEnchantment(Rarity rarity) {
        super(rarity, EnchantmentCategory.ARMOR_CHEST, new EquipmentSlot[]{EquipmentSlot.CHEST});
    }

    @Override
    public int getMinCost(int enchantmentLevel) {
        return 10 + (enchantmentLevel - 1) * 10;
    }

    @Override
    public int getMaxCost(int enchantmentLevel) {
        return this.getMinCost(enchantmentLevel) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public boolean isTreasureOnly() {
        return false; // 正常附魔，不是宝藏
    }

    @Override
    public boolean isTradeable() {
        return true; // 可以通过村民交易
    }

    @Override
    public boolean isDiscoverable() {
        return true; // 可以在附魔台发现
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem() instanceof ElytraItem;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return this.canEnchant(stack); // 可以在附魔台上附魔
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true; // 可以制作成附魔书
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 兼容性：不能与其他神风敢死队附魔叠加
        return super.checkCompatibility(other) && !(other instanceof KamikazeEnchantment);
    }
}