package venice.expertsbridge;

import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.type.Item;
import mindustry.world.Tile;
import mindustry.world.blocks.distribution.BufferedItemBridge;
import mindustry.world.blocks.distribution.ItemBridge;
import mindustry.world.blocks.liquid.LiquidBridge;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.Stats;

public class DistributingItemBridge extends BufferedItemBridge {

    public DistributingItemBridge(String name){
        super(name);
        hasPower = false;
        displayedSpeed = 11f;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.remove(Stat.itemsMoved);
        stats.add(Stat.itemsMoved, displayedSpeed, StatUnit.itemsSecond);
    }

    // Совместимость: можно соединяться с обычными мостами конвейера и с другими распределяющими
    @Override
    public boolean linkValid(Tile tile, Tile other, boolean checkDouble){
        if(tile == null || other == null) return false;
        if(!(other.block() instanceof ItemBridge) || other.block() instanceof LiquidBridge) return false;
        if(other.team() != tile.team()) return false;
        if(!positionsValid(tile.x, tile.y, other.x, other.y)) return false;
        if(checkDouble && other.build instanceof ItemBridgeBuild ob && ob.link == tile.pos()) return false;
        return true;
    }

    public class DistributingItemBridgeBuild extends BufferedItemBridgeBuild {
        private final int[] outputCycles;
        private final int[] lastInputByItem;

        public DistributingItemBridgeBuild(){
            super(DistributingItemBridge.this);
            int count = Vars.content.items().size;
            outputCycles = new int[count];
            lastInputByItem = new int[count];
            for(int i = 0; i < lastInputByItem.length; i++){
                lastInputByItem[i] = -1;
            }
        }

        @Override
        public void handleItem(Building source, Item item){
            super.handleItem(source, item);
            lastInputByItem[item.id] = source == null ? -1 : source.pos();
        }

        // Разрешаем отдавать во все стороны, включая ту, откуда пришла связь
        @Override
        public boolean canDump(Building to, Item item){
            return true;
        }

        @Override
        public void updateTransport(Building other){
            transportCounter += edelta();
            float time = DistributingItemBridge.this.transportTime;
            while(transportCounter >= time){
                Item item = items.take();
                if(item == null){
                    transportCounter = Math.min(transportCounter, time);
                    return;
                }
                Building target = nextOutput(item, other);
                if(target == null){
                    items.add(item, 1);
                    items.undoFlow(item);
                    transportCounter = Math.min(transportCounter, time);
                    return;
                }
                target.handleItem(this, item);
                moved = true;
                transportCounter -= time;
            }
        }

        private Building nextOutput(Item item, Building other){
            int slots = proximity.size + 1;
            if(slots <= 0) return null;
            int cycle = Math.floorMod(outputCycles[item.id], slots);
            int lastInput = lastInputByItem[item.id];

            for(int i = 0; i < slots; i++){
                int idx = (cycle + i) % slots;
                Building candidate = idx == 0 ? other : proximity.get(idx - 1);
                if(candidate == null) continue;
                if(candidate.pos() == lastInput) continue;
                if(candidate.acceptItem(this, item)){
                    outputCycles[item.id] = (idx + 1) % slots;
                    return candidate;
                }
            }
            return null;
        }

        @Override
        public byte version(){
            return 2;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(outputCycles.length);
            for(int i = 0; i < outputCycles.length; i++){
                write.i(outputCycles[i]);
                write.i(lastInputByItem[i]);
            }
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 2){
                int count = read.i();
                for(int i = 0; i < count; i++){
                    int cycle = read.i();
                    int last = read.i();
                    if(i < outputCycles.length){
                        outputCycles[i] = cycle;
                        lastInputByItem[i] = last;
                    }
                }
            }
        }
    }
}
