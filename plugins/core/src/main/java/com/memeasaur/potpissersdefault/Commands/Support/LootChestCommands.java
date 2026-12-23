package com.memeasaur.potpissersdefault.Commands.Support;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.BlockInventoryHolder;
import java.util.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import com.memeasaur.potpissersdefault.loot.LootChestData;
import com.memeasaur.potpissersdefault.loot.LootTableType;
import org.bukkit.block.data.Directional;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import org.bukkit.event.entity.*;
import static org.bukkit.potion.PotionEffectType.*;
import org.bukkit.entity.*;
import static com.memeasaur.potpissersdefault.player.CombatMethods.*;
import static com.memeasaur.potpissersdefault.Commands.PotpissersOpCommands.*;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.loot.LootChestState.lootChestsCache;
import static com.memeasaur.potpissersdefault.Util.LootChest.Methods.handleLootChestLoot;


// The loot chest op commands, which ModeHooks also uses.
public class LootChestCommands {
    public void handleUpsertLootTableChestCommand(Player p, String argLootTableName, int serverId) {
        if (!(p.getTargetBlockExact(4) instanceof Block block) || (!(block.getState() instanceof BlockInventoryHolder blockInventoryHolder)))
            p.sendMessage("?");
        else if (Arrays.stream(LootTableType.values()).noneMatch(enumValue -> enumValue.name().equals(argLootTableName)))
            p.sendMessage("?");
        else {
            LootChestData data = new LootChestData(LootTableType.valueOf(argLootTableName), 1, 2, 600, getLootChestDirection(block), block.getType());
            LocationCoordinate locationCoordinate = new LocationCoordinate(block);
            fetchQueryVoid(POSTGRES_POOL, "call upsert_loot_table_chest(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", new Object[]{serverId, argLootTableName, locationCoordinate.worldName(), locationCoordinate.x(), locationCoordinate.y(), locationCoordinate.z(), data.minAmount(), data.lootVariance(), data.restockTime(), data.enumChestDirection() instanceof BlockFace blockFace ? blockFace.name() : null, data.blockMaterial().name()})
                    .thenRun(() -> {
                        lootChestsCache.put(locationCoordinate, data);
                        handleLootChestLoot(blockInventoryHolder, data.minAmount(), data.lootVariance(), LootTableType.valueOf(argLootTableName));
                        p.sendMessage("done + filled");
                    });
//                                .thenAccept(lootTableId ->
//                                        CompletableFuture.allOf(lootTableType.lootTable.stream()
//                                                .map(entry -> fetchQueryVoid(POSTGRES_POOL, "call insert_loot_table_entry(?, ?, ?)", new Object[]{lootTableId, PlainTextComponentSerializer.plainText().serialize(entry.getKey().get().displayName()), entry.getValue()}))
//                                                .toArray(CompletableFuture[]::new))
//                                                .thenRun(() -> { // TODO fuck doing this shit br
//                                                }));
        }
    }
    public void handleDeleteLootTableChestCommand(Player p, int serverId) {
        if (!(p.getTargetBlockExact(4) instanceof Block block) || (!(block.getState() instanceof BlockInventoryHolder)))
            p.sendMessage("?");
        else if (!lootChestsCache.containsKey(new LocationCoordinate(block)))
            p.sendMessage("?");
        else {
            LocationCoordinate locationCoordinate = new LocationCoordinate(block);
            fetchQueryVoid(POSTGRES_POOL, "call delete_server_loot_chest(?, ?, ?, ?, ?)", new Object[]{serverId, locationCoordinate.worldName(), locationCoordinate.x(), locationCoordinate.y(), locationCoordinate.z()})
                    .thenRun(() -> {
                        lootChestsCache.remove(locationCoordinate);
                        p.sendMessage("done");
                    });
        }
    }
    public static BlockFace getLootChestDirection(Block block) {
        return block.getBlockData() instanceof Directional directional ? directional.getFacing() : null;
    }
}
