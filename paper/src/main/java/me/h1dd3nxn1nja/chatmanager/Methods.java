package me.h1dd3nxn1nja.chatmanager;

import com.ryderbelserion.chatmanager.enums.Files;
import com.ryderbelserion.fusion.kyori.api.constants.ModSupport;
import com.ryderbelserion.fusion.kyori.api.mods.ModRegistry;
import com.ryderbelserion.fusion.paper.internal.configurate.CommentedConfigurationNode;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Methods {

	@NotNull
	private static final ChatManager plugin = ChatManager.get();

	private static final Server server = plugin.getServer();

	private static final ModRegistry modManager = plugin.getModManager();

	public static void playSound(final CommentedConfigurationNode config, final String... path) {
		final boolean isEnabled = config.node(path, "toggle").getBoolean(false);

		if (isEnabled) {
			for (final Player online : server.getOnlinePlayers()) {
				playSound(online, config, path);
			}
		}
	}

	public static void playSound(final Player player, final CommentedConfigurationNode config, final String... path) {
		String sound = config.node(path, "value").getString("");

		if (sound.isEmpty()) return;

		boolean isEnabled = config.node(path, "toggle").getBoolean(false);
		double volume = config.node(path, "volume").getDouble(1.0);
		double pitch = config.node(path, "pitch").getDouble(1.0);

		if (isEnabled) {
			player.playSound(player.getLocation(), Sound.valueOf(sound), (float) volume, (float) pitch);
		}
	}

	public static String color(final String message) {
		Matcher matcher = Pattern.compile("#[a-fA-F\\d]{6}").matcher(message);
		StringBuilder buffer = new StringBuilder();

		while (matcher.find()) {
			matcher.appendReplacement(buffer, net.md_5.bungee.api.ChatColor.of(matcher.group()).toString());
		}

		return org.bukkit.ChatColor.translateAlternateColorCodes('&', matcher.appendTail(buffer).toString());
	}
	
	public static String getPrefix() {
		return color(Files.MESSAGES.getConfiguration().node("Messages", "Prefix").getString("&b[&6ChatManager&b] &r"));
	}
	
	public static void tellConsole(final String message, final boolean prefix) {
		sendMessage(server.getConsoleSender(), message, prefix);
	}
	
	public static boolean inRange(final UUID uuid, final UUID receiver, final int radius) {
		Player player = server.getPlayer(uuid);
		Player other = server.getPlayer(receiver);

		if (other.getLocation().getWorld().equals(player.getLocation().getWorld())) {
			return other.getLocation().distanceSquared(player.getLocation()) <= radius * radius;
		}

		return false;
	}
	
	public static boolean inWorld(final UUID uuid, final UUID receiver) {
		Player player = server.getPlayer(uuid);
		Player other = server.getPlayer(receiver);

		return other.getLocation().getWorld().equals(player.getLocation().getWorld());
	}

	public static void sendMessage(final CommandSender commandSender, final String message, final boolean ignorePrefix) {
		sendMessage(commandSender, getPrefix(), message, ignorePrefix, false, true);
	}

	public static void sendMessage(final CommandSender commandSender, final String prefix, final String message, final boolean ignorePrefix) {
		sendMessage(commandSender, prefix, message, ignorePrefix, false, true);
	}

	public static void sendMessage(final CommandSender commandSender, final String prefix, final String message, final boolean ignorePrefix, final boolean isStaffChat, final boolean parsePapi) {
		if (message == null || message.isEmpty()) return;

		if (commandSender instanceof Player player) {
			player.sendMessage(placeholders(isStaffChat, ignorePrefix, parsePapi, prefix, player, message));

			return;
		}

		commandSender.sendMessage(placeholders(ignorePrefix, prefix, commandSender, message));
	}

	public static void sendMessage(final CommandSender commandSender, final String message) {
		sendMessage(commandSender, "", message, true, true, true);
	}

	public static void broadcast(final Player player, final String message) {
		if (message == null || message.isEmpty()) return;

		server.broadcastMessage(placeholders(getPrefix().isEmpty(), player, color(message)));
	}

	public static String placeholders(final boolean isStaffChat, final boolean ignorePrefix, final boolean parsePapi, final String prefix, final CommandSender sender, final String message) {
		String clonedMessage = message;

		if (!ignorePrefix) {
			clonedMessage = clonedMessage.replace("{Prefix}", prefix).replaceAll("\\{prefix}", prefix);
		}

		if (sender instanceof Player player) {
			if (parsePapi && modManager.getMod(ModSupport.placeholder_api).isEnabled()) {
				clonedMessage = PlaceholderAPI.setPlaceholders(player, clonedMessage);
			}

			if (isStaffChat) {
				return color(clonedMessage);
			}

			return color(clonedMessage.replaceAll("\\{player}", player.getName()));
		}

		return color(clonedMessage);
	}

	public static String placeholders(final boolean ignorePrefix, final String prefix, final CommandSender sender, final String message) {
		return placeholders(false, ignorePrefix, true, prefix, sender, message);
	}

	public static String placeholders(boolean ignorePrefix, final CommandSender sender, final String message) {
		return placeholders(false, ignorePrefix, true, getPrefix(), sender, message);
	}
}