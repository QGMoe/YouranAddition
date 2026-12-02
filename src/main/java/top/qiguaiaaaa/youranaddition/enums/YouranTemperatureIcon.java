package top.qiguaiaaaa.youranaddition.enums;

import top.qiguaiaaaa.youranaddition.temperature.YouranTemperatureRanges;
import toughasnails.api.temperature.TemperatureScale;

public enum YouranTemperatureIcon {
    SNOWFLAKE(0, 9,TemperatureScale.TemperatureRange.ICY),
    BALL(1, 10, TemperatureScale.TemperatureRange.COOL, TemperatureScale.TemperatureRange.WARM),
    FIRE(2, 11, TemperatureScale.TemperatureRange.HOT, YouranTemperatureRanges.YouranTemperatureRange.FIRE.getTANRange());

    public final int backgroundIndex;
    public final int foregroundIndex;
    public final TemperatureScale.TemperatureRange startRange;
    public final TemperatureScale.TemperatureRange endRange;

    YouranTemperatureIcon(int backgroundIndex, int foregroundIndex, TemperatureScale.TemperatureRange startRange, TemperatureScale.TemperatureRange endRange) {
        this.backgroundIndex = backgroundIndex;
        this.foregroundIndex = foregroundIndex;
        this.startRange = startRange;
        this.endRange = endRange;
    }

    YouranTemperatureIcon(int backgroundIndex, int foregroundIndex, TemperatureScale.TemperatureRange range) {
        this(backgroundIndex, foregroundIndex, range, range);
    }
}
