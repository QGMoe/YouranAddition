package top.qiguaiaaaa.youranaddition.mixin.temperature;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.*;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureModifier;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureScale;
import toughasnails.api.TANPotions;
import toughasnails.api.config.GameplayOption;
import toughasnails.api.config.SyncedConfig;
import toughasnails.api.temperature.*;
import toughasnails.temperature.TemperatureDebugger;
import toughasnails.temperature.TemperatureHandler;
import toughasnails.temperature.modifier.TemperatureModifier;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Mixin(value = TemperatureHandler.class ,remap = false )
public abstract class MixinTemperatureHandler {
    @Shadow
    private int temperatureLevel;
    @Shadow
    private int prevTemperatureLevel;
    @Shadow
    private int temperatureTimer;
    @Shadow
    private Map<String, TemperatureModifier.ExternalModifier> externalModifiers;

    @Shadow
    @Final
    public TemperatureDebugger debugger;

    private World overWorld = DimensionManager.getWorld(0);

    private long worldTimer = overWorld.getTotalWorldTime();

    private static TemperatureScale scale = new TemperatureScale();

    /**
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite
    public void update(EntityPlayer player, World world, TickEvent.Phase phase)
    {
        if (!SyncedConfig.getBooleanValue(GameplayOption.ENABLE_TEMPERATURE))
            return;

        if (phase == TickEvent.Phase.END && !world.isRemote)
        {
            worldTimer = overWorld.getTotalWorldTime();
            int targetTemperature = getPlayerTarget(player);
            int tempChangeTicks = TemperatureScale.getRateForTemperatures(temperatureLevel, targetTemperature);

            boolean incrementTemperature = ++temperatureTimer >= tempChangeTicks;
            boolean updateClient = ++debugger.debugTimer % 5 == 0;

            debugger.temperatureTimer = temperatureTimer;
            debugger.changeTicks = tempChangeTicks;

            Iterator<Map.Entry<String, TemperatureModifier.ExternalModifier>> it = externalModifiers.entrySet().iterator();

            List<String> toRemove=new ArrayList();

            while (it.hasNext())
            {
                Map.Entry<String, TemperatureModifier.ExternalModifier> entry = it.next();

                if (((IYouranTemperatureModifier)entry.getValue()).getEndLongTime() < this.worldTimer)
                {
                    toRemove.add(entry.getKey());
                }
            }
            for(String removeEntry: toRemove) {
                this.externalModifiers.remove(removeEntry);
            }

            if (incrementTemperature)
            {
                if (!player.isCreative() && (world.getDifficulty() != EnumDifficulty.PEACEFUL || SyncedConfig.getBooleanValue(GameplayOption.ENABLE_PEACEFUL)))
                {
                    this.addTemperature(new Temperature((int)Math.signum(targetTemperature - this.temperatureLevel)));
                }
                this.temperatureTimer = 0;
            }

            addPotionEffects(player);

            if (updateClient)
            {
                //This works because update is only called if !world.isRemote
                debugger.finalize((EntityPlayerMP)player);
            }
        }
    }

    /**
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite
    public int getPlayerTarget(EntityPlayer player)
    {
        int targetTemperature = TemperatureHelper.getTargetAtPosUnclamped(player.world, player.getPosition(), debugger).getRawValue();

        for (ITemperatureModifier modifier : TemperatureHelper.getTemperatureModifiers().values())
        {
            if (modifier.isPlayerSpecific())
                targetTemperature = modifier.applyPlayerModifiers(player, new Temperature(targetTemperature), debugger).getRawValue();
        }

        Temperature preClimatisationTemp = new Temperature(targetTemperature);
        for (TemperatureModifier.ExternalModifier modifier : this.externalModifiers.values())
        {
            targetTemperature = targetTemperature + modifier.getAmount();
        }
        debugger.addEntry(new IModifierMonitor.Context("climatisation", "Climatisation", preClimatisationTemp, new Temperature(targetTemperature)));
        debugger.targetTemperature = targetTemperature;
        // temperature values can't be above or less than the scale allows
        return targetTemperature;
    }

    /**
     * @author QiguaiAAAA
     * @reason 重写实现
     */
    @Overwrite
    private void addPotionEffects(EntityPlayer player)
    {
        if(player.capabilities.isCreativeMode) {
            return;
        }
        if(!SyncedConfig.getBooleanValue(GameplayOption.ENABLE_TEMPERATURE)){
            return;
        }

        float extremityDelta = (3.0F / 6.0F);

        int hypoRangeSize = (int)(TemperatureScale.TemperatureRange.ICY.getRangeSize() * extremityDelta);
        int hypoRangeStart = hypoRangeSize - 1;
        int hyperRangeSize = (int)(TemperatureScale.TemperatureRange.HOT.getRangeSize() * extremityDelta);
        int hyperRangeStart = (((IYouranTemperatureScale)scale).getScaleNormalTotal() + 1) - hyperRangeSize;

        if (this.temperatureLevel <= hypoRangeStart && (!player.isPotionActive(TANPotions.cold_resistance)) && (temperatureLevel < prevTemperatureLevel || !player.isPotionActive(TANPotions.hypothermia)))
        {
            addPotionEffect(player, TANPotions.hypothermia,getPotionEffectsLevel(hypoRangeStart- temperatureLevel));
        }
        else if (this.temperatureLevel >= hyperRangeStart && (!player.isPotionActive(TANPotions.heat_resistance)) && (temperatureLevel > prevTemperatureLevel || !player.isPotionActive(TANPotions.hyperthermia)))
        {
            int difference = temperatureLevel -hyperRangeStart;
            addPotionEffect(player, TANPotions.hyperthermia,getPotionEffectsLevel(difference));
            if(difference<9){
                return;
            }
            player.setFire(20);

        }
    }

    private void addPotionEffect(EntityPlayer player, Potion potion, int level){
        player.removePotionEffect(potion);
        player.addPotionEffect(new PotionEffect(potion, 200, level));
    }

    private int getPotionEffectsLevel(int difference){
        return Math.min(difference/4,2);
    }

    @Shadow
    public abstract void addTemperature(Temperature difference);

    /**
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite
    public void applyModifier(String name, int amount, int rate, int duration) {
        TemperatureModifier.ExternalModifier modifier;
        if (this.externalModifiers.containsKey(name)) {
            modifier = this.externalModifiers.get(name);
            modifier.setAmount(amount);
            modifier.setRate(rate);
            ((IYouranTemperatureModifier)modifier).setEndLongTime(this.worldTimer + duration);
        } else {
            modifier = new TemperatureModifier.ExternalModifier(name, amount, rate, 0);
            ((IYouranTemperatureModifier)modifier).setEndLongTime(this.worldTimer + duration);
            this.externalModifiers.put(name, modifier);
        }

    }

}
