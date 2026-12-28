package com.notpatch.nOrder.manager;

import com.notpatch.nOrder.NOrder;
import com.notpatch.nOrder.gui.DynamicMenu;
import com.notpatch.nOrder.gui.MainOrderMenu;
import com.notpatch.nOrder.gui.YourOrdersMenu;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class DynamicMenuManager {

    private final NOrder main;
    private final Map<String, ConfigurationSection> menus = new HashMap<>();

    public DynamicMenuManager(NOrder main) {
        this.main = main;
        loadMenus();
    }

    public void loadMenus() {
        menus.clear();
        ConfigurationSection root = main.getConfigurationManager().getMenuConfiguration()
                .getConfiguration().getConfigurationSection("dynamic-menus");
        if (root == null) return;

        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section != null) menus.put(id, section);
        }
    }

    public boolean hasMenu(String id) {
        return menus.containsKey(id);
    }

    public ConfigurationSection getMenuConfig(String id) {
        return menus.get(id);
    }

    public void openMenuById(Player player, String id) {
        if (id == null || id.isEmpty() || id.equalsIgnoreCase("none")) return;

        main.getMorePaperLib().scheduling().entitySpecificScheduler(player).run(() -> {
            switch (id) {
                case "main-orders" -> new MainOrderMenu(player).open(player);
                case "your-orders" -> new YourOrdersMenu(player).open(player);
                case "new-order" -> main.getNewOrderMenuManager().getOrCreateMenu(player).open(player);
                default -> {
                    if (hasMenu(id)) new DynamicMenu(id, getMenuConfig(id)).open(player);
                    else main.getLogger().warning("Unknown menu id: " + id);
                }
            }
        }, null);
    }
}
