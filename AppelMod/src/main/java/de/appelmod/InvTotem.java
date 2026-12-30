package de.appelmod;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

/** Legt beim Öffnen des Inventars ein Totem in die leere Offhand. */
final class InvTotem {
    private static final int OFFHAND_BUTTON = 40;

    private InvTotem() {
    }

    static void refill(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null || mc.player.hasInfiniteMaterials()
                || !mc.player.getOffhandItem().isEmpty()) {
            return;
        }
        Inventory inv = mc.player.getInventory();
        int menuSlot = -1;
        // Erst das normale Inventar, damit Totems in der Hotbar möglichst liegen bleiben.
        for (int i = 9; i < 36 && menuSlot < 0; i++) {
            if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                menuSlot = i;
            }
        }
        for (int i = 0; i < 9 && menuSlot < 0; i++) {
            if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                menuSlot = 36 + i;
            }
        }
        if (menuSlot >= 0) {
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId,
                    menuSlot, OFFHAND_BUTTON, ClickType.SWAP, mc.player);
        }
    }
}
