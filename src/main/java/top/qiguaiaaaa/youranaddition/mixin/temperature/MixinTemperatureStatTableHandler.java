package top.qiguaiaaaa.youranaddition.mixin.temperature;

import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import top.qiguaiaaaa.youranaddition.inter.ITemperatureStatTableHandler;
import top.qiguaiaaaa.youranaddition.temperature.YouranStatTable;
import toughasnails.api.TANCapabilities;
import toughasnails.api.temperature.IModifierMonitor;
import toughasnails.api.temperature.TemperatureScale;
import toughasnails.handler.temperature.TemperatureStatTableHandler;
import toughasnails.temperature.TemperatureDebugger;
import toughasnails.temperature.TemperatureHandler;

import java.util.ArrayList;
import java.util.Map;

@Mixin(value = TemperatureStatTableHandler.class,remap = false)
public class MixinTemperatureStatTableHandler implements ITemperatureStatTableHandler {

    private static ArrayList<YouranStatTable> youranStatTables = Lists.newArrayList();
    private static YouranStatTable YOURAN_TEMPERATURE_TABLE = new YouranStatTable("target");
    private static YouranStatTable YOURAN_RATE_TABLE = new YouranStatTable("rate");

    private static boolean isInited = false;

    /**
     * @author QiguaiAAAA
     * @reason Add Translation Support
     */
    @SubscribeEvent
    @Overwrite
    public void onPostRenderOverlay(RenderGameOverlayEvent.Post event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        TemperatureHandler temperatureHandler = (TemperatureHandler)player.getCapability(TANCapabilities.TEMPERATURE, null);
        TemperatureDebugger debugger = temperatureHandler.debugger;
        int currentTemp = temperatureHandler.getTemperature().getRawValue();

        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL && debugger.isGuiVisible()) {
            String targetProgress = ""+ TextFormatting.RED + currentTemp + "/" + debugger.targetTemperature + getCappedText(debugger.targetTemperature);
            String rateProgress = ""+ TextFormatting.RED + debugger.temperatureTimer + "/" + debugger.changeTicks;

            YOURAN_TEMPERATURE_TABLE.resetRows();
            YOURAN_RATE_TABLE.resetRows();
            YOURAN_TEMPERATURE_TABLE.setAddition(targetProgress);
            YOURAN_RATE_TABLE.setAddition(rateProgress);

            for (Map.Entry<String, IModifierMonitor.Context> entry : debugger.modifiers.entrySet())
            {
                YOURAN_TEMPERATURE_TABLE.addRowWithoutTranslationKey(entry.getValue().description, entry.getValue().endTemperature.getRawValue() - entry.getValue().startTemperature.getRawValue());
            }

            int gradient = TemperatureScale.getRateForTemperatures(currentTemp, debugger.targetTemperature) - TemperatureScale.getAdjustedBaseRate(currentTemp);
            if (gradient != 0) YOURAN_RATE_TABLE.addRow("gradient", gradient);

            int extremityModifier = TemperatureScale.getAdjustedBaseRate(currentTemp) - TemperatureScale.getBaseTemperatureChangeTicks();
            if (extremityModifier != 0) YOURAN_RATE_TABLE.addRow("extremity", extremityModifier);

            drawTables(event.getResolution());
        }

    }

    /**
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite
    private void drawTables(ScaledResolution resolution)
    {
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        int screenWidth = resolution.getScaledWidth();
        int screenHeight = resolution.getScaledHeight();

        int totalTableHeight = 2 * (youranStatTables.size() - 1);
        for (YouranStatTable statTable : youranStatTables)
        {
            totalTableHeight += statTable.getHeight();
        }

        int startY = screenHeight / 2 - totalTableHeight / 2;
        int accumulatedHeight = 0;

        for (int i = 0; i < youranStatTables.size(); i++)
        {
            YouranStatTable currentTable = youranStatTables.get(i);
            currentTable.drawTable(1, startY + accumulatedHeight);
            accumulatedHeight += currentTable.getHeight() + 2;
        }
    }


    @Shadow
    private static String getCappedText(int targetTemperature) {
        return "";
    }

    @Shadow
    private static String getFormattedInt(int i) {
        return "";
    }

    @Override
    public String getFormattedIntPublic(int i){
        return getFormattedInt(i);
    }

    @Override
    public void addStatTable(YouranStatTable table) {
        if(table == null){
            init();
            return;
        }
        youranStatTables.add(table);
    }

    private static void init(){
        if(isInited){
            return;
        }
        youranStatTables.add(YOURAN_TEMPERATURE_TABLE);
        youranStatTables.add(YOURAN_RATE_TABLE);
        isInited = true;
    }
}
