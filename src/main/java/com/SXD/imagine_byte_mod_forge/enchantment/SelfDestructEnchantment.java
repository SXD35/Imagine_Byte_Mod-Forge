package com.SXD.imagine_byte_mod_forge.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class SelfDestructEnchantment extends Enchantment {
    public SelfDestructEnchantment(Rarity rarity) {
        super(rarity, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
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
        return false; // 改为 false，不再是宝藏附魔
    }

    @Override
    public boolean isTradeable() {
        return true; // 可以通过村民交易获得
    }

    @Override
    public boolean isDiscoverable() {
        return true; // 可以在附魔台中发现
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        Item item = stack.getItem();
        return (item instanceof SwordItem || item instanceof AxeItem);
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
        // 兼容性：不能与其他同归于尽附魔叠加
        return super.checkCompatibility(other) && !(other instanceof SelfDestructEnchantment);
    }
}