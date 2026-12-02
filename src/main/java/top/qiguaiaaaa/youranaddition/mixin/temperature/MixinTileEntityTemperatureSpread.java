package top.qiguaiaaaa.youranaddition.mixin.temperature;

import com.google.common.base.Predicate;
import com.google.common.collect.Sets;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import toughasnails.api.TANCapabilities;
import toughasnails.api.stat.capability.ITemperature;
import toughasnails.api.temperature.Temperature;
import toughasnails.block.BlockTANTemperatureCoil;
import toughasnails.core.ToughAsNails;
import toughasnails.init.ModConfig;
import toughasnails.tileentity.TileEntityTemperatureSpread;

import java.util.Iterator;
import java.util.Set;

@Mixin(value = TileEntityTemperatureSpread.class,remap = false)
public class MixinTileEntityTemperatureSpread extends TileEntity {
    @Shadow
    @Final
    public static int MAX_SPREAD_DISTANCE;
    @Shadow
    @Final
    public static int RATE_MODIFIER;
    @Shadow
    @Final
    public static boolean ENABLE_DEBUG;

    @Shadow
    private Set<Entity> spawnedEntities;

    @Shadow
    private Set<BlockPos>[] filledPositions;
    @Shadow
    private Set<BlockPos> obstructedPositions;

    private int[] blackWorld;

    private boolean isCheck;

    private boolean hasCheck =false;

    @Shadow
    private int updateTicks;
    @Shadow
    private int temperatureModifier;

    @Shadow
    private AxisAlignedBB maxSpreadBox;

    /**Update方法
     * @author
     * @reason
     */
    @Overwrite
    public void func_73660_a()
    {
        World world = this.getWorld();

        if(!hasCheck){
            this.blackWorld = getBlackWorld();
            this.isCheck = !isInBlackWorld(world);
            hasCheck = true;
        }

        if (!world.getBlockState(this.getPos()).getValue(BlockTANTemperatureCoil.POWERED))
        {
            reset();
            return;
        }

        if (++updateTicks % 20 == 0)
        {
            if(isCheck){
                if (!this.isActive() || !this.verify())
                {
                    //Refill again
                    fill();
                }
            }

            if (this.maxSpreadBox == null)
            {
                this.maxSpreadBox = new AxisAlignedBB(this.pos.getX() - MAX_SPREAD_DISTANCE, this.pos.getY() - MAX_SPREAD_DISTANCE, this.pos.getZ() - MAX_SPREAD_DISTANCE, this.pos.getX() + MAX_SPREAD_DISTANCE, this.pos.getY() + MAX_SPREAD_DISTANCE, this.pos.getZ() + MAX_SPREAD_DISTANCE);
            }

            for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class, this.maxSpreadBox))
            {
                BlockPos delta = player.getPosition().subtract(this.getPos());
                int distance = Math.abs(delta.getX()) + Math.abs(delta.getY()) + Math.abs(delta.getZ());
                boolean collided = false;
                int difference = MAX_SPREAD_DISTANCE - distance;

                if(difference <0){
                    continue;
                }

                if(!isCheck){
                    collided = true;
                }else{
                    outer:
                    for (int i = difference; i >= 0; i--)
                    {
                        for (BlockPos pos : this.filledPositions[i])
                        {
                            if (player.getEntityBoundingBox().intersects(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1D, pos.getY() + 1D, pos.getZ() + 1D))
                            {
                                collided = true;
                                break outer;
                            }
                        }
                    }
                }

                if (collided)
                {
                    ITemperature temperature = player.getCapability(TANCapabilities.TEMPERATURE, null);
                    if(temperatureModifier<0){
                        temperature.applyModifier("Climatisation", this.temperatureModifier+(distance+1)/10, RATE_MODIFIER, 3 * 20);
                    }else {
                        temperature.applyModifier("Climatisation", this.temperatureModifier-(distance+1)/10, RATE_MODIFIER, 3 * 20);
                    }
                }
            }

