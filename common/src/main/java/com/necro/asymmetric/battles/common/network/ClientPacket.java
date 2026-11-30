package com.necro.asymmetric.battles.common.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public interface ClientPacket extends CustomPacketPayload {
    void handle();
}
