package com.cybersicilian.exile_frontier.resident;

import com.cybersicilian.exile.rules.HomeScore;
import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile.rules.RoomScan;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * The Housing page of the Artificer's Ledger (stand-in item until the Ledger exists). Use it on a floor or wall
 * from inside a room: it says whether someone could live there and why not, and registers the room if it's fit.
 * Sneak-use unregisters the room.
 */
public class HousingLedgerItem extends Item {
    public HousingLedgerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level) || context.getPlayer() == null) {
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        Player player = context.getPlayer();
        BlockPos inside = context.getClickedPos().relative(context.getClickedFace());
        RoomScan.Room room = ArrivalScheduler.scan(level, inside);
        List<String> problems = HomeScore.bedroomProblems(room);
        TownData town = TownData.get(level.getServer());

        List<Long> anchorsInRoom = new ArrayList<>();
        for (Long anchor : town.rooms.keySet()) {
            BlockPos a = BlockPos.of(anchor);
            if (room.interior().contains(new Pos(a.getX(), a.getY(), a.getZ()))) {
                anchorsInRoom.add(anchor);
            }
        }

        if (player.isShiftKeyDown()) {
            anchorsInRoom.forEach(town::removeRoom);
            player.sendSystemMessage(Component.translatable(anchorsInRoom.isEmpty()
                    ? "exile_frontier.ledger.not_registered" : "exile_frontier.ledger.removed"));
            return InteractionResult.SUCCESS;
        }

        if (!problems.isEmpty()) {
            MutableComponent message = Component.translatable("exile_frontier.ledger.unfit").withStyle(ChatFormatting.GOLD);
            for (String problem : problems) {
                message.append(Component.literal("\n - ").append(
                        Component.translatable("exile_frontier.room.problem." + problem)));
            }
            player.sendSystemMessage(message);
            return InteractionResult.SUCCESS;
        }

        if (anchorsInRoom.isEmpty()) {
            town.addRoom(inside);
            player.sendSystemMessage(Component.translatable("exile_frontier.ledger.registered", room.volume())
                    .withStyle(ChatFormatting.GREEN));
            ArrivalScheduler.tryArrival(level, town);
        } else {
            String who = town.rooms.get(anchorsInRoom.get(0));
            player.sendSystemMessage(who == null || who.isEmpty()
                    ? Component.translatable("exile_frontier.ledger.free", room.volume())
                    : Component.translatable("exile_frontier.ledger.occupied", nameOf(who)));
        }
        return InteractionResult.SUCCESS;
    }

    private static String nameOf(String residentId) {
        ResourceLocation id = ResourceLocation.tryParse(residentId);
        ResidentDefinition def = id == null ? null : ResidentDefinitions.get(id);
        return def == null ? residentId : def.name();
    }
}
