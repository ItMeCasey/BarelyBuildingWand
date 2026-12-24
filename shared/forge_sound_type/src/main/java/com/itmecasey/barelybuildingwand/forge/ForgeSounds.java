package com.itmecasey.barelybuildingwand.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** The place sound through Forge's lookup, which lets a block answer for where it stands. */
final class ForgeSounds {
    private ForgeSounds() {
    }

    static void playPlace(ServerLevel level, BlockPos pos, BlockState state) {
        SoundType sounds = state.getSoundType(level, pos, null);
        level.playSound(null, pos, sounds.getPlaceSound(), SoundSource.BLOCKS, (sounds.getVolume() + 1.0f) / 2.0f, sounds.getPitch() * 0.8f);
    }
}
