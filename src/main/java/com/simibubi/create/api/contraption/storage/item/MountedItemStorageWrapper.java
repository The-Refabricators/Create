package com.simibubi.create.api.contraption.storage.item;

import com.google.common.collect.ImmutableMap;
import com.simibubi.create.foundation.item.CombinedSlottedStackStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/**
 * Wrapper around many MountedItemStorages, providing access to all of them as one storage.
 * They can still be accessed individually through the map.
 * 
 * Uses O(1) lookup arrays instead of O(n) linear scan.
 */
public class MountedItemStorageWrapper extends CombinedSlottedStackStorage<MountedItemStorage> {
	public final ImmutableMap<BlockPos, MountedItemStorage> storages;

	// Lookup arrays
	private final int[] slotToStorage;   // Maps each slot to its storage index
	private final int[] slotOffsets;     // Starting slot for each storage

	public MountedItemStorageWrapper(ImmutableMap<BlockPos, MountedItemStorage> storages) {
		super(storages.values().stream().toList());
		this.storages = storages;

		// Build lookup arrays
		int totalSlots = getSlotCount();
		this.slotToStorage = new int[totalSlots];
		this.slotOffsets = new int[parts.size()];

		int currentSlot = 0;
		for (int storageIdx = 0; storageIdx < parts.size(); storageIdx++) {
			slotOffsets[storageIdx] = currentSlot;
			int slotsInStorage = parts.get(storageIdx).getSlotCount();

			for (int i = 0; i < slotsInStorage; i++) {
				slotToStorage[currentSlot + i] = storageIdx;
			}

			currentSlot += slotsInStorage;
		}
	}

	protected int getIndexForSlot(int slot) {
		if (slot < 0 || slot >= slotToStorage.length) {
			return -1;
		}
		return slotToStorage[slot];
	}

	protected int getSlotFromIndex(int slot, int index) {
		return slot - slotOffsets[index];
	}

	private int checkedIndexForSlot(int slot) {
		int index = getIndexForSlot(slot);
		if (index < 0)
			throw new IndexOutOfBoundsException(slot);
		return index;
	}

	@Override
	public SingleSlotStorage<ItemVariant> getSlot(int slot) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).getSlot(getSlotFromIndex(slot, index));
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).getStackInSlot(getSlotFromIndex(slot, index));
	}

	@Override
	public void setStackInSlot(int slot, ItemStack stack) {
		int index = checkedIndexForSlot(slot);
		parts.get(index).setStackInSlot(getSlotFromIndex(slot, index), stack);
	}

	@Override
	public int getSlotLimit(int slot) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).getSlotLimit(getSlotFromIndex(slot, index));
	}

	@Override
	public boolean isItemValid(int slot, ItemVariant resource, int count) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).isItemValid(getSlotFromIndex(slot, index), resource, count);
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).isItemValid(getSlotFromIndex(slot, index), stack);
	}

	@Override
	public long insertSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).insertSlot(getSlotFromIndex(slot, index), resource, maxAmount, transaction);
	}

	@Override
	public long extractSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).extractSlot(getSlotFromIndex(slot, index), resource, maxAmount, transaction);
	}
}
