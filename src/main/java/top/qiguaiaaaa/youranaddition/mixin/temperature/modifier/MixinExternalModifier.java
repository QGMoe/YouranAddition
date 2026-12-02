package top.qiguaiaaaa.youranaddition.mixin.temperature.modifier;

import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureModifier;
import toughasnails.temperature.modifier.TemperatureModifier;

@Mixin(value = TemperatureModifier.ExternalModifier.class,remap = false)
public class MixinExternalModifier implements IYouranTemperatureModifier {
    @Shadow
    private String name;
    @Shadow
    private int amount;
    @Shadow
    private int rate;
    @Shadow
    private int endTime;

    private long endLongTime = this.endTime;

    @Overwrite
    public NBTTagCompound serializeNBT() {
        NBTTagCompound compound = new NBTTagCompound();

        compound.setString("Name", this.name);
        compound.setInteger("Amount", this.amount);
        compound.setInteger("Rate", this.rate);
        compound.setLong("EndTime", this.endLongTime);

        return compound;
    }

    @Overwrite
    public void deserializeNBT(NBTTagCompound nbt) {
        this.name = nbt.getString("Name");
        this.amount = nbt.getInteger("Amount");
        this.rate = nbt.getInteger("Rate");
        this.endLongTime = nbt.getLong("EndTime");
        if(endTime==0L){
            //处理以前采用Int的值
            this.endTime = nbt.getInteger("EndTime");
        }
    }

    @Override
    public void setEndLongTime(long endLongTime) {
        this.endLongTime = endLongTime;
    }

    @Override
    public long getEndLongTime() {
        return endLongTime;
    }


    /**
     * @author QiguaiAAAA
     * @reason reriter
     */
    @Overwrite
    public void setEndTime(int endTime){
        this.endLongTime = endTime;
    }

    /**
     * @author QiguaiAAAA
     * @reason overwrite just
     */
    @Overwrite
    public int getEndTime(){
        return (int) this.endLongTime;
    }
}
