package com.memeasaur.potpissersdefault.Classes;

import com.memeasaur.potpissersdefault.VariantHooks;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.WeatherType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.UUID;
import java.util.stream.Stream;

import static com.memeasaur.potpissersdefault.Classes.FactionData.fetchExistingFaction;
import static com.memeasaur.potpissersdefault.Classes.FactionData.handleNameplateReset;
import static com.memeasaur.potpissersdefault.Classes.TeamType.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.CLASS_HIT_TIMER;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Constants.*;
import static com.memeasaur.potpissersdefault.ModeConstants.UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE;
import static com.memeasaur.potpissersdefault.CubecoreState.*;

public class PlayerData extends VariantPlayerData {
    // Reverted opple start
    public final ScoreboardTimer oppleTimer;
    public final ScoreboardTimer totemTimer;
    // Reverted opple end

    private final FactionData[] mutableFaction = new FactionData[]{null}; // -> init in playerJoinListener for nameTags
    public void handleSetFaction(FactionData factionData, Player p) {
        mutableFaction[0] = factionData;
        if (factionData != null) {
            factionData.handleNameplateCreate(p.getScoreboard(), p, this);
            fetchQueryVoid(POSTGRES_POOL, "call insert_dtr_regen_player(?, ?)", new Object[]{uuid, factionData.uuid});
        }
    }
    public FactionData getNullableFaction() {
        return mutableFaction[0];
    }
    public FactionData[] getFaction() {
        return mutableFaction;
    }

    public CubecoreClass currentCubecoreClass; // TODO -> cubecore class gets checked by loggerUpdate's inventory I think

    public final ScoreboardTimer gappleTimer;

    public final ScoreboardTimer antidoteMilkTimer;

    public final ScoreboardClassItemTimer featherTimer;
    public final ScoreboardClassItemTimer membraneTimer;

    public final ScoreboardClassItemTimer sugarTimer;
    public final ScoreboardClassItemTimer regenTimer;
    public final ScoreboardClassItemTimer invisTimer;
    public final ScoreboardClassItemTimer fresTimer;
    public final ScoreboardClassItemTimer waterTimer;
    public final ScoreboardClassItemTimer hasteTimer;
    public final ScoreboardClassItemTimer wheatTimer;
    public final ScoreboardClassItemTimer strengthTimer;
    public final ScoreboardClassItemTimer resistanceTimer;
    public final ScoreboardClassItemTimer melonTimer;
    public final ScoreboardClassItemTimer weaknessTimer;
    public final ScoreboardClassItemTimer poisonTimer;
    public final ScoreboardClassItemTimer slownessTimer;
    public final ScoreboardClassItemTimer witherTimer;
    public final ScoreboardClassItemTimer hungerTimer;
    public final ScoreboardClassItemTimer fatigueTimer;
    public final ScoreboardClassItemTimer fallTimer;

    public transient boolean isPlayerAttackAirborne = false;
    public transient int classHitCounter;
    public transient int classHitTimer;
    public transient BukkitTask classHitTask;
    public transient BukkitTask elytraTask;
    public transient Integer diamondsMinedCache;

    private final transient WeakHashMap<PlayerData, ClassTagData> incomingClassTags = new WeakHashMap<>();
    public boolean hasIncomingClassTags() {
        return !incomingClassTags.isEmpty();
    }
    public void handleIncomingClassTag(PlayerData data1, Player taggedPlayer, Player taggerPlayer) {
        if (incomingClassTags.get(data1) instanceof ClassTagData classTagData) {
            classTagData.tagLevel = Math.max(data1.classHitCounter, classTagData.tagLevel);
            classTagData.taskTimer = CLASS_HIT_TIMER;
        }
        else
            incomingClassTags.put(data1, new ClassTagData(data1.classHitCounter, this, data1, taggedPlayer, taggerPlayer));
    }
    public void removeIncomingClassTag(PlayerData data) {
        this.incomingClassTags.remove(data);
    }
    public boolean getIsArgTaggingMe(PlayerData data) {
        if (data.getNullableFaction() instanceof FactionData factionData)
            return this.incomingClassTags.keySet().stream()
                    .anyMatch(dataIteration -> factionData.equals(dataIteration.getNullableFaction()));
        else
            return this.incomingClassTags.containsKey(data);
    }
    public int getArgClassTaggingMeLevel(PlayerData data) {
        if (data.getNullableFaction() instanceof FactionData factionData)
            return this.incomingClassTags.entrySet().stream()
                    .filter(entry -> factionData.equals(entry.getKey().getNullableFaction()))
                    .map(entry -> entry.getValue().tagLevel)
                    .max(Integer::compareTo)
                    .orElse(0);
        else
            return this.incomingClassTags.get(data) instanceof ClassTagData classTagData
                    ? classTagData.tagLevel
                    : 0;
    }

