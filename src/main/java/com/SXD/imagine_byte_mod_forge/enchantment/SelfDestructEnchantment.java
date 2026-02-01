package com.SXD.imagine_byte_mod_forge.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class SelfDestructEnchantment extends Enchantment {

    public SelfDestructEnchantment(Rarity rarity) {
        super(rarity, EnchantmentCategory.WEAPON,
                new EquipmentSlot[] {EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinCost(int enchantmentLevel) {
        return 15 + (enchantmentLevel - 1) * 9;
    }

    @Override
    public int getMaxCost(int enchantmentLevel) {
        return super.getMinCost(enchantmentLevel) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    @Override
    public boolean isTradeable() {
        return true;
    }

    @Override
    public boolean isDiscoverable() {
        return false;
    }

    @Override
    public boolean canEnchant(net.minecraft.world.item.ItemStack stack) {
        // 允许附魔在任何武器上，包括不可损坏的物品
        return stack.canApplyAtEnchantingTable(this);
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 与其他附魔兼容，但不能与其他"同归于尽"附魔叠加
        return super.checkCompatibility(other) && other != this;
    }
}