package com.hp.stalwartdungeonsbugfix.mixin.item;

import com.hp.stalwartdungeonsbugfix.config.SdBugfixConfig;
import com.hp.stalwartdungeonsbugfix.item.SdItemLogicHelper;
import net.mcreator.stalwartdungeons.item.AncientFireItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复远古之火（AncientFireItem）参与工作台合成留存时直接新建空白 ItemStack 导致附魔、自定义命名与 NBT 全部丢失，
 * 且扣耐久分支无视 Unbreakable 标签的问题（MCR-66）。
 */
@Mixin(AncientFireItem.class)
public abstract class AncientFireItemMixin {
    // Forge IForgeItem#getCraftingRemainingItem(ItemStack) 为非混淆方法，必须使用 remap = false
    @Inject(
            method = "getCraftingRemainingItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void sd$preserveAncientFireNbtOnCraft(ItemStack itemstack, CallbackInfoReturnable<ItemStack> cir) {
        if (!SdBugfixConfig.isFixItemProceduresAndMechanicsEnabled()) {
            return;
        }
        cir.setReturnValue(SdItemLogicHelper.createAncientFireCraftingRemaining(itemstack));
    }
}
