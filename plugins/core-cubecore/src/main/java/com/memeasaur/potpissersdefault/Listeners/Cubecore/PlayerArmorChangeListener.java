package com.memeasaur.potpissersdefault.Listeners.Cubecore;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import com.memeasaur.potpissersdefault.Util.Constants.Cubecore.CubecoreClass;
import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.ClassUtils.*;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.doElytraDisable;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.server.ServerState.protectionLimit;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;


public class PlayerArmorChangeListener implements Listener {
    @EventHandler
    void onArmorChange (PlayerArmorChangeEvent e) {
        Player p = e.getPlayer();
        PlayerData data = playerDataCache.get(p);
        if (data == null)
            return; // TODO hate this
        ItemStack is = e.getNewItem(); // TODO this doesn't let me edit the item for some reason
        Material isType = is.getType();
        if (isType.equals(Material.ELYTRA))
            if (!p.isGliding() && data.movementTimer.timer != 0)
                doElytraDisable(p.getInventory(), p);
        else if (is.hasItemMeta()) {
            ItemStack isEditable = p.getInventory().getItem(e.getNewItem().getType().getEquipmentSlot());
            Damageable imDamageable = (Damageable) isEditable.getItemMeta();
            imDamageable.setMaxDamage((int) (isType.getMaxDurability() * 1.4));
            isEditable.setItemMeta(imDamageable);
        }
        Material oldMaterial = e.getOldItem().getType();
        if (isType != oldMaterial && isType != Material.ELYTRA && oldMaterial != Material.ELYTRA) {
            if (data.currentCubecoreClass != null)
                doClassRemove(p, data);
            else { // TODO going from elytra back to chestPlate resets class oh well
                PlayerInventory pi = p.getInventory();
                if (pi.getHelmet() instanceof ItemStack head && pi.getChestplate() instanceof ItemStack chest && pi.getLeggings() instanceof ItemStack legs && pi.getBoots() instanceof ItemStack feet) {
                    switch (head.getType()) {
                        case LEATHER_HELMET -> {
                            if (chest.getType().equals(Material.LEATHER_CHESTPLATE)
                                    && legs.getType().equals(Material.LEATHER_LEGGINGS)
                                    && feet.getType().equals(Material.LEATHER_BOOTS)) {
                                if (isProtectionLimitArmor(head, chest, legs, feet))
                                    doClassActivate(p, data, CubecoreClass.CUBECORE_ARCHER);
                                else
                                    p.sendMessage(getFocusComponent("cubecore archer: protection limit armor required"));
                            }
                        }
                        case GOLDEN_HELMET -> {
                            if (chest.getType().equals(Material.GOLDEN_CHESTPLATE) && legs.getType().equals(Material.GOLDEN_LEGGINGS) && feet.getType().equals(Material.GOLDEN_BOOTS)) {
                                if (isProtectionLimitArmor(head, chest, legs, feet))
                                    doClassActivate(p, data, CubecoreClass.BARD);
                                else
                                    p.sendMessage(getFocusComponent("bard: protection limit armor required"));
                            }
                        }
                        case CHAINMAIL_HELMET -> {
                            if (chest.getType().equals(Material.CHAINMAIL_CHESTPLATE) && legs.getType().equals(Material.CHAINMAIL_LEGGINGS) && feet.getType().equals(Material.CHAINMAIL_BOOTS)) {
                                if (isProtectionLimitArmor(head, chest, legs, feet))
                                    doClassActivate(p, data, CubecoreClass.CUBECORE_ROGUE);
                                else
                                    p.sendMessage(getFocusComponent("cubecore rogue: protection limit armor required"));
                            }
                            else if (chest.getType().equals(Material.LEATHER_CHESTPLATE) && legs.getType().equals(Material.LEATHER_LEGGINGS) && feet.getType().equals(Material.LEATHER_BOOTS)) {
                                if (isProtectionLimitArmor(head, chest, legs, feet))
                                    doClassActivate(p, data, CubecoreClass.ARCHER);
                                else
                                    p.sendMessage(getFocusComponent("archer: protection limit armor required"));
                            }
                            else if (chest.getType().equals(Material.GOLDEN_CHESTPLATE) && legs.getType().equals(Material.GOLDEN_LEGGINGS) && feet.getType().equals(Material.GOLDEN_BOOTS)) {
                                if (isProtectionLimitArmor(head, chest, legs, feet))
                                    doClassActivate(p, data, CubecoreClass.CUBECORE_BARD);
                                else
                                    p.sendMessage(getFocusComponent("cubecore bard: protection limit armor required"));
                            }
                        }
                        case IRON_HELMET -> {
                            if (chest.getType().equals(Material.IRON_CHESTPLATE) && legs.getType().equals(Material.IRON_LEGGINGS) && feet.getType().equals(Material.IRON_BOOTS)) {
                                int protLevel = head.getEnchantmentLevel(Enchantment.PROTECTION) + chest.getEnchantmentLevel(Enchantment.PROTECTION) + legs.getEnchantmentLevel(Enchantment.PROTECTION) + feet.getEnchantmentLevel(Enchantment.PROTECTION);
                                if (protLevel == 0)
                                    doClassActivate(p, data, CubecoreClass.MINER);
                                else if (protLevel == protectionLimit * 4)
                                    doClassActivate(p, data, CubecoreClass.WARRIOR);
                                else
                                    p.sendMessage(getFocusComponent("warrior + miner: protection limit armor or 0 protection armor required, respectively"));
                            }
                            else if (chest.getType().equals(Material.CHAINMAIL_CHESTPLATE) && legs.getType().equals(Material.CHAINMAIL_LEGGINGS) && feet.getType().equals(Material.CHAINMAIL_BOOTS)) {
                                if (isProtectionLimitArmor(head, chest, legs, feet))
                                    doClassActivate(p, data, CubecoreClass.ROGUE);
                                else
                                    p.sendMessage(getFocusComponent("rogue: protection limit armor required"));
                            }
                        }
                    }
                }
            }
        }
    }
    boolean isProtectionLimitArmor(ItemStack head, ItemStack chest, ItemStack legs, ItemStack feet) {
        return (head.getEnchantmentLevel(Enchantment.PROTECTION) >= protectionLimit
                && chest.getEnchantmentLevel(Enchantment.PROTECTION) >= protectionLimit
                && legs.getEnchantmentLevel(Enchantment.PROTECTION) >= protectionLimit
                && feet.getEnchantmentLevel(Enchantment.PROTECTION) >= protectionLimit);
    }
}
