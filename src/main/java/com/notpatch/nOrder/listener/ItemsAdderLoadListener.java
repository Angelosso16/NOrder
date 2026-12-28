package com.notpatch.nOrder.listener;

import com.notpatch.nOrder.Settings;
import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ItemsAdderLoadListener implements Listener {

    // ItemsAdder loads its items after startup and again on /iareload and /iazip
    @EventHandler
    public void onItemsLoaded(ItemsAdderLoadDataEvent event) {
        Settings.loadCustomItems();
    }
}
