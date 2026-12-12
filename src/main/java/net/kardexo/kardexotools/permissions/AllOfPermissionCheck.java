package net.kardexo.kardexotools.permissions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;

public record AllOfPermissionCheck(PermissionCheck left, PermissionCheck right) implements PermissionCheck
{
	public static final MapCodec<AllOfPermissionCheck> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
		instance.group
		(
			PermissionCheck.CODEC.fieldOf("left").forGetter(AllOfPermissionCheck::left),
			PermissionCheck.CODEC.fieldOf("right").forGetter(AllOfPermissionCheck::right)
		)
			.apply(instance, AllOfPermissionCheck::new)
	);
	
	public boolean check(PermissionSet source)
	{
		return this.left.check(source) && this.right.check(source);
	}
	
	public MapCodec<AllOfPermissionCheck> codec()
	{
		return MAP_CODEC;
	}
}
