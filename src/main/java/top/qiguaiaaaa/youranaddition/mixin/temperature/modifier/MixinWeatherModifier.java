package top.qiguaiaaaa.youranaddition.mixin.temperature.modifier;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import top.qiguaiaaaa.youranaddition.config.YouranConfig;
import toughasnails.api.temperature.IModifierMonitor;
import toughasnails.api.temperature.Temperature;
import toughasnails.init.ModConfig;
import toughasnails.temperature.modifier.TemperatureModifier;
import toughasnails.temperature.modifier.WeatherModifier;

@Mixin(value = WeatherModifier.class,remap = false)
public abstract class MixinWeatherModifier extends TemperatureModifier{
    static private float multiplier = generateMultiplier();

    public MixinWeatherModifier(String id) {
        super(id);
    }

    /**
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite
    public Temperature applyPlayerModifiers(EntityPlayer player, Temperature initialTemperature, IModifierMonitor monitor) {
        World world = player.world;
        int temperatureLevel = initialTemperature.getRawValue();
        int newTemperatureLevel = temperatureLevel;

        BlockPos playerPos = player.getPosition();
        Block block = world.getBlockState(playerPos).getBlock();

        if (player.isWet()) {
            Fluid fluid = null;
            try{
                IFluidBlock fluidBlock = (IFluidBlock)block;
                fluid = fluidBlock.getFluid();
            }catch(ClassCastException e) {
                fluid = null;
            }
            int temp = 300;
            if(fluid != null){
                temp = fluid.getTemperature();
                if(!((temp<=350)&&(temp>=280))){
                    return initialTemperature;
                }
            }
            double different =(temp - 300)*multiplier;
            newTemperatureLevel += (int) (ModConfig.temperature.wetModifier + different);
            monitor.addEntry(new IModifierMonitor.Context(this.getId(), "Wet", initialTemperature, new Temperature(newTemperatureLevel)));
        }
        else if (world.isRaining() && world.canSeeSky(playerPos) && world.getBiome(playerPos).getEnableSnow()) {
            newTemperatureLevel += ModConfig.temperature.snowModifier;
            monitor.addEntry(new IModifierMonitor.Context(this.getId(), "Snow", initialTemperature, new Temperature(newTemperatureLevel)));
        }

        return new Temperature(newTemperatureLevel);
    }

    private static float generateMultiplier(){
        return YouranAddition.config.weatherModifierMultiplier;
    }

    @Shadow
    public abstract boolean isPlayerSpecific();
}
