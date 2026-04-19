package io.aetherengine.modules.player.domain;

public record ActivePlayerPresence(
        Player player,
        PlayerConnection connection
) {
}

