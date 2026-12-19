package venice.expertsbridge;

import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.Building;
import mindustry.type.Liquid;
import mindustry.world.Tile;
import mindustry.world.blocks.distribution.ItemBridge;
import mindustry.world.blocks.liquid.LiquidBridge;

public class DistributingLiquidBridge extends LiquidBridge {

    public DistributingLiquidBridge(String name){
        super(name);
        hasPower = false;
    }

    // Совместимость: соединяться можно только с трубопроводными мостами
    @Override
    public boolean linkValid(Tile tile, Tile other, boolean checkDouble){
        if(tile == null || other == null) return false;
        if(!(other.block() instanceof LiquidBridge)) return false;
        if(other.team() != tile.team()) return false;
        if(!positionsValid(tile.x, tile.y, other.x, other.y)) return false;
        if(checkDouble && other.build instanceof ItemBridge.ItemBridgeBuild ob && ob.link == tile.pos()) return false;
        return true;
    }

    public class DistributingLiquidBridgeBuild extends LiquidBridgeBuild {
        private int outputCycle;
        private int lastInputPos;

        public DistributingLiquidBridgeBuild(){
            super(DistributingLiquidBridge.this);
            lastInputPos = -1;
        }

        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount){
            super.handleLiquid(source, liquid, amount);
            lastInputPos = source == null ? -1 : source.pos();
        }

        @Override
        public void updateTransport(Building other){
            if(warmup < 0.25f || liquids.currentAmount() <= 0.001f) return;
            Liquid liquid = liquids.current();
            if(liquid == null) return;

            int slots = proximity.size + 1;
            for(int i = 0; i < slots; i++){
                int idx = (outputCycle + i) % slots;
                Building candidate = idx == 0 ? other : proximity.get(idx - 1);
                if(candidate == null) continue;
                if(candidate.pos() == lastInputPos) continue;
                if(!candidate.acceptLiquid(this, liquid)) continue;
                if(moveLiquid(candidate, liquid) > 0.05f){
                    moved = true;
                    outputCycle = (idx + 1) % slots;
                    return;
                }
            }
        }

        @Override
        public byte version(){
            return 2;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(outputCycle);
            write.i(lastInputPos);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 2){
                outputCycle = read.i();
                lastInputPos = read.i();
            }
        }
    }
}
