package com.simibubi.create.compat.emi.recipes.basin;

import com.simibubi.create.content.processing.basin.BasinRecipe;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

public class ShapelessEmiRecipe extends MixingEmiRecipe {

	public ShapelessEmiRecipe(EmiRecipeCategory category, RecipeHolder<BasinRecipe> holder) {
		super(category, holder.value());
		ResourceLocation id = holder.id();
		this.id = ResourceLocation.fromNamespaceAndPath("emi", "create/shapeless/" + id.getNamespace() + "/" + id.getPath());
	}
}
