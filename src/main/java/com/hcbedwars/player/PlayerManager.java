package com.hcbedwars.player;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerManager {

    private final Map<UUID, BedWarsPlayer> players = new HashMap<>();

    public BedWarsPlayer getOrCreate(Player player) {
        return players.computeIfAbsent(player.getUniqueId(),
                uuid -> new BedWarsPlayer(uuid, player.getName()));
    }

    public BedWarsPlayer get(UUID uuid) { return players.get(uuid); }

    public BedWarsPlayer get(Player player) { return players.get(player.getUniqueId()); }

    public void remove(UUID uuid) { players.remove(uuid); }

    public Collection<BedWarsPlayer> getAll() { return players.values(); }

    public void clearAll() { players.clear(); }
}
