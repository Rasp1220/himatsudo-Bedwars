package com.hcbedwars.player;

import com.hcbedwars.team.TeamColor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BedWarsPlayer {

    private final UUID uuid;
    private final String name;
    private TeamColor team;
    private boolean spectating = false;
    private int kills = 0;
    private int finalKills = 0;
    private int deaths = 0;
    private int bedsDestroyed = 0;
    private final List<Integer> quickBuySlots = new ArrayList<>();

    public BedWarsPlayer(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        initDefaultQuickBuy();
    }

    private void initDefaultQuickBuy() {
        for (int i = 0; i < 9; i++) quickBuySlots.add(-1);
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }

    public TeamColor getTeam() { return team; }
    public void setTeam(TeamColor team) { this.team = team; }

    public boolean isSpectating() { return spectating; }
    public void setSpectating(boolean spectating) { this.spectating = spectating; }

    public int getKills() { return kills; }
    public void addKill() { this.kills++; }

    public int getFinalKills() { return finalKills; }
    public void addFinalKill() { this.finalKills++; }

    public int getDeaths() { return deaths; }
    public void addDeath() { this.deaths++; }

    public int getBedsDestroyed() { return bedsDestroyed; }
    public void addBedDestroyed() { this.bedsDestroyed++; }

    public List<Integer> getQuickBuySlots() { return quickBuySlots; }

    public void setQuickBuySlot(int slot, int shopItemIndex) {
        if (slot >= 0 && slot < quickBuySlots.size()) {
            quickBuySlots.set(slot, shopItemIndex);
        }
    }
}
