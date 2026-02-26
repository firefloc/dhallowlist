# dh-dimension-allowlist v0.0

## Resume
Premiere release publique du mod serveur Fabric qui applique une allowlist de dimensions pour Distant Horizons.

## Contenu
- `dh-dimension-allowlist-0.0.jar`
- `SHA256SUMS.txt`

## Fonctionnement
- Interception de `DhServerWorld#getOrLoadLevel(...)` via Mixin.
- Autorise seulement les dimensions dans l'allowlist.
- Log explicite des dimensions bloquees.

## Dimensions autorisees par defaut
- `minecraft:overworld`
- `minecraft:the_nether`
- `minecraft:the_end`
- `aether:the_aether`

## Override runtime
`-Ddh.allowlist.dimensions=...`
