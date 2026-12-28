package com.simibubi.create.foundation.utility;

import com.simibubi.create.foundation.item.CombinedSlottedStackStorage;
import com.simibubi.create.infrastructure.fabric.transfer.item.SlottedStackStorage;

import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/**
 * Specialized combined inventory wrapper with faster slot -> inv lookup
 * for the case when all inventories are the same size.
 *
 * <p>For context, CombinedSlottedStackStorage implements this lookup by doing a linear scan of base indices per-inventory.
 * We could optimize this by using a binary search, however for vaults we control all the inventories going into
 * this and know that they all have the same number of slots. Just dividing by the number of slots per inventory
 * is sufficient to get the inventory index.
 *
 * <p>Throw in some sanity checks and fallbacks so this isn't obscenely fragile.
 */
public class SameSizeCombinedInvWrapper extends CombinedSlottedStackStorage<SlottedStackStorage> {

	private final int numSlotsPerInv;
	private final int numCombinedSlots;

	private SameSizeCombinedInvWrapper(int numSlotsPerInv, SlottedStackStorage... itemHandler) {
		super(itemHandler);

		this.numSlotsPerInv = numSlotsPerInv;
		this.numCombinedSlots = numSlotsPerInv * itemHandler.length;
	}

	/**
	 * Create a SameSizeCombinedInvWrapper if all item handlers actually have the same size.
	 * Otherwise, falls back to the parent class.
	 */
	public static CombinedSlottedStackStorage<SlottedStackStorage> create(SlottedStackStorage... itemHandler) {
		if (itemHandler.length == 0) {
			// No need to subclass here.
			// Early out because we need to validate that all slots have the same length.
			return new CombinedSlottedStackStorage<>(itemHandler);
		}

		// If any inventories have different slot counts, fall back to the default impl.
		int firstInvNumSlots = itemHandler[0].getSlotCount();
		if (firstInvNumSlots <= 0) {
			return new CombinedSlottedStackStorage<>(itemHandler);
		}
		for (int i = 1; i < itemHandler.length; i++) {
			if (firstInvNumSlots != itemHandler[i].getSlotCount()) {
				return new CombinedSlottedStackStorage<>(itemHandler);
			}
		}

		return new SameSizeCombinedInvWrapper(firstInvNumSlots, itemHandler);
	}

	protected int getIndexForSlot(int slot) {
		// -1 means invalid input.
		if (slot < 0 || slot >= numCombinedSlots) {
			return -1;
		}

		// Floor div go brr.
		return slot / numSlotsPerInv;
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
		return parts.get(index).getSlot(slot - index * numSlotsPerInv);
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).getStackInSlot(slot - index * numSlotsPerInv);
	}

	@Override
	public void setStackInSlot(int slot, ItemStack stack) {
		int index = checkedIndexForSlot(slot);
		parts.get(index).setStackInSlot(slot - index * numSlotsPerInv, stack);
	}

	@Override
	public int getSlotLimit(int slot) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).getSlotLimit(slot - index * numSlotsPerInv);
	}

	@Override
	public boolean isItemValid(int slot, ItemVariant resource, int count) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).isItemValid(slot - index * numSlotsPerInv, resource, count);
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).isItemValid(slot - index * numSlotsPerInv, stack);
	}

	@Override
	public long insertSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).insertSlot(slot - index * numSlotsPerInv, resource, maxAmount, transaction);
	}

	@Override
	public long extractSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
		int index = checkedIndexForSlot(slot);
		return parts.get(index).extractSlot(slot - index * numSlotsPerInv, resource, maxAmount, transaction);
	}
}
