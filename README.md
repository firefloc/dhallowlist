# dh-dimension-allowlist

## English

Small **server-side** Fabric mod to restrict Distant Horizons to an allowlist of dimensions.

This project is maintained with a **vibe coding** workflow and is available for anyone who wants to use, extend, or adapt it.

### Goal

Prevent DH generation/loading on non-target dimensions (often a source of overhead, sync conflicts, or SQLite/WAL corruption).

### Behavior

- Hooks `DhServerWorld#getOrLoadLevel(...)` via Mixin.
- If a dimension is not in the allowlist, DH is blocked for that dimension (`null` return).
- If a dimension is allowed, DH behavior stays unchanged.
- Logs active allowed dimensions at startup.

### Default allowed dimensions

- `minecraft:overworld`
- `minecraft:the_nether`
- `minecraft:the_end`
- `aether:the_aether`

### Config file (recommended)

Config path:

`config/dh-dimension-allowlist.txt`

Format:
- one dimension ID per line
- or comma-separated IDs on a single line
- lines starting with `#` are comments

Example:

```txt
# DH Dimension Allowlist
minecraft:overworld
minecraft:the_nether
minecraft:the_end
aether:the_aether
```

If the file is missing, it is auto-created with default values.

### Runtime override (higher priority)

JVM property:

`-Ddh.allowlist.dimensions=minecraft:overworld,minecraft:the_nether,minecraft:the_end,aether:the_aether`

Format:
- CSV list of full dimension IDs
- spaces are allowed
- empty entries are ignored

### Full process (build -> deploy -> verify)

1. Build:

```bash
./gradlew --no-daemon remapJar
```

2. Artifact:

`build/libs/dh-dimension-allowlist-<version>.jar`

3. Deploy:
- copy jar into `mods/`
- restart the server

4. Verify in logs:
- `[DHAllowlist] Enabled dimensions (source: ...): [...]`
- optional `[DHAllowlist] Blocking DH for dimension [...]`

### Release v0.0

- Gradle version: `0.0`
- Expected artifact: `dh-dimension-allowlist-0.0.jar`
- Recommended release bundle:
  - jar
  - SHA-256 checksum
  - release notes

## Francais

Petit mod Fabric **cote serveur** pour limiter Distant Horizons aux dimensions autorisees.

Ce projet est maintenu en mode **vibe coding** et est mis a disposition pour toute personne qui veut l'utiliser, l'etendre ou l'adapter.

### Objectif

Eviter la generation/lecture DH sur des dimensions non souhaitees (souvent source de surcharge, conflits de synchro ou corruption SQLite/WAL).

### Comportement

- Le mod hook `DhServerWorld#getOrLoadLevel(...)` via Mixin.
- Si la dimension n'est pas dans l'allowlist: DH est bloque pour cette dimension (retour `null`).
- Si la dimension est autorisee: comportement DH normal.
- Le mod log au demarrage la liste active des dimensions autorisees.

### Dimensions autorisees par defaut

- `minecraft:overworld`
- `minecraft:the_nether`
- `minecraft:the_end`
- `aether:the_aether`

### Fichier de configuration (recommande)

Chemin de config:

`config/dh-dimension-allowlist.txt`

Format:
- un id de dimension par ligne
- ou plusieurs ids separes par des virgules sur une ligne
- les lignes commencant par `#` sont des commentaires

Exemple:

```txt
# DH Dimension Allowlist
minecraft:overworld
minecraft:the_nether
minecraft:the_end
aether:the_aether
```

Si le fichier n'existe pas, il est cree automatiquement avec les valeurs par defaut.

### Configuration runtime (prioritaire)

Override de l'allowlist via propriete JVM:

`-Ddh.allowlist.dimensions=minecraft:overworld,minecraft:the_nether,minecraft:the_end,aether:the_aether`

Format:
- liste CSV de dimension ids complets
- espaces acceptes
- valeurs vides ignorees

### Process complet (build -> deploy -> verification)

1. Build du jar:

```bash
./gradlew --no-daemon remapJar
```

2. Recuperer l'artefact:

`build/libs/dh-dimension-allowlist-<version>.jar`

3. Deployer en serveur:
- copier le jar dans `mods/`
- redemarrer le serveur

4. Verifier dans les logs:
- presence de `[DHAllowlist] Enabled dimensions (source: ...): [...]`
- presence eventuelle de `[DHAllowlist] Blocking DH for dimension [...]`

### Release v0.0

- Version Gradle: `0.0`
- Artefact attendu: `dh-dimension-allowlist-0.0.jar`
- Contenu release recommande:
  - jar
  - checksum SHA-256
  - notes de version
