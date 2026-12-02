package top.qiguaiaaaa.youranaddition.temperature.modifier;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidBlock;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import top.qiguaiaaaa.youranaddition.config.YouranConfig;
import toughasnails.api.temperature.IModifierMonitor;
import toughasnails.api.temperature.Temperature;
import toughasnails.temperature.modifier.TemperatureModifier;

public class LiquidModifier extends TemperatureModifier {

    public static double multiplier = generateMultiplier();

    public LiquidModifier(String id) {
        super(id);
    }

    @Override
    public Temperature applyPlayerModifiers(EntityPlayer player, Temperature initialTemperature, IModifierMonitor monitor) {
        Fluid fluid = isPlayerInLiquid(player);
        int newTemperatureLevel = initialTemperature.getRawValue();
        int difference = 0;
        boolean isLava = false;
        if(fluid == null && !(isLava = checkIsLava(player))){
            return initialTemperature;
        }

        if(isLava){
            difference = (int)(1000*multiplier);
        }else if(isFuildWater(fluid)){
            return initialTemperature;
        }else{
            newTemperatureLevel = initialTemperature.getRawValue();
            int fluidTemp = fluid.getTemperature()-274-37;
            difference = (int)(fluidTemp*multiplier);
        }
        newTemperatureLevel += difference;
        monitor.addEntry(new IModifierMonitor.Context(this.getId(), "Fluid", initialTemperature, new Temperature(newTemperatureLevel)));

        return new Temperature(newTemperatureLevel);
    }

    @Override
    public boolean isPlayerSpecific() {
        return true;
    }

    private static double generateMultiplier(){
        return YouranAddition.config.liquidModifierMultiplier;
    }

    private Fluid isPlayerInLiquid(EntityPlayer player){
        World world = player.getEntityWorld();
        BlockPos pos = player.getPosition();
        Block block = world.getBlockState(pos).getBlock();
        try{
            IFluidBlock Iblock = (IFluidBlock)block;
            return Iblock.getFluid();
        }catch(ClassCastException e) {
            return null;
        }
    }

    public static boolean isFuildWater(Fluid fluid){
        Material material =  fluid.getBlock().getMaterial(fluid.getBlock().getDefaultState());
        if(material == Material.WATER){
            int temp = fluid.getTemperature();
            if(temp==300){
                return true;
            }
        }
        return false;
    }

    private boolean checkIsLava(EntityPlayer player){
        World world = player.getEntityWorld();
        BlockPos pos = player.getPosition();
        Block block = world.getBlockState(pos).getBlock();
        Material material = block.getMaterial(block.getDefaultState());
        if(material == Material.LAVA){
            return true;
        }
        return false;
    }
}
