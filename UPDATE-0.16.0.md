# LegendsJEI 0.16.0 for Minecraft 26.2

## Build and publish

1. Extract over the project root containing BUILD.bat. The baseline is main at d0c64da, the source matching the supplied 0.15.4 release data.
2. Run BUILD.bat with Java 25. Gradle build produces the distributable JAR and rewrites both root update manifests with its SHA-256.
3. Create the LegendsJEI GitHub release tagged v0.16.0-26.2 with the unrenamed build/libs/LegendsRPG-JEI-0.16.0-MC26.2.jar. Put update.json and update-dev.json from that same build on main once the asset is available. Stable and Development clients both get this full release.

## Player changes

- Search 821 obtainable entries by name or server ID, up from 700. Use the Quest Tracker's Uses page for progression and Bestiary guides.
- Follow clippers through seven crops, seven XP potions, seven bee species, breeding and production. The cyan underline identifies retained parents or prerequisites. Greenhouse, Azalea Gardens, hive and storage upgrades have separate cost pages.
- Browse 836 trades across 37 vendors, including 227 Expert prices. The purple ⚚ marks changed costs. Ore Forge includes both modes at levels 1–7. The raw cost view follows one acquisition path and does not optimize prices or combine random drops.
- Check the Winter Waters variants, regional catch tables, all seven Melon sources, Royal equipment and the Goblin Underbelly. Hover a mob's output for quantities, odds and eligibility. Probabilities are base values with applicable modifiers described separately.
- Look up the 24 new materials and 10 existing Hex materials on compatible equipment. Review sack contents, all 23 baits, Journey research, Dark Auction lots, Foraging perks, milestones, seasonal rewards and profile rules.
- Updated shortbows including 12 stale shot cooldowns, wand abilities, merchant and raw material quantities, and model and tooltip data. Kingspiercer has 24.5 base Arrow Damage. Each Royal Deadeye piece has 5.5 and its set bonus applies within eight blocks.

## Source decisions

The December 30 server archive takes precedence over the earlier checklist. The sources used include the following files and directories.

- yaml/customitems.yml, yaml/beastiarydevdata.yml and yaml/bazaar-dev.yml
- scripts/development/customitems.sk, itemUpgradePrototypes.sk, beastiary-dev.sk, journeyMode.sk, bazaar.sk and coopFunctions.sk
- scripts/shops including varkul.sk, expertEconomy.sk and foragingrep.sk, scripts/apiary including config.sk and gardeningPotions.sk, scripts/quests and scripts/smithing/forge.sk
- scripts/fishing.sk, drops.sk, mobs.sk, mining.sk, lore.sk, stats.sk, damage.sk, beastiary.sk, lb.sk and buycraft.sk
- scripts/abilities including main.sk, hex.sk, royalGoblins.sk, shortbowPerks.sk, resourceSacks.sk, miningsack.sk and darkAuctionRewards.sk, plus scripts/events
- The supplied server resource pack, including assets/minecraft/items, models and textures. Continue using the server pack in game.

Vanguard consumes Flamin' Hot, Deadeye consumes Pale Archer and Oracle consumes Fallen Godly. Frostbound and Frostveil fish quantities use the kill code. Ice Skater's scale qualifies at one damage and other rewards at five. The live Bestiary index has 53 entries for regular milestones and 51 for Journey. The viewer omits staff encounters. Both legacy disabled Abyss key recipes are hidden. Template-only, unreleased and administrator items have no public recipes. The existing scavenger hunts and released Void Bait remain.

Three older model IDs lack a custom item dispatcher in the provided pack. Pig Hide Boots, Moltenfernal Mixture and Riptide Scale retain their server bases and model values. Copper Pickaxe and Raw Copper Block use the pack's lower matching range thresholds. All newly added model values have corresponding entries.

## Verification

