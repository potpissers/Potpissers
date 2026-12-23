package com.memeasaur.potpissersdefault.Util.Cubecore.Methods;

import com.memeasaur.potpissersdefault.hooks.variant.VariantHooks;
import com.memeasaur.potpissersdefault.player.AbstractPartyData;
import com.memeasaur.potpissersdefault.player.PlayerData;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.fetchNonnullPartyName;
import static com.memeasaur.potpissersdefault.loot.LootTableType.SUPPLY_DROP;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.player.CombatMethods.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static org.bukkit.enchantments.Enchantment.PROTECTION;
import static com.memeasaur.potpissersdefault.hooks.ModeHooks.handleGivePiglinLoggerItem;
import static com.memeasaur.potpissersdefault.world.CubecoreState.*;



public class CombatUtils {

    public static void doElytraDisable(PlayerInventory pi, Player p) {
        ItemStack elytra = pi.getChestplate();
        pi.setChestplate(null);
//        pi.setChestplate(activeItem.getType().name().contains("CHESTPLATE") ? activeItem : null);
//        activeItem.setAmount(0); TODO
        p.getWorld().playSound(p, Sound.ITEM_ARMOR_EQUIP_ELYTRA, 1, 1);
        p.sendActionBar(getDangerComponent("elytra disabled"));
        handleGivePlayerItem(pi, p, elytra);
    }

    public static void doClientMovementTimers(Player p, int timer) {
        p.setCooldown(Material.ENDER_PEARL, timer / 2);
        p.setCooldown(Material.CHORUS_FRUIT, timer / 2);
        p.setCooldown(Material.FIREWORK_ROCKET, timer / 2);
        p.setCooldown(Material.WIND_CHARGE, timer / 2);
        p.setCooldown(Material.ELYTRA, timer / 2);
    }

    public static void doTotemDisable(Player p1, double finalDamage) {
        if (p1.getHealth() - finalDamage <= 0 && p1.getInventory().getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING) {
            PlayerInventory pi = p1.getInventory();
            pi.setItemInOffHand(null);
            p1.getWorld().dropItem(p1.getLocation(), new ItemStack(Material.TOTEM_OF_UNDYING));
            p1.sendMessage(getDangerComponent("totem cancelled by enemy sword"));
        }
    }

    // Cubecore start

    public static void handleKothCapture(PlayerData data, int lootFactor, LivingEntity capper, String capName) {
        data.activeKothData = null;
        AbstractPartyData party = data.getActiveMutableParty()[0];
        CompletableFuture<String> futurePartyName = party != null
                ? fetchNonnullPartyName(party.uuid)
                : CompletableFuture.completedFuture(null);

        List<ItemStack> kothLoot = new ArrayList<>();
        for (int i = lootFactor; i > 0; i--) {
            kothLoot.addAll(getLootTableLoot(1, 1, SUPPLY_DROP));
            VariantHooks.addVariantKothLoot(kothLoot);
        }

        Component kothLootComponent = getFocusComponent("loot: ");
        boolean isFirst = true;
        for (ItemStack is : kothLoot) {
            if (!isFirst)
                kothLootComponent = kothLootComponent.append(Component.text(", "));
            kothLootComponent = kothLootComponent.append(is.displayName());
            if (capper instanceof Player player)
                handleGivePlayerItem(player.getInventory(), player, is);
            else {
                Piglin piglin = (Piglin) capper;
                handleGivePiglinLoggerItem(loggerDataCache.get(piglin), is, piglin);
            }
            isFirst = false;
        }

        final Component finalKothLootComponent = kothLootComponent;
        futurePartyName
                .thenAccept(partyName ->
                        Bukkit.broadcast(getFocusComponent(capName + " has been captured by " + partyName + "'s " + capper.getName() + ". ").append(finalKothLootComponent)));
        for (Player player : capper.getLocation().getNearbyPlayers(15))
            player.sendActionBar(getFocusComponent(capper.getName() + " has captured " + capName));
        capper.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 600, 0));
    }
    public static int getCubecoreLootingModifier(int lootingLevel) {
        return 1 + lootingLevel;
    }
    public static boolean handleIsRestrictedMovementKothCheck(Object toClaim, Cancellable e, Player p) {
        if (toClaim instanceof Integer postgresId && movementRestrictedKothsCache.contains(postgresId)) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (movement restricted koth)"));
            return true; // TODO -> un-autistic this
        }
        else
            return false;
    }
    // Cubecore end
}
