package top.qiguaiaaaa.youranaddition.inter;

import top.qiguaiaaaa.youranaddition.temperature.YouranStatTable;

public interface ITemperatureStatTableHandler {
    String getFormattedIntPublic(int i);

    void addStatTable(YouranStatTable table);
}
