package com.simibubi.create.api.contraption.storage.item.menu;

import java.util.function.Consumer;
import java.util.function.Predicate;

import com.simibubi.create.foundation.blockEntity.ItemHandlerContainer;
import com.simibubi.create.infrastructure.fabric.transfer.item.SlottedStackStorage;

import net.minecraft.world.entity.player.Player;

public class StorageInteractionWrapper extends ItemHandlerContainer {
	private final Predicate<Player> stillValid;
	private final Consumer<Player> onClose;

	public StorageInteractionWrapper(SlottedStackStorage storage, Predicate<Player> stillValid, Consumer<Player> onClose) {
		super(storage);
		this.stillValid = stillValid;
		this.onClose = onClose;
	}

	@Override
	public boolean stillValid(Player player) {
		return this.stillValid.test(player);
	}

	@Override
	public void stopOpen(Player player) {
		this.onClose.accept(player);
	}
}
