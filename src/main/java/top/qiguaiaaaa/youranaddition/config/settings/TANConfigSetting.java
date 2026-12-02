package top.qiguaiaaaa.youranaddition.config.settings;

import top.qiguaiaaaa.youranaddition.YouranAddition;

public enum TANConfigSetting implements IConfigSetting{
    TEMPERATURES_SECOND_DERIVATIVE("Temperatures Second Derivative","The change speed of the temperature changes. Higher number means faster changes."),
    COIL_DIMENSIONS_BLACK_LIST("Coil Dimensions Black List","The black list decides where Temperature Coils will check if the area is hollow./n Add any dimension id where Temperature Coils will cause high lags when working."),

    LIQUID_MODIFIER_MULTIPLIER("Liquid Modifier Multiplier","The higher the value, the temperature effect to liquids is more larger."),
    WEATHER_MODIFIER_MULTIPLIER("Weather Modifier Multiplier","The higher the value, the temperature effect to Wet Status is more larger.");

    private String settingName;
    private String commit;
    private String translationKey;
    TANConfigSetting(String settingName,String commit){
        this.settingName = settingName;
        this.translationKey = YouranAddition.MODID+".tan_config."+settingName.toLowerCase().replaceAll("\\s+", "_");;
        this.commit = commit;
    }

    @Override
    public String getName() {
        return settingName;
    }

    @Override
    public String getCommit() {
        return commit;
    }

    @Override
    public String getTranslationKey() {
        return translationKey;
    }

    @Override
    public void setCommit(String commit) {
        this.commit = commit;
    }
}
