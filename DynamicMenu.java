package com.notpatch.nOrder.gui;

import com.notpatch.nOrder.NOrder;
import com.notpatch.nOrder.util.ItemStackHelper;
import com.notpatch.nlib.fastinv.FastInv;
import com.notpatch.nlib.util.ColorUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

public class DynamicMenu extends FastInv {

    private final boolean backOnClose;
    private final String parentMenuId;
    private boolean closedByAction = false;

    public DynamicMenu(String id, ConfigurationSection config) {
        super(config.getInt("size", 27), ColorUtil.hexColor(config.getString("title", id)));
        this.backOnClose = config.getBoolean("back-on-close", false);
        this.parentMenuId = config.getString("parent-menu-id");

        ConfigurationSection items = config.getConfigurationSection("items");
        if (items == null) return;

        for (String key : items.getKeys(false)) {
            ConfigurationSection section = items.getConfigurationSection(key);
            if (section == null) continue;

            ItemStack item = ItemStackHelper.fromSection(section);
            String action = section.getString("action");

            Object raw = section.contains("slots") ? section.get("slots") : section.get("slot");
            if (raw == null) continue;

            for (String part : raw.toString().replaceAll("[\\[\\] ]", "").split(",")) {
                if (part.isEmpty()) continue;
                String[] range = part.split("-");
                int from = Integer.parseInt(range[0]);
                int to = Integer.parseInt(range[range.length - 1]);

                for (int slot = from; slot <= to && slot < getInventory().getSize(); slot++) {
                    setItem(slot, item, e -> {
                        if (action == null) return;
                        Player player = (Player) e.getWhoClicked();
                        closedByAction = true;
                        player.closeInventory();
                        if (action.equals("back")) {
                            NOrder.getInstance().getDynamicMenuManager().openMenuById(player, parentMenuId);
                        } else {
                            NOrder.getInstance().getDynamicMenuManager().openMenuById(player, action);
                        }
                    });
                }
            }
        }
    }

    @Override
    protected void onClose(InventoryCloseEvent event) {
        if (closedByAction || !backOnClose) return;
        NOrder.getInstance().getDynamicMenuManager().openMenuById((Player) event.getPlayer(), parentMenuId);
    }
}
