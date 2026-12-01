package com.github.jarva.arsadditions.setup.registry;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.util.codec.TagModifier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegistryBuilder;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;

public class ModifyTagRegistry {
    public static final ResourceKey<Registry<MapCodec<? extends TagModifier>>> TAG_MODIFIER_REGISTRY_KEY = ResourceKey.createRegistryKey(ArsAdditions.prefix("tag_modifiers"));
    public static final Registry<MapCodec<? extends TagModifier>> TAG_MODIFIER_REGISTRY = new RegistryBuilder<>(TAG_MODIFIER_REGISTRY_KEY).create();
    public static final DeferredRegister<MapCodec<? extends TagModifier>> TAG_MODIFIER = DeferredRegister.create(TAG_MODIFIER_REGISTRY, ArsAdditions.MODID);

    private static final DeferredHolder<MapCodec<? extends TagModifier>, MapCodec<RemoveGuaranteedDrops>> REMOVE_GUARANTEED_DROPS = TAG_MODIFIER.register("remove_guaranteed_drops", () -> RemoveGuaranteedDrops.CODEC);
    private static final DeferredHolder<MapCodec<? extends TagModifier>, MapCodec<RemoveTag>> REMOVE_TAG = TAG_MODIFIER.register("remove_tag", () -> RemoveTag.CODEC);
    private static final DeferredHolder<MapCodec<? extends TagModifier>, MapCodec<SetTag>> SET_TAG = TAG_MODIFIER.register("set_tag", () -> SetTag.CODEC);
    private static final DeferredHolder<MapCodec<? extends TagModifier>, MapCodec<AppendTag>> APPEND_TAG = TAG_MODIFIER.register("append_tag", () -> AppendTag.CODEC);

    public record RemoveGuaranteedDrops() implements TagModifier {
        public static MapCodec<RemoveGuaranteedDrops> CODEC = MapCodec.unit(RemoveGuaranteedDrops::new);

        @Override
        public MapCodec<RemoveGuaranteedDrops> type() {
            return REMOVE_GUARANTEED_DROPS.get();
        }

        @Override
        public void modify(CompoundTag nbt) {
            nbt.getCompound("drop_chances").ifPresent(chances -> {
                for (String slot : chances.keySet()) {
                    if (chances.getFloatOr(slot, 0.0F) == 2.0F) {
                        chances.putFloat(slot, 0.0F);
                    }
                }
            });
        }
    }

    public record RemoveTag(List<String> strip) implements TagModifier {
        public static MapCodec<RemoveTag> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.listOf().optionalFieldOf("strip_tags", List.of()).forGetter(RemoveTag::strip)
        ).apply(instance, RemoveTag::new));

        @Override
        public MapCodec<RemoveTag> type() {
            return REMOVE_TAG.get();
        }

        private void removeTag(CompoundTag nbt, ArrayDeque<String> compounds) {
            if (nbt.isEmpty()) return;
            if (compounds.isEmpty()) return;
            String first = compounds.pollFirst();
            if (compounds.isEmpty()) {
                nbt.remove(first);
                return;
            }
            nbt.getCompound(first).ifPresent(child -> removeTag(child, compounds));
        }

        @Override
        public void modify(CompoundTag nbt) {
            List<String> tags = strip();
            if (tags.isEmpty()) {
                for (String key : List.copyOf(nbt.keySet())) {
                    nbt.remove(key);
                }
                return;
            }
            for (String tag : strip()) {
                ArrayDeque<String> compounds = new ArrayDeque<>(List.of(tag.split("\\.")));
                removeTag(nbt, compounds);
            }
        }
    }

    public record SetTag(Map<String, Tag> set) implements TagModifier {
        private static final Codec<Tag> TAG_CODEC = Codec.PASSTHROUGH.xmap(dynamic -> dynamic.convert(NbtOps.INSTANCE).getValue(), tag -> new Dynamic<>(NbtOps.INSTANCE, tag));
        public static final MapCodec<SetTag> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.unboundedMap(Codec.STRING, TAG_CODEC).fieldOf("set").forGetter(SetTag::set)
        ).apply(instance, SetTag::new));

        @Override
        public MapCodec<SetTag> type() {
            return SET_TAG.get();
        }

        private void setTag(CompoundTag nbt, ArrayDeque<String> compounds, Tag value) {
            if (compounds.isEmpty()) return;
            String first = compounds.pollFirst();
            if (compounds.isEmpty()) {
                nbt.put(first, value);
                return;
            }
            nbt.getCompound(first).ifPresent(child -> setTag(child, compounds, value));
        }

        @Override
        public void modify(CompoundTag nbt) {
            for (Map.Entry<String, Tag> entry : set().entrySet()) {
                String tag = entry.getKey();
                Tag value = entry.getValue();
                ArrayDeque<String> compounds = new ArrayDeque<>(List.of(tag.split("\\.")));
                setTag(nbt, compounds, value);
            }
        }
    }

    public record AppendTag(Map<String, Tag> append) implements TagModifier {
        private static final Codec<Tag> TAG_CODEC = Codec.PASSTHROUGH.xmap(dynamic -> dynamic.convert(NbtOps.INSTANCE).getValue(), tag -> new Dynamic<>(NbtOps.INSTANCE, tag));
        public static final MapCodec<AppendTag> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.unboundedMap(Codec.STRING, TAG_CODEC).fieldOf("append").forGetter(AppendTag::append)
        ).apply(instance, AppendTag::new));

        @Override
        public MapCodec<AppendTag> type() {
            return APPEND_TAG.get();
        }

        private void appendTag(CompoundTag nbt, ArrayDeque<String> compounds, Tag value) {
            if (compounds.isEmpty()) return;
            String first = compounds.pollFirst();
            if (compounds.isEmpty()) {
                ListTag list = nbt.getListOrEmpty(first);
                if (!list.isEmpty() && list.getFirst().getId() != value.getId()) {
                    list = new ListTag();
                }
                list.add(value);
                nbt.put(first, list);
                return;
            }
            nbt.getCompound(first).ifPresent(child -> appendTag(child, compounds, value));
        }

        @Override
        public void modify(CompoundTag nbt) {
            for (Map.Entry<String, Tag> entry : append().entrySet()) {
                String tag = entry.getKey();
                Tag value = entry.getValue();
                ArrayDeque<String> compounds = new ArrayDeque<>(List.of(tag.split("\\.")));
                appendTag(nbt, compounds, value);
            }
        }
    }
}
