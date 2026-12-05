package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.playerdata.VisualFireable;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Entity.class)
public abstract class EntityMixin implements VisualFireable {

    @Shadow
    @Final
    protected static int FLAG_ONFIRE;
    @Shadow
    private boolean hasVisualFire;

    @Shadow
    protected abstract void setSharedFlag(int index, boolean value);

    @Override
    public void bigchickenblocks$setHasVisualFire(boolean hasVisualFire) {
        this.hasVisualFire = hasVisualFire;
        setSharedFlag(FLAG_ONFIRE, hasVisualFire);
    }
}
