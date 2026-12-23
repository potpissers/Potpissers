package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDamageEvent;
import static com.memeasaur.potpissersdefault.Util.Constants.Claim.Constants.SHULKER_BOXES;
import static com.memeasaur.potpissersdefault.world.WorldState.claimsBlocks;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;

public class BlockDamageListener implements Listener {
    @EventHandler
    void onBlockDamage(BlockDamageEvent e) {
        Block block = e.getBlock();
        if (SHULKER_BOXES.contains(block.getType())) {
            if (claimsBlocks.containsKey(new LocationCoordinate(block)))
                e.setInstaBreak(true); // if owner, no instant break TODO
        }
        else
            ModeHooks.handleModeBlockDamage(e, block);
    }
}
