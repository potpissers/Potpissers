package com.memeasaur.potpissersdefault.Util.Cubecore.Methods;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_NETHERITE_REPAIR_INGOT;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.ItemUtils.*;
import static com.memeasaur.potpissersdefault.Util.Item.Constants.KEY_GRAPPLE;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.getGrapple;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.KEY_OPPLE_TOTEM;


public class RecipeUtils {
    public static void doCubecoreRecipes() {
        doGrappleRecipe();
        doGrappleRecipe1();
        doOppleRecipe();
        doTotemRecipe();
        doRevertedOppleRecipe();
        doOppleTotemRecipe();
        doElytraRecipe();
        doTridentRecipe();
        doAntidoteHoneyRecipe();
        doAntidoteHoneyRecipe1();
        doAntidoteHoneyRecipe2();
        doAntidoteMilkRecipe();
        doAntidoteMilkRecipe1();
        doAntidoteMilkRecipe2();
        doEmeraldRecipe();
        doEmeraldRecipeBlock();
        doEmeraldRecipe1();
        doEmeraldRecipe1Block();
        doCharcoalBlockRecipe();
        doTemplateRecipe();
        doHeartOfTheSeaRecipe();
        doNetheriteRepairBrickRecipe();
        doHeavyCoreRecipe();
    }
    static void doGrappleRecipe() {
        ShapelessRecipe grappleRecipe = new ShapelessRecipe(KEY_GRAPPLE, getGrapple(0));
        grappleRecipe.addIngredient(Material.FISHING_ROD);
        grappleRecipe.addIngredient(4, Material.IRON_BLOCK);
        grappleRecipe.addIngredient(4, Material.COPPER_BLOCK);
        Bukkit.addRecipe(grappleRecipe);
    }
    static void doGrappleRecipe1() {
        ShapelessRecipe grappleRecipe1 = new ShapelessRecipe(new NamespacedKey("grapplerecipe1", "grapplerecipe1"), getGrapple(0));
        grappleRecipe1.addIngredient(8, Material.IRON_BLOCK);
        grappleRecipe1.addIngredient(1, Material.FISHING_ROD);
        Bukkit.addRecipe(grappleRecipe1);
    }
    static void doOppleRecipe() {
        ShapelessRecipe oppleRecipe = new ShapelessRecipe(new NamespacedKey("opple", "opple"), new ItemStack(Material.ENCHANTED_GOLDEN_APPLE));
        oppleRecipe.addIngredient(8, Material.GOLD_BLOCK);
        oppleRecipe.addIngredient(1, Material.APPLE);
        Bukkit.addRecipe(oppleRecipe);
    }
    static void doTotemRecipe() {
        ShapelessRecipe totemRecipe = new ShapelessRecipe(new NamespacedKey("totem", "totem"), new ItemStack(Material.TOTEM_OF_UNDYING));
        totemRecipe.addIngredient(3, Material.EMERALD_BLOCK);
        totemRecipe.addIngredient(4, Material.GOLD_INGOT);
        Bukkit.addRecipe(totemRecipe);
    }
    static void doRevertedOppleRecipe() {
        ShapelessRecipe revertedOppleRecipe = new ShapelessRecipe(KEY_OPPLE_TOTEM, getRevertedOpple());
        revertedOppleRecipe.addIngredient(8, Material.EMERALD_BLOCK);
        revertedOppleRecipe.addIngredient(1, Material.ENCHANTED_GOLDEN_APPLE);
        Bukkit.addRecipe(revertedOppleRecipe);
    }
    static void doOppleTotemRecipe() {
        ShapelessRecipe oppleTotemRecipe = new ShapelessRecipe(new NamespacedKey("oppletotem1", "oppletotem1"), getOppleTotem());
        oppleTotemRecipe.addIngredient(8, Material.GOLD_BLOCK);
        oppleTotemRecipe.addIngredient(1, Material.TOTEM_OF_UNDYING);
        Bukkit.addRecipe(oppleTotemRecipe);
    }
    static void doElytraRecipe() {
        ShapelessRecipe elytraRecipe = new ShapelessRecipe(new NamespacedKey("elytra", "elytra"), new ItemStack(Material.ELYTRA));
        elytraRecipe.addIngredient(4, Material.DIAMOND_BLOCK);
        elytraRecipe.addIngredient(4, Material.PHANTOM_MEMBRANE);
        elytraRecipe.addIngredient(Material.POPPED_CHORUS_FRUIT);
        Bukkit.addRecipe(elytraRecipe);
    }
    static void doTridentRecipe() {
        ShapelessRecipe tridentRecipe = new ShapelessRecipe(new NamespacedKey("trident", "trident"), new ItemStack(Material.TRIDENT));
        tridentRecipe.addIngredient(4, Material.DIAMOND_BLOCK);
        tridentRecipe.addIngredient(2, Material.PRISMARINE_SHARD);
        tridentRecipe.addIngredient(Material.PRISMARINE_CRYSTALS);
        tridentRecipe.addIngredient(Material.NAUTILUS_SHELL);
        tridentRecipe.addIngredient(Material.INK_SAC);
        Bukkit.addRecipe(tridentRecipe);
    }
    static void doAntidoteHoneyRecipe() {
        ShapelessRecipe antidoteHoney = new ShapelessRecipe(new NamespacedKey("antidotehoneyrecipe0", "antidotehoneyrecipe0"), getAntidoteHoney());
        antidoteHoney.addIngredient(Material.HONEY_BOTTLE);
        antidoteHoney.addIngredient(4, Material.COAL);
        antidoteHoney.addIngredient(4, Material.LAPIS_ORE);
        Bukkit.addRecipe(antidoteHoney);
    }
    static void doAntidoteHoneyRecipe1() {
        ShapelessRecipe antidoteHoney = new ShapelessRecipe(new NamespacedKey("antidotehoneyrecipe1", "antidotehoneyrecipe1"), getAntidoteHoney());
        antidoteHoney.addIngredient(8, Material.LAPIS_LAZULI);
        antidoteHoney.addIngredient(1, Material.HONEY_BOTTLE);
        Bukkit.addRecipe(antidoteHoney);
    }
    static void doAntidoteHoneyRecipe2() {
        ShapelessRecipe antidoteHoney = new ShapelessRecipe(new NamespacedKey("antidotehoneyrecipe2", "antidotehoneyrecipe2"), getAntidoteHoney());
        antidoteHoney.addIngredient(8, Material.COAL);
        antidoteHoney.addIngredient(1, Material.HONEY_BOTTLE);
        Bukkit.addRecipe(antidoteHoney);
    }
    static void doAntidoteMilkRecipe() { // TODO add crapple to these?
        ShapelessRecipe antidoteMilk = new ShapelessRecipe(new NamespacedKey("antidotemilkrecipe0", "antidotemilkrecipe0"), getAntidoteMilk());
        antidoteMilk.addIngredient(Material.MILK_BUCKET);
        antidoteMilk.addIngredient(4, Material.COAL_BLOCK);
        antidoteMilk.addIngredient(4, Material.LAPIS_BLOCK);
        Bukkit.addRecipe(antidoteMilk);
    }
    static void doAntidoteMilkRecipe1() {
        ShapelessRecipe antidoteMilk = new ShapelessRecipe(new NamespacedKey("antidotemilkrecipe1", "antidotemilkrecipe1"), getAntidoteMilk());
        antidoteMilk.addIngredient(8, Material.COAL_BLOCK);
        antidoteMilk.addIngredient(1, Material.MILK_BUCKET);
        Bukkit.addRecipe(antidoteMilk);
    }
    static void doAntidoteMilkRecipe2() {
        ShapelessRecipe antidoteMilk = new ShapelessRecipe(new NamespacedKey("antidotemilkrecipe2", "antidotemilkrecipe2"), getAntidoteMilk());
        antidoteMilk.addIngredient(8, Material.LAPIS_BLOCK);
        antidoteMilk.addIngredient(1, Material.MILK_BUCKET);
        Bukkit.addRecipe(antidoteMilk);
    }
    static void doEmeraldRecipe() {
        ShapelessRecipe emeraldRecipe = new ShapelessRecipe(new NamespacedKey("emerald", "emerald"), new ItemStack(Material.EMERALD, 2));
        emeraldRecipe.addIngredient(Material.DIAMOND);
        emeraldRecipe.addIngredient(Material.IRON_INGOT);
        emeraldRecipe.addIngredient(Material.COPPER_INGOT);
        Bukkit.addRecipe(emeraldRecipe);
    }
    static void doEmeraldRecipeBlock() {
        ShapelessRecipe emeraldRecipeBlock = new ShapelessRecipe(new NamespacedKey("emeraldblock", "emeraldblock"), new ItemStack(Material.EMERALD_BLOCK, 2));
        emeraldRecipeBlock.addIngredient(Material.DIAMOND_BLOCK);
        emeraldRecipeBlock.addIngredient(Material.IRON_BLOCK);
        emeraldRecipeBlock.addIngredient(Material.COPPER_BLOCK);
        Bukkit.addRecipe(emeraldRecipeBlock);
    }
    static void doEmeraldRecipe1() {
        ShapelessRecipe emeraldRecipe1 = new ShapelessRecipe(new NamespacedKey("emerald1", "emerald1"), new ItemStack(Material.EMERALD));
        emeraldRecipe1.addIngredient(2, Material.GOLD_INGOT);
        Bukkit.addRecipe(emeraldRecipe1);
    }
    static void doEmeraldRecipe1Block() {
        ShapelessRecipe emeraldRecipe1Block = new ShapelessRecipe(new NamespacedKey("emerald1block", "emerald1block"), new ItemStack(Material.EMERALD_BLOCK));
        emeraldRecipe1Block.addIngredient(2, Material.GOLD_BLOCK);
        Bukkit.addRecipe(emeraldRecipe1Block);
    }
    static void doCharcoalBlockRecipe() {
        ShapelessRecipe charcoalBlockRecipe = new ShapelessRecipe(new NamespacedKey("charcoalblock", "charcoalblock"), new ItemStack(Material.COAL_BLOCK));
        charcoalBlockRecipe.addIngredient(9, Material.CHARCOAL);
        Bukkit.addRecipe(charcoalBlockRecipe);
    }
    static void doTemplateRecipe() {
        ShapelessRecipe templateRecipe = new ShapelessRecipe(new NamespacedKey("template", "template"), new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
        templateRecipe.addIngredient(7, Material.DIAMOND);
        templateRecipe.addIngredient(Material.NETHERRACK);
        Bukkit.addRecipe(templateRecipe);
    }
    static void doHeartOfTheSeaRecipe() {
        ShapelessRecipe hotsRecipe = new ShapelessRecipe(new NamespacedKey("hots", "hots"), new ItemStack(Material.HEART_OF_THE_SEA));
        hotsRecipe.addIngredient(8, Material.DIAMOND_BLOCK);
        hotsRecipe.addIngredient(1, Material.NAUTILUS_SHELL);
        Bukkit.addRecipe(hotsRecipe);
    }
    static void doScuteRecipe() {
        // TODO
    }
    static void doAppleRecipe() {
        // TODO
    }
    static void doNetheriteRepairBrickRecipe() {
        ShapelessRecipe hotsRecipe = new ShapelessRecipe(KEY_NETHERITE_REPAIR_INGOT, getNetheriteRepairIngot());
        hotsRecipe.addIngredient(1, Material.GOLD_INGOT);
        hotsRecipe.addIngredient(1, Material.NETHER_BRICK);
        hotsRecipe.addIngredient(1, Material.DIAMOND);
        Bukkit.addRecipe(hotsRecipe);
    }
    static void doHeavyCoreRecipe() {
        ShapelessRecipe hotsRecipe = new ShapelessRecipe(new NamespacedKey("heavycore", "heavycore"), new ItemStack(Material.HEAVY_CORE));
        hotsRecipe.addIngredient(2, Material.NETHERITE_INGOT);
        hotsRecipe.addIngredient(2, Material.DIAMOND_BLOCK);
        hotsRecipe.addIngredient(4, Material.IRON_BLOCK);
        hotsRecipe.addIngredient(1, Material.COPPER_BLOCK);
        Bukkit.addRecipe(hotsRecipe);
    }
}
