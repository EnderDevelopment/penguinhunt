package com.enderdevelopment.plugin;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;

/**
 * One penguin built from an invisible armor stand wearing the penguin skin.
 * It waddles side to side and hunts nearby fish when it gets hungry.
 */
public final class Penguin {

    private record FishTarget(EntityType type, String name) {
    }

    private static final List<FishTarget> FISH_TARGETS = List.of(
            new FishTarget(EntityType.COD, "cod"),
            new FishTarget(EntityType.SALMON, "salmon"),
            new FishTarget(EntityType.TROPICAL_FISH, "tropical fish"));

    private static final double HUNT_SPEED = 0.18;

    private final Main plugin;
    private final ArmorStand body;
    private final ArmorStand head;
    private final UUID id;

    private int age;
    private int hunger = 200;
    private UUID fishTarget;
    private double waddlePhase;
    private float faceYaw;
    private boolean hunting;

    Penguin(Main plugin, Location loc) {
        this.plugin = plugin;
        World world = loc.getWorld();
        this.body = (ArmorStand) world.spawnEntity(loc, EntityType.ARMOR_STAND);
        this.head = (ArmorStand) world.spawnEntity(loc.clone().add(0, 1.35, 0), EntityType.ARMOR_STAND);
        this.id = body.getUniqueId();
        setup(body, false);
        setup(head, true);
        body.getEquipment().setHelmet(PenguinSkins.penguinBody(), false);
        body.getEquipment().setChestplate(PenguinSkins.penguinBelly(), false);
        body.getEquipment().setBoots(PenguinSkins.penguinFeet(), false);
        head.getEquipment().setHelmet(PenguinSkins.penguinHead(), false);
        this.faceYaw = loc.getYaw();
    }

    private void setup(ArmorStand stand, boolean small) {
        stand.setGravity(false);
        stand.setVisible(false);
        stand.setInvulnerable(true);
        stand.setCollidable(false);
        stand.setSilent(true);
        stand.setPersistent(false);
        stand.setSmall(small);
        stand.setMarker(small);
    }

    public UUID id() {
        return id;
    }

    public Location location() {
        return body.getLocation();
    }

    public int getAge() {
        return age;
    }

    public boolean isHunting() {
        return hunting;
    }

    public boolean isDead() {
        return !body.isValid() || body.isDead();
    }

    public boolean isEntity(UUID uuid) {
        return body.getUniqueId().equals(uuid) || head.getUniqueId().equals(uuid);
    }

    public void tick() {
        if (isDead()) {
            return;
        }
        age++;
        hunger--;
        faceYaw = body.getLocation().getYaw();
        updateHunger();
        waddle();
        settleOnGround();
    }

    public void remove() {
        body.remove();
        head.remove();
    }

    private void updateHunger() {
        if (hunger <= 0 && fishTarget == null) {
            LivingEntity fish = findFish();
            if (fish != null) {
                fishTarget = fish.getUniqueId();
                hunting = true;
            } else {
                hunger = 100;
            }
        }
        if (fishTarget != null) {
            LivingEntity fish = findEntity(fishTarget);
            if (fish == null || !fish.isValid() || fish.isDead()) {
                fishTarget = null;
                hunting = false;
                hunger = 200;
            } else {
                chase(fish);
            }
        }
    }

    private LivingEntity findFish() {
        double best = Double.MAX_VALUE;
        LivingEntity bestEntity = null;
        for (Entity e : body.getNearbyEntities(10, 5, 10)) {
            if (!(e instanceof LivingEntity living)) {
                continue;
            }
            for (FishTarget target : FISH_TARGETS) {
                if (e.getType() == target.type()) {
                    double d = body.getLocation().distanceSquared(e.getLocation());
                    if (d < best) {
                        best = d;
                        bestEntity = living;
                    }
                }
            }
        }
        return bestEntity;
    }

    private LivingEntity findEntity(UUID uuid) {
        for (Entity e : body.getNearbyEntities(16, 16, 16)) {
            if (e.getUniqueId().equals(uuid) && e instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    private void chase(LivingEntity fish) {
        Location from = body.getLocation();
        Location to = fish.getLocation();
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double dist = Math.hypot(dx, dz);
        if (dist < 0.7) {
            eatFish(fish);
            return;
        }
        Vector step = new Vector(dx / dist * HUNT_SPEED, 0, dz / dist * HUNT_SPEED);
        Location next = from.clone().add(step);
        org.bukkit.block.Block ground = next.clone().subtract(0, 1, 0).getBlock();
        org.bukkit.block.Block feet = next.getBlock();
        if (ground.isSolid() && !feet.isSolid()) {
            faceYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            body.teleport(next);
            body.setRotation(faceYaw, 0.0f);
        } else {
            hunting = false;
            fishTarget = null;
            hunger = 200;
        }
    }

    private void eatFish(LivingEntity fish) {
        fish.remove();
        fishTarget = null;
        hunting = false;
        hunger = 600;
        Location loc = body.getLocation();
        World world = loc.getWorld();
        world.playSound(loc, Sound.ENTITY_DOLPHIN_EAT, 1.0f, 1.0f);
        world.spawnParticle(Particle.HEART, loc.clone().add(0, 1.9, 0), 1, 0.2, 0.2, 0.2, 0);
    }

    private void waddle() {
        waddlePhase += hunting ? 0.35 : 0.12;
        if (waddlePhase > Math.PI * 2) {
            waddlePhase -= Math.PI * 2;
        }
        float roll = hunting ? (float) (Math.sin(waddlePhase) * 12.0) : (float) (Math.sin(waddlePhase) * 3.0);
        body.setRotation(faceYaw, roll);
        double bob = hunting ? 0.06 : 0.02;
        head.teleport(body.getLocation().add(0, 1.35 + Math.abs(Math.sin(waddlePhase)) * bob, 0));
    }

    private void settleOnGround() {
        Location loc = body.getLocation();
        org.bukkit.block.Block below = loc.getBlock().getRelative(org.bukkit.block.BlockFace.DOWN);
        double surface = below.getY() + 1.0;
        if (!below.isSolid() && loc.getY() > surface - 3.0) {
            Location fall = loc.clone();
            fall.setY(Math.max(loc.getY() - 0.3, surface - 3.0));
            body.teleport(fall);
        } else if (below.isSolid() && Math.abs(loc.getY() - surface) > 0.01) {
            Location snap = loc.clone();
            snap.setY(surface);
            body.teleport(snap);
        }
    }
}
