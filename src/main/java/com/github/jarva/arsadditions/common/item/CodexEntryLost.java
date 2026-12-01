package com.github.jarva.arsadditions.common.item;

import com.github.jarva.arsadditions.setup.registry.names.AddonItemNames;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import net.minecraft.util.RandomSource;

public class CodexEntryLost extends CodexEntry {
    public CodexEntryLost() {
        super(AddonItemNames.CODEX_ENTRY_LOST);
    }

    @Override
    public int getExpAmount(RandomSource random) {
        return 160;
    }

    @Override
    public SpellTier getTier() {
        return SpellTier.TWO;
    }
}
