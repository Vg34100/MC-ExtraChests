# Release notes

## 1.5.0

- Adds ender chest boats for every boat wood, plus a bamboo raft with ender chest (pale oak on versions that have it).
- Craft one from a boat (or bamboo raft) and an ender chest.
- Opening it (sneak-use, or the inventory key while riding) shows your own ender chest inventory, the same one every ender chest uses. The boat stores nothing itself and drops only itself when broken.
- Adds the Mangrove Chest and Trapped Mangrove Chest, which were missing. Boats with a mangrove chest can now be crafted.
- All chest boats are now in the `minecraft:chest_boats` tag.
- Any Extra Chests chest now works in place of a plain chest when crafting a hopper, a shulker box, or (on versions that have it) a copper chest.
- The chests are in the standard wooden and trapped chest tags (`c:chests/wooden`, `c:chests/trapped`; `forge:chests/*` and `c:chests` on 1.20.1), so other mods treat them as chests.
- Piglins now get angry when you break one of these chests, like vanilla chests.
- Adds minecarts with each Extra Chests wood chest and a minecart with ender chest. Craft one from a minecart and the chest. The wood ones work like the vanilla minecart with chest; the ender one opens your own ender chest inventory.
- Available on all 16 supported versions and loaders.

## 1.0.3

- also figured out stonecutter to allow for 1.20.1 forge/fabric and 26.3 neoforge/fabric&#x20;
- so more versions available

(same process as fishing frenzy and lootexplorer so far!)

## 1.0.2

- Supports Minecraft 1.21, 1.21.1, 26.1, 26.1.1, 26.1.2, and 26.2 on Fabric and NeoForge.
- Adds matching wood chests, trapped chests, and chest boats, including double-chest storage.
- Corrects chest item orientation and chest-boat rendering on Minecraft 1.21 and 1.21.1.

Install the JAR matching your Minecraft version and loader on both client and server. Architectury API is required on both loaders; Fabric also requires Fabric API.
