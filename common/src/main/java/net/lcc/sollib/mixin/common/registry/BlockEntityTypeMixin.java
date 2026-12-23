package net.lcc.sollib.mixin.common.registry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityType.class)
public class BlockEntityTypeMixin {
    @ModifyReturnValue(method = "isValid", at = @At("RETURN"))
    private boolean isValid(boolean original, BlockState state) {
        BlockEntityType<?> self = (BlockEntityType<?>) (Object) this;
        if (BlockEntityType.SIGN.equals(self) && (state.getBlock() instanceof StandingSignBlock || state.getBlock() instanceof WallSignBlock)) {
            return true;
        }
        else if (BlockEntityType.HANGING_SIGN.equals(self) && (state.getBlock() instanceof CeilingHangingSignBlock || state.getBlock() instanceof WallHangingSignBlock)) {
            return true;
        }
        else return original;
    }
}
