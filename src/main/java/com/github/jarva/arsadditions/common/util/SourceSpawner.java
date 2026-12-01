package com.github.jarva.arsadditions.common.util;

import com.github.jarva.arsadditions.common.block.tile.SourceSpawnerTile;
import com.github.jarva.arsadditions.common.recipe.SourceSpawnerRecipe;
import com.github.jarva.arsadditions.common.util.codec.TagModifier;
import com.github.jarva.arsadditions.datagen.tags.EntityTypeTagDatagen;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.github.jarva.arsadditions.setup.registry.ModifyTagRegistry;
import com.github.jarva.arsadditions.setup.registry.recipes.SourceSpawnerRegistry;
import com.hollingsworth.arsnouveau.common.block.tile.MobJarTile;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class SourceSpawner extends BaseSpawner {
    private final BlockEntity blockEntity;
    public boolean disabled = false;
    public WeightedList<SpawnData> spawnPotentials = WeightedList.of();
    public HashMap<EntityType<?>, SourceSpawnerRecipe> recipes = new HashMap<>();
    public short spawnDelay = 20;
    public short minSpawnDelay = 200;
    public short maxSpawnDelay = 800;
    public short spawnCount = 4;
    public short maxNearbyEntities = 6;
    public short requiredPlayerRange = 16;
    public short spawnRange = 4;

    public SourceSpawner(SourceSpawnerTile sourceSpawnerTile) {
        this.blockEntity = sourceSpawnerTile;
    }

    @Override
    public void load(@Nullable Level level, BlockPos pos, ValueInput input) {
        this.spawnDelay = (short) input.getShortOr("Delay", (short) 0);
        if (input.getInt("MinSpawnDelay").isPresent()) {
            this.minSpawnDelay = (short) input.getShortOr("MinSpawnDelay", (short) 0);
            this.maxSpawnDelay = (short) input.getShortOr("MaxSpawnDelay", (short) 0);
            this.spawnCount = (short) input.getShortOr("SpawnCount", (short) 0);
        }
        if (input.getInt("MaxNearbyEntities").isPresent()) {
            this.maxNearbyEntities = (short) input.getShortOr("MaxNearbyEntities", (short) 0);
            this.requiredPlayerRange = (short) input.getShortOr("RequiredPlayerRange", (short) 0);
        }
        this.spawnRange = (short) input.getShortOr("SpawnRange", this.spawnRange);
        this.disabled = input.getBooleanOr("Disabled", false);
    }

    @Override
    public void save(ValueOutput output) {
        output.putShort("Delay", this.spawnDelay);
        output.putShort("MinSpawnDelay", this.minSpawnDelay);
        output.putShort("MaxSpawnDelay", this.maxSpawnDelay);
        output.putShort("SpawnCount", this.spawnCount);
        output.putShort("MaxNearbyEntities", this.maxNearbyEntities);
        output.putShort("RequiredPlayerRange", this.requiredPlayerRange);
        output.putShort("SpawnRange", this.spawnRange);
        output.putBoolean("Disabled", this.disabled);
    }

    @Override
    public void broadcastEvent(Level level, BlockPos pos, int eventId) {
        level.blockEvent(pos, AddonBlockRegistry.SOURCE_SPAWNER.get(), eventId, 0);
    }

    private void delay(Level level, BlockPos pos) {
        RandomSource randomSource = level.getRandom();
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = (short) (this.minSpawnDelay + randomSource.nextInt(this.maxSpawnDelay - this.minSpawnDelay));
        }
    }

    private static final ModifyTagRegistry.AppendTag APPEND_SOURCE_SPAWNER_TAG = new ModifyTagRegistry.AppendTag(Map.of("Tags", StringTag.valueOf("ars_additions:source_spawner")));

    private WeightedList<SpawnData> getEntities(ServerLevel level, BlockPos pos) {
        WeightedList.Builder<SpawnData> builder = WeightedList.builder();

        for(BlockPos b : BlockPos.withinBoxByManhattanDistance(pos, 10, 10, 10)){
            if(level.getBlockEntity(b) instanceof MobJarTile mobJarTile && mobJarTile.getEntity() instanceof LivingEntity livingEntity){
                EntityType<?> type = livingEntity.getType();
                if (type.builtInRegistryHolder().is(EntityTypeTagDatagen.SOURCE_SPAWNER_DENYLIST)) {
                    continue;
                }

                Optional<SourceSpawnerRecipe> matchedRecipe = getRecipe(livingEntity);
                matchedRecipe.ifPresent(recipe -> recipes.put(type, recipe));
                var modifiers = matchedRecipe.flatMap(SourceSpawnerRecipe::tag_modifiers);
                var entityOutput = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
                entityOutput.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
                if (modifiers.isPresent()) {
                    livingEntity.saveAsPassenger(entityOutput);
                }

                CompoundTag entityTag = entityOutput.buildResult();
                for (TagModifier modifier : modifiers.orElseGet(List::of)) {
                    modifier.modify(entityTag);
                }
                entityTag.remove("UUID");
                APPEND_SOURCE_SPAWNER_TAG.modify(entityTag);
                builder.add(new SpawnData(entityTag, Optional.empty(), Optional.empty()), 1);
            }
        }

        return builder.build();
    }

    public void removeEntry(SpawnData entry) {
        this.spawnPotentials = WeightedList.<SpawnData>builder().addAll(this.spawnPotentials).remove(new Weighted<>(entry, 1)).build();
    }

    public Optional<SourceSpawnerRecipe> getRecipe(Entity entity) {
        return SourceSpawnerRegistry.INSTANCE.getRecipes().stream().filter(r -> r.value().isMatch(entity.getType())).findFirst().map(RecipeHolder::value);
    }

    public int calculateSource(Entity entity) {
        EntityType<?> type = entity.getType();
        SourceSpawnerRecipe recipe = recipes.get(type);
        if (recipe != null && recipe.source().isPresent()) {
            return recipe.source().get();
        }

        int source = 200;
        if (type.builtInRegistryHolder().is(EntityTypeTagDatagen.BOSSES)) {
            source += 10_000;
        }

        if (type.getCategory().isPersistent()) {
            source += 1_000;
        }

        if (entity instanceof Mob mob) {
            source += (int) (mob.getMaxHealth() * 50);
        }

        return source;
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos) {
        if (!this.isNearPlayer(level, pos)) return;

        if (this.spawnDelay == -1) {
            this.delay(level, pos);
            return;
        }

        if (this.spawnDelay > 0) {
            --this.spawnDelay;
            return;
        }

        if (disabled) {
            return;
        }

        this.spawnPotentials = getEntities(level, pos);

        if (this.spawnPotentials.isEmpty()) {
            this.delay(level, pos);
            return;
        }

        RandomSource randomSource = level.getRandom();
        int count = this.spawnCount;
        while (count > 0) {
            int total = this.spawnPotentials.unwrap().size();
            if (total == 0) {
                delay(level, pos);
                return;
            }

            SpawnData spawnData = this.spawnPotentials.getRandom(randomSource).orElse(null);
            if (spawnData == null) {
                this.delay(level, pos);
                return;
            }

            CompoundTag entityTag = spawnData.getEntityToSpawn();
            ValueInput entityInput = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), entityTag);
            Optional<EntityType<?>> entityTypeOptional = EntityType.by(entityInput);
            if (entityTypeOptional.isEmpty()) {
                removeEntry(spawnData);
                continue;
            }
            EntityType<?> entityType = entityTypeOptional.get();

            double x = pos.getX() + (randomSource.nextDouble() - randomSource.nextDouble()) * this.spawnRange + 0.5;
            double y = pos.getY() + randomSource.nextInt(3) - 1;
            double z = pos.getZ() + (randomSource.nextDouble() - randomSource.nextDouble()) * this.spawnRange + 0.5;

            if (!level.noCollision(entityType.getSpawnAABB(x, y, z))) continue;

            if (!entityType.getCategory().isFriendly() && level.getDifficulty() == Difficulty.PEACEFUL) {
                removeEntry(spawnData);
                continue;
            }

            Entity entity = EntityType.loadEntityRecursive(entityInput, level, EntitySpawnReason.SPAWNER, (arg) -> {
                arg.snapTo(x, y, z, arg.getYRot(), arg.getXRot());
                return arg;
            });

            if (entity == null) {
                removeEntry(spawnData);
                continue;
            }

            int nearby = level.getEntitiesOfClass(entity.getClass(), new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).inflate(this.spawnRange)).size();
            if (nearby >= this.maxNearbyEntities) {
                removeEntry(spawnData);
                continue;
            }

            entity.snapTo(entity.getX(), entity.getY(), entity.getZ(), randomSource.nextFloat() * 360, 0.0F);

            if (!level.tryAddFreshEntityWithPassengers(entity)) {
                removeEntry(spawnData);
                continue;
            }

            int neededSource = calculateSource(entity);
            boolean tookSource = AddonSourceUtil.takeSource(pos, level, 5, neededSource);
            if (!tookSource) {
                entity.remove(Entity.RemovalReason.DISCARDED);
                removeEntry(spawnData);
                continue;
            }

            level.levelEvent(2004, pos, 0);
            level.gameEvent(entity, GameEvent.ENTITY_PLACE, pos);
            if (entity instanceof Mob mob) {
                mob.spawnAnim();
            }

            count--;
        }

        if (count < this.spawnCount) {
            this.delay(level, pos);
        }
    }

    private boolean isNearPlayer(Level level, BlockPos pos) {
        return level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.requiredPlayerRange);
    }

    @Override
    public void clientTick(Level level, BlockPos pos) {
        if (this.isNearPlayer(level, pos) && !this.disabled) {
            RandomSource randomSource = level.getRandom();
            double x = pos.getX() + randomSource.nextDouble();
            double y = pos.getY() + randomSource.nextDouble();
            double z = pos.getZ() + randomSource.nextDouble();
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.0, 0.0);

            if (this.spawnDelay > 0) {
                --this.spawnDelay;
            }
        }
    }

    @Override
    public @Nullable Either<BlockEntity, Entity> getOwner() {
        return Either.left(blockEntity);
    }
}
