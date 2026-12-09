# Eldoria visual identity starter pack

The pack targets Minecraft Java 26.2 resource-pack format 88. It currently contains four original 32x32 pixel-art relic texture concepts and Italian item-name translations. These are source assets for the next item-model integration step; they are not yet wired to live item model definitions or custom creature rigs.

For the server download flow, zip the *contents* of the `resource-pack/` directory (so `pack.mcmeta` is at the ZIP root), host the ZIP over a direct HTTPS URL, compute its SHA-1, and set the URL/hash in the plugin config. Keep resource-pack delivery disabled until that hosted ZIP is the intended client pack.
