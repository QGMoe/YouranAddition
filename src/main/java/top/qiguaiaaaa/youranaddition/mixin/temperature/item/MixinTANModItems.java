package top.qiguaiaaaa.youranaddition.mixin.temperature.item;

import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import top.qiguaiaaaa.youranaddition.item.YouranItemThermometer;
import toughasnails.api.item.TANItems;
import toughasnails.core.ToughAsNails;
import toughasnails.init.ModItems;
import toughasnails.item.ItemCanteen;
import toughasnails.item.ItemFruitJuice;
import toughasnails.item.ItemPurifiedWaterBottle;
import toughasnails.item.ItemThermometer;
import toughasnails.util.inventory.CreativeTabTAN;

import static toughasnails.api.item.TANItems.*;

@Mixin(value = ModItems.class,remap = false)
public class MixinTANModItems {
    /**
     * @author QiguaiAAAA
     * @reason Overwrite a Item
     */
    @Overwrite
    public static void registerItems()
    {
        // TAN Creative Tab Icon
        tan_icon = youranToughAsNails$registerMixinItem(new Item(), "tan_icon");
        tan_icon.setCreativeTab(null);

        // Armor Materials
        wool_armor_material = EnumHelper.addArmorMaterial("WOOL", "toughasnails:wool_armor", 2, new int[]{1, 1, 1, 1}, 5, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0.0F);
        wool_armor_material.repairMaterial = new ItemStack(Blocks.WOOL);
        jelled_slime_armor_material = EnumHelper.addArmorMaterial("JELLED_SLIME", "toughasnails:jelled_slime_armor", 9, new int[]{2, 5, 3, 2}, 11, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0.0F);
        jelled_slime_armor_material.repairMaterial = new ItemStack(TANItems.jelled_slime);
        respirator_material = EnumHelper.addArmorMaterial("RESPIRATOR", "toughasnails:respirator", -1, new int[]{0,0,0,0}, 0, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0.0F);

        // Main Items
        thermometer = youranToughAsNails$registerMixinItem(new YouranItemThermometer(), "thermometer");
        canteen = youranToughAsNails$registerMixinItem(new ItemCanteen(), "canteen");
        purified_water_bottle = youranToughAsNails$registerMixinItem(new ItemPurifiedWaterBottle(), "purified_water_bottle");
        fruit_juice = youranToughAsNails$registerMixinItem(new ItemFruitJuice(), "fruit_juice");

        // Materials
        ice_cube = youranToughAsNails$registerMixinItem(new Item(), "ice_cube");
        magma_shard = youranToughAsNails$registerMixinItem(new Item(), "magma_shard");
        jelled_slime = youranToughAsNails$registerMixinItem(new Item(), "jelled_slime");
        charcoal_filter = youranToughAsNails$registerMixinItem(new Item(), "charcoal_filter");
        //bottle_of_gas = registerItem(new ItemBottleOfGas(), "bottle_of_gas", null);

        // Respirators
        //air_filter = registerItem(new Item(), "air_filter", null);
        //respirator = registerItem(new ItemRespirator(respirator_material, 0), "respirator", null);

        // Armor
        wool_helmet = youranToughAsNails$registerMixinItem(new ItemArmor(wool_armor_material, 0, EntityEquipmentSlot.HEAD), "wool_helmet");
        wool_chestplate = youranToughAsNails$registerMixinItem(new ItemArmor(wool_armor_material, 0, EntityEquipmentSlot.CHEST), "wool_chestplate");
        wool_leggings = youranToughAsNails$registerMixinItem(new ItemArmor(wool_armor_material, 0, EntityEquipmentSlot.LEGS), "wool_leggings");
        wool_boots = youranToughAsNails$registerMixinItem(new ItemArmor(wool_armor_material, 0, EntityEquipmentSlot.FEET), "wool_boots");
        jelled_slime_helmet = youranToughAsNails$registerMixinItem(new ItemArmor(jelled_slime_armor_material, 0, EntityEquipmentSlot.HEAD), "jelled_slime_helmet");
        jelled_slime_chestplate = youranToughAsNails$registerMixinItem(new ItemArmor(jelled_slime_armor_material, 0, EntityEquipmentSlot.CHEST), "jelled_slime_chestplate");
        jelled_slime_leggings = youranToughAsNails$registerMixinItem(new ItemArmor(jelled_slime_armor_material, 0, EntityEquipmentSlot.LEGS), "jelled_slime_leggings");
        jelled_slime_boots = youranToughAsNails$registerMixinItem(new ItemArmor(jelled_slime_armor_material, 0, EntityEquipmentSlot.FEET), "jelled_slime_boots");
    }

    @Unique
    private static Item youranToughAsNails$registerMixinItem(Item item, String key){
        item.setUnlocalizedName(key);
        item.setCreativeTab(CreativeTabTAN.instance);

        item.setRegistryName(new ResourceLocation(ToughAsNails.MOD_ID, key));
        ForgeRegistries.ITEMS.register(item);
        ToughAsNails.proxy.registerItemSided(item);

        return item;
    }
}
