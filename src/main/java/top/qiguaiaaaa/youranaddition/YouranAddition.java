package top.qiguaiaaaa.youranaddition;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;
import top.qiguaiaaaa.youranaddition.config.YouranConfig;
import top.qiguaiaaaa.youranaddition.helper.HelperMixin;
import top.qiguaiaaaa.youranaddition.helper.TemperatureRangeModifier;
import top.qiguaiaaaa.youranaddition.init.YouranBlockInit;
import top.qiguaiaaaa.youranaddition.init.YouranModifiersInit;
import top.qiguaiaaaa.youranaddition.temperature.YouranTemperatureRanges;
import toughasnails.api.temperature.TemperatureScale.TemperatureRange;

import java.io.File;

@Mod(modid = YouranAddition.MODID, name = YouranAddition.NAME, version = YouranAddition.VERSION,dependencies = "required-before:toughasnails;required:mixinbooter;required:youranmod")
public class YouranAddition {
    public static final String MODID = "youranaddition";
    public static final String NAME = "Youran Addition";
    public static final String VERSION = "1.0.0";

    @SidedProxy(clientSide = "top.qiguaiaaaa.youranaddition.ClientProxy", serverSide = "top.qiguaiaaaa.youranaddition.CommonProxy")
    private static CommonProxy proxy;

    private static Logger logger;

    public static YouranConfig config;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        File configFile = new File(event.getModConfigurationDirectory(), "Youran_Addition.cfg");
        config = new YouranConfig(configFile);
        config.loadConfig();
        logger.info(YouranTemperatureRanges.loadingRanges()?"Loading Temperature Ranges Succeeded":"Failed to Loading Temperature Ranges");
        HelperMixin.loadingMixinedClass();

        YouranModifiersInit.init();
        YouranBlockInit.init();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        logger.info(Test.test());
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event){
    }
    public static Logger getLogger(){
        return logger;
    }
}