- The supplied JAR's SHA-256 matched GitHub's original update.json. All 12 original data files matched.
- A clean overlay build produced the same distributable checksum as the working checkout with Java 25, Gradle 9.5.1, Fabric Loader 0.20.1 and bundled JEI 30.48.0.244. The build used cached dependencies and an environment-only workaround for the sandbox's unsupported Unix socket probe.
- Headless Minecraft registry checks passed for 828 item definitions, including seven hidden templates, 111 trims, 19 potion entries, 13,101 constructed stacks, 3,527 recipe snapshots and 152 purchases with counts above 64.
- JEI registration and layout checks used test doubles for the GUI. All 821 aliases and 2,638 layouts across the changed categories passed. There are 289 progression pages, 104 drop rows and 333 other source rows.
- Checked the 24 material IDs and compatible targets, 15 Royal gear exchanges in both modes, 180 research links, crops and bees, all baits, seven Melon odds, all new model routes, numeric equipment stats, sell values, duplicate IDs and circular raw totals. The 111 crafting, 14 Smithing, 16 Mining Research and eight treasure records are preserved.
- The original and updated client updaters both parsed each new manifest, recognized the version increase, validated the JAR identity and checksum and rejected corrupted bytes.
- Live checks remain for the in-game search and tooltips, animated dyes, model rendering, permissions, random rewards, Windows launcher and the GitHub download and restart after publication.

## Catalog differences

### New public item IDs

`abyssal_lens`, `advanced_azalea_clippers`, `advanced_combat_xp_lamp`, `advanced_flower_clippers`, `advanced_gardener_boots`, `advanced_gardener_chestplate`, `advanced_gardener_helmet`, `advanced_gardener_leggings`, `advanced_pale_clippers`, `advanced_xp_lamp`, `amber_lure`, `ancestral_scepter_wand`, `animated_winter_solstice_2026_dye`, `azalea_clippers`, `azalea_petals`, `bait_sack`, `basic_apiary`, `bee_pollen`, `casting_line`, `crowncleaver_sword`, `crystalcomb`, `crystalline_bee`, `dandelion_petals`, `dark_auction_dye`, `dark_auction_parry_sword`, `dark_oak_augment`, `darkcomb`, `deepwater_catalyst`, `divine_spinner`, `enchanted_azalea_petal`, `enchanted_dandelion_petal`, `enchanted_pale_daisy_petal`, `enchanted_pale_tulip_petal`, `enchanted_pollen_block`, `enchanted_poppy_petal`, `firecomb`, `fishing_iron`, `fishing_sack`, `foraging_sack`, `fossil_pickhead`, `frozen_pickhead`, `gardening_azalea_potion`, `gardening_boots`, `gardening_chestplate`, `gardening_chip`, `gardening_dandelion_potion`, `gardening_helmet`, `gardening_leggings`, `gardening_moonbloom_potion`, `gardening_pale_daisy_potion`, `gardening_pale_tulip_potion`, `gardening_poppy_potion`, `gardening_sack`, `gardening_sunburst_potion`, `goblin_hook`, `goblin_soulbone`, `goblin_soulsteel`, `greenhouse_azalea`, `greenhouse_dandelion`, `greenhouse_pale_daisy`, `greenhouse_pale_tulip`, `greenhouse_poppy`, `hallucinogenic_resin`, `hellish_bee`, `honey_bee`, `honey_jar`, `honeycomb`, `infinite_arachnid_eye`, `kingspiercer_shortbow`, `lapis_sights`, `magical_weave`, `moonbloom`, `mossy_bee`, `mossycomb`, `mysterious_bee`, `mystical_apiary`, `oozing_apiary`, `pale_clippers`, `pale_daisy_petals`, `pale_heart_hook`, `pale_oak_charm`, `pale_tulip_petals`, `poppy_petals`, `refractal_hilt`, `reinforced_apiary`, `riptide_fletching`, `robocomb`, `robotic_bee`, `royal_deadeye_boots`, `royal_deadeye_chestplate`, `royal_deadeye_helmet`, `royal_deadeye_leggings`, `royal_jelly_seal`, `royal_oracle_boots`, `royal_oracle_chestplate`, `royal_oracle_helmet`, `royal_oracle_leggings`, `royal_vanguard_boots`, `royal_vanguard_chestplate`, `royal_vanguard_helmet`, `royal_vanguard_leggings`, `royalty_foil`, `silken_bootlace`, `soulsteel_edge`, `spruce_apiary`, `spruce_grip`, `stonecomb`, `stony_bee`, `strength_plating`, `sunburst_bloom`, `tempered_lining`, `thermal_filament`, `tungsten_bracing`, `verdant_stitch`, `winter_sack`

