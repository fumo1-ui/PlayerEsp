package playeresp.mixin;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import playeresp.ChunkScan;

@Mixin(ClientChunkCache.class)
abstract class ChunkHook {
    @Inject(method="replaceWithPacketData",at=@At("RETURN"))
    private void esp$loaded(CallbackInfoReturnable<LevelChunk> ci){
        ChunkScan.track(ci.getReturnValue());
    }
}
