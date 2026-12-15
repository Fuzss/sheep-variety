package fuzs.sheepvariety.common.handler;

import fuzs.puzzleslib.common.api.event.v1.core.EventResult;
import fuzs.puzzleslib.common.api.event.v1.core.EventResultHolder;
import fuzs.puzzleslib.common.api.event.v1.data.MutableValue;
import fuzs.sheepvariety.common.init.ModRegistry;
import fuzs.sheepvariety.common.world.entity.animal.sheep.SheepVariant;
import fuzs.sheepvariety.common.world.entity.animal.sheep.SheepVariants;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class SheepSpawnVariantHandler {

    public static void onEntityLoad(Entity entity, ServerLevel serverLevel, boolean isLoadedFromDisk, @Nullable EntitySpawnReason entitySpawnReason) {
        if (!isLoadedFromDisk && entity instanceof Sheep sheep && entitySpawnReason != null) {
            SheepVariants.selectVariantToSpawn(serverLevel.getRandom(),
                            serverLevel.registryAccess(),
                            SpawnContext.create(serverLevel, entity.blockPosition()))
                    .ifPresent((Holder.Reference<SheepVariant> holder) -> {
                        ModRegistry.SHEEP_VARIANT_ATTACHMENT_TYPE.set(entity, holder);
                    });
        }
    }

    public static EventResult onBabyEntitySpawn(Mob partnerMob, Mob otherPartnerMob, MutableValue<AgeableMob> childMob) {
        if (childMob.get() instanceof Sheep sheep) {
            Holder<SheepVariant> holder;
            if (sheep.getRandom().nextBoolean()) {
                holder = ModRegistry.SHEEP_VARIANT_ATTACHMENT_TYPE.get(partnerMob);
            } else {
                holder = ModRegistry.SHEEP_VARIANT_ATTACHMENT_TYPE.get(otherPartnerMob);
            }

            if (holder == null) {
                holder = sheep.registryAccess()
                        .lookupOrThrow(ModRegistry.SHEEP_VARIANT_REGISTRY_KEY)
                        .getOrThrow(SheepVariants.DEFAULT);
            }

            ModRegistry.SHEEP_VARIANT_ATTACHMENT_TYPE.set(sheep, holder);
        }

        return EventResult.PASS;
    }

    public static EventResultHolder<InteractionResult> onUseEntity(Player player, Level level, InteractionHand interactionHand, Entity entity, Vec3 hitVector) {
        if (level instanceof ServerLevel serverLevel && entity instanceof Sheep sheep) {
            ItemStack itemInHand = player.getItemInHand(interactionHand);
            if (itemInHand.getItem() instanceof SpawnEggItem) {
                Optional<Mob> optional = SpawnEggItem.spawnOffspringFromSpawnEgg(player,
                        sheep,
                        (EntityType<? extends Mob>) TypedEntityData.getType(itemInHand),
                        serverLevel,
                        sheep.position(),
                        itemInHand);
                if (optional.isPresent()) {
                    Holder<SheepVariant> holder = ModRegistry.SHEEP_VARIANT_ATTACHMENT_TYPE.get(sheep);
                    if (holder != null) {
                        ModRegistry.SHEEP_VARIANT_ATTACHMENT_TYPE.set(optional.get(), holder);
                    }

                    return EventResultHolder.interrupt(InteractionResult.SUCCESS_SERVER);
                }
            }
        }

        return EventResultHolder.pass();
    }
}