### Newly indexed existing items

`animated_greenblue_flash_dye`, `compact_deepslate`, `exquisite_cube`, `flower_clippers`, `golden_scroll`, `hardened_stone`, `mithril_ore`, `stone_chunk`

### Corrected purchases

Currency counts now preserve the full amounts, including values above 64. Duplicate offers at Hawn and Being of Flames are merged. Jack handles the Amalgamated Axe exchange. The three retired upgrade names and the misspelled pale tulip petal ID resolve to their current entries.

| Merchant | Result | Current payment |
|---|---|---|
| Costen Exchange | 1× Bag With a Coin | 1 Coin |
| Hawn | 4× Leaflet Head | 1× Wooden Heart |
| Hawn | 1× Leather Handle | 6× Pig Leather |
| Hawn | 1× Wooden Heart | 16× Leaflet Head |
| Jack | 1× Amalgamated Axe | 18× Dark Oak Singularity + 16× Enchanted Magical Wood + 1× Dark Oak Singularity Axe |
| Micheal | 1× Dark Oak Boots | 8× Enchanted Dark Oak Wood + 1× Singularity Spruce Boots |
| Micheal | 1× Dark Oak Chestplate | 8× Enchanted Dark Oak Wood + 1× Singularity Spruce Chestplate |
| Micheal | 1× Dark Oak Helmet | 8× Enchanted Dark Oak Wood + 1× Singularity Spruce Helmet |
| Micheal | 1× Dark Oak Leggings | 8× Enchanted Dark Oak Wood + 1× Singularity Spruce Leggings |
| Micheal | 1× Enhanced Stone Axe | 8× Enchanted Dark Oak Wood + 1× Stone Axe |
| Mongrael | 1× Bloody Fishing Rod | 1× Riverbed Material + 8× Shrimp + 2× Corrupt Fragment |
| Mongrael | 1× Riptide Fishing Rod | 12× Riptide Scale + 4× Riverbed Material + 1× Sunfish Fishing Rod |
| Onyx | 1× Smithing Scroll | 32× Cobalt Ingot + 32× Gold Ingot |

### Additional merchant outputs by vendor