    public ActiveKothData activeKothData;

    PlayerData(UUID uuid, HashMap<String, Object> resultDict, Player p, String playerAddress) {
        super(uuid, resultDict, p, playerAddress);

        this.gappleTimer = new ScoreboardTimer(ScoreboardData.GAPPLE, (Integer) resultDict.get("gapple_cd"), 0, this, uuid, sqliteId);

        this.antidoteMilkTimer = new ScoreboardTimer(ScoreboardData.ANTIDOTE_MILK, (Integer) resultDict.get("antidote_milk_cd"), null, this, uuid, sqliteId);

        this.featherTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_FEATHER, (Integer) resultDict.get("feather_cd"), 0, this, uuid, sqliteId, Material.FEATHER);
        this.membraneTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_MEMBRANE, (Integer) resultDict.get("membrane_cd"), 0, this, uuid, sqliteId, Material.PHANTOM_MEMBRANE);

        this.sugarTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_SUGAR, (Integer) resultDict.get("sugar_cd"), null, this, uuid, sqliteId, Material.SUGAR);
        this.regenTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_REGEN, (Integer) resultDict.get("regen_cd"), null, this, uuid, sqliteId, Material.GHAST_TEAR);
        this.invisTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_INVIS, (Integer) resultDict.get("invis_cd"), null, this, uuid, sqliteId, Material.ENDER_EYE);
        this.fresTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_FRES, (Integer) resultDict.get("fres_cd"), null, this, uuid, sqliteId, Material.MAGMA_CREAM);
        this.waterTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_WATER_BREATHING, (Integer) resultDict.get("water_cd"), null, this, uuid, sqliteId, Material.PUFFERFISH);
        this.hasteTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_HASTE, (Integer) resultDict.get("haste_cd"), null, this, uuid, sqliteId, Material.GOLD_INGOT);
        this.wheatTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_WHEAT, (Integer) resultDict.get("wheat_cd"), null, this, uuid, sqliteId, Material.WHEAT);
        this.strengthTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_STRENGTH, (Integer) resultDict.get("strength_cd"), null, this, uuid, sqliteId, Material.BLAZE_POWDER);
        this.resistanceTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_RESISTANCE, (Integer) resultDict.get("resistance_cd"), null, this, uuid, sqliteId, Material.IRON_INGOT);
        this.melonTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_MELON, (Integer) resultDict.get("melon_cd"), null, this, uuid, sqliteId, Material.GLISTERING_MELON_SLICE);
        this.weaknessTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_WEAKNESS, (Integer) resultDict.get("weakness_cd"), null, this, uuid, sqliteId, Material.INK_SAC);
        this.poisonTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_POISON, (Integer) resultDict.get("poison_cd"), null, this, uuid, sqliteId, Material.SPIDER_EYE);
        this.slownessTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_SLOWNESS, (Integer) resultDict.get("slowness_cd"), null, this, uuid, sqliteId, Material.FERMENTED_SPIDER_EYE);
        this.witherTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_WITHER, (Integer) resultDict.get("wither_cd"), null, this, uuid, sqliteId, Material.COAL);
        this.hungerTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_HUNGER, (Integer) resultDict.get("hunger_cd"), null, this, uuid, sqliteId, Material.BOWL);
        this.fatigueTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_FATIGUE, (Integer) resultDict.get("fatigue_cd"), null, this, uuid, sqliteId, Material.CHARCOAL);
        this.fallTimer = new ScoreboardClassItemTimer(ScoreboardData.BARD_SLOW_FALLING, (Integer) resultDict.get("fall_cd"), null, this, uuid, sqliteId, Material.RABBIT_FOOT);

        VariantHooks.handleVariantLogin(this, resultDict, p);

        sendDiscordLink(p);
        resumeCombatTag();
        // Reverted opple start
        this.oppleTimer = new ScoreboardTimer(ScoreboardData.OPPLE, (int) resultDict.get("opple_cd"), 0, this, uuid, sqliteId);
        this.totemTimer = new ScoreboardTimer(ScoreboardData.TOTEM, (int) resultDict.get("totem_cd"), 0, this, uuid, sqliteId);
        // Reverted opple end
        for (ItemStack i : p.getInventory().getContents()) {
            if (i != null && i.containsEnchantment(Enchantment.RIPTIDE)) {
                p.setPlayerWeather(WeatherType.DOWNFALL);
                p.sendMessage(getConsoleComponent("incoming client riptide downfall"));
                break;
            }
        }
        fetchExistingFaction(uuid)
                .thenAccept(optionalParty -> {
                    optionalParty
                            .ifPresentOrElse(
                                    party ->
                                            handleSetFaction(party, p),
                                    () ->
                                            handleSoloNameplateCreate(p.getScoreboard(), p));
                    upsertOnlinePlayer(p);
                });
    }

    @Override
    public AbstractPartyData[] getActiveMutableParty() {
        return mutableFaction[0] != null ? mutableFaction : super.getActiveMutableParty();
    }

    @Override
    public Stream<? extends AbstractPartyData> getCurrentParties() {
        return Stream.of(mutableNetworkParty[0], mutableFaction[0]).filter(Objects::nonNull);
    }

    @Override
    public void handleAbstractPartyLeave(UUID partyUUID) {
        super.handleAbstractPartyLeave(partyUUID);
        if (mutableFaction[0] instanceof AbstractPartyData party && party.uuid.equals(partyUUID)) {
            mutableFaction[0] = null;
            if (Bukkit.getPlayer(uuid) instanceof Player player)
                handleSoloNameplateCreate(player.getScoreboard(), player);
        }
    }

    public void handleSoloNameplateCreate(Scoreboard s, Player p) {
        handleNameplateReset(s); // TODO -> this makes teams that solos don't use

        handleSoloNameplates(s, Bukkit.getOnlinePlayers(), p);
    }
    public void handleSoloNameplates(Scoreboard s, Collection<? extends Player> collection, Player p) {
        Team neutrals = s.getTeam(NEUTRAL.name());
        Team taggedNeutrals = s.getTeam(NEUTRAL.taggedTeamName);
        Team solos = s.getTeam(SOLO.name());
        Team taggedSolos = s.getTeam(SOLO.taggedTeamName);

        for (Player p1 : collection) {
            PlayerData data1 = playerDataCache.get(p1);

            if (this.getIsArgTaggingMe(data1))
                p1.getScoreboard().getTeam(SOLO.taggedTeamName).addPlayer(p);
            else
                p1.getScoreboard().getTeam(SOLO.name()).addPlayer(p);


            if (data1.getActiveMutableParty()[0] instanceof FactionData factionData && factionData.getIsAbsolutelyRiskingRaidable()) {
                if (data1.getIsArgTaggingMe(this))
                    taggedNeutrals.addPlayer(p1);
                else
                    neutrals.addPlayer(p1);
            }
            else {
                if (data1.getIsArgTaggingMe(this))
                    taggedSolos.addPlayer(p1);
                else
                    solos.addPlayer(p1);
            }

        }
    }
    public CompletableFuture<Integer> fetchAddBalanceReturningNewBalance(int amount) {
        return fetchSqliteNonnullT(UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE, new Object[]{amount, sqliteId}, "current_balance", Integer.class);
    }
}
