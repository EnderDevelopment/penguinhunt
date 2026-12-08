package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Keeps track of all penguins and the mob vote. Penguins tick through one
 * repeating scheduler task run by this manager.
 */
public final class PenguinManager {

    private final Main plugin;
    private final Map<UUID, Penguin> penguins = new HashMap<>();
    private final Map<UUID, String> votes = new HashMap<>();
    private final List<BukkitTask> tasks = new ArrayList<>();

    public PenguinManager(Main plugin) {
        this.plugin = plugin;
    }

    public void start() {
        BukkitTask tick = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Penguin p : snapshot()) {
                p.tick();
            }
            cleanup();
        }, 20L, 2L);
        tasks.add(tick);
    }

    public void stop() {
        for (BukkitTask task : tasks) {
            task.cancel();
        }
        tasks.clear();
    }

    public Penguin spawnPenguin(Location loc) {
        World world = loc.getWorld();
        if (world == null) {
            return null;
        }
        Penguin penguin = new Penguin(plugin, loc);
        penguins.put(penguin.id(), penguin);
        return penguin;
    }

    public int spawnColony(Location center, int size) {
        int count = 0;
        for (int i = 0; i < size; i++) {
            double angle = ThreadLocalRandom.current().nextDouble(Math.PI * 2);
            double radius = 2 + ThreadLocalRandom.current().nextDouble(4);
            double x = center.getX() + Math.cos(angle) * radius;
            double z = center.getZ() + Math.sin(angle) * radius;
            Location at = new Location(center.getWorld(), x, center.getY(), z);
            if (spawnPenguin(at) != null) {
                count++;
            }
        }
        return count;
    }

    public boolean castVote(UUID playerId, String name) {
        if (votes.containsKey(playerId)) {
            return false;
        }
        votes.put(playerId, name);
        return true;
    }

    public int votes() {
        return votes.size();
    }

    public void resetVotes() {
        votes.clear();
    }

    public int count() {
        return penguins.size();
    }

    public void clearAll() {
        for (Penguin p : snapshot()) {
            p.remove();
        }
        penguins.clear();
    }

    public Collection<Penguin> all() {
        return penguins.values();
    }

    private List<Penguin> snapshot() {
        return new ArrayList<>(penguins.values());
    }

    private void cleanup() {
        Iterator<Map.Entry<UUID, Penguin>> it = penguins.entrySet().iterator();
        while (it.hasNext()) {
            Penguin p = it.next().getValue();
            if (p.isDead()) {
                it.remove();
            }
        }
    }
}
