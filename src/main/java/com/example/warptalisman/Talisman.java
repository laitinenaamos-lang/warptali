package com.example.warptalisman;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

final class Talisman {
    static final Material MATERIAL = Material.WARPED_FUNGUS_ON_A_STICK;
    static final int MODEL = 200;
    private static final String COMBAT_KEY = "combatsystem_combat_until";
    static final Style FAT_MAGENTA = Style.style((StyleBuilderApplicable[])new StyleBuilderApplicable[]{NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD, TextDecoration.ITALIC.withState(false)});
    private final NamespacedKey key;

    Talisman(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "warp_talisman");
    }

    ItemStack create() {
        ItemStack itemStack = new ItemStack(MATERIAL);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.displayName((Component)Component.text((String)"Warp Talisman", (Style)FAT_MAGENTA));
        itemMeta.setCustomModelData(Integer.valueOf(200));
        itemMeta.getPersistentDataContainer().set(this.key, PersistentDataType.BYTE, (byte) 1);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    boolean is(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() != MATERIAL || !itemStack.hasItemMeta()) {
            return false;
        }
        return itemStack.getItemMeta().getPersistentDataContainer().has(this.key, PersistentDataType.BYTE);
    }

    int max(ItemStack itemStack) {
        Damageable damageable;
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta instanceof Damageable && (damageable = (Damageable)itemMeta).hasMaxDamage()) {
            return damageable.getMaxDamage();
        }
        return itemStack.getType().getMaxDurability();
    }

    int remaining(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof Damageable)) {
            return 0;
        }
        Damageable damageable = (Damageable)itemMeta;
        return this.max(itemStack) - damageable.getDamage();
    }

    void drain(Player player, int n, int n2) {
        PlayerInventory playerInventory = player.getInventory();
        ItemStack itemStack = playerInventory.getItem(n);
        if (!this.is(itemStack)) {
            return;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof Damageable)) {
            return;
        }
        Damageable damageable = (Damageable)itemMeta;
        int n3 = damageable.getDamage() + n2;
        if (n3 >= this.max(itemStack)) {
            playerInventory.setItem(n, null);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 1.0f);
        } else {
            damageable.setDamage(n3);
            itemStack.setItemMeta(itemMeta);
        }
    }

    boolean inCombat(Player player) {
        long l = System.currentTimeMillis();
        for (MetadataValue metadataValue : player.getMetadata(COMBAT_KEY)) {
            try {
                if (metadataValue.asLong() <= l) continue;
                return true;
            }
            catch (RuntimeException runtimeException) {
            }
        }
        return false;
    }
}

