package top.qiguaiaaaa.youranaddition.config.settings;

public interface IConfigSetting {

    abstract String getName();

    abstract String getCommit();

    abstract String getTranslationKey();

    abstract void setCommit(String commit);
}
