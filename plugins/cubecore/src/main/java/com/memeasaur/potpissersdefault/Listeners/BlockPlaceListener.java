package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.*;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.UUID;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static com.memeasaur.potpissersdefault.ModeHooks.isUnbreakableClaim;
import com.memeasaur.potpissersdefault.ModeHooks;
import static com.memeasaur.potpissersdefault.ModeConstants.OVERWORLD_ROAD_CLAIM;
import static com.memeasaur.potpissersdefault.ModeConstants.PLACELESS_CLAIMS;
import static com.memeasaur.potpissersdefault.ModeConstants.EVENT_PLACEABLE_BLOCKS;

public class BlockPlaceListener implements Listener {
    @EventHandler
    void onBlockPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        if (!p.getGameMode().isInvulnerable()) {
            Block block = e.getBlockPlaced();
            Object blockClaim = getClaim(new ClaimCoordinate(block));

            // Cubecore start
            if (capZones.containsKey(new LocationCoordinate(block)) || blockClaim.equals(OVERWORLD_ROAD_CLAIM)) {
                e.setCancelled(true);
                return;
            } // TODO ? zero blocks placed here, shulker blocks placed in placeless_claims, event_placable blocks placed in foreign claims
            // Cubecore end
            if (isUnbreakableClaim(blockClaim, playerDataCache.get(p))) { // Cubecore
                Material blockType = block.getType();
                int timerDuration = CLAIM_BLOCK_TIMER;
                if (blockClaim instanceof String && PLACELESS_CLAIMS.contains(blockClaim)) { // Cubecore
                    if (!SHULKER_BOXES.contains(blockType)) {
                        e.setCancelled(true);
                        return;
                    } else
                        handleClaimBlockTask(block, timerDuration, Material.AIR);
                } else {

                    // Cubecore start
                    PlayerData data = playerDataCache.get(p);
                    if (blockClaim instanceof UUID factionUUID &&
                            (!(data.playerFightTracker instanceof PlayerFightTracker playerFightTracker) || !(playerFightTracker.statTracker instanceof FightTracker fightTracker) || !ModeHooks.fightPartiesContains(fightTracker, factionUUID))) {
                        e.setCancelled(true);
                        return;
                    }
                    else
                        // Cubecore end

                    if (!EVENT_PLACEABLE_BLOCKS.contains(blockType) &&
                            (!EVENT_NON_COMBAT_PLACEABLE_BLOCKS.contains(blockType) || playerDataCache.get(p).combatTag != 0)) {
                        e.setCancelled(true);
                        return;
                    } else if (claimsBlocks.containsKey(new LocationCoordinate(block)))
                        claimsBlocks.get(new LocationCoordinate(block))[0] = timerDuration;
                    else
                        handleClaimBlockTask(block, timerDuration, Material.AIR);
                }
            }

            // Cubecore start
            if (block.getType().equals(Material.ANCIENT_DEBRIS))
                chatOres.add(block);
            // Cubecore end

        }
    }
}
