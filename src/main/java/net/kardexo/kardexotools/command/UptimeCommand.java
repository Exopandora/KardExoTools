package net.kardexo.kardexotools.command;

import com.mojang.brigadier.CommandDispatcher;
import net.kardexo.kardexotools.KardExo;
import net.kardexo.kardexotools.permissions.BooleanPermissionCheck;
import net.kardexo.kardexotools.util.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class UptimeCommand
{
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
	{
		dispatcher.register(Commands.literal("uptime")
			.requires(Commands.hasPermission(new BooleanPermissionCheck(() -> KardExo.CONFIG.getData().isUptimeCommandEnabled())))
			.executes(context -> uptime(context.getSource())));
	}
	
	private static int uptime(CommandSourceStack source)
	{
		RuntimeMXBean bean = ManagementFactory.getRuntimeMXBean();
		Duration duration = Duration.ofMillis(bean.getUptime());
		String formattedDuration = Util.format(duration);
		Instant start = Instant.ofEpochMilli(bean.getStartTime());
		String formattedStart = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
			.withZone(ZoneId.systemDefault())
			.format(start);
		source.sendSuccess(() -> Component.literal("Uptime: " + formattedDuration + ", Start time: " + formattedStart), false);
		return (int) duration.toSeconds();
	}
}
