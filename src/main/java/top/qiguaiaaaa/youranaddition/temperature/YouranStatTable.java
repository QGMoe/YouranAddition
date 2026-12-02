package top.qiguaiaaaa.youranaddition.temperature;

import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import top.qiguaiaaaa.youranaddition.inter.ITemperatureStatTableHandler;
import toughasnails.core.ToughAsNails;
import toughasnails.handler.temperature.TemperatureStatTableHandler;

import java.util.ArrayList;

@SideOnly(Side.CLIENT)
public class YouranStatTable {
    private ArrayList<Pair<String, Integer>> rows = Lists.newArrayList();
    private String id;

    private String addition = "";

    private String title;

    private String translationKey;

    private String titleAll;

    private ITemperatureStatTableHandler handler = (ITemperatureStatTableHandler) new TemperatureStatTableHandler();

    public YouranStatTable(String id)
    {
        this.id = id.toLowerCase();
        generateTranslationKey();
    }

    public void addRow(String id, int value)
    {
        String transKey = ToughAsNails.MOD_ID+".stat_table.row."+id.toLowerCase().replaceAll("\\s","");
        this.rows.add(Pair.of(transKey, value));
    }
    public void addRowWithoutTranslationKey(String name, int value)
    {
        this.rows.add(Pair.of(name, value));
    }

    public void resetRows(){
        this.rows.clear();
    }

    public void setAddition(String addition)
    {
        this.addition = addition;
        titleAll = title + " "+addition;
    }

    private void generateTranslationKey(){
        this.translationKey= ToughAsNails.MOD_ID+".stat_table."+this.id.toLowerCase();
        try{
            this.title = I18n.format(translationKey);
            titleAll = title + " "+addition;
        }catch(NullPointerException e){
            YouranAddition.getLogger().error("Cannot find the translation for "+translationKey);
            title = translationKey;
        }
    }

    public void drawTable(int x, int y)
    {
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        int lineWidth = getRowWidth(titleAll);
        int textStart = x + 2;
        int textEnd = textStart + lineWidth;

        for (int i = 0; i < this.rows.size() + 1; i++)
        {
            int rowTopY = y + i * fontRenderer.FONT_HEIGHT + 1;
            int rowBottomY = rowTopY + fontRenderer.FONT_HEIGHT;

            if (i == 0)
            {
                Gui.drawRect(x, rowBottomY - 1, textEnd, y, 1610612736);
                Gui.drawRect(x, rowBottomY, textEnd, rowBottomY - 1, 1342177280);
                fontRenderer.drawString(titleAll, textStart + lineWidth / 2 - fontRenderer.getStringWidth(titleAll) / 2, y + 1, 553648127);
            }
            else
            {
                Pair<String, Integer> row = this.rows.get(i - 1);
                String text = row.getLeft();
                if(text.contains(".")){
                    try{
                        text = I18n.format(row.getLeft());
                    }catch(NullPointerException e){
                        YouranAddition.getLogger().error("Cannot find the translation for "+row.getLeft());
                    }
                }
                int value = row.getRight();
                String formattedValue = handler.getFormattedIntPublic(value);

                Gui.drawRect(x, rowBottomY, textEnd, rowTopY, 1342177280);
                fontRenderer.drawString(text, textStart, rowTopY, 553648127);
                fontRenderer.drawString(formattedValue, textEnd - fontRenderer.getStringWidth(formattedValue), rowTopY, 553648127);
            }
        }
    }

    public int getRowWidth(String title) {
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        int lineWidth = 0;

        for (Pair<String, Integer> entry : this.rows)
        {
            int i = entry.getValue();
            String text = entry.getKey();
            if(text.contains(".")){
                try{
                    text = I18n.format(entry.getLeft());
                }catch(NullPointerException e){
                    YouranAddition.getLogger().error("Cannot find the translation for "+entry.getLeft());
                }
            }
            String string = text + ": " + handler.getFormattedIntPublic(i);

            lineWidth = Math.max(fontRenderer.getStringWidth(string), lineWidth);
        }

        lineWidth = Math.max(fontRenderer.getStringWidth(title), lineWidth);

        return lineWidth;
    }

    public int getHeight() {
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        return (this.rows.size() + 1) * fontRenderer.FONT_HEIGHT + 1;
    }
}
