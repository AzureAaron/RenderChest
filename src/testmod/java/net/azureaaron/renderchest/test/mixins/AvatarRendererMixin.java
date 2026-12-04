package net.azureaaron.renderchest.test.mixins;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;

@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin {
	@WrapMethod(method = "shouldShowName")
	protected <AvatarLikeEntity extends Avatar & ClientAvatarEntity> boolean renderChest$showSelfName(AvatarLikeEntity entity, double distanceToCameraSq, Operation<Boolean> original) {
		return entity == Minecraft.getInstance().player || original.call(entity, distanceToCameraSq);
	}
}
