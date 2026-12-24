package com.itmecasey.barelybuildingwand.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/** The place sound through Forge's lookup, which lets a block answer for where it stands. */
final class ForgeSounds {
    private ForgeSounds() {
    }

    static void playPlace(ServerLevel level, BlockPos pos, BlockState state) {
        BlockSoundSet sounds = state.getSounds(level, pos, null);
        sounds.placeSound().ifPresent(sound ->
            level.playSound(null, pos, sound.value(), SoundSource.BLOCKS, (sounds.volume() + 1.0f) / 2.0f, sounds.pitch() * 0.8f));
    }
}
