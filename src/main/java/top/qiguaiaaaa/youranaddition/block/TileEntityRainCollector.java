package top.qiguaiaaaa.youranaddition.block;

import blusunrize.immersiveengineering.common.util.Utils;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import toughasnails.fluids.PurifiedWaterFluid;

import javax.annotation.Nullable;

public class TileEntityRainCollector extends TileEntity implements IFluidHandler, IFluidTank, ICapabilityProvider, ITickable {
    public static int idNow = 0;

    public static int[] sideConfig = {1, 0,1,1,1,1};

    public int id = ++idNow;

    public FluidTank fluidTank = new FluidTank(1000);

    public TileEntityRainCollector(){
        fluidTank.setFluid(new FluidStack(PurifiedWaterFluid.instance,0));
        this.setUpFluidTank();
    }

    public TileEntityRainCollector(World world,int amount){
        fluidTank.setFluid(new FluidStack(PurifiedWaterFluid.instance,amount));
        this.setUpFluidTank();
    }

    private void setUpFluidTank(){
        //fluidTank.setTileEntity(this);
        //fluidTank.setCanDrain(true);
        //fluidTank.setCanFill(false);
    }

    public void setFluidTank(FluidStack stack){
        if(stack.amount<0){
            stack.amount=0;
        }
        fluidTank.setFluid(stack);
        this.markDirty();
    }


    @Override
    public IFluidTankProperties[] getTankProperties() {
        return fluidTank.getTankProperties();
    }

    @Nullable
    @Override
    public FluidStack getFluid() {
        return fluidTank.getFluid();
    }

    @Override
    public int getFluidAmount() {
        return fluidTank.getFluidAmount();
    }

    @Override
    public int getCapacity() {
        return fluidTank.getCapacity();
    }

    @Override
    public FluidTankInfo getInfo() {
        return fluidTank.getInfo();
    }

    @Override
    public int fill(FluidStack resource, boolean doFill) {
        return 0;
    }

    @Nullable
    @Override
    public FluidStack drain(FluidStack resource, boolean doDrain) {
        return drain(resource.amount,doDrain);
    }

    @Nullable
    @Override
    public FluidStack drain(int maxDrain, boolean doDrain) {
        System.out.println("lalalallalaa" + doDrain);
        FluidStack fluidStack = fluidTank.drain(maxDrain,doDrain);
        this.markDirty();
        return fluidStack;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        NBTTagCompound storage = compound.getCompoundTag("Storage");
        String id = storage.getString("id");
        int amount = storage.getInteger("amount");
        this.setFluidTank(new FluidStack(FluidRegistry.getFluid(id),amount));

    }

    @MethodsReturnNonnullByDefault
    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        NBTTagCompound newCompound = new NBTTagCompound();
        FluidStack fluidStack = fluidTank.getFluid();
        if(fluidStack == null){
            return compound;
        }
        Fluid fluid = fluidStack.getFluid();
        if(fluid == null){
            return compound;
        }

        newCompound.setString("id",fluid.getName());
        newCompound.setInteger("amount",fluidTank.getFluidAmount());
        compound.setTag("Storage",newCompound);
        return compound;
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newSate)
    {
        return oldState.getBlock() != newSate.getBlock();
    }

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
        if(facing == EnumFacing.UP){
            return false;
        }
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY;
    }

    @Override
    public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
        if(facing == EnumFacing.UP){
            return super.getCapability(capability,facing);
        }
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return (T) this;
        } else {
            return super.getCapability(capability, facing);
        }
    }

    @Override
    public void update()
    {
        if(world.isRemote) {
            return;
        }

        boolean update = false;
        for(int i = 0; i < 6; i++)
            if(this.getFluidAmount() > 0 && sideConfig[i] == 1 )
            {
                EnumFacing f = EnumFacing.getFront(i);
                int out = Math.min(40, fluidTank.getFluidAmount());
                TileEntity te = world.getTileEntity(this.getPos().offset(f));
                if(te!=null&&te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite()))
                {
                    IFluidHandler handler = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
                    int accepted = handler.fill(Utils.copyFluidStackWithAmount(fluidTank.getFluid(), out, false), false);
                    FluidStack drained = this.fluidTank.drain(accepted, true);
                    if(drained!=null)
                    {
                        handler.fill(drained, true);
                        update = true;
                    }
                }
            }
        if(update) {
            this.markDirty();
            IBlockState state = world.getBlockState(pos);
            Block block = state.getBlock();
            if(block instanceof BlockYouranRainCollector){
                BlockYouranRainCollector youranRainCollector = (BlockYouranRainCollector) block;
                youranRainCollector.checkState(world,pos,state);
            }
        }
    }

}
