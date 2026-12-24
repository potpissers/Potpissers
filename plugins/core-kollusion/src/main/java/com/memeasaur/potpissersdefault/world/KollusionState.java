package com.memeasaur.potpissersdefault.world;

import com.memeasaur.database.postgres.Routines;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.postgres;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import java.util.*;
import static com.memeasaur.potpissersdefault.server.ServerState.MODE_JOIN_MESSAGES;

// State only kollusion and minez have. PotpissersDefault has what every mode shares.
public class KollusionState {
    public static final List<Component> KOLLUSION_JOIN_MESSAGES = MODE_JOIN_MESSAGES.getOrDefault("kollusion", List.of());

    public static HashMap<UUID, ItemStack[]> playerZombiesMap = new HashMap<>();

    public static Player grenadeExplosion = null; // single-threading
    public static HashMap<LocationCoordinate, Zombie> naturallySpawnedGiants = new HashMap<>();
    public static HashSet<Player> giantStomp = null;

    public static final Integer MINEZ_SERVER_ID;
    static { // TODO -> method-ize this
        MINEZ_SERVER_ID = Routines.upsertServerReturnData(postgres(), "mz", "").get(0).getServerId();
    }
}
