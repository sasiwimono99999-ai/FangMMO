
package me.fang.mmo;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class FangMMO extends JavaPlugin
        implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager()
                .registerEvents(this, this);

        getLogger().info("FangMMO enabled!");
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    private String path(Player player) {
        return "players." + player.getUniqueId();
    }

    private int getLevel(Player player) {
        return getConfig().getInt(
                path(player) + ".level", 1
        );
    }

    private long getExp(Player player) {
        return getConfig().getLong(
                path(player) + ".exp", 0
        );
    }

    // EXP เริ่มต้น 200 และเพิ่ม 3 เท่าทุกเลเวล
    private long requiredExp(int level) {
        long exp = 200;

        for (int i = 1; i < level; i++) {
            if (exp > Long.MAX_VALUE / 3) {
                return Long.MAX_VALUE;
            }
            exp *= 3;
        }

        return exp;
    }

    private void addExp(Player player, long amount) {
        int level = getLevel(player);
        long exp = getExp(player) + amount;

        while (exp >= requiredExp(level)) {
            long needed = requiredExp(level);

            if (needed == Long.MAX_VALUE) break;

            exp -= needed;
            level++;

            player.sendMessage(
                ChatColor.LIGHT_PURPLE
                + "LEVEL UP! Level " + level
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

        addExp(killer, 10);

        killer.sendMessage(
            ChatColor.GREEN + "+10 EXP"
        );
    }

    // สร้างจุดวาร์ป
    private void setWarp(Player player, String name) {
        getConfig().set(
            "warps." + name,
            player.getLocation()
        );

        saveConfig();

        player.sendMessage(
            ChatColor.GREEN + "Created warp: " + name
        );
    }

    // วาร์ปไปยังจุดที่กำหนด
    private void teleportWarp(Player player, String name) {
        Location location = getConfig().getLocation(
            "warps." + name
        );

        if (location == null || location.getWorld() == null) {
            player.sendMessage(
                ChatColor.RED + "Warp not found!"
            );
            return;
        }

        player.teleport(location);

        player.sendMessage(
            ChatColor.GREEN + "Teleported to " + name
        );
    }

    // แสดงรายการวาร์ป
    private void listWarps(Player player) {
        if (getConfig().getConfigurationSection("warps") == null) {
            player.sendMessage("No warps available.");
            return;
        }

        List<String> warps = new ArrayList<>(
            getConfig().getConfigurationSection("warps")
                    .getKeys(false)
        );

        player.sendMessage(
            ChatColor.LIGHT_PURPLE + "===== WARPS ====="
        );

        player.sendMessage(
            ChatColor.YELLOW + String.join(", ", warps)
        );
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        String cmd = command.getName().toLowerCase();

        if (!(sender instanceof Player)) {
            sender.sendMessage("Players only!");
            return true;
        }

        Player player = (Player) sender;

        if (cmd.equals("level")) {
            int level = getLevel(player);
            long exp = getExp(player);

            player.sendMessage(
                ChatColor.LIGHT_PURPLE + "===== FANG MMO ====="
            );

            player.sendMessage(
                ChatColor.YELLOW + "Level: " + level
            );

            player.sendMessage(
                ChatColor.GREEN + "EXP: " + exp
                + " / " + requiredExp(level)
            );

            return true;
        }

        if (cmd.equals("warp")) {
            if (args.length == 0) {
                listWarps(player);
                return true;
            }

            teleportWarp(player, args[0].toLowerCase());
            return true;
        }

        if (cmd.equals("setwarp")) {
            if (!player.hasPermission("fangmmo.setwarp")) {
                player.sendMessage(
                    ChatColor.RED + "No permission!"
                );
                return true;
            }

            if (args.length != 1) {
                player.sendMessage("/setwarp <name>");
                return true;
            }

            setWarp(player, args[0].toLowerCase());
            return true;
        }

        if (cmd.equals("delwarp")) {
            if (!player.hasPermission("fangmmo.setwarp")) {
                player.sendMessage(
                    ChatColor.RED + "No permission!"
                );
                return true;
            }

            if (args.length != 1) {
                player.sendMessage("/delwarp <name>");
                return true;
            }

            String name = args[0].toLowerCase();
            String path = "warps." + name;

            if (!getConfig().contains(path)) {
                player.sendMessage("Warp not found!");
                return true;
            }

            getConfig().set(path, null);
            saveConfig();

            player.sendMessage(
                ChatColor.GREEN + "Deleted warp: " + name
            );

            return true;
        }

        return false;
    }
                }
