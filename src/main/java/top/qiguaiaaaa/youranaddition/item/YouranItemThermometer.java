package top.qiguaiaaaa.youranaddition.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureScale;
import toughasnails.api.temperature.TemperatureHelper;
import toughasnails.api.temperature.TemperatureScale;

public class YouranItemThermometer extends Item {
    public YouranItemThermometer()
    {
        this.addPropertyOverride(new ResourceLocation("temperature"), new IItemPropertyGetter()
        {
            @Override
            @SideOnly(Side.CLIENT)
            public float apply(ItemStack stack, World worldIn, EntityLivingBase entityIn)
            {
               IYouranTemperatureScale scale =  (IYouranTemperatureScale)new TemperatureScale();

                if (entityIn == null && !stack.isOnItemFrame())
                    return TemperatureScale.getScaleMidpoint();

                Entity entity = entityIn;
                if (stack.isOnItemFrame())
                    entity = stack.getItemFrame();

                World world = worldIn;
                if (world == null)
                    world = entity.world;

                int temp = TemperatureHelper.getTargetAtPos(world, entity.getPosition(), null).getRawValue();
                float result = (temp>scale.getScaleNormalTotal())?1.0F:(float)temp/(float)scale.getScaleNormalTotal();

                return result;
            }
        });
    }
}
