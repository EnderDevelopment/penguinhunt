package com.enderdevelopment.plugin;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

/**
 * Builds the penguin look out of dyed leather armour instead of a player skull.
 * Black body, white belly, orange feet and beak.
 */
final class PenguinSkins {

    private PenguinSkins() {
    }

    static ItemStack penguinBody() {
        ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0x1B1B1B));
        item.setItemMeta(meta);
        return item;
    }

    static ItemStack penguinHead() {
        ItemStack item = new ItemStack(Material.LEATHER_HELMET);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0x1B1B1B));
        item.setItemMeta(meta);
        return item;
    }

    static ItemStack penguinBelly() {
        ItemStack item = new ItemStack(Material.LEATHER_LEGGINGS);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0xF2F2F2));
        item.setItemMeta(meta);
        return item;
    }

    static ItemStack penguinFeet() {
        ItemStack item = new ItemStack(Material.LEATHER_BOOTS);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0xE8901A));
        item.setItemMeta(meta);
        return item;
    }
}
