package top.qiguaiaaaa.youranaddition.init;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.common.registry.GameRegistry;
import top.qiguaiaaaa.youranaddition.block.TileEntityRainCollector;
import toughasnails.core.ToughAsNails;

public class YouranBlockInit {

    public static void init(){
        initTileEntitys();
    }

    public static void initTileEntitys(){
        registerTileEntity(TileEntityRainCollector.class, ToughAsNails.MOD_ID,"raincollector");
    }

    public static void registerTileEntity(Class<? extends TileEntity> tileEntityClass,String modid, String id)
    {
        GameRegistry.registerTileEntity(tileEntityClass,  modid+ ":" + id);
    }
}
