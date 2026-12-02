package top.qiguaiaaaa.youranaddition.init;

import top.qiguaiaaaa.youranaddition.temperature.modifier.LiquidModifier;
import toughasnails.api.temperature.TemperatureHelper;

public class YouranModifiersInit {

    public static void init(){
        TemperatureHelper.registerTemperatureModifier(new LiquidModifier("fluid"));
    }
}
