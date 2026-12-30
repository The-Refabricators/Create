package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.createmod.catnip.command.CatnipCommands;
import net.createmod.catnip.platform.CatnipServices;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class AllCommands {
	// Client Commands

	public static void registerClient(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		LiteralCommandNode<FabricClientCommandSource> util = buildClientUtilityCommands();

		LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommandManager.literal("create")
			// general purpose
			.then(ToggleDebugCommand.register())
			.then(FabulousWarningCommand.register())
			.then(OverlayConfigCommand.register())
			//.then(FixLightingCommand.register()) // fabric: NeoForge only command

			// utility
			.then(util);

		LiteralCommandNode<FabricClientCommandSource> createRoot = dispatcher.register(root);
		dispatcher.register(ClientCommandManager.literal("u").redirect(util));
		dispatcher.register(ClientCommandManager.literal("c").redirect(createRoot));
	}

	private static LiteralCommandNode<FabricClientCommandSource> buildClientUtilityCommands() {
		return ClientCommandManager.literal("util")
			.then(ClearBufferCacheCommand.register())
			.then(CameraDistanceCommand.register())
			.then(CameraAngleCommand.register())
			.build();
	}

	// Server Commands

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralCommandNode<CommandSourceStack> util = buildUtilityCommands();

		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("create")
			.requires(cs -> cs.hasPermission(0))
			// general purpose
			.then(DumpRailwaysCommand.register())
			.then(DebugInfoCommand.register())
			.then(HighlightCommand.register())
			.then(PassengerCommand.register())
			.then(CouplingCommand.register())
			.then(CloneCommand.register())
			.then(TrainCommand.register())
			.then(GlueCommand.register())

			// utility
			.then(util);

		if (CatnipServices.PLATFORM.isDevelopmentEnvironment() && CatnipServices.PLATFORM.getEnv().isClient())
			root.then(CreateTestCommand.register());

		LiteralCommandNode<CommandSourceStack> createRoot = dispatcher.register(root);
		createRoot.addChild(CatnipCommands.buildRedirect("u", util));
		CatnipCommands.createOrAddToShortcut(dispatcher, "c", createRoot);
	}

	private static LiteralCommandNode<CommandSourceStack> buildUtilityCommands() {
		return Commands.literal("util")
			.then(ReplaceInCommandBlocksCommand.register())
			//.then(DebugValueCommand.register())
			//.then(KillTPSCommand.register())
			//.then(DebugHatsCommand.register())
			.build();

	}
}
