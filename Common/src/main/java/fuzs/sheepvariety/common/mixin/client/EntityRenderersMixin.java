package fuzs.sheepvariety.common.mixin.client;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fuzs.sheepvariety.common.client.renderer.entity.SheepVariantRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {

    @ModifyReturnValue(method = "createEntityRenderers", at = @At("RETURN"))
    private static Map<EntityType<?>, EntityRenderer<?, ?>> createEntityRenderers(Map<EntityType<?>, EntityRenderer<?, ?>> entityRenderers, EntityRendererProvider.Context context) {
        return ImmutableMap.<EntityType<?>, EntityRenderer<?, ?>>builder()
                .putAll(entityRenderers)
                .put(EntityTypes.SHEEP, new SheepVariantRenderer(context))
                .buildKeepingLast();
    }
}
