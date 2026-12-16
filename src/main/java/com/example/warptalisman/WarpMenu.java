package com.example.warptalisman;

import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

final class WarpMenu
implements InventoryHolder {
    static final int SIZE = 27; // full chest: filler row, options row, filler row
    /** Custom model data of the filler texture (hotbar_selection) in SantPack2. */
    private static final int FILLER_MODEL = 204;
    private static final Style NAME = Style.style((StyleBuilderApplicable[])new StyleBuilderApplicable[]{NamedTextColor.WHITE, TextDecoration.BOLD, TextDecoration.ITALIC.withState(false)});
    private static final Style COST = Style.style((StyleBuilderApplicable[])new StyleBuilderApplicable[]{NamedTextColor.RED, TextDecoration.ITALIC.withState(false)});
    final int talismanSlot;
    private final Inventory inventory;

    WarpMenu(int n, ItemStack itemStack, Talisman talisman) {
        this.talismanSlot = n;
        this.inventory = Bukkit.createInventory((InventoryHolder)this, (int)SIZE, WarpMenu.title());
        ItemStack filler = WarpMenu.filler();
        for (int i = 0; i < SIZE; ++i) {
            this.inventory.setItem(i, filler.clone());
        }
        int n2 = talisman.max(itemStack);
        int n3 = talisman.remaining(itemStack);
        for (Destination destination : Destination.values()) {
            this.inventory.setItem(destination.slot, WarpMenu.icon(destination, n2, n3));
        }
    }

    /**
     * Title trick: SantPack2's santpack:gui font draws a gray panel over the filler slots,
     * so only the four option slots look like slots. Needs the resource pack.
     */
    private static Component title() {
        return Component.text("\uF801\uE001\uF802", NamedTextColor.WHITE)
                .font(Key.key("santpack", "gui"))
                .append(Component.text("Pick Location", Talisman.FAT_MAGENTA).font(Key.key("minecraft", "default")));
    }

    private static ItemStack filler() {
        ItemStack stack = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(" "));
        meta.setHideTooltip(true);
        meta.setMaxStackSize(Integer.valueOf(1));
        meta.setCustomModelData(Integer.valueOf(FILLER_MODEL));
        stack.setItemMeta(meta);
        return stack;
    }

    private static ItemStack icon(Destination destination, int n, int n2) {
        ItemStack itemStack = new ItemStack(destination.icon);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.displayName((Component)Component.text((String)destination.label, (Style)NAME));
        itemMeta.lore(List.of(Component.text((String)("Costs " + destination.cost + " durability"), (Style)COST)));
        itemMeta.setMaxStackSize(Integer.valueOf(1));
        if (itemMeta instanceof Damageable) {
            Damageable damageable = (Damageable)itemMeta;
            int n3 = Math.max(0, n2 - destination.cost);
            damageable.setMaxDamage(Integer.valueOf(n));
            damageable.setDamage(n - n3);
        }
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public Inventory getInventory() {
        return this.inventory;
    }
}

