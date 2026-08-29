package com.cryingruby.createdistancerouting.mixin;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Mixin(LogisticsManager.class)
public class DistanceRoutingMixin {

    @Inject(
            method = "findPackagersForRequest",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt()I", shift = At.Shift.AFTER),
            remap = false
    )
    private static void modifyRouting(
            UUID freqId, PackageOrderWithCrafts order,
            IdentifiedInventory ignoredHandler,
            String address,
            CallbackInfoReturnable<Multimap<PackagerBlockEntity, PackagingRequest>> cir,
            @Local(name = "availableLinks")List<LogisticallyLinkedBehaviour> availableLinks
            ){

        LogisticallyLinkedBehaviour addressLinker = null;
        BlockPos goalPackagerPos = null;
        for (LogisticallyLinkedBehaviour link : availableLinks){
            if(link.blockEntity instanceof PackagerLinkBlockEntity plbe && plbe.getPackager() != null) {
                plbe.getPackager().updateSignAddress();
                if (plbe.getPackager().signBasedAddress.equals(address)) {
                    goalPackagerPos = plbe.getPackager().getBlockPos();
                    addressLinker = link;
                    availableLinks.remove(link);
                    break;
                }
            }
        }
        if (goalPackagerPos == null)
            return;

        final BlockPos addressPos = goalPackagerPos;
        availableLinks.sort(Comparator.comparingDouble(llb -> (llb.blockEntity.getBlockPos().distSqr(addressPos))));
        availableLinks.add(addressLinker);
    }
}
