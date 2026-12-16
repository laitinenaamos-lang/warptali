package com.example.warptalisman;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

final class WarpManager {
    private static final int WARP_TICKS = 100;
    private static final int SLOWNESS_AMPLIFIER = 4;
    private static final double MAX_STEP = 0.075;
    private static final int DARKNESS_AMPLIFIER = 19;
    private final Plugin plugin;
    private final Talisman talisman;
    private final Map<UUID, Warp> active = new HashMap<UUID, Warp>();
    private final Particle.DustOptions dustA = new Particle.DustOptions(Color.fromRGB((int)170, (int)60, (int)255), 1.0f);
    private final Particle.DustOptions dustB = new Particle.DustOptions(Color.fromRGB((int)225, (int)85, (int)255), 1.0f);

    WarpManager(Plugin plugin, Talisman talisman) {
        this.plugin = plugin;
        this.talisman = talisman;
    }

    boolean isWarping(Player player) {
        return this.active.containsKey(player.getUniqueId());
    }

    void start(Player player, Location location) {
        Warp warp = new Warp(player, location);
        this.active.put(player.getUniqueId(), warp);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 4, false, false, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 19, false, false, true));
        player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRIGGER, SoundCategory.PLAYERS, 1.0f, 1.0f);
        warp.task = Bukkit.getScheduler().runTaskTimer(this.plugin, () -> this.tick(warp), 1L, 1L);
    }

    private void tick(Warp warp) {
        Player player = warp.player;
        if (!player.isOnline() || player.isDead()) {
            this.end(player, false);
            return;
        }
        ++warp.ticks;
        this.particles(warp);
        if (warp.ticks >= 100) {
            this.finish(warp);
        }
    }

    private void finish(Warp warp) {
        Player player = warp.player;
        this.end(player, false);
        if (this.talisman.inCombat(player)) {
            player.sendMessage((Component)Component.text((String)"Warp failed: you entered combat.", (TextColor)NamedTextColor.RED));
            return;
        }
        if (warp.target.getWorld() == null) {
            return;
        }
        player.teleport(warp.target);
        warp.target.getWorld().playSound(warp.target, Sound.ENTITY_PLAYER_TELEPORT, 1.0f, 1.0f);
    }

    void interrupt(Player player) {
        if (this.end(player, true)) {
            player.sendMessage((Component)Component.text((String)"Your warp was interrupted!", (TextColor)NamedTextColor.RED));
        }
    }

    void cancel(Player player) {
        this.end(player, true);
    }

    void cancelAll() {
        for (Warp warp : new ArrayList<Warp>(this.active.values())) {
            this.end(warp.player, true);
        }
    }

    private boolean end(Player player, boolean bl) {
        Warp warp = this.active.remove(player.getUniqueId());
        if (warp == null) {
            return false;
        }
        if (warp.task != null) {
            warp.task.cancel();
        }
        if (bl) {
            player.removePotionEffect(PotionEffectType.SLOWNESS);
            player.removePotionEffect(PotionEffectType.DARKNESS);
            player.stopSound(Sound.BLOCK_PORTAL_TRIGGER);
        } else {
            player.removePotionEffect(PotionEffectType.SLOWNESS);
            player.removePotionEffect(PotionEffectType.DARKNESS);
        }
        return true;
    }

    private void particles(Warp warp) {
        double d;
        double d2;
        int n;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        Location location = warp.player.getLocation();
        World world = location.getWorld();
        if (world == null) {
            return;
        }
        double d3 = location.getX();
        double d4 = location.getY();
        double d5 = location.getZ();
        for (n = 0; n < 25; ++n) {
            d2 = threadLocalRandom.nextDouble() * Math.PI * 2.0;
            d = Math.sqrt(threadLocalRandom.nextDouble());
            double d6 = -1.0 + threadLocalRandom.nextDouble() * 1.8;
            world.spawnParticle(Particle.PORTAL, d3, d4, d5, 0, Math.cos(d2) * d, d6, Math.sin(d2) * d, 1.0);
        }
        for (n = 0; n < 2; ++n) {
            d2 = threadLocalRandom.nextDouble() * Math.PI * 2.0;
            d = Math.sqrt(threadLocalRandom.nextDouble());
            warp.motes.add(new double[]{Math.cos(d2) * d, 2.4, Math.sin(d2) * d});
        }
        Iterator<double[]> iterator = warp.motes.iterator();
        while (iterator.hasNext()) {
            double[] dArray = iterator.next();
            dArray[1] = dArray[1] - 0.05;
            if (dArray[1] < 0.0) {
                iterator.remove();
                continue;
            }
            Particle.DustOptions dustOptions = threadLocalRandom.nextBoolean() ? this.dustA : this.dustB;
            world.spawnParticle(Particle.DUST, d3 + dArray[0], d4 + dArray[1], d5 + dArray[2], 1, 0.0, 0.0, 0.0, 0.0, dustOptions);
        }
    }

    Location limitMove(Location location, Location location2) {
        double d;
        double d2 = location2.getX() - location.getX();
        double d3 = Math.sqrt(d2 * d2 + (d = location2.getZ() - location.getZ()) * d);
        if (d3 <= 0.075) {
            return null;
        }
        double d4 = 0.075 / d3;
        return new Location(location2.getWorld(), location.getX() + d2 * d4, location2.getY(), location.getZ() + d * d4, location2.getYaw(), location2.getPitch());
    }

    private static final class Warp {
        final Player player;
        final Location target;
        BukkitTask task;
        int ticks;
        final List<double[]> motes = new ArrayList<double[]>();

        Warp(Player player, Location location) {
            this.player = player;
            this.target = location;
        }
    }
}

