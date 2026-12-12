package net.kardexo.kardexotools.mixin;

import com.mojang.serialization.MapCodec;
import net.kardexo.kardexotools.KardExo;
import net.kardexo.kardexotools.permissions.AllOfPermissionCheck;
import net.kardexo.kardexotools.permissions.BooleanPermissionCheck;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionCheckTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PermissionCheckTypes.class)
public class MixinPermissionCheckTypes
{
	@Inject
	(
		method = "bootstrap",
		at = @At("TAIL")
	)
	private static void registerCarpetChecks(WritableRegistry<MapCodec<? extends PermissionCheck>> registry, CallbackInfo ci)
	{
		Registry.register(registry, Identifier.fromNamespaceAndPath(KardExo.MOD_ID, "boolean"), BooleanPermissionCheck.MAP_CODEC);
		Registry.register(registry, Identifier.fromNamespaceAndPath(KardExo.MOD_ID, "all_of"), AllOfPermissionCheck.MAP_CODEC);
	}
}
