package a2thx;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;

public class dontkickmewhenidie extends JavaPlugin {
    public static boolean isRecording = false;

    @Override
    public void onEnable() {
        // Register events
        getServer().getPluginManager().registerEvents(new DeathHandler(), this);

        // Register commands
        getCommand("disableChat").setExecutor(new DisableChatAndLeaveMessages());
    }

    public static class DeathHandler implements Listener {
        @EventHandler
        public void onPlayerDeath(PlayerDeathEvent event) {
            Player player = event.getEntity();
            if (isRecording) {
                event.setDeathMessage(null);
                Bukkit.broadcastMessage(ChatColor.YELLOW + player.getName() + " left the game.");
                player.setGameMode(GameMode.SPECTATOR);
            }
        }

        @EventHandler
        public void onPlayerQuit(PlayerQuitEvent event) {
            Player player = event.getPlayer();
            if (isRecording) {
                event.setQuitMessage(null);
                player.setGameMode(GameMode.SPECTATOR);
            }
        }

        @EventHandler
        public void onPlayerChat(AsyncPlayerChatEvent event) {
            if (isRecording) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(ChatColor.RED + "Chat is currently disabled!");
            }
        }
    }

    public static class DisableChatAndLeaveMessages implements CommandExecutor {
        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "This command can only be executed by a player.");
                return true;
            }
            Player player = (Player) sender;
            if (!player.hasPermission("disablechat.use") && !player.isOp()) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                        new TextComponent(ChatColor.RED + "You dont have permission to use this command"));
                return false;
            }
            isRecording = !isRecording;
            if (isRecording) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                        new TextComponent(ChatColor.RED + " leave and chat messages disabled"));
            } else {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                        new TextComponent(ChatColor.GREEN + " leave and chat messages enabled"));
            }
            return true;
        }
    }
}