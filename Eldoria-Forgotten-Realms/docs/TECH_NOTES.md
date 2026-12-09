# Technical notes

- Biomes use Wyck 3.4.0's `CustomBiome` registry and `BiomeSetter` API.
- Registration happens in `onLoad()` so biome keys exist before chunk loading. If registration fails, the server is asked to stop rather than continue with potentially invalid biome references.
- The first preview uses deterministic region selection to choose a biome per chunk. This is intentionally a safe first step; true biome-source/noise-based terrain generation is a separate milestone.
- New chunks only is enforced with `ChunkLoadEvent#isNewChunk()`.
- Resource-pack delivery uses Paper's player resource-pack request API. The operator must host the ZIP and provide its SHA-1.
