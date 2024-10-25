package com.memeasaur.potpissersdefault.Commands.Cubecore;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import java.sql.Types;
import java.time.OffsetDateTime;

import static com.memeasaur.potpissersdefault.Classes.FactionData.fetchExistingFactionUUID;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Constants.CombatConstants.PVP_PROTECTION_TIMER;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_CUBECORE_VILLAGER;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.handlePvpProtectionTimer;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.getCustomPotion;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.handleKothCapture;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.ItemUtils.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Constants.UPDATE_SET_CURRENT_BALANCE_RETURNING_NEW_BALANCE;

public class CubecoreOpCommands implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p) {
            switch (command.getName().toLowerCase()) {
                case "opplereset" -> {
                    handleOppleResetCommand(strings, p, true);
                    return true;
                }
                case "totemreset" -> { // TODO make this usable for all cd
                    handleOppleResetCommand(strings, p, false);
                    return true;
                }
                case "getcubecorearmor" -> {
                    PlayerInventory pi = p.getInventory();
                    pi.addItem(getRevertedOpple());
                    pi.addItem(getOppleTotem());
                    pi.addItem(getAntidoteHoney());
                    pi.addItem(getAntidoteMilk());
                    pi.addItem(getCustomPotion(Material.POTION, "Splash Potion of Healing", PotionEffectType.INSTANT_HEALTH.getColor(), new PotionEffect(PotionEffectType.INSTANT_HEALTH, 1, 2)));
                    pi.addItem(getCustomPotion(Material.SPLASH_POTION, "Splash Potion of Healing", PotionEffectType.INSTANT_HEALTH.getColor(), new PotionEffect(PotionEffectType.INSTANT_HEALTH, 1, 2)));
                    pi.addItem(getCustomPotion(Material.POTION, "Potion of Regeneration", PotionEffectType.REGENERATION.getColor(), new PotionEffect(PotionEffectType.REGENERATION, 2400, 1)));
                    pi.addItem(getCustomPotion(Material.SPLASH_POTION, "Potion of Regeneration", PotionEffectType.REGENERATION.getColor(), new PotionEffect(PotionEffectType.REGENERATION, 2400, 1)));
                    pi.addItem(getCustomPotion(Material.POTION, "Potion of Regeneration", PotionEffectType.REGENERATION.getColor(), new PotionEffect(PotionEffectType.REGENERATION, 2400, 0)));
                    pi.addItem(getCustomPotion(Material.SPLASH_POTION, "Potion of Regeneration", PotionEffectType.REGENERATION.getColor(), new PotionEffect(PotionEffectType.REGENERATION, 2400, 0)));

                    pi.addItem(getNetheriteRepairIngot());
                    pi.addItem(getStarterCowEgg());
                    pi.addItem(getCrowbarItem(0));
                }
                case "setbalance" -> {
                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(strings[0]);
                    if (strings.length != 2)
                        p.sendMessage("?");
                    else if (!(offlinePlayer.getName() instanceof String playerName))
                        p.sendMessage("invalid (player)");
                    else
                        fetchSqliteOptionalT(UPDATE_SET_CURRENT_BALANCE_RETURNING_NEW_BALANCE, new Object[]{Integer.parseInt(strings[1]), offlinePlayer.getUniqueId()}, "current_balance", Integer.class)
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (player)");
                                    else
                                        Bukkit.broadcast(getFocusComponent(p.getName() + " has set " + playerName + "'s balance to " + Integer.parseInt(strings[1])));
                                });
                    return true;
                }
                case "sellsign" -> {
                    if (strings.length != 1) {
                        p.sendMessage("?");
                        return true;
                    }
                    Block block = p.getTargetBlockExact(4);
                    if (block == null) {
                        p.sendMessage("not block");
                        return true;
                    } else if (!(block.getState() instanceof Sign)) {
                        p.sendMessage("not sign");
                        return true;
                    }
                    Sign sign = (Sign) block.getState();
                    int sellValue = Integer.parseInt(strings[0]);
                    Material sellMaterial = p.getInventory().getItemInMainHand().getType();

                    sign.getSide(Side.FRONT).line(0, Component.text("sell"));
                    sign.getSide(Side.FRONT).line(1, Component.text(sellMaterial.name()));
                    sign.getSide(Side.FRONT).line(2, Component.text(sellValue + " each"));
                    sign.getSide(Side.BACK).line(0, Component.text("sell"));
                    sign.getSide(Side.BACK).line(1, Component.text(sellMaterial.name()));
                    sign.getSide(Side.BACK).line(2, Component.text(sellValue + " each"));
                    sign.getPersistentDataContainer().set(KEY_SELL_SIGN_STRING, PersistentDataType.STRING, sellMaterial.name());
                    sign.getPersistentDataContainer().set(KEY_SELL_SIGN_VALUE, PersistentDataType.INTEGER, sellValue);
                    sign.update();
                    p.sendMessage("done");
                    return true;
                }
                case "buysign" -> {
                    if (strings.length != 1) {
                        p.sendMessage("?");
                        return true;
                    }
                    Block block = p.getTargetBlockExact(4);
                    if (block == null) {
                        p.sendMessage("not block");
                        return true;
                    } else if (!(block.getState() instanceof Sign)) {
                        p.sendMessage("not sign");
                        return true;
                    }
                    Sign sign = (Sign) block.getState();
                    int buyValue = Integer.parseInt(strings[0]);
                    ItemStack buyItem = p.getInventory().getItemInMainHand();

                    sign.getSide(Side.FRONT).line(0, Component.text("buy " + buyItem.getAmount()));
                    sign.getSide(Side.FRONT).line(1, buyItem.displayName());
                    sign.getSide(Side.FRONT).line(2, Component.text("for " + buyValue));
                    sign.getSide(Side.BACK).line(0, Component.text("buy " + buyItem.getAmount()));
                    sign.getSide(Side.BACK).line(1, buyItem.displayName());
                    sign.getSide(Side.BACK).line(2, Component.text("for " + buyValue));
                    sign.getPersistentDataContainer().set(KEY_BUY_SIGN_ITEM_BYTE_ARRAY, PersistentDataType.BYTE_ARRAY, buyItem.serializeAsBytes());
                    sign.getPersistentDataContainer().set(KEY_BUY_SIGN_VALUE, PersistentDataType.INTEGER, buyValue);
                    sign.update();
                    p.sendMessage("done");
                    return true;
                }
                case "adddtr" -> {
                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(strings[0]);
                    if (strings.length != 2) {
                        p.sendMessage("?");
                        return true;
                    }
                    else if (!(offlinePlayer.getName() instanceof String playerName))
                        p.sendMessage("invalid (name)");
                    else
                        fetchExistingFactionUUID(offlinePlayer.getUniqueId())
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (faction)");
                                    else
                                        fetchPgCallNonnullT("{? = CALL update_add_faction_minimum_dtr_return_name(?, ?)}", Types.VARCHAR, new Object[]{optional.get(), strings[1]}, String.class)
                                                .thenAccept(name -> Bukkit.broadcast(getFocusComponent(p.getName() + " has added " + strings[1] + " dtr to " + name + " (" + playerName + ")")));
                                });
                    return true;
                }
                case "setdtrfreeze" -> {
                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(strings[0]);
                    if (strings.length != 2)
                        p.sendMessage("?");
                    else if (!(offlinePlayer.getName() instanceof String playerName))
                        p.sendMessage("invalid (name)");
                    else
                        fetchExistingFactionUUID(offlinePlayer.getUniqueId())
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (faction)");
                                    else
                                        fetchPgCallNonnullT("{? = CALL update_set_faction_frozen_until_return_name(?, ?)}", Types.VARCHAR, new Object[]{optional.get(), OffsetDateTime.now().plusSeconds(Integer.parseInt(strings[1]))}, String.class)
                                                .thenAccept(name -> Bukkit.broadcast(getFocusComponent(p.getName() + " has set " + name + "'s (" + playerName + ") freeze to " + Integer.parseInt(strings[1]) + "s")));
                                });
                    return true;
                }
                case "setcubecorevillager" -> {
                    Villager villager = (Villager) p.getTargetEntity(4);
                    if (villager == null) {
                        p.sendMessage("?");
                        return true;
                    }
                    else {
                        villager.setAI(false);
                        villager.setSilent(true);
                        villager.getPersistentDataContainer().set(KEY_CUBECORE_VILLAGER, PersistentDataType.BOOLEAN, Boolean.TRUE);
                        for (MerchantRecipe merchantRecipe : villager.getRecipes())
                            merchantRecipe.setUses(0);
                        p.sendMessage("done");
                        return true;
                    }
                }
                case "handlecubecorespawnersdontusethis" -> {
//                    World world = p.getWorld();
//                    if (!world.getEnvironment().equals(World.Environment.NORMAL)) {
//                        p.sendMessage("?");
//                        return true;
//                    }
//                    ArrayList<Block> spawners = new ArrayList<>();
//
//                    int[] x = new int[]{-worldBorderRadius};
//                    int[] z = new int[]{-worldBorderRadius};
//
//                    new BukkitRunnable() {
//                        @Override
//                        public void run() {
//                            Chunk chunkIteration = null;
//
//                            while (chunkIteration == null) { // could use chunkSnapshot and make this run even faster
//                                if ((Math.abs(x[0]) > WARZONE_RADIUS || Math.abs(z[0]) > WARZONE_RADIUS) && world.getChunkAt(x[0] >> 4, z[0] >> 4).contains(SPAWNER_BLOCK_DATA)) // 62,500 chunks there are
//                                    chunkIteration = world.getChunkAt(x[0] >> 4, z[0] >> 4);
//
//                                z[0] += 16;
//                                if (z[0] >= worldBorderRadius) {
//                                    z[0] = -worldBorderRadius;
//                                    x[0] += 16;
//                                }
//                                if (x[0] >= worldBorderRadius) {
//                                    p.sendMessage(String.valueOf(spawners.size()));
//                                    cancel();
//                                    new BukkitRunnable() {
//                                        @Override
//                                        public void run() {
//                                            for (Block spawner : spawners) {
//                                                int x = spawner.getX();
//                                                int z = spawner.getZ();
//                                                Block highestBlock = world.getHighestBlockAt(x, z);
//                                                int highestY = highestBlock.getY() + 4;
//                                                for (int y = spawner.getY() + 1; y <= highestY; y++) {
//                                                    Block iterationBlock = world.getBlockAt(x, y, z);
//                                                    if (y == highestY) {
//                                                        iterationBlock.setType(Material.BEDROCK);
////                                                        iterationBlock.getRelative(BlockFace.UP).setType(Material.OAK_SIGN);
////                                                        iterationBlock.getRelative(BlockFace.UP).getBlockData()
//                                                        break;
//                                                    }
//                                                    else if (iterationBlock.getType().isAir())
//                                                        iterationBlock.setType(Material.GLASS);
//                                                }
//                                            }
//                                            spawners.clear();
//                                        }
//                                    }.runTask(plugin);
//                                    return;
//                                }
//                            }
//                            chunkIteration.load();
//                            for (int x = 0; x < 16; x++)
//                                for (int y = -64; y < 192; y++)
//                                    for (int z = 0; z < 16; z++)
//                                        if (chunkIteration.getBlock(x, y, z).getType().equals(Material.SPAWNER))
//                                            spawners.add(chunkIteration.getBlock(x, y, z));
////                            chunkIteration.unload(); // server handles this
//                        }
//                    }.runTaskTimer(plugin, 0L, 1L);
                }
                case "setbardregenlevel" -> {
                    int value = Integer.parseInt(strings[0]);
                    fetchQueryVoid(POSTGRES_POOL, "CALL update_server_regen_limit(?, ?)", new Object[]{value, POSTGRESQL_SERVER_ID})
                            .thenRun(() -> {
                                bardRegenLevel = value;
                                Bukkit.broadcast(getFocusComponent(p.getName() + " has updated the regen limit to " + value));
                            });
                    return true;
                }
                case "setbardstrengthlevel" -> {
                    int value = Integer.parseInt(strings[0]);
                    fetchQueryVoid(POSTGRES_POOL, "CALL update_server_strength_limit(?, ?)", new Object[]{value, POSTGRESQL_SERVER_ID})
                            .thenRun(() -> {
                                bardStrengthLevel = value;
                                Bukkit.broadcast(getFocusComponent(p.getName() + " has updated the strength limit to " + value));
                            });
                    return true;
                }
                case "simulatekothcapture" -> {
                    handleKothCapture(playerDataCache.get(p), 1, p, null);
                    return true;
                }

                // Hcf start
                case "enablepvpprotection" -> {
                    if (strings.length < 1) {
                        p.sendMessage("?");
                        return true;
                    }
                    Player pArg = Bukkit.getPlayer(strings[0]);
                    if (pArg == null) {
                        p.sendMessage("?");
                        return true;
                    }
                    handlePvpProtectionTimer(playerDataCache.get(pArg), PVP_PROTECTION_TIMER);
                    p.sendMessage("done");
                    return true;
                }
                // Hcf end
            }
        }
        return false;
    }
    void handleOppleResetCommand(String[] args, Player p, boolean isOppleElseTotem) {
        if (args.length != 1) {
            p.sendMessage("?");
            return;
        }
        Player pArg = Bukkit.getPlayer(args[0]);
        if (pArg == null) {
            p.sendMessage("?");
            return;
        }
        if (isOppleElseTotem)
            playerDataCache.get(pArg).oppleTimer.timer = 0;
        else
            playerDataCache.get(pArg).totemTimer.timer = 0;
        Bukkit.broadcast(getFocusComponent(p.getName() + " has reset " + pArg.getName() + "'s " + (isOppleElseTotem ? "opple cooldown" : "totem cooldown")));
        return;
    }
}
