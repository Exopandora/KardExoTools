package net.kardexo.kardexotools.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kardexo.kardexotools.KardExo;
import net.kardexo.kardexotools.permissions.AllOfPermissionCheck;
import net.kardexo.kardexotools.permissions.BooleanPermissionCheck;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class BackupCommand
{
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
	{
		dispatcher.register(Commands.literal("backup")
			.requires(
				Commands.hasPermission(
					new AllOfPermissionCheck(
						new BooleanPermissionCheck(() -> KardExo.CONFIG.getData().isBackupCommandEnabled()),
						CommandPermissionLevels.LEVEL_GAMEMASTERS
					)
				)
			)
				.executes(context -> backup(context.getSource())));
	}
	
	private static int backup(CommandSourceStack source) throws CommandSyntaxException
	{
		KardExo.TASK_BACKUP.execute(source.getServer(), true);
		return 1;
	}
}
