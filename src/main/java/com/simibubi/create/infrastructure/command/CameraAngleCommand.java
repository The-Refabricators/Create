package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService.Mode;

import net.createmod.catnip.lang.Lang;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class CameraAngleCommand {
	public static ArgumentBuilder<FabricClientCommandSource, ?> register() {
		LiteralArgumentBuilder<FabricClientCommandSource> modeBranch = ClientCommandManager.literal("mode");
		for (Mode mode : Mode.values()) {
			modeBranch.then(ClientCommandManager.literal(Lang.asId(mode.name()))
				.executes(ctx -> {
					CameraAngleAnimationService.setAnimationMode(mode);
					return Command.SINGLE_SUCCESS;
				})
				.then(ClientCommandManager.argument("speed", FloatArgumentType.floatArg(0))
					.executes(ctx -> {
						float speed = FloatArgumentType.getFloat(ctx, "speed");

						CameraAngleAnimationService.setAnimationMode(mode);
						CameraAngleAnimationService.setAnimationSpeed(speed);

						return Command.SINGLE_SUCCESS;
					})
				));
		}

		return ClientCommandManager.literal("angle")
			.then(ClientCommandManager.literal("yaw")
				.then(ClientCommandManager.argument("degrees", FloatArgumentType.floatArg())
					.executes(ctx -> {
						float angleTarget = FloatArgumentType.getFloat(ctx, "degrees");
						CameraAngleAnimationService.setYawTarget(angleTarget);

						return Command.SINGLE_SUCCESS;
					})
				)
			).then(ClientCommandManager.literal("pitch")
				.then(ClientCommandManager.argument("degrees", FloatArgumentType.floatArg())
					.executes(ctx -> {
						float angleTarget = FloatArgumentType.getFloat(ctx, "degrees");
						CameraAngleAnimationService.setPitchTarget(angleTarget);

						return Command.SINGLE_SUCCESS;
					})
				)
			).then(modeBranch);
	}
}
