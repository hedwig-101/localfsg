Local FSG (Fabric, Minecraft 1.16.1, client-only). Works with cracked/offline accounts:
it only uses singleplayer worlds and never touches login/auth.

BUILD
  1. Install JDK 8.
  2. In this folder: gradle wrapper --gradle-version 6.8   (once)
  3. ./gradlew build  -> build/libs/localfsg-1.0.0.jar  -> put in .minecraft/mods (Fabric 1.16.1)

USE
  Title screen + pause menu each get:
    [Change Seed]        finds a seed, makes a new world, joins it
    [Seed Type: ...]     opens the picker (type + Nether requirement)
  Types (ONE structure each): Village, Desert Temple, Ruined Portal, Buried Treasure, Random
  Nether: Fortress + Bastion / Fortress or Bastion / Off
  Choices saved in config/localfsg.properties. A background thread pre-finds the next seed.
