package frostbyteforge.datapackextensions.mixin.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.NonNull;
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

    @Unique
    private static final Codec<Ingredient> ITEM_WITHOUT_COMPONENT = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(o -> null)
    ).apply(instance, Ingredient::of));

    @Inject(
            method = "<clinit>",
            at = @At(
                    value = "TAIL"
            )
    )
    private static void ingredientCodec(CallbackInfo ci) {
        Codec<Ingredient> original = CODEC;

        Codec<Ingredient> enabledCodec = Codec.either(ITEM_WITH_COMPONENT, original).xmap(
                either -> either.map(custom -> custom, vanilla -> vanilla),
                Either::right
        );

        Codec<Ingredient> disabledCodec = Codec.either(ITEM_WITHOUT_COMPONENT, original).xmap(
                either -> either.map(plainItem -> plainItem, vanilla -> vanilla),
                Either::right
        );

        CODEC = new Codec<>() {
            @Override
            public <T> @NonNull DataResult<Pair<Ingredient, T>> decode(@NonNull DynamicOps<T> ops, @NonNull T input) {
                if (ModConfig.recipeInputsUseComponents) {
                    return enabledCodec.decode(ops, input);
                }
                return disabledCodec.decode(ops, input);
            }

            @Override
            public <T> @NonNull DataResult<T> encode(@NonNull Ingredient input, @NonNull DynamicOps<T> ops, @NonNull T prefix) {
                return original.encode(input, ops, prefix);
            }
        };
    }
}
