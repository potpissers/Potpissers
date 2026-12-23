package com.memeasaur.potpissersdefault.Util.Cubecore;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.player.FactionData;
import com.memeasaur.potpissersdefault.player.PlayerData;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.Sign;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;
import java.util.*;
import java.util.stream.Stream;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_SUBCLAIM;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.world.CubecoreState.*;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;



// Inside a faction's claim its members may only use what a subclaim sign protects if the sign names them,
// or if they are officer or above. Non-members are left to the claim checks. A raidable faction has no subclaims.
public class SubclaimSigns {
    // set only while an officer's cancelled click or break is being redone
    private static Player approvedPlayer;
    private static Block approvedBlock;
    private static final Map<UUID, Long> pendingRankChecks = new HashMap<>();

    public static boolean handleOpen(PlayerInteractEvent e, Player p, Block block, UUID claimFaction) {
        if (!isRestricted(p, block, claimFaction))
            return false;
        e.setCancelled(true);
        BlockFace face = e.getBlockFace();
        if (e.getHand() == EquipmentSlot.HAND && !(p.isSneaking() && e.getItem() != null)) // sneaking with an item places it, not opens
            redoIfOfficer(p, block, () -> open(p, block, face));
        return true;
    }
    public static boolean handleBreak(Player p, Block block, UUID claimFaction) {
        if (!isRestricted(p, block, claimFaction))
            return false;
        redoIfOfficer(p, block, () -> p.breakBlock(block)); // normal event, drops and tool durability
        return true;
    }

    public static boolean isRestricted(Player p, Block block, UUID claimFaction) {
        if (p.equals(approvedPlayer) && block.equals(approvedBlock))
            return false;
        PlayerData data = playerDataCache.get(p);
        return data != null && data.getNullableFaction() instanceof FactionData factionData && factionData.uuid.equals(claimFaction)
                && isUnnamed(p.getName(), block, claimFaction)
                && !raidableFactionsCacheContains(claimFaction); // asked last, it queries the database
    }
    public static boolean isUnnamed(String name, Block block, UUID claimFaction) {
        return getSigns(block, claimFaction).stream().anyMatch(sign -> Stream.concat(sign.getSide(Side.FRONT).lines().stream(), sign.getSide(Side.BACK).lines().stream())
                .noneMatch(line -> PlainTextComponentSerializer.plainText().serialize(line).equalsIgnoreCase(name)));
    }
    // the block itself if it is a subclaim sign, and every subclaim sign hanging on it or on the other half of its chest
    public static List<Sign> getSigns(Block block, UUID claimFaction) {
        List<Sign> signs = new ArrayList<>();
        if (asSubclaimSign(block, claimFaction) instanceof Sign sign)
            signs.add(sign);
        for (Block half : getHalves(block))
            for (BlockFace face : List.of(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.UP)) {
                Block neighbour = half.getRelative(face);
                if (asSubclaimSign(neighbour, claimFaction) instanceof Sign sign && half.equals(getSupport(neighbour)))
                    signs.add(sign);
            }
        return signs;
    }
    private static @Nullable Sign asSubclaimSign(Block block, UUID claimFaction) {
        return block.getState() instanceof Sign sign && claimFaction.toString().equals(sign.getPersistentDataContainer().get(KEY_SUBCLAIM, PersistentDataType.STRING))
                ? sign
                : null;
    }
    private static @Nullable Block getSupport(Block sign) {
        if (sign.getBlockData() instanceof WallSign wallSign)
            return sign.getRelative(wallSign.getFacing().getOppositeFace());
        return sign.getBlockData() instanceof org.bukkit.block.data.type.Sign ? sign.getRelative(BlockFace.DOWN) : null;
    }
    private static List<Block> getHalves(Block block) {
        return block.getState() instanceof Chest chest && chest.getInventory().getHolder() instanceof DoubleChest doubleChest
                && doubleChest.getLeftSide() instanceof Chest left && doubleChest.getRightSide() instanceof Chest right
                ? List.of(left.getBlock(), right.getBlock())
                : List.of(block);
    }

    // ranks are asked for every time, so a demotion applies at once
    private static void redoIfOfficer(Player p, Block block, Runnable action) {
        long now = System.currentTimeMillis();
        Long pending = pendingRankChecks.get(p.getUniqueId());
        if (pending != null && now < pending)
            return;
        Long expiry = now + 5000; // a query that never answers must not lock the player out
        pendingRankChecks.put(p.getUniqueId(), expiry);

        PlayerData data = playerDataCache.get(p);
        FactionData factionData = (FactionData) data.getNullableFaction();
        Material type = block.getType();
        factionData.fetchIsPlayerOfficer(data.uuid)
                .thenAccept(isOfficer -> {
                    if (!pendingRankChecks.remove(p.getUniqueId(), expiry) || System.currentTimeMillis() > expiry)
                        return;
                    if (!isOfficer)
                        p.sendMessage(getDangerComponent("cancelled (subclaim)"));
                    else if (p.isConnected() && !p.isDead() && !p.getGameMode().isInvulnerable() && playerDataCache.get(p) == data
                            && data.getNullableFaction() == factionData
                            && block.getType() == type && p.getWorld().equals(block.getWorld()) && p.getEyeLocation().distance(block.getLocation().toCenterLocation()) <= 6
                            && factionData.uuid.equals(getClaim(new ClaimCoordinate(block)))) {
                        approvedPlayer = p;
                        approvedBlock = block;
                        try {
                            action.run();
                        } finally {
                            approvedPlayer = null;
                            approvedBlock = null;
                        }
                    }
                });
    }
    // the click is raised again so that every other rule about using this block still applies
    private static void open(Player p, Block block, BlockFace face) {
        ItemStack item = p.getInventory().getItemInMainHand();
        PlayerInteractEvent click = new PlayerInteractEvent(p, Action.RIGHT_CLICK_BLOCK, item.getType().isAir() ? null : item, block, face, EquipmentSlot.HAND);
        Bukkit.getPluginManager().callEvent(click);
        if (click.useInteractedBlock() != Event.Result.DENY && block.getState() instanceof Container container
                && !(container instanceof Chest chest && chest.isBlocked()))
            p.openInventory(container.getInventory());
    }
}
