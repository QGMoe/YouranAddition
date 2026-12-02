package top.qiguaiaaaa.youranaddition.mixin.temperature;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import top.qiguaiaaaa.youranaddition.config.YouranConfig;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureScale;
import top.qiguaiaaaa.youranaddition.temperature.YouranTemperatureRanges.YouranTemperatureRange;
import toughasnails.api.config.SyncedConfig;
import toughasnails.api.config.TemperatureOption;
import toughasnails.api.temperature.TemperatureScale;

@Mixin(value=TemperatureScale.class,remap = false,priority = 100)
public class MixinTemperatureScale implements IYouranTemperatureScale {
    /**
     * 实际上的温度上限
     */
    @Shadow
    private static int scaleTotal;

    /**
     * 一般的温度上限
     */
    private static int scaleNormalTotal = scaleTotal - YouranTemperatureRange.VERY_HOT.getRangeSize()- YouranTemperatureRange.FIRE.getRangeSize();

    /**
     * 各温度区域开始的地方
     */
    @Shadow
    private static int[] rangeStarts;

    /**
     * 关于温度变化延迟的二阶导数
     */
    private static final double tempSecondDerivative = generateTempSecondDerivative();

    /**
     * 获取当前温度到目标温度变化的时差
     * @param temperature 当前温度
     * @param targetTemperature 目标温度
     * @return 时差，单位为刻，最小为20（1秒）
     * @author QiguaiAAAA
     * @reason 原版不好(
     */
    @Overwrite
    public static int getRateForTemperatures(int temperature, int targetTemperature) {
        //温差越大,Rate值越大,且呈几何倍速增长
        double difference = temperature - targetTemperature;
        double rateDelta = Math.abs(difference*difference*getTempeSecondDerivative());

        //温度最快20次改变一次
        return Math.max(20, getBaseTemperatureChangeTicks() - (int)(rateDelta));
    }

    /**
     * 建议直接使用getBaseTemperatureChangeTicks()方法
     * @author QiguaiAAAA
     * @reason 不好
     */
    @Deprecated
    @Overwrite
    public static int getAdjustedBaseRate(int currentScalePos) {
        return getBaseTemperatureChangeTicks();
    }

    /**
     * 获取到一般温度的中心值
     * @return
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite
    public static int getScaleMidpoint() {
        return scaleNormalTotal / 2;
    }

    private static float generateTempSecondDerivative() {
        return YouranAddition.config.temperaturesSecondDerivative;
    }

    @Shadow
    public static int getScaleTotal() {
        return scaleTotal;
    }

    @Override
    public int getScaleNormalTotal() {
        return scaleNormalTotal;
    }

    private static double getTempeSecondDerivative(){
        return tempSecondDerivative;
    }

    @Override
    public double getTemperaturesSecondDerivative() {
        return tempSecondDerivative;
    }

    @Shadow
    public static int getBaseTemperatureChangeTicks(){
        return SyncedConfig.getIntValue(TemperatureOption.BASE_TEMPERATURE_CHANGE_TICKS);
    }
}