            if (ENABLE_DEBUG && isCheck)
            {
                if (!world.isRemote && spawnedEntities.isEmpty() && !this.filledPositions[MAX_SPREAD_DISTANCE].isEmpty())
                {
                    for (int strength = 0; strength <= MAX_SPREAD_DISTANCE; strength++)
                    {
                        for (BlockPos pos : this.filledPositions[strength])
                        {
                            final AxisAlignedBB boundingBox = new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D);

                            Predicate<EntitySmallFireball> predicate = new Predicate<EntitySmallFireball>()
                            {
                                @Override
                                public boolean apply(EntitySmallFireball input)
                                {
                                    BlockPos pos = input.getPosition();
                                    return boundingBox.intersects(pos.getX() - 0.1D, pos.getY() - 0.1D, pos.getZ() - 0.1D, pos.getX() + 1.1D, pos.getY() + 1.1D, pos.getZ() + 1.1D);
                                }
                            };

                            spawnedEntities.addAll(this.getWorld().getEntities(EntitySmallFireball.class, predicate));
                        }
                    }
                }
            }
        }
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public void reset()
    {
        if(!hasCheck){
            return;
        }
        if(!isCheck){
            return;
        }
        if (ENABLE_DEBUG)
        {
            for (Entity entity : this.spawnedEntities)
            {
                entity.setDead();
            }
            this.spawnedEntities.clear();
        }

        for (Set<BlockPos> set : this.filledPositions)
        {
            set.clear();
        }
        this.obstructedPositions.clear();
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public void fill()
    {
        if(!hasCheck){
            return;
        }
        if(!isCheck){
            return;
        }
        reset();

        for (EnumFacing facing : EnumFacing.values())
        {
            BlockPos offsetPos = pos.offset(facing);

            if (this.canFill(offsetPos))
                this.filledPositions[MAX_SPREAD_DISTANCE].add(offsetPos);
        }

        runStage(MAX_SPREAD_DISTANCE - 1);

        if (ENABLE_DEBUG)
        {
            for (Set<BlockPos> trackedPositions : this.filledPositions)
            {
                for (BlockPos trackedPosition : trackedPositions)
                {
                    if (trackedPosition != null)
                    {
                        BlockPos pos = trackedPosition;
                        EntitySmallFireball fireball = new EntitySmallFireball(getWorld(), (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
                        this.spawnedEntities.add(fireball);
                        this.getWorld().spawnEntity(fireball);
                    }
                }
            }
        }
    }

    @Shadow
    private boolean canFill(BlockPos pos){return false;}

    @Shadow
    public boolean isActive() {
        return !this.filledPositions[50].isEmpty();
    }

    @Shadow
    public boolean verify() {
        return false;
    }

    @Shadow
    private void runStage(int strength) {}

    /**
     * @author
     * @reason
     */
    @Overwrite
    public void func_145839_a(NBTTagCompound compound)
    {
        super.readFromNBT(compound);

        this.maxSpreadBox = new AxisAlignedBB(this.pos.getX() - MAX_SPREAD_DISTANCE, this.pos.getY() - MAX_SPREAD_DISTANCE, this.pos.getZ() - MAX_SPREAD_DISTANCE, this.pos.getX() + MAX_SPREAD_DISTANCE, this.pos.getY() + MAX_SPREAD_DISTANCE, this.pos.getZ() + MAX_SPREAD_DISTANCE);

        this.temperatureModifier = compound.getInteger("TemperatureModifier");

        this.isCheck = compound.getBoolean("isCheckable");
        if(!hasCheck){
            return;
        }
        if(!isCheck){
            return;
        }

        if (compound.hasKey("FilledPositions"))
        {
            NBTTagCompound filledCompound = compound.getCompoundTag("FilledPositions");

            for (int strength = 0; strength <= MAX_SPREAD_DISTANCE; strength++)
            {
                if (!filledCompound.hasKey("Strength" + strength)) throw new IllegalArgumentException("Compound missing strength sub-compound Strength" + strength + "!");

                NBTTagCompound strengthCompound = filledCompound.getCompoundTag("Strength" + strength);
                this.filledPositions[strength] = readPosSet(strengthCompound);
            }
            this.spawnedEntities = Sets.newConcurrentHashSet(); //Recreate spawned entities set and repopulate later

            NBTTagCompound obstructedCompound = compound.getCompoundTag("ObstructedPositions");
            this.obstructedPositions = readPosSet(obstructedCompound);
        }
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public NBTTagCompound func_189515_b(NBTTagCompound compound)
    {
        super.writeToNBT(compound);

        NBTTagCompound filledCompound = new NBTTagCompound();

        compound.setInteger("TemperatureModifier", this.temperatureModifier);

        compound.setBoolean("isCheckable", this.isCheck);

        if(!hasCheck){
            return compound;
        }
        if(!isCheck){
            return compound;
        }

        for (int i = 0; i <= MAX_SPREAD_DISTANCE; i++)
        {
            NBTTagCompound strengthCompound = new NBTTagCompound();
            writePosSet(strengthCompound, this.filledPositions[i]);
            filledCompound.setTag("Strength" + i, strengthCompound);
        }
        compound.setTag("FilledPositions", filledCompound);

        NBTTagCompound obstructedCompound = new NBTTagCompound();
        writePosSet(obstructedCompound, this.obstructedPositions);
        compound.setTag("ObstructedPositions", obstructedCompound);

        return compound;
    }

    @Shadow
    private void writePosSet(NBTTagCompound compound, Set<BlockPos> posSet) {}

    @Shadow
    private Set<BlockPos> readPosSet(NBTTagCompound compound) {return null;}

    private boolean isInBlackWorld(World world) {
        if(world == null){
            ToughAsNails.logger.error("What happened? Temperature Coil in "+this.getPos()+" cannot access the world information.");
            return false;
        }
        int id = world.provider.getDimension();
        for(int blackWorldId :this.blackWorld){
            if(blackWorldId != id)
                continue;
            return true;
        }
        return false;
    }

    private int[] getBlackWorld(){
        return YouranAddition.config.coilDimensionsBlackList.getIntList();
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public boolean isPosRegulated(BlockPos pos)
    {
        if(!hasCheck){
            return false;
        }
        if(!isCheck){
            BlockPos delta = pos.subtract(this.getPos());
            int difference = MAX_SPREAD_DISTANCE -( Math.abs(delta.getX()) + Math.abs(delta.getY()) + Math.abs(delta.getZ()));
            return difference>=0;
        }else{
            for (int i = 0; i < MAX_SPREAD_DISTANCE; i++)
            {
                Set<BlockPos> regulatedPositions = this.filledPositions[i];
                if (regulatedPositions.contains(pos)) return true;
            }
        }

        return false;
    }
}
