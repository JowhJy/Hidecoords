package com.jowhjy.hidecoords;

import com.jowhjy.hidecoords.mixin.PlayerMoveC2SPacketAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class C2SPacketOffsetter {
    public static <T extends PacketListener> Packet<ServerGamePacketListener> offsetPacket(Packet<T> packet, Offset offset) {

        PacketType<? extends Packet<T>> packetType = packet.type();

        if (packetType.equals(GamePacketTypes.SERVERBOUND_MOVE_VEHICLE))
        {
            ServerboundMoveVehiclePacket typedPacket = (ServerboundMoveVehiclePacket) packet;

            PositionAndRotation movingTo = typedPacket.movingTo();

            var newMovingTo = PositionAndRotation.of(unoffset(movingTo.position(),offset), movingTo.yRot(), movingTo.xRot());

            return new ServerboundMoveVehiclePacket(newMovingTo, typedPacket.onGround());

        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_PLAYER_ACTION))
        {
            ServerboundPlayerActionPacket typedPacket = (ServerboundPlayerActionPacket) packet;
            return new ServerboundPlayerActionPacket(typedPacket.getAction(),unoffset(typedPacket.getPos(),offset),typedPacket.getDirection(),typedPacket.getSequence());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS_ROT))
        {
            ServerboundMovePlayerPacket.PosRot typedPacket = (ServerboundMovePlayerPacket.PosRot) packet;
            PlayerMoveC2SPacketAccessor packetAccessor = (PlayerMoveC2SPacketAccessor) packet;
            return new ServerboundMovePlayerPacket.PosRot(unoffsetX(packetAccessor.getX(),offset),packetAccessor.getY(),unoffsetZ(packetAccessor.getZ(),offset),packetAccessor.getYaw(),packetAccessor.getPitch(),typedPacket.isOnGround(), typedPacket.horizontalCollision());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS))
        {
            ServerboundMovePlayerPacket.Pos typedPacket = (ServerboundMovePlayerPacket.Pos) packet;
            PlayerMoveC2SPacketAccessor packetAccessor = (PlayerMoveC2SPacketAccessor) packet;
            return new ServerboundMovePlayerPacket.Pos(unoffsetX(packetAccessor.getX(),offset),packetAccessor.getY(),unoffsetZ(packetAccessor.getZ(),offset),typedPacket.isOnGround(), typedPacket.horizontalCollision());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_JIGSAW_GENERATE))
        {
            ServerboundJigsawGeneratePacket typedPacket = (ServerboundJigsawGeneratePacket) packet;
            return new ServerboundJigsawGeneratePacket(unoffset(typedPacket.getPos(),offset),typedPacket.levels(),typedPacket.keepJigsaws());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_SET_JIGSAW_BLOCK))
        {
            ServerboundSetJigsawBlockPacket typedPacket = (ServerboundSetJigsawBlockPacket) packet;
            return new ServerboundSetJigsawBlockPacket(unoffset(typedPacket.getPos(),offset),typedPacket.getName(),typedPacket.getTarget(),typedPacket.getPool(),typedPacket.getFinalState(),typedPacket.getJoint(),typedPacket.getSelectionPriority(),typedPacket.getPlacementPriority());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_SET_COMMAND_BLOCK))
        {
            ServerboundSetCommandBlockPacket typedPacket = (ServerboundSetCommandBlockPacket) packet;
            return new ServerboundSetCommandBlockPacket(unoffset(typedPacket.getPos(),offset),typedPacket.getCommand(),typedPacket.getMode(),typedPacket.isTrackOutput(),typedPacket.isConditional(),typedPacket.isAutomatic());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_USE_ITEM_ON))
        {
            ServerboundUseItemOnPacket typedPacket = (ServerboundUseItemOnPacket) packet;
            BlockHitResult blockHitResult = typedPacket.hitResult();
            BlockHitResult newBlockHitResult = new BlockHitResult(unoffset(blockHitResult.getLocation(),offset), blockHitResult.getDirection(), unoffset(blockHitResult.getBlockPos(),offset), blockHitResult.isInside());

            return new ServerboundUseItemOnPacket(typedPacket.hand(), newBlockHitResult, typedPacket.sequence());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_SET_CREATIVE_MODE_SLOT))
        {
            ServerboundSetCreativeModeSlotPacket typedPacket = (ServerboundSetCreativeModeSlotPacket) packet;

            return new ServerboundSetCreativeModeSlotPacket(typedPacket.slotNum(), unoffset(typedPacket.itemStack(),offset));
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_SIGN_UPDATE))
        {
            ServerboundSignUpdatePacket typedPacket = (ServerboundSignUpdatePacket) packet;

            return new ServerboundSignUpdatePacket(unoffset(typedPacket.pos(),offset), typedPacket.lines(), typedPacket.slot());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_PICK_ITEM_FROM_BLOCK))
        {
            ServerboundPickItemFromBlockPacket typedPacket = (ServerboundPickItemFromBlockPacket) packet;

            return new ServerboundPickItemFromBlockPacket(unoffset(typedPacket.pos(),offset), typedPacket.includeData());
        }

        if (packetType.equals(GamePacketTypes.SERVERBOUND_SET_STRUCTURE_BLOCK))
        {
            ServerboundSetStructureBlockPacket typedPacket = (ServerboundSetStructureBlockPacket) packet;

            return new ServerboundSetStructureBlockPacket(unoffset(typedPacket.getPos(),offset), typedPacket.getUpdateType(), typedPacket.getMode(), typedPacket.getName(),typedPacket.getOffset(),typedPacket.getSize(),typedPacket.getMirror(),typedPacket.getRotation(),typedPacket.getData(),typedPacket.isIgnoreEntities(),typedPacket.isStrict(), typedPacket.isShowAir(),typedPacket.isShowBoundingBox(),typedPacket.getIntegrity(),typedPacket.getSeed());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_SET_TEST_BLOCK))
        {
            ServerboundSetTestBlockPacket typedPacket = (ServerboundSetTestBlockPacket) packet;

            return new ServerboundSetTestBlockPacket(unoffset(typedPacket.position(),offset), typedPacket.mode(), typedPacket.message());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_TEST_INSTANCE_BLOCK_ACTION))
        {
            ServerboundTestInstanceBlockActionPacket typedPacket = (ServerboundTestInstanceBlockActionPacket) packet;

            return new ServerboundTestInstanceBlockActionPacket(unoffset(typedPacket.pos(),offset), typedPacket.action(), typedPacket.data());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_ACCEPT_TELEPORTATION))
        {
            ServerboundAcceptTeleportationPacket typedPacket = (ServerboundAcceptTeleportationPacket) packet;

            return new ServerboundAcceptTeleportationPacket(typedPacket.id(), unoffsetX(typedPacket.x(),offset), typedPacket.y(), unoffsetZ(typedPacket.z(),offset), typedPacket.yRot(), typedPacket.xRot());
        }
        if (packetType.equals(GamePacketTypes.SERVERBOUND_BLOCK_ENTITY_TAG_QUERY))
        {
            ServerboundBlockEntityTagQueryPacket typedPacket = (ServerboundBlockEntityTagQueryPacket) packet;

            return new ServerboundBlockEntityTagQueryPacket(typedPacket.getTransactionId(), unoffset(typedPacket.getPos(), offset));
        }
        //CONTAINER_CLICK_C2S cannot be unoffset because the item is sent as a hash, causing the ghost item desyncs for lodestone compasses. (see also https://github.com/joshuaprince/CoordinateOffset/blob/master/src/main/java/com/jtprince/coordinateoffset/offsetter/client/OffsetterClientClickWindow.java)
        //there is nothing I can do about that for now


        return (Packet<ServerGamePacketListener>) packet;
    }

    private static Vec3 unoffset(Vec3 pos, Offset offset) {
        return new Vec3(pos.x() - offset.getX(), pos.y, pos.z() - offset.getZ());
    }

    private static BlockPos unoffset(BlockPos pos, Offset offset) {
        return new BlockPos(pos.getX() - offset.getX(), pos.getY(), pos.getZ() - offset.getZ());
    }

    private static double unoffsetX(double x, Offset offset) {
        return x - offset.getX();
    }

    private static double unoffsetZ(double z, Offset offset) {
        return z - offset.getZ();
    }

    public static ItemStack unoffset(ItemStack itemStack, Offset offset) {
        if (itemStack == null) return null;

        ItemStack result = itemStack.copy();

        BundleContents comp;
        if ((comp = itemStack.get(DataComponents.BUNDLE_CONTENTS)) != null)
        {
            BundleContents.Mutable newBundleComp = new BundleContents.Mutable();
            comp.items().forEach(innerStack -> newBundleComp.tryInsert(unoffset(innerStack.create(), offset)));
            result.set(DataComponents.BUNDLE_CONTENTS, newBundleComp.toImmutable());
        }

        if (itemStack.is(Items.COMPASS)) {
            itemStack.getComponents().forEach(componentMapEntry -> {
                if (!(componentMapEntry.value() instanceof LodestoneTracker(
                        Optional<GlobalPos> target, boolean tracked
                ))) return;

                DataComponentType<LodestoneTracker> test = (DataComponentType<LodestoneTracker>) componentMapEntry.type();

                if (target.isEmpty()) return;
                LodestoneTracker newLodestoneComponent = new LodestoneTracker(Optional.of(unoffset(target.get(), offset)), tracked);
                result.set(test, newLodestoneComponent);
            });
        }
        return result;
    }

    private static GlobalPos unoffset(GlobalPos globalPos, Offset offset) {
        return new GlobalPos(globalPos.dimension(), unoffset(globalPos.pos(),offset));
    }
}
