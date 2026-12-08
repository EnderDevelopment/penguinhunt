package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Penguin Mob plugin entry point. Wires the manager, command and vote listener together.
 */
public final class Main extends JavaPlugin {

    private PenguinManager manager;
    private PenguinCommand command;

    @Override
    public void onEnable() {
        manager = new PenguinManager(this);
        command = new PenguinCommand(this, manager);

        manager.start();
        getCommand("penguin").setExecutor(command);
        getCommand("penguinvote").setExecutor(command);
        getLogger().info("Penguin Mob enabled: penguins waddle and hunt fish!");
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.stop();
        }
        getLogger().info("Penguin Mob disabled.");
    }

    public PenguinManager getManager() {
        return manager;
    }
}
