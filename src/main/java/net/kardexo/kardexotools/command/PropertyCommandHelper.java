package net.kardexo.kardexotools.command;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.kardexo.kardexotools.config.MapFile;
import net.kardexo.kardexotools.property.Property;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.ComponentUtils;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;

public class PropertyCommandHelper
{
	static int list(CommandSourceStack source, Map<String, Property> properties) throws NoSuchElementException
	{
		if(properties == null || properties.isEmpty())
		{
			throw new NoSuchElementException();
		}
		
		source.sendSuccess(() -> ComponentUtils.formatList(properties.entrySet(), entry -> entry.getValue().getDisplayName(entry.getKey(), source.getServer().services().nameToIdCache())), false);
		return properties.size();
	}
	
	static SuggestionProvider<CommandSourceStack> suggestChildren(MapFile<String, Property> file)
	{
		return SuggestionProviders.serverOnly((_, context, builder) ->
		{
			String parent = StringArgument.getString(context, "id");
			Property property = file.get(parent);
			
			if(property == null)
			{
				return SuggestionContext.suggest(Collections.emptyList(), builder);
			}
			
			return SuggestionContext.suggest(property.getChildrenIds(), builder);
		});
	}
}
