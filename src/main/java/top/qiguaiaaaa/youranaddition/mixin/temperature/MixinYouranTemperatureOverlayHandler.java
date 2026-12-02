package top.qiguaiaaaa.youranaddition.mixin.temperature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureOverlayHandler;
import top.qiguaiaaaa.youranaddition.temperature.YouranTemperatureRanges.YouranTemperatureRange;
import toughasnails.api.temperature.Temperature;
import toughasnails.api.temperature.TemperatureScale;
import toughasnails.handler.temperature.TemperatureOverlayHandler;

import static toughasnails.util.RenderUtils.drawTexturedModalRect;

import top.qiguaiaaaa.youranaddition.enums.YouranFlashType;
import top.qiguaiaaaa.youranaddition.enums.YouranTemperatureIcon;

import java.util.Random;

@Mixin(value = TemperatureOverlayHandler.class,remap = false)
public class MixinYouranTemperatureOverlayHandler implements IYouranTemperatureOverlayHandler {

    @Shadow
    @Final
    public static ResourceLocation ICE_VIGNETTE;
    @Shadow
    @Final
    public static ResourceLocation FIRE_VIGNETTE;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private int updateCounter;
    @Shadow
    private int flashCounter;
    @Shadow
    private int prevTemperatureLevel;

    private YouranFlashType youranFlashType = YouranFlashType.DECREASE;

    @Shadow
    @Final
    private Random random = new Random();

    private int hotRangeStart = TemperatureScale.getRangeStart(TemperatureScale.TemperatureRange.HOT);
    private int veryHotRangeStart = TemperatureScale.getRangeStart(YouranTemperatureRange.VERY_HOT.getTANRange());

    /**
     * @author
     * @reason
     */
    @Overwrite
    private void drawTemperatureVignettes(int width, int height, Temperature temperature) {
        TemperatureScale.TemperatureRange temperatureRange = temperature.getRange();
        float opacityDelta = temperature.getRangeDelta(false);

        ResourceLocation vignetteLocation = null;

        if (temperatureRange == TemperatureScale.TemperatureRange.ICY) {
            opacityDelta = 1.0F - temperature.getRangeDelta(true);
            vignetteLocation = ICE_VIGNETTE;
        } else if (temperatureRange == TemperatureScale.TemperatureRange.HOT) {
            vignetteLocation = FIRE_VIGNETTE;
        } else if (temperatureRange == YouranTemperatureRange.VERY_HOT.getTANRange() || temperatureRange == YouranTemperatureRange.FIRE.getTANRange()) {
            opacityDelta = 1.0F;
            vignetteLocation = FIRE_VIGNETTE;
        }

        if (vignetteLocation != null) {
            minecraft.getTextureManager().bindTexture(vignetteLocation);

            GlStateManager.enableBlend();
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, opacityDelta);
            GlStateManager.disableAlpha();
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.getBuffer();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
            buffer.pos(0.0D, height, -90.0D).tex(0.0D, 1.0D).endVertex();
            buffer.pos(width, height, -90.0D).tex(1.0D, 1.0D).endVertex();
            buffer.pos(width, 0.0D, -90.0D).tex(1.0D, 0.0D).endVertex();
            buffer.pos(0.0D, 0.0D, -90.0D).tex(0.0D, 0.0D).endVertex();
            tessellator.draw();
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.enableAlpha();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    private void drawTemperature(int width, int height, Temperature temperature)
    {
        int left = width / 2 - 8;
        int top = height - 52;

        int temperatureLevel = temperature.getRawValue();

        TemperatureScale.TemperatureRange temperatureRange = temperature.getRange();

        if (temperatureRange == TemperatureScale.TemperatureRange.ICY || temperatureLevel>=hotRangeStart)
        {
            float shakeDelta = temperatureRange == TemperatureScale.TemperatureRange.ICY ? temperature.getRangeDelta(true) : temperature.getRangeDelta(false);
            if(temperatureRange == YouranTemperatureRange.VERY_HOT.getTANRange() || temperatureRange == YouranTemperatureRange.FIRE.getTANRange()){
                shakeDelta = (float)((temperatureLevel-veryHotRangeStart+1)/5)+1.0F;
            }

            if ((updateCounter % 1) == 0)
            {
                top += (int)((random.nextInt(3) - 1) * Math.min(shakeDelta * 3F, 1.0));
                left += (int)((random.nextInt(3) - 1) * Math.min(shakeDelta * 1.5F, 1.0));
            }
        }

        if (prevTemperatureLevel == -1) prevTemperatureLevel = temperatureLevel;

        if (temperatureLevel > prevTemperatureLevel)
        {
            flashCounter = updateCounter + 16;
            youranFlashType = YouranFlashType.INCREASE;
        }
        else if (temperatureLevel < prevTemperatureLevel)
        {
            flashCounter = updateCounter + 16;
            youranFlashType = YouranFlashType.DECREASE;
        }

        prevTemperatureLevel = temperatureLevel;

        YouranTemperatureIcon  temperatureIcon = getYouranTemperatureIcon(temperatureLevel);
        int updateDelta = flashCounter - updateCounter;

        drawTexturedModalRect(left, top, 16 * (temperatureIcon.backgroundIndex), 0, 16, 16);
        drawTexturedModalRect(left, top, 16 * (temperatureIcon.foregroundIndex), 0, 16, 16);

        if (temperatureIcon == YouranTemperatureIcon.BALL)
        {
            renderColouredBall(left, top, temperature, 0);
        }

        if (flashCounter > (long)updateCounter)
        {
            if (updateDelta > 6 && updateDelta / 3L % 2L == 1L)
            {
                drawTexturedModalRect(left, top, 16 * (temperatureIcon.backgroundIndex + youranFlashType.backgroundShift), 0, 16, 16);
                drawTexturedModalRect(left, top, 16 * (temperatureIcon.foregroundIndex + youranFlashType.foregroundShift), 0, 16, 16);

                if (temperatureIcon == YouranTemperatureIcon.BALL)
                {
                    renderColouredBall(left, top, temperature, 2);
                }
            }

            GlStateManager.pushMatrix();

            if (youranFlashType == YouranFlashType.INCREASE)
            {
                GL11.glTranslatef(left + 16F, top + 16F, 0F);
                GL11.glRotatef(180F, 0F, 0F, 1F);
            }
            else
            {
                GL11.glTranslatef(left, top, 0F);
            }

            drawTexturedModalRect(0, 0, 16 * (16 - updateDelta), 16 * 15, 16, 16);
            GlStateManager.popMatrix();
        }
    }

    @Shadow
    private void renderColouredBall(int x, int y, Temperature temperature, int textureShift) {}

    private static YouranTemperatureIcon getYouranTemperatureIcon(int scalePos) {
        if (scalePos >= 0 && scalePos <= TemperatureScale.getScaleTotal()) {
            YouranTemperatureIcon temperatureIcon = null;

            for(int index = 0; index < YouranTemperatureIcon.values().length; ++index) {
                temperatureIcon = YouranTemperatureIcon.values()[index];
                if (TemperatureScale.isScalePosInRange(scalePos, temperatureIcon.startRange, temperatureIcon.endRange)) {
                    break;
                }
            }

            return temperatureIcon;
        } else {
            return null;
        }
    }

    @Override
    public int getFlashCounter() {
        return flashCounter;
    }
}
