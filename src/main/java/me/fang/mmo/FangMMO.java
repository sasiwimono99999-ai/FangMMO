
package me.fang.mmo;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class FangMMO extends JavaPlugin
        implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager()
                .registerEvents(this, this);

        getLogger().info("FangMMO is enabled!");
    }

    @Override
    public void onDisable() {
        saveConfig();
        getLogger().info("FangMMO is disabled!");
    }

    private String path(Player player) {
        return "players." + player.getUniqueId();
    }

    private int getLevel(Player player) {
        return getConfig().getInt(
                path(player) + ".level", 1
        );
    }

    private int getExp(Player player) {
        return getConfig().getInt(
                path(player) + ".exp", 0
        );
    }

    private void addExp(Player player, int amount) {
        int level = getLevel(player);
        int exp = getExp(player) + amount;

        while (exp >= level * 100) {
            exp -= level * 100;
            level++;

            player.sendMessage(
                ChatColor.LIGHT_PURPLE
                + "LEVEL UP! Now Level " + level
            );
        }

        getConfig().set(path(player) + ".level", level);
        getConfig().set(path(player) + ".exp", exp);

        saveConfig();
    }

    @EventHandler
    public void onMonsterKill(EntityDeathEvent event) {

        Player killer = event.getEntity().getKiller();

        if (killer == null) return;

        if (!(event.getEntity() instanceof Monster)) return;

        int reward = 10;

        addExp(killer, reward);

        killer.sendMessage(
            ChatColor.GREEN + "+ " + reward + " EXP"
        );
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (command.getName().equalsIgnoreCase("level")) {

            if (!(sender instanceof Player)) {
                sender.sendMessage("Players only!");
                return true;
            }

            Player player = (Player) sender;

            int level = getLevel(player);
            int exp = getExp(player);
            int required = level * 100;

            player.sendMessage(
                ChatColor.LIGHT_PURPLE
                + "===== FANG MMO ====="
            );

            player.sendMessage(
                ChatColor.YELLOW
                + "Level: " + level
            );

            player.sendMessage(
                ChatColor.GREEN
                + "EXP: " + exp + " / " + required
            );

            return true;
        }

        return false;
    }
        }
