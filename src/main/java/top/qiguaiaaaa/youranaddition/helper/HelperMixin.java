package top.qiguaiaaaa.youranaddition.helper;

import net.minecraftforge.common.MinecraftForge;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import top.qiguaiaaaa.youranaddition.inter.ITemperatureStatTableHandler;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureOverlayHandler;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureScale;
import toughasnails.api.temperature.TemperatureScale;
import toughasnails.handler.temperature.TemperatureOverlayHandler;
import toughasnails.handler.temperature.TemperatureStatTableHandler;

public class HelperMixin {
    private static void loadingTemperatureScale(){
        sendLoadingMessage(TemperatureScale.class.getName());
        ((IYouranTemperatureScale)new TemperatureScale()).getTemperaturesSecondDerivative();
    }

    private static void sendLoadingMessage(String className){
        YouranAddition.getLogger().info("Is loading Mixin for Class "+className);
    }

    public static void loadingMixinedClass(){
        loadingTemperatureScale();
        loadingTemperatureOverlayHandler();
        loadingTemperatureStatTableHandler();
    }

    private static void loadingTemperatureOverlayHandler() {
        sendLoadingMessage(TemperatureOverlayHandler.class.getName());
        ((IYouranTemperatureOverlayHandler)new TemperatureOverlayHandler()).getFlashCounter();
    }

    private static void loadingTemperatureStatTableHandler() {
        sendLoadingMessage(TemperatureStatTableHandler.class.getName());
        TemperatureStatTableHandler handler = new TemperatureStatTableHandler();
        ((ITemperatureStatTableHandler)handler).addStatTable(null);
        //MinecraftForge.EVENT_BUS.register(handler);
    }
}
