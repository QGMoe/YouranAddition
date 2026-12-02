package top.qiguaiaaaa.youranaddition.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeModContainer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.UniversalBucket;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import top.qiguaiaaaa.youranaddition.helper.YouranModHelper;
import toughasnails.api.ITANBlock;
import toughasnails.api.item.TANItems;
import toughasnails.fluids.PurifiedWaterFluid;
import toughasnails.item.ItemTANBlock;

import javax.annotation.Nullable;

public class BlockYouranRainCollector extends BlockContainer implements ITANBlock {
    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 3);

    // implement ITANBlock
    @Override
    public Class<? extends ItemBlock> getItemClass() { return ItemTANBlock.class; }
    @Override
    public IProperty[] getPresetProperties() { return new IProperty[] {}; }
    @Override
    public IProperty[] getNonRenderingProperties() { return null; }
    @Override
    public String getStateName(IBlockState state) {return "";}

    public BlockYouranRainCollector() {
        super(Material.IRON, MapColor.STONE);
        this.setHardness(2.0F);
        this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
    }

    @Override
    public boolean isOpaqueCube(IBlockState state)
    {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state)
    {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getBlockLayer()
    {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        if(worldIn.isRemote) {
            return false;
        }
        ItemStack heldItem = playerIn.getHeldItem(hand);
        this.checkState(worldIn,pos,state);

        if (heldItem == null) {
            return true;
        }else{
            TileEntityRainCollector tileEntity = (TileEntityRainCollector) worldIn.getTileEntity(pos);
            int amount = tileEntity.getFluidAmount();
            Item item = heldItem.getItem();

            if (item == Items.BUCKET && amount >= 1000) {
                playerIn.getHeldItem(hand).setCount(playerIn.getHeldItem(hand).getCount() - 1);

                if (playerIn.getHeldItem(hand).isEmpty()) {
                    playerIn.setHeldItem(hand, UniversalBucket.getFilledBucket(ForgeModContainer.getInstance().universalBucket, PurifiedWaterFluid.instance));
                } else if (!playerIn.inventory.addItemStackToInventory(UniversalBucket.getFilledBucket(ForgeModContainer.getInstance().universalBucket, PurifiedWaterFluid.instance)))
                {
                    playerIn.dropItem(UniversalBucket.getFilledBucket(ForgeModContainer.getInstance().universalBucket, PurifiedWaterFluid.instance), false);
                }
                this.setWaterLevel(tileEntity,worldIn, pos, state, 0);
                return true;
            }else if (item == Items.GLASS_BOTTLE && amount >= 333) {
                this.setWaterLevel(tileEntity,worldIn, pos, state, amount==334?0:amount-333);
                ItemStack itemstack1 = new ItemStack(TANItems.purified_water_bottle, 1);
                playerIn.getHeldItem(hand).setCount(playerIn.getHeldItem(hand).getCount() - 1);
                if (playerIn.getHeldItem(hand).isEmpty()) {
                    playerIn.setHeldItem(hand, itemstack1);
                } else if (!playerIn.inventory.addItemStackToInventory(itemstack1)) {
                    playerIn.dropItem(itemstack1, false);
                } else if (playerIn instanceof EntityPlayerMP) {
                    ((EntityPlayerMP)playerIn).sendContainerToPlayer(playerIn.inventoryContainer);
                }

                return true;
            } else if (item == TANItems.canteen) {
                if (amount >= 333)
                {
                    heldItem.setItemDamage(2);

                    this.setWaterLevel(tileEntity,worldIn, pos, state, amount==334?0:amount-333);
                }

                return true;
            } else if (item == YouranModHelper.mineralWaterBottle && amount >= 1000) {
                playerIn.getHeldItem(hand).setCount(playerIn.getHeldItem(hand).getCount() - 1);

                ItemStack stack = new ItemStack(YouranModHelper.drinkingWater,1);

                if (playerIn.getHeldItem(hand).isEmpty()) {
                    playerIn.setHeldItem(hand,stack);
                } else if (!playerIn.inventory.addItemStackToInventory(stack));{
                    playerIn.dropItem(stack, false);
                }
                this.setWaterLevel(tileEntity,worldIn, pos, state, 0);
                return true;
            } else{
                return false;
            }
        }
    }

    public void setWaterLevel(TileEntityRainCollector tile,World worldIn,BlockPos pos, IBlockState state,int amount) {
        tile.setFluidTank(new FluidStack(PurifiedWaterFluid.instance,amount));
        worldIn.setBlockState(pos, state.withProperty(LEVEL, MathHelper.clamp((int) Math.floor(amount / 333.0), 0, 3)), 2);
        worldIn.updateComparatorOutputLevel(pos, this);
    }

    @Override
    public void fillWithRain(World worldIn, BlockPos pos) {
        if (worldIn.rand.nextInt(3) <= 1) {
            float f = worldIn.getBiome(pos).getTemperature(pos);

            if (worldIn.getBiomeProvider().getTemperatureAtHeight(f, pos.getY()) >= 0.15F) {
                IBlockState iblockstate = worldIn.getBlockState(pos);
                TileEntityRainCollector tile = (TileEntityRainCollector) worldIn.getTileEntity(pos);
                if(tile == null){
                    return;
                }

                if (tile.getFluidAmount()<1000) {
                    this.setWaterLevel(tile,worldIn,pos,iblockstate,tile.getFluidAmount()+333);
                    if(tile.getFluidAmount() == 999){
                        this.setWaterLevel(tile,worldIn,pos,iblockstate,1000);
                    }
                }
            }
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block neighborBlock, BlockPos neighborPos) {
        checkState(world,pos,state);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state)
    {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos)
    {
        return blockState.getValue(LEVEL);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(LEVEL, meta);
    }

    public void checkState(World world,BlockPos pos,IBlockState state){
        if(world.isRemote){
            return;
        }
        TileEntityRainCollector tile = (TileEntityRainCollector) world.getTileEntity(pos);
        world.setBlockState(pos,state.withProperty(LEVEL,MathHelper.clamp((int) Math.floor(tile.getFluidAmount() / 333.0), 0, 3)),2);
        world.updateComparatorOutputLevel(pos, this);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(LEVEL);
    }

    @Override
    protected BlockStateContainer createBlockState()
    {
        return new BlockStateContainer(this, LEVEL);
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        switch (meta) {
            case 0:
                return new TileEntityRainCollector(world, 0);
            case 1:
                return new TileEntityRainCollector(world, 333);
            case 2:
                return new TileEntityRainCollector(world, 666);
            case 3:
                return new TileEntityRainCollector(world, 1000);
        }
        return null;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }
}
