package com.simibubi.create.foundation.blockEntity;

import com.simibubi.create.infrastructure.fabric.transfer.item.SlottedStackStorage;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemHandlerContainer implements Container {
	protected final SlottedStackStorage inv;

	public ItemHandlerContainer(SlottedStackStorage inv) {
		this.inv = inv;
	}

	/**
	 * Returns the size of this inventory.
	 */
	@Override
	public int getContainerSize() {
		return inv.getSlotCount();
	}

	/**
	 * Returns the stack in this slot.  This stack should be a modifiable reference, not a copy of a stack in your inventory.
	 */
	@Override
	public ItemStack getItem(int slot) {
		return inv.getStackInSlot(slot);
	}

	/**
	 * Attempts to remove n items from the specified slot.  Returns the split stack that was removed.  Modifies the inventory.
	 */
	@Override
	public ItemStack removeItem(int slot, int count) {
		if (slot >= 0 && slot < inv.getSlotCount()) {
			ItemStack current = inv.getStackInSlot(slot);
			if (current.isEmpty())
				return ItemStack.EMPTY;
			current = current.copy();
			ItemStack extracted = current.split(count);
			inv.setStackInSlot(slot, current);
			return extracted;
		}
		return ItemStack.EMPTY;
	}

	/**
	 * Sets the contents of this slot to the provided stack.
	 */
	@Override
	public void setItem(int slot, ItemStack stack) {
		inv.setStackInSlot(slot, stack);
	}

	/**
	 * Removes the stack contained in this slot from the underlying handler, and returns it.
	 */
	@Override
	public ItemStack removeItemNoUpdate(int index) {
		return removeItem(index, Integer.MAX_VALUE);
	}

	@Override
	public boolean isEmpty() {
		for (int i = 0; i < inv.getSlotCount(); i++) {
			if (!inv.getStackInSlot(i).isEmpty())
				return false;
		}
		return true;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return inv.isItemValid(slot, ItemVariant.of(stack), stack.getCount());
	}

	@Override
	public void clearContent() {
		for (int i = 0; i < inv.getSlotCount(); i++)
			inv.setStackInSlot(i, ItemStack.EMPTY);
	}

	@Override
	public void setChanged() {
	}

	@Override
	public boolean stillValid(Player player) {
		return false;
	}

	@Override
	public void startOpen(Player player) {
	}

	@Override
	public void stopOpen(Player player) {
	}
}
