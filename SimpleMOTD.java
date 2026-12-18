// Author: Kazet
package com.simplemotd;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;

public class SimpleMOTD extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private String apply(String s, int online, int max) {
        return s.replace("[ONLINEPLAYER]", String.valueOf(online))
                .replace("[MAXPLAYER]", String.valueOf(max))
                .replace("[DISCORD]", getConfig().getString("discord", ""))
                .replace("[VERSION]", getConfig().getString("version", ""));
    }

    @EventHandler
    public void onPing(PaperServerListPingEvent e) {
        int online = e.getNumPlayers();
        int max = e.getMaxPlayers();

        List<String> motd = getConfig().getStringList("motd");
        if (!motd.isEmpty()) {
            String text = apply(String.join("\n", motd), online, max);
            e.motd(LegacyComponentSerializer.legacyAmpersand().deserialize(text));
        }

        if (getConfig().getBoolean("hover.enabled", true)) {
            var sample = e.getPlayerSample();
            sample.clear();
            for (String line : getConfig().getStringList("hover.lines")) {
                String colored = ChatColor.translateAlternateColorCodes('&', apply(line, online, max));
                sample.add(Bukkit.createProfile(UUID.randomUUID(), colored));
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("simplemotd.reload")) {
                sender.sendMessage(ChatColor.RED + "Kamu tidak punya izin.");
                return true;
            }
            reloadConfig();
            sender.sendMessage(ChatColor.GREEN + "SimpleMOTD config di-reload.");
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "Pakai: /simplemotd reload");
        return true;
    }
}
