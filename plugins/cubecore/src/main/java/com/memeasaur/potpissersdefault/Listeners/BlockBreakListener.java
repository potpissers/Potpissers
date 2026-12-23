package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import com.memeasaur.potpissersdefault.Classes.*;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.BlockFace;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.fetchNonnullPartyName;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_CROWBAR_ITEM;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_SUBCLAIM;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.getCubecoreLootingModifier;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_CUBECORE_SPAWNER;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getConsoleComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchNonnullDict;
import static com.memeasaur.potpissersdefault.ModeHooks.isUnbreakableClaim;
import static com.memeasaur.potpissersdefault.ModeConstants.WARZONE_CLAIM;
import static com.memeasaur.potpissersdefault.ModeConstants.ROAD_CLAIMS;

public class BlockBreakListener implements Listener {
    @EventHandler
    void onBlockBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (!p.getGameMode().isInvulnerable()) {
            Block block = e.getBlock();
            Object blockClaim = getClaim(new ClaimCoordinate(block));

            // Cubecore start
            if (blockClaim instanceof String string && ROAD_CLAIMS.contains(string))
                e.setDropItems(false);
            // Cubecore end
            if (block.getState() instanceof Chest chest && chest.getPersistentDataContainer().has(KEY_SUPPLY_DROP_LOCKED_CHEST)) {
                e.setCancelled(true);
                return;
            }
            if (isUnbreakableClaim(blockClaim, playerDataCache.get(p))) { // Cubecore
                LocationCoordinate blockCoordinate = new LocationCoordinate(block);
                if (!claimsBlocks.containsKey(blockCoordinate)) {
                    Material blockType = block.getType();
                    if (EVENT_BREAKABLE_BLOCKS.contains(blockType)) {
                        e.setDropItems(false); // explosion still drops :/
                        handleClaimBlockTask(block, CLAIM_BLOCK_TIMER, block.getType());
                    } else {
                        e.setCancelled(true);
                        return;
                    }
                } else {
                    claimsBlocks.get(blockCoordinate)[0] = CLAIM_BLOCK_TIMER;
                } // Cubecore
            }

            // Cubecore start
            if (block instanceof Sign sign && sign.getPersistentDataContainer().get(KEY_SUBCLAIM, PersistentDataType.STRING) instanceof String factionUUIDString && UUID.fromString(factionUUIDString).equals(blockClaim)) {
                switch (PlainTextComponentSerializer.plainText().serialize(sign.getSide(Side.FRONT).line(0))) {
                    case "[Subclaim]" -> {

                    }
                }
                e.setCancelled(true);
                return; // TODO officer+
            }
            switch (block.getType()) {
                case DIAMOND_ORE, DEEPSLATE_DIAMOND_ORE -> {
                    Integer broadCastedAmount = !chatOres.contains(block) && p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.SILK_TOUCH) == 0
                            ? handleOreBroadcastGetAmount(p, block)
                            : null;

                    if (!p.getInventory().getItemInMainHand().getEnchantments().containsKey(Enchantment.SILK_TOUCH)) {
                        PlayerData data = playerDataCache.get(p);
                        UUID factionUUID = data.getNullableFaction() instanceof FactionData factionData ? factionData.uuid : null;
                        fetchNonnullDict(POSTGRES_POOL, "SELECT * FROM handle_diamond_ores_mined_upsert_return_results(?, ?, ?, ?)", new Object[]{data.uuid, POSTGRESQL_SERVER_ID, 1, factionUUID})
                                .thenAccept(dict -> {
                                    data.diamondsMinedCache = (int) dict.get("user_diamonds_mined");
                                    if (broadCastedAmount != null) {
                                        p.sendMessage(getConsoleComponent("current diamonds mined: ~" + (data.diamondsMinedCache - 1 + broadCastedAmount)));
                                        if (factionUUID != null)
                                            executeNetworkPartyMessage(factionUUID, fetchNonnullPartyName(factionUUID), getConsoleComponent("current diamonds mined: ~" + ((Integer) dict.get("faction_diamonds_mined") - 1 + broadCastedAmount)));
                                    }
                                });
                    }
//                    else //TODO hey

                }
                case EMERALD_ORE, DEEPSLATE_EMERALD_ORE -> {
                    if (!chatOres.contains(block) && p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.SILK_TOUCH) == 0)
                        handleOreBroadcastGetAmount(p, block);
                }
                case ANCIENT_DEBRIS -> { // TODO -> track stats, has to be done by tracking furnace
                    if (!chatOres.contains(block))
                        handleOreBroadcastGetAmount(p, block);
                }

