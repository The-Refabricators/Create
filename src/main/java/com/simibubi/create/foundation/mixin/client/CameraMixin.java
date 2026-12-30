package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.trains.CameraDistanceModifier;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	public abstract float getXRot();

	@Shadow
	public abstract float getYRot();

	@Shadow
	protected abstract void setRotation(float pYRot, float pXRot);

	@ModifyArg(
			method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"),
			index = 0
	)
	private float create$modifyCameraOffset(float originalValue) {
		return originalValue * CameraDistanceModifier.getMultiplier();
	}

	@Inject(
			method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
			at = @At("TAIL")
	)
	private void create$applyCameraAngleAnimation(BlockGetter level, Entity entity, boolean thirdPerson,
												  boolean inverseView, float partialTicks, CallbackInfo ci) {
		boolean yawAnimating = CameraAngleAnimationService.isYawAnimating();
		boolean pitchAnimating = CameraAngleAnimationService.isPitchAnimating();
		if (!yawAnimating && !pitchAnimating)
			return;

		float yaw = yawAnimating ? CameraAngleAnimationService.getYaw(partialTicks) : getYRot();
		float pitch = pitchAnimating ? CameraAngleAnimationService.getPitch(partialTicks) : getXRot();
		setRotation(yaw, pitch);
	}
}
