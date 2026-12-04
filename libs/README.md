# libs

Mod jars this mod compiles against (compile only; the game supplies the real mods at runtime). Not committed.
`build-sealing.ps1` fills these folders from `Forge Modding\AdAstraSealingLibs\<mc>-<loader>`:

- `libs/forge` (or `libs/neoforge`): Ad Astra, Botarium and Resourceful Lib for that loader
- `libs/fabric`: the same three for Fabric (the common module compiles against these too)

The file names must match the versions in `gradle.properties` (`blank:<name>:<version>` → `<name>-<version>.jar`).