                case SPAWNER -> {
                    if (block.getWorld().getName().equals("world")) {

                        CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();

                        if (p.getInventory().getItemInMainHand().getPersistentDataContainer().has(KEY_CROWBAR_ITEM)) {

                            p.getInventory().getItemInMainHand().damage(1000, p);

                            ItemStack spawner = new ItemStack(Material.SPAWNER);

                            String spawnerEggName = creatureSpawner.getSpawnedType().name() + "_SPAWN_EGG";
                            ItemStack spawnerEgg = new ItemStack(Material.getMaterial(spawnerEggName));

                            block.getWorld().dropItemNaturally(block.getLocation(), spawner);
                            block.getWorld().dropItemNaturally(block.getLocation(), spawnerEgg);
                        }
                        else {
                            e.setCancelled(true);

                            if (creatureSpawner.getPersistentDataContainer().has(KEY_CUBECORE_SPAWNER))
                                p.sendMessage(getFocusComponent("spawner inactive. will not be functional or breakable unless claimed"));
                            else if (!blockClaim.equals(WARZONE_CLAIM)) {
                                ExperienceOrb experienceOrb = (ExperienceOrb) creatureSpawner.getWorld().spawnEntity(creatureSpawner.getLocation(), EntityType.EXPERIENCE_ORB);
                                experienceOrb.setExperience(e.getExpToDrop());
                                creatureSpawner.getPersistentDataContainer().set(KEY_CUBECORE_SPAWNER, PersistentDataType.BOOLEAN, Boolean.TRUE);
                                creatureSpawner.update();
                            }

                            return;
                        }
                    }
                }
            }

            int fortuneLevel = p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.FORTUNE);
            if (fortuneLevel != 0)
                e.setExpToDrop(e.getExpToDrop() * getCubecoreLootingModifier(fortuneLevel));
            // Cubecore end
        }
    }

    // Cubecore start
    int floodFill(Block block, Material blockType) {
        if (block == null || !block.getType().equals(blockType) || chatOres.contains(block))
            return 0;

        chatOres.add(block);
        int count = 1;

        count += floodFill(block.getRelative(BlockFace.NORTH), blockType);
        count += floodFill(block.getRelative(BlockFace.SOUTH), blockType);
        count += floodFill(block.getRelative(BlockFace.EAST), blockType);
        count += floodFill(block.getRelative(BlockFace.WEST), blockType);
        count += floodFill(block.getRelative(BlockFace.UP), blockType);
        count += floodFill(block.getRelative(BlockFace.DOWN), blockType);
        count += floodFill(block.getRelative(BlockFace.NORTH_EAST), blockType);
        count += floodFill(block.getRelative(BlockFace.NORTH_WEST), blockType);
        count += floodFill(block.getRelative(BlockFace.SOUTH_EAST), blockType);
        count += floodFill(block.getRelative(BlockFace.SOUTH_WEST), blockType);
        // TODO this doesn't get up-north-east etc

        return count;
    }
    int handleOreBroadcastGetAmount(Player p, Block block) {
        Material blockType = block.getType();

        int oresFound = floodFill(block, blockType);
        Bukkit.broadcast(getConsoleComponent(p.getName() + " has found " + oresFound + " " + blockType));
        return oresFound;
    }
    // Cubecore end
}
