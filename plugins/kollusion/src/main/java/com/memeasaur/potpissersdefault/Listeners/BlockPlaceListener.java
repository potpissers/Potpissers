package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.persistence.PersistentDataType;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KEY_KOLLUSION_SMALL_BAG;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.getSmallBagGlass;
import static com.memeasaur.potpissersdefault.ModeHooks.isUnbreakableClaim;
import static com.memeasaur.potpissersdefault.ModeConstants.EVENT_PLACEABLE_BLOCKS;

public class BlockPlaceListener implements Listener {
    @EventHandler
    void onBlockPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        if (!p.getGameMode().isInvulnerable()) {
            Block block = e.getBlockPlaced();
            Object blockClaim = getClaim(new ClaimCoordinate(block));
            if (isUnbreakableClaim(blockClaim)) {
                Material blockType = block.getType();
                int timerDuration = blockType.equals(Material.OAK_BUTTON) ? 30 : CLAIM_BLOCK_TIMER; // Kollusion
                if (blockClaim.equals(SPAWN_CLAIM)) {
                    if (!SHULKER_BOXES.contains(blockType)) {
                        e.setCancelled(true);
                        return;
                    } else
                        handleClaimBlockTask(block, timerDuration, Material.AIR);
                } else {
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
        }
        // Kollusion start
        if (e.getItemInHand().getPersistentDataContainer().has(KEY_KOLLUSION_SMALL_BAG)) {
            ShulkerBox shulkerBox = (ShulkerBox) e.getBlockPlaced().getState();
            shulkerBox.getPersistentDataContainer().set(KEY_KOLLUSION_SMALL_BAG, PersistentDataType.BOOLEAN, Boolean.TRUE);
            shulkerBox.update();

            Inventory inventory = shulkerBox.getInventory();
//            inventory.setContents();
            for (int i = 0 ; i < 9 ; i++)
                inventory.setItem(i, getSmallBagGlass());
            for (int i = 18; i < 27; i++)
                inventory.setItem(i, getSmallBagGlass());
        }
        // Kollusion end
    }
}
