package net.kardexo.kardexotools.permissions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;

import java.util.function.Supplier;

public record BooleanPermissionCheck(Supplier<Boolean> supplier) implements PermissionCheck
{
	public static final MapCodec<BooleanPermissionCheck> MAP_CODEC = Codec.BOOL
		.fieldOf("value")
		.xmap(value -> new BooleanPermissionCheck(() -> value), check -> check.supplier.get());
	
	@Override
	public boolean check(final PermissionSet source)
	{
		return this.supplier.get();
	}
	
	@Override
	public MapCodec<BooleanPermissionCheck> codec()
	{
		return MAP_CODEC;
	}
}
