package top.qiguaiaaaa.youranaddition.temperature;

import net.minecraftforge.common.util.EnumHelper;
import top.qiguaiaaaa.youranaddition.helper.TemperatureRangeModifier;
import toughasnails.api.temperature.TemperatureScale.TemperatureRange;

public class YouranTemperatureRanges {
    private static TemperatureRange[] ranges;

    public static boolean loadingRanges(){
        YouranTemperatureRange[] youranRanges = YouranTemperatureRange.values();
        ranges = new TemperatureRange[youranRanges.length];
        for(int i=0;i< ranges.length;i++){
            //ranges[i] = TemperatureRangeModifier.addNewRange(youranRanges[i].name(),youranRanges[i].getRangeSize());
            ranges[i] = EnumHelper.addEnum(TemperatureRange.class,youranRanges[i].name(),new Class[]{int.class},youranRanges[i].getRangeSize());
            youranRanges[i].setTANRange(ranges[i]);
            if(ranges[i] == null){
                return false;
            }
        }
        return true;
    }

    public enum YouranTemperatureRange{
        VERY_HOT(6),
        FIRE(6);

        private int rangeSize;

        private TemperatureRange range;

        YouranTemperatureRange(int rangeSize){
            this.rangeSize = rangeSize;
        }

        public void setTANRange(TemperatureRange range){
            if(this.range != null){
                return;
            }
            this.range = range;
        }

        public int getRangeSize(){
            return rangeSize;
        }

        public TemperatureRange getTANRange(){
            return range;
        }

        public boolean isSame(TemperatureRange range){
            if(this.range == null){
                return false;
            }
            if(this.range == range){
                return true;
            }
            return false;
        }

        public boolean isSetTANRange(){
            return this.range != null;
        }
    }
}
