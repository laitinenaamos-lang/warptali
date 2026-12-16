package com.example.warptalisman;

import org.bukkit.Material;

enum Destination {
    AETHER(10, Material.GLOWSTONE, "Aether", 5, false),
    SPAWN_POINT(12, Material.WHITE_BED, "Spawn Point", 10, true),
    LAND_SPAWN(14, Material.GRASS_BLOCK, "Land Spawn", 10, false),
    DEATH_POINT(16, Material.TOTEM_OF_UNDYING, "Death Point", 20, true);

    final int slot;
    final Material icon;
    final String label;
    final int cost;
    final boolean active;

    private Destination(int n2, Material material, String string2, int n3, boolean bl) {
        this.slot = n2;
        this.icon = material;
        this.label = string2;
        this.cost = n3;
        this.active = bl;
    }

    static Destination bySlot(int n) {
        for (Destination destination : Destination.values()) {
            if (destination.slot != n) continue;
            return destination;
        }
        return null;
    }
}

