package com.memeasaur.potpissersdefault.Util.Cubecore.Methods;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Lore.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.KEY_OPPLE_TOTEM;

public class ItemUtils {
    public static ItemStack getRevertedOpple() {
        ItemStack revertedOpple = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE);
        ItemMeta im = revertedOpple.getItemMeta(); // can't stack with these :(, which is fine if vanilla totems stack
        im.lore(List.of(Component.text(revertedOppleLore.get(new Random().nextInt(revertedOppleLore.size())))));
        im.displayName(Component.text("Reverted Enchanted Golden Apple").decoration(TextDecoration.ITALIC, false));
        im.getPersistentDataContainer().set(KEY_OPPLE_TOTEM, PersistentDataType.BOOLEAN, Boolean.TRUE);
        revertedOpple.setItemMeta(im);
        return revertedOpple;
    }
    public static ItemStack getOppleTotem() {
        ItemStack oppleTotem = new ItemStack(Material.TOTEM_OF_UNDYING);
        oppleTotem.addUnsafeEnchantment(Enchantment.UNBREAKING, 1);
        ItemMeta im = oppleTotem.getItemMeta();
        im.lore(List.of(Component.text(oppleTotemLore.get(new Random().nextInt(oppleTotemLore.size())))));
        im.displayName(Component.text("Enchanted Totem of Undying").decoration(TextDecoration.ITALIC, false));
        im.getPersistentDataContainer().set(KEY_OPPLE_TOTEM, PersistentDataType.BOOLEAN, Boolean.TRUE);
        im.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        oppleTotem.setItemMeta(im);
        return oppleTotem;
    }
    public static ItemStack getAntidoteHoney() {
        ItemStack antidote = new ItemStack(Material.HONEY_BOTTLE);
        antidote.addUnsafeEnchantment(Enchantment.UNBREAKING, 1);
        ItemMeta im = antidote.getItemMeta();
        im.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        //im.lore(List.of(Component.text("Antidote")));
        im.displayName(Component.text("Honey Antidote"));
        im.getPersistentDataContainer().set(KEY_ANTIDOTE, PersistentDataType.BOOLEAN, Boolean.TRUE);
        antidote.setItemMeta(im);
        return antidote;
    }
    public static ItemStack getAntidoteMilk() {
        ItemStack antidoteMilk = new ItemStack(Material.MILK_BUCKET);
        antidoteMilk.addUnsafeEnchantment(Enchantment.UNBREAKING, 1);
        ItemMeta im = antidoteMilk.getItemMeta();
        im.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        im.lore(List.of(Component.text(antidoteMilkLore.get(new Random().nextInt(antidoteMilkLore.size())))));
        im.displayName(Component.text("Milk Antidote"));
        im.getPersistentDataContainer().set(KEY_ANTIDOTE, PersistentDataType.BOOLEAN, Boolean.TRUE);
        antidoteMilk.setItemMeta(im);
        return antidoteMilk;
    }
//    public static ItemStack doTeammateStick() {
//        ItemStack teammateStick = new ItemStack(Material.STICK);
//        teammateStick.addUnsafeEnchantment(Enchantment.POWER, 1);
//        ItemMeta im = teammateStick.getItemMeta();
//        im.addItemFlags(ItemFlag.HIDE_ENCHANTS);
//        im.displayName(Component.text("Teammate Stick"));
//        im.getPersistentDataContainer().set(teammateStickKey, PersistentDataType.BOOLEAN, Boolean.TRUE);
//        teammateStick.setItemMeta(im);
//        return teammateStick;
//    }
    public static ItemStack getEventItem(String name, Material material, Map<Enchantment, Integer> enchantments, int damage, boolean isRepairable) {
        ItemStack itemStack = new ItemStack(material);
        itemStack.addUnsafeEnchantments(enchantments);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setRarity(ItemRarity.EPIC);
        itemMeta.displayName(Component.text(name).decoration(TextDecoration.ITALIC, false));
        if (!isRepairable)
            ((Repairable)itemMeta).setRepairCost(999999999);
        ((Damageable)itemMeta).setDamage(damage);
        itemMeta.getPersistentDataContainer().set(KEY_EVENT_ITEM, PersistentDataType.BOOLEAN, Boolean.TRUE);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    public static ItemStack getCrowbarItem(int damage) {
        ItemStack crowbar = new ItemStack(Material.GOLDEN_PICKAXE);
        ItemMeta itemMeta = crowbar.getItemMeta();
        itemMeta.getPersistentDataContainer().set(KEY_CROWBAR_ITEM, PersistentDataType.BOOLEAN, Boolean.TRUE);
        itemMeta.setRarity(ItemRarity.EPIC);
        ((Repairable) itemMeta).setRepairCost(999999999);
        itemMeta.setEnchantmentGlintOverride(true);
        itemMeta.displayName(Component.text("Crowbar").decoration(TextDecoration.ITALIC, false));
        itemMeta.lore(List.of(
                Component.text("(overworld) spawner: 12 durability"),
                Component.text("end portal frame: 1 durability")
        ));
        ((Damageable)itemMeta).setMaxDamage(12);
        ((Damageable)itemMeta).setDamage(damage);
        crowbar.setItemMeta(itemMeta);
        return crowbar;
    }
    public static ItemStack getNetheriteRepairIngot() {
        ItemStack ingot = new ItemStack(Material.NETHER_BRICK);
        ItemMeta itemMeta = ingot.getItemMeta();
        itemMeta.getPersistentDataContainer().set(KEY_NETHERITE_REPAIR_INGOT, PersistentDataType.BOOLEAN, Boolean.TRUE);
        itemMeta.setEnchantmentGlintOverride(true);
        itemMeta.displayName(Component.text("Netherite Repair Brick").decoration(TextDecoration.ITALIC, false));

        ingot.setItemMeta(itemMeta);
        return ingot;
    }
    public static ItemStack getStarterCowEgg() {
        ItemStack ingot = new ItemStack(Material.COW_SPAWN_EGG);
        ItemMeta itemMeta = ingot.getItemMeta();
        itemMeta.getPersistentDataContainer().set(KEY_STARTER_COW_EGG, PersistentDataType.BOOLEAN, Boolean.TRUE);
        itemMeta.displayName(Component.text("Starter Cow Spawn Egg").decoration(TextDecoration.ITALIC, false));

        ingot.setItemMeta(itemMeta);
        return ingot;
    }
}
