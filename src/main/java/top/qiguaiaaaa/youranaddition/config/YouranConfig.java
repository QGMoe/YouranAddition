package top.qiguaiaaaa.youranaddition.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import top.qiguaiaaaa.youranaddition.config.settings.IConfigSetting;
import top.qiguaiaaaa.youranaddition.config.settings.TANConfigSetting;

import java.io.File;

public class YouranConfig{
    private Configuration config;

    //TANConfig
    public final String TAN_SETTINGS = "Tough As Nails Settings";
    public float temperaturesSecondDerivative;
    public Property coilDimensionsBlackList;

    public float liquidModifierMultiplier;

    public float weatherModifierMultiplier;

    public YouranConfig(File configFile){
        config = new Configuration(configFile);
    }

    public void loadConfig(){
        config.load();
        temperaturesSecondDerivative = getFloatSetting(TANConfigSetting.TEMPERATURES_SECOND_DERIVATIVE, TAN_SETTINGS,4.8f, 0.0f, 100.0f);
        coilDimensionsBlackList = getIntArraySetting(TANConfigSetting.COIL_DIMENSIONS_BLACK_LIST,TAN_SETTINGS,new int[]{-1,1,7},Integer.MIN_VALUE,Integer.MAX_VALUE);
        liquidModifierMultiplier = getFloatSetting(TANConfigSetting.LIQUID_MODIFIER_MULTIPLIER,TAN_SETTINGS,0.02f,0.0f,1.0f);
        weatherModifierMultiplier = getFloatSetting(TANConfigSetting.WEATHER_MODIFIER_MULTIPLIER,TAN_SETTINGS,0.1f,0.0f,1.0f);

        if (config.hasChanged()) {
            config.save(); // 保存配置文件
        }
    }

    public int getIntSetting(IConfigSetting setting,String category,int defaultValue,int minValue,int maxValue){
        return config.getInt(setting.getName(),category,defaultValue,minValue,maxValue,setting.getCommit(),setting.getTranslationKey());
    }

    public Property getIntArraySetting(IConfigSetting setting, String category, int[] defaultValue, int minValue, int maxValue){
        return config.get(category,setting.getName(),defaultValue,setting.getCommit(),minValue,maxValue);
    }

    public float getFloatSetting(IConfigSetting setting,String category,float defaultValue,float minValue,float maxValue){
        return config.getFloat(setting.getName(),category,defaultValue,minValue,maxValue,setting.getCommit(),setting.getTranslationKey());
    }


    @SubscribeEvent
    public void onConfigurationChangedEvent(ConfigChangedEvent.OnConfigChangedEvent event)
    {
        if (event.getModID().equalsIgnoreCase(YouranAddition.MODID))
        {
            loadConfig();
        }
    }


}
