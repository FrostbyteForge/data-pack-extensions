package frostbyteforge.datapackextensions.mixin;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Ingredient.class)
public class IngredientMixin {
    @Shadow
    @Final
    @Mutable
    public static Codec<Ingredient> CODEC;

    @Unique
    private static final Codec<Ingredient> ITEM_WITH_COMPONENT = RecordCodecBuilder.create(ingredientInstance -> ingredientInstance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(o -> null),
            DataComponentPatch.CODEC.fieldOf("components").forGetter(o -> null)
    ).apply(ingredientInstance, (item, dataComponentPatch) -> DefaultCustomIngredients.components(Ingredient.of(item), dataComponentPatch)));

    @Inject(
            method = "<clinit>",
            at = @At(
                    value = "TAIL"
            )
    )
    private static void ingredientCodec(CallbackInfo ci) {
        Codec<Ingredient> original = CODEC;

        CODEC = Codec.either(ITEM_WITH_COMPONENT, original).xmap(
                either -> either.map(custom -> custom, vanilla -> vanilla),
                Either::right
        );
    }
}
