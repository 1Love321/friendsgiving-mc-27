package com.cybersicilian.exile_core.data;

import com.cybersicilian.exile_core.ExileCore;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ExileAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ExileCore.MODID);

    /** The player's Exile Core data; kept through death (skills and stomach are not lost on respawn). */
    public static final Supplier<AttachmentType<PlayerData>> PLAYER =
            TYPES.register("player", () -> AttachmentType.serializable(PlayerData::new).copyOnDeath().build());

    private ExileAttachments() {}
}
