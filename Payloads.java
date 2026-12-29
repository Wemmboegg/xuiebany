package ru.wizorigins;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class Payloads {
    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("wizorigins", path));
    }

    public record OpenMenu() implements CustomPacketPayload {
        public static final Type<OpenMenu> TYPE = type("open");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenMenu> CODEC = StreamCodec.unit(new OpenMenu());
        @Override public Type<OpenMenu> type() { return TYPE; }
    }

    public record Choose(String name) implements CustomPacketPayload {
        public static final Type<Choose> TYPE = type("choose");
        public static final StreamCodec<RegistryFriendlyByteBuf, Choose> CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Choose::name, Choose::new);
        @Override public Type<Choose> type() { return TYPE; }
    }

    public record Cast() implements CustomPacketPayload {
        public static final Type<Cast> TYPE = type("cast");
        public static final StreamCodec<RegistryFriendlyByteBuf, Cast> CODEC = StreamCodec.unit(new Cast());
        @Override public Type<Cast> type() { return TYPE; }
    }
}
