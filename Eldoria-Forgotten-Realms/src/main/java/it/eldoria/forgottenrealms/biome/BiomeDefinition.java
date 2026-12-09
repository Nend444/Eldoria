package it.eldoria.forgottenrealms.biome;

public record BiomeDefinition(
        String id,
        String displayName,
        String fog,
        String sky,
        String water,
        String waterFog,
        String grass,
        String foliage
) {}