- **Ashysomm** sells or exchanges Foraging Sack, Spruce Grip.
- **Buzzier Kimi** sells or exchanges Advanced Azalea Clippers, Advanced Flower Clippers, Advanced Gardener Boots, Advanced Gardener Chestplate, Advanced Gardener Helmet, Advanced Gardener Leggings, Advanced Pale Clippers, Amber Lure, Azalea Clippers, Azalea Petals, Basic Apiary, Bee Pollen, Dandelion Petals, Enchanted Azalea Petal, Enchanted Dandelion Petal, Enchanted Pale Daisy Petal, Enchanted Pale Tulip Petal, Enchanted Pollen Block, Enchanted Poppy Petal, Flower Clippers, Azalea Foraging XP Potion, Gardening Boots, Gardening Chestplate, Gardening Chip, Dandelion Mining XP Potion, Gardening Helmet, Gardening Leggings, Moonbloom Magic XP Potion, Pale Daisy Ranged XP Potion, Pale Tulip Melee XP Potion, Poppy Fishing XP Potion, Gardening Sack, Sunburst Bloom Smithing XP Potion, Mystical Apiary, Oozing Apiary, Pale Clippers, Pale Daisy Petals, Pale Tulip Petals, Poppy Petals, Reinforced Apiary, Royal Jelly Seal, Spruce Apiary.
- **Cryptkeep** sells or exchanges Fossil Pickhead.
- **Faniel** sells or exchanges Deepwater Catalyst.
- **Fisherman Kent** sells or exchanges Hallucinogenic Resin.
- **Frozen Chad** sells or exchanges Frozen Pickhead.
- **Hawn** sells or exchanges Goblin Hook.
- **Instability** sells or exchanges Abyssal Lens.
- **Jack** sells or exchanges Amalgamated Axe, Magical Weave, Thermal Filament.
- **Jeremiah** sells or exchanges Golden Scroll, Magical Phone, Speedy Sword.
- **Karla** sells or exchanges Pale Oak Charm.
- **Micheal** sells or exchanges Casting Line, Dark Oak Augment, Verdant Stitch.
- **Mongrael** sells or exchanges Bait Sack, Fishing Iron, Fishing Sack, Refractal Hilt, Riptide Fletching.
- **Natea** sells or exchanges Pale Heart Hook.
- **Negative Claus** sells or exchanges Winter Sack.
- **Noblequeen** sells or exchanges Royal Gold, Royal Miner's Crown.
- **Shady Guy** sells or exchanges Tempered Lining, Tungsten Bracing.
- **Spider Crafting Altar** sells or exchanges Arachnid Eye, Infinite Arachnid Eye, Silken Bootlace.
- **Thalia** sells or exchanges A Medallion of War, Alpha Bread, Boring Fishing Rod, Broken Axe, Broken Dagger, Broken Pickaxe, Chain Strap, Imperial's Bandana, iQTz's House Papers, Magical Chestplate, Old Pants, Quest Tracker, Stone Pickaxe, Wooden Shortbow, Wooden Wand.
- **The Hunt** sells or exchanges Developers Scroll, The Hunt II Shard.
- **TheyRespawn** sells or exchanges Lapis Sights.
- **Titanbo** sells or exchanges Divine Spinner.
- **Wandering Goblin** sells or exchanges Ancestral Scepter Wand, Crowncleaver Greatsword, Kingspiercer Shortbow, Royal Deadeye Boots, Royal Deadeye Chestplate, Royal Deadeye Helmet, Royal Deadeye Leggings, Royal Oracle Boots, Royal Oracle Chestplate, Royal Oracle Helmet, Royal Oracle Leggings, Royal Vanguard Boots, Royal Vanguard Chestplate, Royal Vanguard Helmet, Royal Vanguard Leggings, Royalty Foil, Soulsteel Edge.

### New and revised mob drops

