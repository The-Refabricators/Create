package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService.Mode;

import net.createmod.catnip.lang.Lang;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

public class CameraAngleCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		LiteralArgumentBuilder<CommandSourceStack> modeBranch = Commands.literal("mode");
		for (Mode mode : Mode.values()) {
			modeBranch.then(Commands.literal(Lang.asId(mode.name()))
				.executes(ctx -> {
					CameraAngleAnimationService.setAnimationMode(mode);
					return Command.SINGLE_SUCCESS;
				})
				.then(Commands.argument("speed", FloatArgumentType.floatArg(0))
					.executes(ctx -> {
						float speed = FloatArgumentType.getFloat(ctx, "speed");

						CameraAngleAnimationService.setAnimationMode(mode);
						CameraAngleAnimationService.setAnimationSpeed(speed);

						return Command.SINGLE_SUCCESS;
					})
				));
		}

		return Commands.literal("angle")
			.requires(cs -> cs.hasPermission(2))
			.then(Commands.argument("players", EntityArgument.players())
				.then(Commands.literal("yaw")
					.then(Commands.argument("degrees", FloatArgumentType.floatArg())
						.executes(ctx -> {
							float angleTarget = FloatArgumentType.getFloat(ctx, "degrees");
							CameraAngleAnimationService.setYawTarget(angleTarget);

							return Command.SINGLE_SUCCESS;
						})
					)
				).then(Commands.literal("pitch")
					.then(Commands.argument("degrees", FloatArgumentType.floatArg())
						.executes(ctx -> {
							float angleTarget = FloatArgumentType.getFloat(ctx, "degrees");
							CameraAngleAnimationService.setPitchTarget(angleTarget);

							return Command.SINGLE_SUCCESS;
						})
					)
				).then(modeBranch)
			);
	}
}
