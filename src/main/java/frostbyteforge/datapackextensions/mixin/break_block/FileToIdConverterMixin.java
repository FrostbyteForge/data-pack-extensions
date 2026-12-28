package frostbyteforge.datapackextensions.mixin.break_block;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.io.Reader;
import java.util.Map;

@Mixin(FileToIdConverter.class)
public class FileToIdConverterMixin {
    @Inject(
            method = "listMatchingResources",
            at = @At("RETURN")
    )
    void filterBlockedResources(ResourceManager manager, CallbackInfoReturnable<Map<Identifier, Resource>> cir) {
        Map<Identifier, Resource> resources = cir.getReturnValue();

        if (!ModConfig.breakBlockEnchantment) {
            resources.entrySet().removeIf(entry -> {
                if (entry.getKey().getPath().startsWith("enchantment/")) {
                    try (Reader reader = entry.getValue().openAsReader()) {
                        JsonObject json = GsonHelper.parse(reader);

                        return json.has("effects") && json.getAsJsonObject("effects").has("data-pack-extensions:break_block");
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }

                return false;
            });
        }

        if (!ModConfig.breakBlockAdvancement) {
            resources.entrySet().removeIf(entry -> {
                if (entry.getKey().getPath().startsWith("advancement/")) {
                    try (Reader reader = entry.getValue().openAsReader()) {
                        JsonObject json = GsonHelper.parse(reader).getAsJsonObject("criteria");

                        for (Map.Entry<String, JsonElement> criteriaEntry : json.entrySet()) {
                            if (criteriaEntry.getValue().isJsonObject()) {
                                String trigger = GsonHelper.getAsString(criteriaEntry.getValue().getAsJsonObject(), "trigger", "");
                                if ("data-pack-extensions:break_block".equals(trigger)) {
                                    return true;
                                }
                            }
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }

                return false;
            });
        }
    }
}