| Mob | Item | Prior base | Current base |
|---|---|---|---|
| Runt Pig | Pig Leather | 1 at 35% | 1–2 at 35% |
| Wild Sheep | White Wool | 1 at 100% | 1–2 at 100% |
| Goblin Mage | Copper Ore | 2 at 2.5% | 2–5 at 2.5% |
| Goblin Mage | Coal | 2 at 7.5% | 2–5 at 7.5% |
| Goblin Warrior | Goblin Iron | 1 at 100% | 2 at 100% |
| Goblin Warrior | Iron Ore | 2 at 5% | 2–4 at 5% |
| Goblin Warrior | Coal | 2 at 7.5% | 2–5 at 7.5% |
| Crypt Walker | Fossilized Flesh | 2 at 100% | 3–5 at 100% |
| Crypt Walker | Vial of Frost | 1 at 2% | 1 at 3.5% |
| Cryptking | Enriched Fossilized Flesh | 1 at 100% | 2 at 100% |
| Cryptking | Vial of Frost | 1 at 55% | 1 at 75% |
| Cryptking | Royal Gem | 1 at 25% | 1 at 33% |
| Cave Dweller | Stone Tablet | 1 at 100% | 1–4 at 100% |
| Energetic Vampire | Vampiric Tooth | 1 at 100% | 1–4 at 100% |
| Brood Spider | Unspindled String | 2 at 100% | 2–5 at 100% |
| Arachnid Hybrid | Soul String | 1 at 100% | 1–5 at 100% |
| Clock King | Time Keeper Key | — | 1 at 100% |
| Clock King | Depth Fragment | — | 1 at 100% |
| Skeleton King | Underwater Soul | 1 at 10% | 1–2 at 10% |
| Ice Skater | Riptide Scale | — | 1 at 100% |
| Underwater Krampus | Fragment of the Abyss | — | 1 at 100% |
| Mossy Strider | Mossy Lakegrass | 1 at 4.999999999999998% | 1 at 5% |
| Goblin Royal Guard | Goblin Soulbone | — | 1–2 at 100% |
| Goblin Royalty | Goblin Soulsteel | — | 1 at 100% |
| Goblin Warcaller | Goblin Soulbone | — | 1–2 at 100% |
| Frostbound Strider | Raw Cod | — | 5 at 25% |
| Frostbound Strider | Raw Chub | — | 4 at 25% |
| Frostbound Strider | Raw Carp | — | 3 at 25% |
| Frostbound Strider | Raw Herring | — | 2 at 25% |
| Frostbound Strider | Mossy Lakegrass | — | 1 at 5% |
| Frostbound Strider | Snowball | — | 1 at 100% |
| Frostbound Strider | Present | — | 1 at 100% |
| Frostbound Strider | Proficiently Terrestrial Melon | — | 1 at 0.001% |
| Rimewater Feeder | Sunfish | — | 4 at 33.33% |
| Rimewater Feeder | Vampire Squid | — | 4 at 33.33% |
| Rimewater Feeder | Raw Herring | — | 3 at 33.33% |
| Rimewater Feeder | Riverbed Material | — | 1 at 45% |
| Rimewater Feeder | Sea Pickle | — | 1 at 10% |
| Rimewater Feeder | Snowball | — | 1 at 100% |
| Rimewater Feeder | Present | — | 1 at 100% |
| Rimewater Feeder | Proficiently Terrestrial Melon | — | 1 at 0.001% |
| Glacial Champion | Refractal Shard | — | 1 at 100% |
| Glacial Champion | Snowball | — | 2 at 100% |
| Glacial Champion | Present | — | 1 at 100% |
| Glacial Champion | Proficiently Terrestrial Melon | — | 1 at 0.001% |
| Frostveil Lurker | Anglerfish | — | 5 at 12.5% |
| Frostveil Lurker | Abyssalfish | — | 4 at 12.5% |
| Frostveil Lurker | Blobfish | — | 3 at 12.5% |
| Frostveil Lurker | Jellyfish | — | 2 at 12.5% |
| Frostveil Lurker | Dark Obelisk | — | 1 at 33% |
| Frostveil Lurker | Snowball | — | 2 at 100% |
| Frostveil Lurker | Present | — | 1 at 100% |
| Frostveil Lurker | Proficiently Terrestrial Melon | — | 1 at 0.01% |
| Permafrost Nightmare | Hallucinogenic Core | — | 1 at 100% |
| Permafrost Nightmare | Solid Ice | — | 1–2 at 100% |
| Permafrost Nightmare | Snowball | — | 3 at 100% |
| Permafrost Nightmare | Present | — | 2 at 100% |
| Permafrost Nightmare | Proficiently Terrestrial Melon | — | 1 at 1.2% |

Full per-item routes and mode-specific quantities are in the bundled data files shops.json, sources.json, drops.json, ore_forge.json and guides.json.
