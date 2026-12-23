package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.Inventory;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.*;
import static com.memeasaur.potpissersdefault.ModeHooks.isUnbreakableClaim;

public class BlockBreakListener implements Listener {
    @EventHandler
    void onBlockBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (!p.getGameMode().isInvulnerable()) {
            Block block = e.getBlock();
            Object blockClaim = getClaim(new ClaimCoordinate(block));
            if (block.getState() instanceof Chest chest && chest.getPersistentDataContainer().has(KEY_SUPPLY_DROP_LOCKED_CHEST)) {
                e.setCancelled(true);
                return;
            }
            if (isUnbreakableClaim(blockClaim)) {
                LocationCoordinate blockCoordinate = new LocationCoordinate(block);
                if (!claimsBlocks.containsKey(blockCoordinate)) {
                    Material blockType = block.getType();
                    if (EVENT_BREAKABLE_BLOCKS.contains(blockType)) {
                        e.setDropItems(false); // TODO explosion still drops :/
                        handleClaimBlockTask(block, CLAIM_BLOCK_TIMER, block.getType());
                    }
                    // Kollusion start
                    else if (KOLLUSION_HOE_NON_GROWING_BLOCKS.contains(blockType) && p.getInventory().getItemInMainHand().getType().name().contains("HOE")) {
                        handleClaimBlockTask(block, CLAIM_BLOCK_TIMER, blockType);
                    }
                    // Kollusion end
                    else if (!KOLLUSION_HOE_GROWING_BLOCKS.contains(blockType) || !p.getInventory().getItemInMainHand().getType().name().contains("HOE")) { // Kollusion
                        e.setCancelled(true);
                        return;
                    }
                } else {

                    // Kollusion start
                    if (block.getType().equals(Material.OAK_BUTTON))
                        e.setDropItems(false);
                    // Kollusion end
                    claimsBlocks.get(blockCoordinate)[0] = CLAIM_BLOCK_TIMER;
                }
            }
            // Kollusion start
            if (block.getState() instanceof ShulkerBox shulkerBox && shulkerBox.getPersistentDataContainer().has(KEY_KOLLUSION_SMALL_BAG)) {
                Inventory inventory = shulkerBox.getInventory();
//            inventory.setContents();
                for (int i = 0; i < 9; i++)
                    inventory.setItem(i, null);
                for (int i = 18; i < 27; i++)
                    inventory.setItem(i, null); // TODO math instead
            }
            // Kollusion end
        }
    }
}
