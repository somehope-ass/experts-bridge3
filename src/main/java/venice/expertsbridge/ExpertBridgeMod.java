package venice.expertsbridge;

import mindustry.content.Items;
import mindustry.mod.Mod;
import mindustry.type.Category;
import mindustry.type.ItemStack;

public class ExpertBridgeMod extends Mod {
    public static DistributingItemBridge distributingBridge;
    public static DistributingLiquidBridge distributingLiquidBridge;

    public ExpertBridgeMod(){
    }

    @Override
    public void loadContent(){
        distributingBridge = new DistributingItemBridge("distributing-bridge");
        distributingBridge.requirements(Category.distribution, ItemStack.with(
                Items.copper, 12, Items.lead, 12, Items.graphite, 6, Items.silicon, 4));
        distributingBridge.range = 4;
        distributingBridge.transportTime = 5.4545455f;
        distributingBridge.bufferCapacity = 14;
        distributingBridge.speed = 74f;
        distributingBridge.hasPower = false;
        distributingBridge.fadeIn = false;
        distributingBridge.moveArrows = false;
        distributingBridge.arrowSpacing = 6f;
        distributingBridge.noAcceptDisabled = true;
        distributingBridge.crushFragile = true;
        distributingBridge.alwaysUnlocked = true;

        distributingLiquidBridge = new DistributingLiquidBridge("distributing-liquid-bridge");
        distributingLiquidBridge.requirements(Category.liquid, ItemStack.with(
                Items.graphite, 8, Items.metaglass, 12, Items.silicon, 6));
        distributingLiquidBridge.range = 4;
        distributingLiquidBridge.hasPower = false;
        distributingLiquidBridge.liquidCapacity = 100f;
        distributingLiquidBridge.floating = true;
        distributingLiquidBridge.fadeIn = false;
        distributingLiquidBridge.moveArrows = false;
        distributingLiquidBridge.arrowSpacing = 6f;
        distributingLiquidBridge.noAcceptDisabled = true;
        distributingLiquidBridge.alwaysUnlocked = true;
    }
}
