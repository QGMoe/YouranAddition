package top.qiguaiaaaa.youranaddition.mixin.temperature.block;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.qiguaiaaaa.youranaddition.block.BlockYouranRainCollector;
import toughasnails.init.ModBlocks;
import toughasnails.util.inventory.CreativeTabTAN;

@Mixin(value = ModBlocks.class,remap = false)
public abstract class MixinTANModBlocks {

    @Shadow
    public static Block registerBlock(Block block, String blockName, CreativeTabs tab) {
        return null;
    }

    /**
     * @author
     * @reason
     */
    @Redirect(method = "init",at = @At(ordinal = 1,target = "Ltoughasnails/init/ModBlocks;registerBlock(Lnet/minecraft/block/Block;Ljava/lang/String;)Lnet/minecraft/block/Block;" , value = "INVOKE"))
    private static Block returnYouranRainCollector(Block block,String name){
        block = new BlockYouranRainCollector();
        return registerBlock(block,name,CreativeTabTAN.instance);
    }

}
