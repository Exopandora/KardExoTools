package net.kardexo.kardexotools.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.kardexo.kardexotools.KardExo;
import net.kardexo.kardexotools.permissions.BooleanPermissionCheck;
import net.kardexo.kardexotools.property.Property;
import net.kardexo.kardexotools.util.CommandUtils;
import net.kardexo.kardexotools.util.PropertyUtils;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.NoSuchElementException;

public class PlacesCommand
{
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
	{
		dispatcher.register(Commands.literal("places")
			.requires(Commands.hasPermission(new BooleanPermissionCheck(() -> KardExo.CONFIG.getData().isPlacesCommandEnabled())))
			.then(Commands.literal("add")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS))
				.then(Commands.argument("id", StringArgument.word())
					.then(Commands.argument("dimension", DimensionArgument.dimension())
						.then(Commands.argument("from", BlockPosArgument.blockPos())
							.then(Commands.argument("to", BlockPosArgument.blockPos())
								.executes(context -> add(context.getSource(), StringArgument.getString(context, "id"), DimensionArgument.getDimension(context, "dimension"), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(context, "from"), BlockPosArgument.getLoadedBlockPos(context, "to")), null))
								.then(Commands.argument("displayName", ComponentArgument.textComponent())
									.executes(context -> add(context.getSource(), StringArgument.getString(context, "id"), DimensionArgument.getDimension(context, "dimension"), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(context, "from"), BlockPosArgument.getLoadedBlockPos(context, "to")), ComponentArgument.getResolvedComponent(context, "displayName")))))))))
			.then(Commands.literal("remove")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS))
				.then(Commands.argument("id", StringArgument.word())
					.executes(context -> remove(context.getSource(), StringArgument.getString(context, "id")))))
			.then(Commands.literal("list")
				.executes(context -> list(context.getSource())))
			.then(Commands.literal("reload")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS))
				.executes(context -> reload(context.getSource())))
			.then(Commands.literal("children")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS))
				.then(Commands.argument("id", StringArgument.word())
					.suggests(suggestPlaces())
					.then(Commands.literal("add")
						.then(Commands.argument("child", StringArgument.word())
							.then(Commands.argument("dimension", DimensionArgument.dimension())
								.then(Commands.argument("from", BlockPosArgument.blockPos())
									.then(Commands.argument("to", BlockPosArgument.blockPos())
										.executes(context -> addChild(context.getSource(), StringArgument.getString(context, "id"), StringArgument.getString(context, "child"), DimensionArgument.getDimension(context, "dimension"), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(context, "from"), BlockPosArgument.getLoadedBlockPos(context, "to")), null))
										.then(Commands.argument("displayName", ComponentArgument.textComponent())
											.executes(context -> addChild(context.getSource(), StringArgument.getString(context, "id"), StringArgument.getString(context, "child"), DimensionArgument.getDimension(context, "dimension"), BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(context, "from"), BlockPosArgument.getLoadedBlockPos(context, "to")), ComponentArgument.getResolvedComponent(context, "displayName")))))))))
					.then(Commands.literal("remove")
						.then(Commands.argument("child", StringArgument.word())
							.suggests(suggestChildren())
							.executes(context -> removeChild(context.getSource(), StringArgument.getString(context, "id"), StringArgument.getString(context, "child")))))
					.then(Commands.literal("list")
						.executes(context -> listChildren(context.getSource(), StringArgument.getString(context, "id"))))))
			.then(Commands.literal("protection")
				.then(Commands.argument("id", StringArgument.word())
					.suggests(suggestPlaces())
					.then(Commands.argument("enabled", BooleanArgument.bool())
						.executes(context -> setProtection(context.getSource(), StringArgument.getString(context, "id"), BooleanArgument.getBool(context, "enabled")))))));
	}
	
	private static int add(CommandSourceStack source, String id, ServerLevel dimension, BoundingBox boundingBox, Component displayName) throws CommandSyntaxException
	{
		try
		{
			PropertyUtils.add(id, dimension, boundingBox, null, displayName, KardExo.PLACES);
			source.sendSuccess(() -> Component.literal("Added base with id " + id), false);
		}
		catch(IllegalStateException e)
		{
			throw CommandUtils.simpleException("Place with id " + id + " already exists");
		}
		
		return 1;
	}
	
	private static int remove(CommandSourceStack source, String id) throws CommandSyntaxException
	{
		ensurePermission(source, id, null);
		
		try
		{
			PropertyUtils.remove(id, KardExo.PLACES);
			source.sendSuccess(() -> Component.literal("Removed base with id " + id), false);
		}
		catch(NoSuchElementException e)
		{
			throw CommandUtils.simpleException("No such place with id " + id);
		}
		
		return 1;
	}
	
	private static int list(CommandSourceStack source) throws CommandSyntaxException
	{
		try
		{
			return PropertyCommandHelper.list(source, KardExo.PLACES.getData());
		}
		catch(NoSuchElementException e)
		{
			throw CommandUtils.simpleException("There are no places");
		}
	}
	
	private static int reload(CommandSourceStack source) throws CommandSyntaxException
	{
		try
		{
			KardExo.PLACES.read();
			source.sendSuccess(() -> Component.literal("Successfully reloaded places"), false);
		}
		catch(Exception e)
		{
			throw CommandUtils.simpleException("Could not reload places");
		}
		
		return KardExo.PLACES.getData().size();
	}
	
	private static int addChild(CommandSourceStack source, String id, String child, ServerLevel dimension, BoundingBox boundingBox, Component displayName) throws CommandSyntaxException
	{
		ensurePermission(source, id, null);
		Property parent = getPlace(id);
		
		try
		{
			PropertyUtils.addChild(parent, child, dimension, boundingBox, displayName, KardExo.PLACES);
			source.sendSuccess(() -> Component.literal("Added child with id " + child + " to place with id " + id), false);
		}
		catch(IllegalStateException e)
		{
			throw CommandUtils.simpleException("Child with id " + child + " already exists for place with id " + id);
		}
		
		return 1;
	}
	
	private static int removeChild(CommandSourceStack source, String id, String child) throws CommandSyntaxException
	{
		ensurePermission(source, id, null);
		Property parent = getPlace(id);
		
		try
		{
			PropertyUtils.removeChild(parent, child, KardExo.PLACES);
			source.sendSuccess(() -> Component.literal("Removed child with id " + child + " from place with id " + id), false);
		}
		catch(NoSuchElementException e)
		{
			throw CommandUtils.simpleException("No child with id " + child + " for place with id " + id);
		}
		
		return 1;
	}
	
	private static int listChildren(CommandSourceStack source, String id) throws CommandSyntaxException
	{
		try
		{
			return PropertyCommandHelper.list(source, getPlace(id).getChildren());
		}
		catch(NoSuchElementException e)
		{
			throw CommandUtils.simpleException("There are no children for place with id " + id);
		}
	}
	
	private static int setProtection(CommandSourceStack source, String id, boolean enabled) throws CommandSyntaxException
	{
		ensurePermission(source, id, null);
		getPlace(id).setProtected(enabled);
		KardExo.PLACES.save();
		
		if(enabled)
		{
			source.sendSuccess(() -> Component.literal("Enabled protection for place with id " + id), false);
		}
		else
		{
			source.sendSuccess(() -> Component.literal("Disabled protection for place with id " + id), false);
		}
		
		return 1;
	}
	
	private static void ensurePermission(CommandSourceStack source, String id, Player target) throws CommandSyntaxException
	{
		if(!PropertyUtils.hasPermission(source, id, target, KardExo.PLACES.getData()))
		{
			throw CommandUtils.simpleException("You must be a creator of place with id " + id);
		}
	}
	
	private static Property getPlace(String id) throws CommandSyntaxException
	{
		try
		{
			return PropertyUtils.getProperty(id, KardExo.PLACES.getData());
		}
		catch(NoSuchElementException e)
		{
			throw CommandUtils.simpleException("No such place with id " + id);
		}
	}
	
	private static SuggestionProvider<CommandSourceStack> suggestPlaces()
	{
		return SuggestionProviders.serverOnly((_, _, builder) -> SuggestionContext.suggest(KardExo.PLACES.getData().keySet(), builder));
	}
	
	private static SuggestionProvider<CommandSourceStack> suggestChildren()
	{
		return PropertyCommandHelper.suggestChildren(KardExo.PLACES);
	}
}
