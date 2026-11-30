# Design calls from the progression ledger

> 2026-11-29: L_Ender's Cataclysm left the pack; calls about it below are void.

Every real choice the 15 family audits made that changes the game (not balance numbers). Each has the options, the
recommendation and the default already applied in the ledger and data pack. Change a default by editing that family's
ledger and generator. Collected from `families/*.md` on 2026-11-29; the family notes stay the source.

Ruled by Ian, 2026-11-29: **fission** is Oritech's uranium reactor. New Age's thorium reactor, fuel and thorium ore are cut (create-power ledger), and its heat pipe stays for the solar heating plate. This overrides the create-power and late-tech defaults below.
Rulings R1-R12 that settled cross-family conflicts are in `WAVE2.md`.

## bosses

1. **Reaches: dimensions or quadrants of the outer ring.** Settled by world generation (22df525): the Reaches are Act 10
   dimensions and the outer ring is the Outlands (Acts 7-9). Applied here: the Harbinger's factory is the Outlands' boss
   content; the four Reach gates may sit in its quadrants.
2. **Mowzie's boss gear: cut or keep as boss charms.** The ice crystal, Sol Visage, Earthrend Gauntlet and staves are each a
   unique verb. Options: (a) cut, carry each idea on as a Tinkers modifier (rule 6); (b) keep them as non-Tinkers boss
   trophies. Recommend (a). Default applied: cut, and the gear family is asked for the modifiers.
3. **Cataclysm accessories** (Belt of Beginner, Sticky Gloves, Blazing Grips, Berserker Soul Amulet, Ring of Grudged, Chain
   of Soul Binding, Vitality Ankh, Necklace of the Desert, Unbreakable Skull, Sandstorm in a Bottle, the Elokosa paws).
   They overlap the "our own accessories" plan. Options: (a) keep them as found accessories of their act in Curios slots;
   (b) cut them for ours. Recommend (a) until ours exist. Default applied: kept.
4. **Black steel and ancient metal.** Options: (a) merge into steel and bronze; (b) keep each as its own Tinkers material.
   Recommend (a): neither brings a verb. Default applied: merged (needs the materials family's tags).
5. **Terralith structures off.** #40 already says so; recorded here because it also drops Terralith's spires and glacial
   huts, which fit the look. Default applied: off; world generation may want a few back as our own ruins.
6. **Boss plans' open questions** (#566, `docs/bosses/`). Defaults applied, Ian to confirm: first-kill core and
   drops are one per player present; the Ooze Regent (1b), the Thrummother (2) and the Gleam Consort (9) are optional
   side rungs with a core and a gate; rung 5 and up have three phases (#181); the built slag wave is cut. Each plan's
   own questions take its recommended option, listed at the top of its Open questions; where it had none: the Foundry
   Keeper's Great Casting copies the current target, the Gale Orrery adds no material, the Drill Abbot's Recurrence
   stamps a one-floor Delving House, the Key of Motion is one per player, and the Crucible Wyrm's body crumbles.

## by hand, Act 0 (#168)

1. **Obsidian is no knapping stone.** Options: (a) an obsidian shard item to knap; (b) cut obsidian from knapping.
   Its heads used flint's material, so it brought no verb of its own (rule 11), and laying it as a stone stopped the
   block placing. Applied: (b); flint is the one sharp stone. Chert, when Frontier supplies the item, knaps as flint too.
2. **No grid binding.** The spec allowed binding a head to a handle on the crafting grid. Hand assembly on the bench
   (Ian, 29 Nov: "you have to put it all together") is the one way to put a tool together (rule 1). Applied: none.
3. **No native copper or malachite nuggets.** First copper is raw copper (ec33d2bb). Applied: none.

## computers

1. **Tool turtles take Tinkers tools.** CC makes its tool upgrades from vanilla diamond tools, which are cut (rule 6).
   **Decided (Ian, 29 Nov 2026): "work turtles; but genericized to tinkers tools".** Five pack upgrades (mining,
   felling, digging, farming, fighting) each take any Tinkers tool of that kind and keep the whole tool; a turtle hits
   with the tool's attack damage (TurtleToolDamageMixin). The crafting turtle stays cut with the crafting table
   (#170). #534
2. **The CC terminal is an allowed menu** (#38), like AE2's terminals; monitors are the in-world surface. Default applied.

## create-core

1. **Heated without a blaze.** Options: (a) a crafted coal-fired burner (empty burner + coal block); (b) a Core
   mixin that makes the lit (fire-only) burner count as Heated, fuelled. Recommend (a): data only, burns coal, and
   Superheated still needs a blaze cake from the Nether. Applied: (a).
2. **Experience nuggets.** Options: strip them; or turn them into a Resonance nugget. Recommend strip (Resonance is
   made by Arcana machines, not by crushing). Applied: stripped.
3. **Robo bees (Mobile Packages).** Options: cut with Oritech's drones; keep as local delivery. Recommend keep, capped
   to 256 blocks, at Act 4: physical, and trains stay the long-haul. Applied: keep, capped.
4. **Petrol's pneumatic tubes.** Options: cut (one item transport); keep as a Create-family carrier. Recommend cut.
   Applied: cut by config.
5. **The four striated stones.** Options: world generation places them as decor layers in the Act 1 ring (their
   crushing gives zinc, iron, gold and copper, so either keep that as an ore source in the ore table or strip it);
   or leave them unobtainable with their decor sets. Recommend placing them with metal crushing kept, owned by the
   ore table. Applied: left as is (rows at Act 1, no source).
6. **Create's table-cloth shops.** Options: keep (stock ticker shops, Act 4) beside Commons' shop counters; switch
   the shop use off; have Commons read them as counters. Recommend Commons reads them. Applied: kept.
7. **Gold gates the precision mechanism.** Arms, steam engines and speed controllers land at Act 2, not 1.
   Recommend keep (a new verb at the gold act). Applied: kept.
8. **Power Loader is cut, not budgeted (#72, 2026-11-29).** Ian: keep it only if needed. Options: the brass loader
   draws from a town or Outpost Deed chunk budget (a Commons hook into Power Loader); trains only; cut both. Applied:
   cut both. Create trains already run through unloaded chunks on the rail graph and their stations sit in kept towns
   or under deeds, and a loader on a contraption that never moves is a stationary loader. The jar can be dropped at
   the next manifest pass.

## create-power

1. **Drop three jars.** Power Grid, Better Motors and Create: Stats & Power have nothing left in play. Options: drop
   them from the roster, or keep them loaded with everything cut. Recommend dropping. Default applied: everything
   cut by data, jars still ship. (Advanced Electricity also can't be fetched by packwiz, #108; if it is dropped, CA
   still works alone, without fuses, pylons and lamps.)
2. **Wires after Act 7.** Options: CA overhead wire and the Oritech fork's cables are two carriers on one FE network
   (wire spans between buildings, cables inside them); or CA connectors stop being craftable once Oritech arrives.
   Recommend the first. Default applied: both stay, one network. Since #407 the cables inside buildings are the energy wires (Ender IO
   conduits, Act 3, `docs/wiring-conduits.md`), not Oritech's energy pipe, which is cut: CA overhead wire between
   buildings, energy wires inside them, one FE network.
3. **One combustion engine.** Options: Diesel Generators' engines (small, then modular) or TFMG's engine line. Recommend
   Diesel's (scales by building it longer, Create-native, burns any fuel by tag). Default applied: Diesel's kept at Act
   7; TFMG's cut by materials.
4. **Fission.** Options: New Age's thorium reactor (heat into Create boilers, stays on the rotation path), Oritech's
   uranium reactor (FE direct), or both as two fuels. Recommend New Age's at Act 8 and Oritech's cut or moved later.
   Default applied: New Age's kept at Act 8.
5. **Solar.** Options: New Age's solar heating plate (sunlight heats a boiler) or an FE panel (Advanced Electricity,
   Power Grid, Stats). Recommend the plate: it keeps sunlight lossy through the alternator. Default applied: the plate,
   at Act 7 with free power.

6. **One liquid-fuel generator at Act 7.** Options: Diesel's engine (rotation, works on contraptions, feeds the CA
   alternator) or Oritech's fuel generator (FE direct, burns oil, diesel, heavy oil, naphtha). Recommend Diesel's: it
   keeps fuel on the rotation path, so the alternator's loss applies. Default applied here: Diesel's kept; Oritech's
   generator left to late-tech (request 2).
7. **Oil refining (R1).** Oritech's refinery turns crude into heavy oil and heavy oil into diesel, so it is the one
   refinery; Diesel's distillation stays cut and gasoline is cut (Oritech makes none). Asphalt is Diesel's, bound with
   Oritech heavy oil.
8. **JEI beside EMI for Create Horse Power (#338, 2026-11-29).** Modrinth lists JEI as a required dependency of Create
   Horse Power; its `neoforge.mods.toml` requires only Create and it has no JEI plugin. JEI is in the pack anyway
   (`pack/ROSTER.md`, Core): EMI hides JEI's screens and reads its plugins, so ~30 JEI-only mods show in EMI. One mod
   per job holds: EMI is the one recipe viewer the player sees, and JEI is a plugin source, not a second viewer.
   Applied: no new mod, nothing to settle with Ian. The Horse Crank keeps its own verb among rotation sources: power
   with no water, wind or fuel, from a fed draft animal on a laid path (Act 1).

## decor

1. **One way to copy a block's look.** FramedBlocks, Copycats+ and Create's own copycat step and panel all do it
   (Create: Framed does not: it is coloured framed glass and cardboard). Options: (a) FramedBlocks for every
   decorative shape, made at the carpentry bench from planks (the design's "carpentry bench: frames"), and Copycats+
   kept only for what FramedBlocks can't do: copycat cogwheels, shaft and fluid pipes that still work as Create parts,
   and the walk-through ghost block; (b) Copycats+ only (Create's zinc look, Act 1), FramedBlocks cut, losing its
   slopes, corners and prisms; (c) Copycats+ first, FramedBlocks only for missing shapes (two items for one job in
   many shapes). Recommend and applied: (a).
2. **Dreams & Desires' superheated "seething" fan.** It turns crushed ore into 1.25 to 1.75 ingots: a second ore chain.
   Options: cut it (applied: one chain, Create's crush-wash-smelt then Oritech's later steps), or make it the Act 4
   Blazing tier of that one chain with the same yields as washing. Recommend cut.
3. **Interiors chairs beside Handcrafted chairs.** Kept because they are Create seats that ride contraptions and
   trains. Option: hide them and leave Create's plain seats for contraptions. Applied: keep.
4. **Macaw's Paths and Pavings beside Stoneworks' pavers and Chipped's stone variants (#594).** Eleven paving
   patterns per stone with path, slab and stairs forms, against one paver per stone. Options: keep both (different
   patterns), or hide Macaw's pavings for Stoneworks'. Applied: keep.
5. **Macaw's metal candle holders and chandeliers beside Supplementaries' candle holders and rope chandeliers (#594).**
   Applied: keep both, at the forge. Option: hide Macaw's.
6. **Macaw's one-way glass beside FramedBlocks' one-way window, and Macaw's street lamps and ceiling lights beside the
   Light Bulb addon's (#594).** Applied: keep. Options: hide Macaw's one-way glass and pane; hide Macaw's street lamps
   (the addon's run on Create power).
7. **Macaw's Holidays: seasonal or gated (#570).** Applied: gated like the rest, at the station of its material, by its
   inputs' act (most of it Act 0); nothing is limited to a season.

## fauna

1. **Quackling trades.** Duckling's quackling, a fisherman duck in swamps, trades in emeralds, which the pack cuts. Options: a general Core hook that turns any mod merchant's emerald trades into coins; cut the quackling. Default: keep it, with the hook pending (#640).
2. **Locators (#426).** Alex's echolocator and endolocator and Ender Zoology's strange fish finder overlap the
   Exploration skill's job of finding places. Options: keep; cut (Exploration finds places); keep as Exploration's
   Act 4+ tools. Default applied: kept, each a different target (caves, End cities, fish).
3. **Which duplicate keeps its spawn (#426).** Ten animals in two mods keep one spawn (`fauna_table.py` DEDUPE:
   Alex's blobfish, catfish, elephant, komodo dragon and rhino over Naturalist's, Naturalist's tiger over Alex's).
   Default applied: the richer mob stays; swapping one is a one-line change.
4. **Wave-1 gear drops (#339).** Each of Naturalist's gear drops gets one verb in Tinkers' existing systems, no new
   material: antler = bone material (handles), tooth = Sharpness input, scorpion gland = venom (venombone's
   poison), fur = Tailoring hide, tortoise scute = vanilla's Turtle Shell input. Options for later: a Tinkers
   antler material of its own; a serrated modifier for teeth. Default applied: the reuse above.
5. **Fauna second wave (#339).** Options: Environmental (yak, reindeer; doubles deer and duck), none. Default applied:
   none now; Meadow (#582) and Spawn (fauna wave 3, #644) fill the open niches. Revisit only for a niche that is empty.

## fishing

1. **Tide's off-style names (#351).** Options: rename every Tide fish to a pack name; rename only names that clash;
   keep all. Default applied: rename only clashes. The planet names (Neptune Koi, Pluto Snail, Saturn Cuttlefish,
   Urania's Pisces, Marstilus) become Moonless Koi, Crescent Snail, Halo Cuttlefish, Heavenfish and Rustilus; Red 40
   (a real food dye) becomes Void Skitter; Angler Fish becomes Cave Anglerfish, apart from Aquamirae's Anglerfish mob.
   Sun Emblem, Flying Dutchman's Sock and the rest keep Tide's names. Change a name in Tide's `TideLanguageProvider`
   and the generated `en_us.json` (FORK.md change 6). New Frontier species: none; any later one takes #250's art rule.

## food

1. **Knives become Tinkers daggers.** Options: keep FD knives as kitchen tools (not weapons); cut to the dagger. Recommend
   cut (rule 6; a dagger is the knife). Default applied: cut, dagger tagged as a knife. Needs the gear family's tag.
2. **Dough is Create's.** Options: keep FD hand dough (wheat + water, Act 0); merge into Create dough (flour, millstone).
   Recommend merge (one dough; the millstone is cheap and hand-cranked). Default: merged; Act 0 bread is vanilla's.
   R11 keeps both bread routes (Create dough and three wheat) for now as a call for Ian.
3. **Zultanite generator.** Options: keep extruding as a decor generator; replace with finite compacting. Recommend keep
   (it is Create's cobblestone generator for a dye palette) and strip every resource it could become. Default: kept.
4. **Garnished's Create cider and hot chocolate as automation of FD drinks.** Options: two recipes per drink (kitchen
   pot and Create mixer) or one. Recommend both (the mixer is the Act 3 rung of the same drink, like a press for a
   crafting recipe). Default: both, bottling into the FD item.
5. **Cafe effects.** Options: config minimum now and strip later; keep caffeine as a stamina verb. Default: duration 1
   and the strip hook; caffeine-as-stamina left for Core.

## guns

1. **Wear and misfire numbers (#491).** Options for how long a gun lasts: a fixed count, or its barrel's Tinkers head
   durability. Applied: the barrel's durability in shots (at least 50), so a better barrel metal also lasts longer; an
   ingot of that metal mends a quarter at the vise. Misfire: only a Rough lock, 15% of pulls; a worn-through gun always
   jams. Change in `libs/exile-rules/.../gunsmithing/GunWear.java`.

## gear

1. **Slime-island materials.** HANDOFF (28 Nov) says "Tinkers slime metals cut"; the newer Materials tab says the islands
   and their materials stay. Options: keep, or cut slimesteel, queen's slime and cinderslime. Recommend keep (the slime
   bosses tie into them). Applied: kept.
2. **Twilight metals.** The tab cuts every unlisted material, but the roster says Twilight's metals become Tinkers
   materials. Recommend keep the four. Applied: ironwood, steeleaf, knightmetal, fiery kept at Act 5.
3. **Feather.** Not on the tab, but arrows need fletching. Recommend keep (or list leather fletching). Applied: kept.
4. **Area tools beside Ultimine.** Options: cut the vein hammer only, or also the sledge and excavator (3x3).
   Recommend cut only the vein hammer: veining is Ultimine's, and 3x3 is a tool trait. Applied: vein hammer cut.
5. **Smeltery alloying at Act 1.** The tab opens the alloy tank at Act 4, but Create's mixer makes brass at Act 1.
   Options: lock alloying (hook 4), or let the smeltery alloy the same recipes from Act 1 as a second machine.
   Recommend lock. Applied: data unchanged, hook recorded.
6. **ParCool's own tree until the Agility hook.** Options: keep it (a second progression for a while), or unlock all
   moves now. Recommend keep. Applied: kept.
7. **Lure modifier input (wave 2).** Cheese is cut. Options: spider eyes, a raw fish, or cut Lure. Applied: 3 spider eyes.
8. **Ender-geode knightmetal (wave 2).** Options: cut the cluster, or keep it as late knightmetal. Applied: kept at Act 8.
9. **Act 5-8 verbs after Cataclysm left (#541).** Ian approved Hushed, Displace and the amethyst broadhead (#540). Two
   source calls were left open. Withering: the Wither's drop is the Nether Star, which R3 keeps for the AE2 controller,
   so Withering takes a wither skeleton skull at the worktable (the row the gear ledger already had). Cursed: options
   (a) move it to the Dead King's necrotic bone, (b) cut it. Recommend (b): the necrotic bone already carries the
   necrotic modifier, and two verbs on one material break rule 11. Applied: Cursed and Ignitium cut; Enderite becomes an
   outer-End ore through the ore table (gear hook 2, `mechanic:exile_tinkers:displace`).

9. **One handle part: heavy single-grip tools (#209).** Tinkers' tough handle is merged into the tool handle (Ian,
   29 Nov). Options for the tools that had one tough handle (broad axe, sledge hammer, vein hammer, warhammer, spear):
   (a) stay at 1 tool handle; (b) take 2, as "a heavier grip is 2 handles" suggests (new slot, split part scales,
   station layout). Recommend (a): one handle part is the rule, and weight already shows in the head and plate.
   Applied: 1 handle (`tools/gen_one_handle.py`; `OneHandleGameTest` checks the slots). The cleaver, excavator and
   scythe keep 2. The EMI look (no tough handle or casts listed) is deferred to #632.

## late-tech

1. **Which mod owns space.** (a) Cosmonautics owns crewed rockets, orbit and the Moon; CelesTech owns uncrewed missions,
   star power, implants and the Cannon; Creating Space is cut. (b) Creating Space owns rockets and three planets; cut
   Cosmonautics. (c) Cosmonautics rockets fly to Creating Space's planets (fork work in both). **Recommend and applied:
   (a)**, since it keeps one vehicle family and the map's "Orbit and the Moon".
2. **When Oritech opens.** Act 7 (Materials tab, Audit, the family brief) or the Multiblocks table's Act 3 pulverizer
   and foundry. **Applied: Act 7**; Acts 3-6 processing is Create's, with Immersive Engineering filling Acts 4-6 (#329). The design
   document's Multiblocks table now says Act 7 (#396). Ian to confirm.
3. **One Stellar Cannon.** CelesTech already ships a Stellar Cannon that breaks stars for matter. Make it ours (the fork
   adds firing the four keys) or build ours and rename CelesTech's. **Applied: one cannon, CelesTech's.**
4. **When implants start.** With Oritech's augments cut, nothing fills the design's Act 7 implants, and CelesTech's
   tier I recipes need stellar parts (Act 9). Keep Act 9, or rewrite tier I to Act 8 materials. **Applied: Act 9.**
5. **Breathing in vacuum.** CelesTech's hermetic seal implant or a Tinkers respirator helmet. **Applied: the implant**
   (Tinkers' respirator stays for toxins).
6. **Two endless-ore systems.** Oritech's deep drill (its recipe needs duratium, so Act 8) and Create: Ore Excavation
   (Hardmode). Keep both, make Oritech's nodes the Ore Excavation veins, or cut one. **Applied: both at Act 8**, with
   nodes free of surface ore; recommend one.
7. **The PEM electrolyzer.** CelesTech ships one (Act 8); the Materials tab planned one in the Oritech fork at Act 7.
   **Applied: CelesTech's is the PEM tier**; the fork need not build one.
8. **Fission: Oritech's uranium reactor or New Age's thorium reactor** (new in wave 2, with create-power).
   create-power recommends New Age's at Act 8 and Oritech's cut or moved later. The Materials tab and the Audit put
   Oritech's reactor at Act 8, and its uranium and particle accelerator hang on it. Options: (a) both, two fuels at Act
   8 (thorium heats boilers, uranium makes FE); (b) New Age only, cut Oritech's reactor and uranium; (c) Oritech's at
   Act 9. **Applied: (a), left as is**, so nothing is cut before the coordinator rules.
9. **Oritech's superconductor** (#407, open). With the energy pipe cut, the FE cables are the energy wires (Act 3,
   10,000 FE/t) and Oritech's superconductor (Act 8, 4,194,304 FE/t), which the accelerator ring, core 7, the particle
   collector and motor, the shrinker and the overcharged crystal also take as a part. Options: (a) keep it as Oritech's
   late cable; (b) make it a faster energy wire tier (a second conduit JSON per colour); (c) keep it only as a crafting
   part and give the late cable a new verb (rule 2 asks for a verb, not a number). **Applied: (a), left as is.**
10. **Create's crushed ore into Oritech** (#396, weave). Letting Oritech's fragment forge take Create's `crushed_raw_*`
   would hand one tier to the next mid-chain, but it is a second recipe for one ore step (rule 1). **Applied: every tier
   starts from raw ore.** Ian to confirm.
11. **The weave is a design rule** (#396). Each tier's signature parts go into the next tier's; the design document's
   Integration pass says so, and `check_weave.py` keeps the hand-off list in `weave.md`. **Applied.** Ian to confirm.
12. **Ad Astra stays out** (#333). Compared with CelesTech, Creating Space and Cosmonautics in the design document's
   CelesTech evaluation: its rockets, machines, generators, metals and suits each duplicate a job another mod owns
   (rules 1, 6, 11), it adds about ten dimensions, and its Terrarium Licence rules out a fork. Call 1 (a) stands.
   **Applied: out.** Ian to confirm.
13. **The Oritech chain's yield** (#266). Upstream gave about 4 ingots per raw ore on the water wash (1 and 3/9 grit, 2
   concentrate per grit, 2 concentrate to 3 ingots) and 6 on the acid leach; the Materials tab asks for about 2.5.
   Options: (a) the foundry reduces 1:1 (2.67 per ore; the foundry is then no better than a furnace); (b) grind 1 and
   6/9 grit and wash 1 concentrate per grit (2.5 exactly; the foundry keeps its 2 to 3); (c) the acid leach keeps a
   bigger number. **Applied: (b)**, and the acid leach gives the same concentrate plus the side metal the cut dry spin
   gave (nickel from iron, gold from copper), so acid brings a verb, not a number (rule 2). Chains whose centrifuge
   makes the metal itself (Create zinc) keep upstream's numbers (about 2.33). Fork `MetalProcessingChainBuilder`,
   generator `late-tech/gen.py` `chain_yield`.

## magic

1. **Spell levels.** Iron's spells have levels set by ink rarity, which is "a stronger copy" (the Magic tab says a later
   wand casts a different spell). Options: keep Iron's levels, gated by ink tier per act; or flatten every spell to one
   level and let ink tier decide which spells can be written. Recommend flattening once the spell id list exists.
   Default applied: levels kept, ink tiers on the act ladder, scroll merging off.
2. **Mithril.** Options: an Act 6 deep ore with a materials row; or cut and fold into silver now and Resonium later.
   Recommend cut (Resonium is already the root of Arcana). Default applied: cut, ore feature off, recipes to silver
   and platinum.
3. **Mechanical grindstone grinds mobs.** It disenchants into Liquid Resonance (a fair, finite loop) but also damages
   mobs, which is a mob grinder before Act 7. Options: Act 4 as is; Act 7; or a Core hook that stops grind damage on
   mobs before Act 7. Recommend the hook. Default applied: Act 4, no XP drops from kills.
4. **Iron's accessories as stand-ins.** Kept ward, visibility, expulsion and loot rings stand in for the Magic tab's verb
   accessories until ours exist; number rings are cut. Recommend reskinning the kept ones as Magic tab accessories rather
   than adding new items. Default applied: kept as is.
5. **Enchanted-book printing.** Off for the whole game (config is global). Option: allow from Act 7 through a hook.
   Default applied: off.
6. **The act-by-act pass** (2026-11-29, #368): early focus crystals, the school list, the Starmoss wand moved to
   Act 2, Ars Nouveau dropped from Act 6, a smaller completeness rule, the Hedge mage, Act 9 implants and Reach schools.
   Each is in [magic-by-act.md](magic-by-act.md). Default applied (2026-11-29): every recommended fix, and the Magic
   and Design tabs edited to match. Early foci are Starglass (Act 1) or purified Shardglass (Act 2) shards cut
   whole at the Arcana bench; the nine Iron's schools with their acts (evocation and lightning 1; ice, nature, holy 2;
   fire 4; blood 5; eldritch 6; ender 8; no earth) and each focus's school; the Starmoss wand at Act 2 (holy) and the
   Rainleaf staff nature; the Design tab's Act 6 row is the eldritch school (Ars Nouveau and Botania at 3, Neo Vitae at
   5); completeness is one focus per school at its act; the Hedge mage starts with three lightning scrolls until the
   Spark wand exists; Act 9's magic is CelesTech mana implants; Reach foci are Gearward evocation, Kiln fire, Stormwire
   lightning, Prism holy. Hook notes for #121: Iron's summon spells train Summoning until constructs exist, and Iron's
   base mana is the floor the stats add to.
7. **Mithril and pyrium in the congruency audit** (#545). Iron's mithril ore, raw mithril and pyrium ingot have no
   smelting, blasting or nugget/block recipes, which the audit flags against their `#c:` siblings. Options: (a) give
   them the shared paths by data (smelt raw mithril, storage blocks, pyrium nuggets); (b) classify them in the audit.
   Decided (b): mithril is cut (call 2), so adding paths would revive a cut material and a second silver; pyrium is the
   Echo of Tyros' loot-only trophy metal (materials: it stays an Iron's item and does not merge), and a nugget or block
   would only be a stat-free storage form with no verb (rule 11). Applied: two documented exceptions in
   `data/exile_core/exile/congruency/pack.json`. If pyrium ever gets a materials row, drop its exception and give it
   the paths.

Unverified: `priestHouseWeight = 0` (its allowed range isn't printed in the config); the effects of the kept loot-only
accessories (betrayer signet, wicked bone ring, lurker ring, warding amulet, resonance charm) are assumed to be verbs.

## ars, botania, vitae (the Resonant Art, #382)

The three families joined on 2026-11-29 under one design, [magic-roots.md](magic-roots.md). Each family's calls, with
the defaults applied, are in its notes:

- [ars.md](families/ars.md#design-calls-default-applied): infusion costs at one tenth of the fixed rate; six more
  glyphs cut; warp portals and the planarium cut; spell writing, warp copying and the Drygmy pay Ars' own Source again now pipes fill jars (#509);
  the infinite rituals moved to Act 7.
- [botania.md](families/botania.md#design-calls-each-with-the-default-applied): rune catalysts dropped on the
  apparatus; a terrasteel nugget is the Act 6 elven gate; the kept functional flowers and lenses; the Cirrus Amulet
  kept.
- [vitae.md](families/vitae.md#design-calls-default-applied): the Demon Realm reached through two stand-in rituals
  until Ars' brazier can open it; altar tiers 4 and 5 take certus and platinum, not dungeon drops; slates in the pool
  from Act 3; the kept sigil list.
- **Blood orbs cut (#767), default applied.** No orb fills a soul network any more: sigils pay from the body bar
  (#383), and a recipe that wanted an orb of tier N takes that altar tier's own piece, consumed: Sands of Vitae (tier 1:
  lava crystal, blank rune), a blank rune (tier 2: ritual stone, wood brick path), blood-stained glass (tier 3: master
  ritual stone, stone brick path), bloodstone brick (tier 4: worn stone brick path) and a platinum ingot (tier 5:
  obsidian brick path). The two Demon Realm rituals, which drew 80,000 and 150,000 LP from the network, cost nothing;
  the master ritual stone, Tenebrae stones and keys stay their gates. Alternative: pay those two rituals in Liquid
  Resonance from a jar (a Core hook), if a free entry feels cheap in play.

## materials

1. **Foundry overlap.**
   - Options:
     - (a) Tinkers smeltery and foundry plus the Create mixer as its Create tier.
     - (b) Create Metallurgy's foundry as the Create tier.
     - (c) Both.
   - Recommend (a): Metallurgy repeats both the melt-cast verb and the mixer's alloying, and brings a third steel and
     coke.
   - Default applied: Create Metallurgy cut wholesale.
2. **TFMG's scope.**
   - Options:
     - (a) Keep only concrete, coke, refractory, cast iron, lead, metal decor and smokestacks; cut oil, refining,
       engines, electricity and guns.
     - (b) Also keep the pumpjack and distillation tower as the Act 7 Create-tier oil line.
   - Recommend (a): Oritech owns oil at Act 7, Diesel owns engines, and Crafts & Additions owns electricity. (b) is the
     alternative if the Oritech fork drops oil.
   - Default applied: (a).
3. **Broken Bad and Mad Lab.**
   - Options:
     - (a) Cut every item and recipe, and drop both jars.
     - (b) Keep the reagents.
   - Recommend (a): ChemLib plus the Core flasks cover chemistry and effects.
   - Default applied: everything cut and every recipe removed.
   - The createbb jars: **4.1.0 survives** if either mod is kept, since Mad Lab is built for it. Remove 1.1.3 in either
     case.
4. **Chromatic Return.**
   - Options:
     - (a) Keep only refined radiance (Act 7) and shadow steel (Act 8), as Create's own items, made in the mixer.
     - (b) Cut entirely.
   - Recommend (a): they give Create's decor casings an act.
   - Default applied: (a).
5. **Aluminium act.**
   - Options:
     - (a) Act 9, from space ores.
     - (b) Act 5, from bauxite.
   - Recommend (a): the material table has no Earth bauxite, and the bauxite family is cut.
   - Default applied: Act 9.
6. **Cobalt ingot.**
   - Options:
     - (a) ChemLib's, by the one-element rule.
     - (b) Tinkers'.
   - Recommend (a). Tinkers recipes are unified by AU either way.
   - Default applied: ChemLib's ingot, with the ore and raw from Tinkers.
7. **Industrial iron.**
   - Options:
     - (a) Fold it into cast iron.
     - (b) Keep it separate.
   - Recommend (a): both are "iron, worked", and two would need two recipes.
   - Default applied: (a), by tag substitution.
8. **Elements only makeups hold (#371).** Rock, leaves, neon tubes, emerald, ruby and the radon lamps hold elements no
   ledger row isolated, so the Chemist's Chart drew them as undecided. Options: (a) give each an isolation act beside
   the elements its process already makes; (b) record each as a trace that never comes out. Recommend (a): the chart
   reads acts, and none needs an item of its own (each stays hidden, like hydrogen). Default applied in the materials
   ledger: magnesium Act 3 (salt electrolysis, with sodium and chlorine), neon Act 7 (air separation, with nitrogen),
   argon Act 8 (CelesTech's gases), chromium Act 8, radon Act 8 (uranium's decay), technetium Act 9 (the reactor
   rod), beryllium Act 9 (from emerald, beside aluminium). An element a new page brings in gets the same treatment.

## nature

1. **Redwood and Dynamic Trees.** Our redwoods grow 1x1 to 7x7 trunks from GregTech-style squares, and elders are
   hollow with rooms and loot. Dynamic Trees tops out at 3x3 trunks. Options: (a) young and mature redwoods become a
   Dynamic Trees species (1x1 and 3x3), great and elder stay ours as landmark trees, with Core's per-tree felling for
   them only; (b) all redwoods stay ours, felled by Exile Wilderness' own code (a second felling system); (c) all
   redwoods become Dynamic Trees (elders lose their size and rooms). Recommend (a). Default applied: nothing changed;
   redwood stays as Exile Wilderness has it, listed as a gap.
2. **Ore bees.** Cut outright now (default applied), or keep the species in the data and gate them at Act 7 as the
   design's "few Resonant bees" allow. Recommend cutting now and adding one Resonant line in the fork.
3. **The apiary's act gate.** Silver (Act 2, applied) as a stand-in for the Royal Comb. Recommend the Royal Comb once
   Frontier ships the Thrummother.
4. **The Lepidopterist's Book** (Bok's Banging Butterflies, #314). Rule 4 hides guide books, but this one is the bug
   collection log: it fills in as you catch and study species at the microscope. Options: (a) keep it as the log;
   (b) hide it and log species in the bestiary. Recommend (a), since it needs no new Ledger page. Default applied: kept.

## quark

1. **Quark's new stones without Quark's generation.** Options: (a) let Quark keep placing jasper, shale, permafrost and
   corundum as now; (b) switch it off and let world generation place them in the rings; (c) cut them. Recommend (b):
   world generation owns where stone goes and can put jasper in the arid ring and shale under cold villages. Default
   applied: (b), with hook rows; until world generation acts they are unobtainable in survival.
2. **Quark's crate as the Act 0 wooden crate.** Options: (a) cut it (Act 0 items in chests, the stockpile for blocks);
   (b) keep it with a small capacity (say 54 items) as the Act 0 crate and a later bigger one. Recommend (a) until the
   storage ladder's crate exists. Default applied: (a).
3. **Supplementaries' clock and wind vane** sit in its redstone section. Options: cut with the rest, or keep as decor.
   Default applied: keep as decor (they show time and wind; their redstone output is harmless until wiring).

## storage

1. **AE2 and MEGA cell tiers.** Options: keep every byte tier; or one cell per verb. Recommendation and default: one per
   verb. 1k item cell (networked items), 4k Resonium cell (also holds blocks), 1k fluid cell, MEGA bulk cell (one type,
   no limit, compression). 16k-256k and every MEGA sized cell merge; crafting CPUs grow by building more 1k blocks.
2. **Storage Drawers density tiers.** Options: keep seven multiplier tiers, cut all, or keep a few tied to Resonium
   products (Ian's #76 wording). Default: three (I Resonium salts at Act 3, II echo at Act 6, III certus at Act 7).
   Density earns its place because floor space is the cost of storing blocks.
3. **Backpack tiers and size.** Options: six vanilla tiers with Sophisticated's large slot counts; or four tiers on the
   design's inventory steps. Default: four (Act 1, 4, 7, 9) with 9/18/27/36 slots and 1/2/4/6 upgrade slots, so the
   player's 18 plus the backpack hits the design's 27/36/45/54. Stack upgrades cut as numbers only.
4. **One accessory pool.** Options: Curios' per-type slots from each mod (ring, necklace, spellbook...), or one generic
   pool of 3 growing to 6 plus the back slot. **Decided (Ian, 29 Nov 2026): the generic pool.** Every mod's accessory
   goes in the pool with no retagging (Exile Core's `exile_core:pool` validator), the per-kind slots are taken off the
   player by data (`tools/accessories/gen_slots.py`), packs and wings keep the back slot, Iron's spellbook keeps its
   own, and armour slots take armour only. See docs/accessories.md.
5. **ExtendedAE's bigger machines.** Options: cut them as stat tiers, or keep them as the Hardmode faster tier (the
   audit allows a second machine that runs the same recipe faster). Default: keep at Act 8, except the extended drive
   (density beats floor space) and the extended assembler (the Assembler Matrix is the one faster assembler).
6. **Portable stations in backpacks** (anvil, smithing, stonecutter, Chipped benches). Default: cut, so work happens at
   physical stations; only the crafting upgrade stays, sized by `CraftGrid` (#96).
7. **The backpack smelting upgrade after the furnace cut (#440).** Options: (a) cut the smelting and auto-smelting
   upgrades with the blasting ones; (b) keep them and accept that they smelt ore past the hearth; (c) a mixin so the
   upgrade fires pottery only (`KilnRecipes.firing`). Recommend (a) by rule 1: one smelter, the Blast Furnace hearth,
   and pottery fires in the kiln. Default applied: cut (storage ledger, recipes off, hidden in EMI). The smoking
   upgrades stay: they cook food as the smoker does.

7. **Nearby storage's reach grows by the storage you build, not by the player's act** (#219). Options: a per-player
   reach that rises with acts or skills; or a reach set by the storage block in the room. Default: the block. The base is
   the crafting stump's station reach (4); a Storage Drawers controller within that reach stretches both the inventory's
   nearby sheet and the stump's craft-from-nearby to 8 (`data/exile_core/exile/nearby_storage/ladder.json`, capped at
   16). AE2 doesn't join the box: it reaches through its own network and terminals.

## twilight

1. **Which act opens the portal, and with what.** Options: Act 3 (early side dimension); Act 4 after the Foundry Keeper;
   Act 5 beside the Overworld bosses. **Recommend and applied: Act 4.** Both gates are needed: the Keeper kill (advancement)
   and a Scorchsteel ingot in place of the diamond. TF's Naga and Lich are the Act 4 on-ramp, and its later bosses run beside Acts 5-7.
2. **Cross-locks with our bosses.** Options: TF's own chain only; plus the Warden for the Act 6 zones and the Wither for
   the Act 7 zones. **Applied: the cross-locks**, so that TF's late zones cannot outrun the main ladder.
   The cost: a group that loves TF waits on the Warden before it can go on in TF.
3. **The magic tree cores.** Options: keep them; off; off until Act 7 through a Core hook. **Applied: all four off.** Recommend
   leaving them off. If one comes back, the time core at Act 7 is the least harmful.
4. **The traveller's gear.** Options: keep it as an Act 5 accessory line; fold it into the magic accessories, draughts and perks.
   **Applied: kept as a hook**, with the XP-bottle repair removed. Recommend folding it in, since its verbs (double jump, glide,
   water walk, night vision) already belong to other pack systems.
5. **The charms of life against the totem of undying.** **Applied: the charms are cut** in favour of the totem. If the vanilla family cuts the
   totem, the charm of life is the better-themed one to keep.
6. **Hollow hill ore stalactites.** Options: remove them all, under a strict one ore table; keep them as finite structure treasure.
   **Applied: kept, without diamond and emerald.** They are TF's signature and finite.

Unverified: whether the questing ram places its reward-block table as blocks (if it does, the coin entries do nothing);
what the pocket watch and mystic crown do; and whether Every Compat's TF module covers every mod listed above. None of the files
have been loaded in a game yet.

## vanilla

1. **When trial chambers open.**
   - Options: Acts 1-2 (they're shallow and found early); Act 3 (breezes and wind charges as that act's verb); Act 5.
   - Recommended and applied: Act 3, ominous vaults Act 5.
2. **Respawn anchor.**
   - Options: keep at Act 5 as a Nether respawn point; or cut it, so only beds and cryopods set your respawn.
   - Applied: keep. Frontier already honours anchors, and Power Loader and Oritech recipes use it.
3. **Rails and minecarts.**
   - Options: keep at Act 1 as the track Create's cart contraptions run on; or cut them for one vehicle family (Exile
     carts, then Create trains at Act 5).
   - **Decided (Ian, 29 Nov 2026): keep.** A cut was made and undone the same day ("We like minecarts").
4. **Ender chest.**
   - Options: Act 8 with a shulker shell; or cut it, since dimensional storage is Act 9.
   - Applied: Act 8.
5. **Beacon.**
   - Options: keep its speed and haste buffs at Act 7; or cut them as stat buffs that break "verbs, not numbers".
   - Applied: keep. A built pyramid is an in-world verb. Revisit if the buffs read as stat padding.
6. **Vanilla cobblestone generator** (flowing lava meeting water).
   - Options: allowed; or blocked, so Create's is the one.
   - Applied: allowed. The lava source itself is finite.
7. **Stronghold loot act.**
   - Options: Act 4, when eyes of ender open; or Act 7, when the End path opens.
   - Applied: Act 4, since strongholds are found by accident early.

## vehicles

1. **Jetpack and glider against Tinkers wings.** Options: keep both with their own verbs; cut both (wings only);
   keep only the glider. Recommend and applied: keep both. The glider rides updrafts and can't climb (it is the
   Tailoring 70 perk "Glider"); the jetpack is a builder's hover pack capped at 8 blocks above ground (Act 4, steel);
   wings are true flight. The netherite jetpack is cut.
2. **Balloons before airships.** Options: hot-air balloons at Act 4 and levitite airships at Act 8; or all lift at
   Act 8 as the design's vehicle table says (and cut envelopes and the burner, since two lift systems at one act is
   one job done twice). Recommend and applied: balloons at Act 4 (fuelled, slow, polluting), levitite at Act 8
   (fuel-free, holds altitude); the steam vent is cut.
3. **Railways Untold.** It lays track from spawn (the Foundry's Wake Hall, inside the 512-block exclusion) across the
   act rings, clears 3 by 6 blocks along it and gives a free train at Act 0. Options: drop the mod; re-enable it as
   the old order's derelict lines (no train, starting outside the exclusion, stations at Commons villages, so the
   coach stops' rail links run on it, after a Lens tour); keep it off. Recommend: the derelict-lines version once
   world generation agrees. Applied: generation off.
4. **Track Map** serves a web map of the rail network on port 3876, outside the game, where maps are the Ledger's
   job. Options: drop the mod; keep it as a server-side dispatcher page. Recommend: drop. Applied: disabled.
5. **Artillery from Act 3, not Act 1.** Cast iron is an Act 1 metal, but every cannon now needs a bronze mount or
   carriage, so artillery opens with base defense and pollution raids at Act 3. Option: Act 1 log and cast-iron
   cannons for early defense. Applied: Act 3.
6. **Horseman's horn is the Herder's whistle (#337, 2026-11-29).** Options: leave the Copper Horn ungated; gate its
   recipe; gate binding a horse to it. Applied: binding needs Herder: Training (Farming 70), through Exile Core's
   generic `exile/perk_uses` table (an item use that needs a perk, refused with a puff of smoke); the recipe ships as
   it is, so anyone can carry and toot a horn but only a trained herder's horse answers.

## depths

1. **The Heart of the Deep is the Echo Heart.** Deeper and Darker adds the Heart of the Deep to the Warden's drops, and it
   lights the Otherside portal. Options: (a) it *is* rung 6's core, renamed in the style pass; (b) a separate Echo Heart
   core beside it. Recommend and applied: (a), so one item is both the core and the key.
2. **Captain Cornelia is an Act 5 Overworld boss, not a rung.** Act 5's rung is "the Overworld bosses", so she sits
   beside Frostmaw and the Dead King and is not on the Recurrence ladder. Option: give the oceans a rung of their own.
   Applied: not a rung.
3. **Aquamirae's names (licence).** The Obscuria Modding License forbids presenting the mod under another name. The
   pack's rename rule therefore applies to in-game item and mob names in our resource pack only, and the mod list and
   credits keep "Aquamirae". Applied: no rename yet; the style pass does it this way.

## food and camp: Rustic Delight, Healing Campfire, Crops Love Rain, Scholar (#605)

Added at Ian's request on 2026-11-29 and fitted under the wire-in pass (AGENTS.md, "Boot tests paused"). Defaults
applied by config; the boot check is deferred to #632.

1. **Rustic Delight keeps its bell peppers, pancakes and cheesecakes, and turns off its coffee, cotton and calamari**
   (rule 1). Create Cafe owns coffee, and HerbalBrews brews it too. Cotton only made string, paper and canvas, and
   each of those already has its own way. Squid already drop calamari through Alex's Mobs Continued Delight.
   Villager and wandering trader trades are off (rule 8), and so are its potions (no brewing stand).
   `pack/config/rusticdelight-common.toml`. Option: bring cotton back if a later system needs a farmed fibre with a
   verb of its own. The food ledger rows (calories, station, act) are still owed (#605).
2. **Healing Campfire is the camp's rest verb:** regeneration I within 6 blocks of a *lit* campfire (shipped: 16).
   It heals passive mobs as well. Exile Core's campfires burn their fuel down and go out in rain, so the fuel is
   what the healing costs. Soul campfires work the same way. `pack/config/serilum/healingcampfire.json`.
3. **Crops Love Rain is kept as shipped:** crops under open rain get extra growth ticks. It is the "wet" side of the
   planned per-crop rainfall bands (#21). Revisit when those bands land, so that rain growth and irrigation (#475)
   don't stack past the band.
4. **Scholar is kept as shipped.** It adds no items or recipes, only the book screens, book dyeing, and mobs that now
   and then carry or drop a book. Its verb is writing and reading books. The guide books are untouched (the Ledger
   replaces those).

## mods added 2026-11-29 (WATUT, Macaw's, Cull Leaves, Crafting Tweaks, Double Doors, Immersive Melodies, Ocean's Delight, Explorify, MVS)

Ian asked for each of these by name; the calls below settle how they fit the rules. Defaults are applied.

1. **Connected textures are Athena's, not Continuity's.** Continuity has no native NeoForge build (its NeoForge jar is
   the Fabric mod wrapped for Sinytra Connector). Ian chose Athena, already in for Oritech and Chipped: our blocks get
   `athena:ctm` blockstates, and OptiFine-format resource packs won't connect.
2. **One leaf culler: Cull Leaves.** More Culling stays for item frames, paintings, signs, rain and beacon beams, with
   its leaves mode at `DEFAULT` (vanilla), so the two never cull the same faces (rule 1).
3. **One way to open double doors: Double Doors.** Quark's "Double Door Opening" tweak is off (`quark-common.toml`,
   quark ledger row).
4. **Immersive Melodies plays the Bard's songs; Tinkers still builds the instruments.** Rule 6 and combat-classes.md
   ("every instrument is a Tinkers build") hold. Its trumpet and lute are `hook` rows that stand in for the Exile
   Tinkers Brass horn and Lute (#542); the other nine instruments are gated voices of the same two verbs (calls,
   held songs). Nothing is Act 0: Ian cut the Hide drum so Performance starts at Act 1. Metals by role: brass for
   calls (brass is the instrument metal), steel strings for held songs. **Ian's call, open:** what the nine extra
   voices become once the horn and lute exist (#576).
5. **Ocean's Delight is the sea's kitchen.** Kept, verb: cooking the catch. Act 1 at the kitchen like Farmer's
   Delight; fugu needs Cooking 15 (a poisonous fish prepared); guardian dishes are Act 5 (guardians live only at ocean
   monuments) and the Elder Guardian's are its Act 5 trophy feast (Warm Belly). Nutrition in
   `exile/foods/oceansdelight.json`.
6. **Kept with one verb each:** WATUT (see what other players are doing), Crafting Tweaks (rearrange a crafting grid;
   bought cells must stay locked, #571), Explorify and Moog's Voyager Structures (places to find; spacing and overlap
   with the other structure mods is #569). The ten Macaw's mods are settled in the decor ledger (#570).

## townsfolk family life (#674)

Ian, 2026-11-29: MCA Reborn as the baseline. "Marriage, pregnancy, family trees - that's ok. plus all the stuff you're talking about as recommendations." MCA (GPL-3.0) is a design reference only; nothing is copied. Gifts, likes, traits, memories and couples already existed in Exile Legends `folk/`, so this adds only what was missing.

1. **The proposal token.** Options: (a) a new Betrothal Ring item; (b) flowers or another liked gift. Recommend (a): the ring is the one skeuomorphic verb for "ask", and nothing else in the pack is a ring. Ian, 2026-11-29: "rings should be part of gemcutting and jewelry making". Applied: any ring in `#exile_legends:proposal_rings` proposes. The jewel ring from #684 (band and set gem on the assembly bench) is already listed in the tag as optional. Until it exists, `exile_legends:betrothal_ring` (gold ingot and amethyst shard) stands in, and it goes when #684 lands.
2. **Pregnancy, kept PG.** Ian, 2026-11-29: "keep this PG rated (no body mechanics!)". Applied: the household is expecting for 3 days, then the child is born in the townsperson parent's home.
3. **Player children.** Options: (a) only when the player chooses "Shall we have a child?"; (b) on their own, like townsfolk couples. Recommend (a): players keep control. Default applied: (a). Townsfolk couples conceive on their own when the town could grow, at most 3 children per household.
4. **Growing up.** Default applied: 8 settlement days. A child doesn't work or stand guard, is drawn at half size, and shares a parent's room. Once grown, they take a free bedroom first or move out.
5. **Player-to-player marriage and children who follow orders.** Not built. Follow-up issue.
## XP costs paid in Resonance (#142, Exile Tinkers `bridge/ResonanceCosts`)

1. **The body's bar pays, not a tank.** A paid screen (`#exile_tinkers:resonance_paid`: the enchanting table, anvil,
   Apotheosis reforging and augmenting, Apothic Enchanting's table) lends the levels the player's Resonance pool
   (Core's `ResonancePool`, Iron's mana bar) buys while it is open, takes each charge from that pool and zeroes the bar
   on close. Options: the body's bar; or a nearby Liquid Resonance tank. Default applied: the bar, the one spender API
   Core already has; Liquid Resonance reaches enchanting through Create: Enchantment Industry's machines (R10).
2. **1 R per level** (`XpPrice.R_PER_LEVEL`, a tuning number): the levels a screen names are its price. Raw-point
   charges (Apothic Enchanting, Apotheosis) are priced as the levels they make from zero, rounded up, so holding more
   Resonance never makes a screen cheaper. A level-30 offer needs 30 R held; its three-level charge at Apothic's table
   costs 15 R. Option: a higher rate, which would make Focus capacity a second gate on top of Eterna.

## Exile Core HUD faces (#306)

1. **Dial glass is Create's Engineer's Goggles** (Ian, 2026-11-29): `hud_face/gauge` keeps `create:goggles`, the
   pack's mechanical instrument.
2. **The amber lamp face stays empty until an electric-era instrument exists.** Default applied: `hud_face/lamp` has
   no entries, so the face is dev-only (`-Dexile.hud.face=lamp`). Options were another mod's electric tool or our own
   lamp screen; no instrument in the pack today reads electricity the way the goggles read Create, and adding one only
   to light a face would be content for a number. When an electric-era instrument lands (an Oritech or CelesTech
   reader, or our own lamp screen with the Curios instrument slot, #281), add that one item to the tag.

## redstone on electricity (#405)

1. **A closed switch draws nothing.** Options: (a) a switch passes on power and draws none; (b) it draws a trickle of
   FE while closed. Default applied: (a). A trickle is a number with no new verb, and drawing it would need every
   closed switch to tick against its source. The cost of a circuit is its source: a cell that decays, or a generator.
2. **Cell sickness and lead lining.** The Block of Redstone's Hunger and Weakness I within 2 blocks applies to everyone
   for now. Default: when the late-tech hazard system lands (late-tech hook 4), cell sickness is one of its sources
   and Tinkers lead lining blocks it like any other radiation; until then there is no lining to check.
3. **Vanilla structure traps stay dead.** Jungle temple and other structure tripwires are switches in
   `#exile_core:needs_power`, so with no cell beside them they fire nothing, and their dispensers and pistons sit
   idle. Options: (a) leave them dead; (b) a structure processor that sets a decayed cell beside each trap. Default
   applied: (a). Those traps were a small hazard, an old ruin reads right with its traps run down, and (b) would be a
   worldgen hook for little play. Revisit if a playtest misses them.

## other mods' merchants (#640)

1. **An emerald on another mod's merchant is a silver coin.** Exile Core's `shop/MerchantCoins` rewrites every
   merchant's emerald prices and payouts into coins before you trade (`exile/merchant_coins/vanilla.json`: emerald
   100 copper, emerald block 900). Default applied: a silver coin per emerald, since vanilla prices a cheap good at one
   to a few emeralds and a silver coin is the town's price for a day's small goods. Tune the rate in that file.
2. **One hook for every merchant mod.** It applies to any `Merchant` entity not in `#exile_core:keeps_own_trades`
   (empty: townsfolk price in coins, so the rewrite never touches them). Ribbits (#591) and Stoneborn (#617) need only
   a rate for their own currency item. An emerald offer whose goods are a cut item (`c:hidden_from_recipe_viewers`) is
   dropped. Legendary Monsters' Stratling's emerald-block trades go that way once its gear is cut; its diamond and
   book trades are not money and stay its ledger row's business.

## Enhanced Celestials (#613)

1. **A blood moon is more spawns, not an invasion.** Options: (a) the blood moon stays Enhanced Celestials' own night
   (monster spawns x2.25, no sleeping); (b) it becomes an invasion night for the Command Post (#422). Default applied:
   (a). Invasions are Frontier's and the Command Post's one system, raised by pollution and the town; a second
   trigger on a moon would make two systems decide when a town is attacked (rule 1). The blood moon stays a dangerous
   night to be indoors, which the sleep block already says.

## command post (#423)

Calls 3 to 5 of #423 (calls 1 and 2, more invasions and who moves in, are #554's), settled by default; the full text
is in `docs/invasions-and-command.md` § "Settled by default".

1. **Act 1, the present recipe** (planks, a map, paper). Options: Act 1; or Act 2 with the second-act tools. Applied:
   Act 1, so a town can be commanded from its first raid.
2. **12 blocks up, 160 blocks of sight** (config). Options: lower (6, a rooftop) or higher (20, a real tower).
   Applied: 12; a play-test may move it.
3. **Art by the block-art rule:** an original map-table-on-a-frame design, no recolour. Applied: placeholder kept until
   the art lane draws it.
4. **Building view later:** the post's roster grows a stockpiles-and-rooms tab once #27 reads them from the world.
   Applied: not built now.

## world generation: the rings (#106)

1. **Act per ring, confirmed against the ledger.** Wake 0, Settling 1 to 2, Frontier 3 to 4, Hardlands 5 to 6,
   Outlands 7 to 9 (`rings/overworld.json`, docs/worldgen.md "The world in rings"). Checked against the gate column
   of the content each ring's `guaranteed` biomes hold: the Lantern (dark forest, Settling) is Act 1, Foliaath and its
   seed (jungle, Frontier) Act 3, Frostmaw, the Bluff and the Monastery (snow, Hardlands) Act 5. None of these sits in
   a ring later than its act. Default applied; no change to the data.
2. **The Reaches take no quadrant.** Settled with the bosses call 1: the four Reaches are Act 10 pillar dimensions,
   reached from their gates, so the Outlands are one ring with no quadrant split, and nothing in `rings/overworld.json`
   reads a bearing. Where the Reach gates stand is the Reaches' own placement, not the ring layout's. Default applied.
3. **Tuning moves to #638.** `cell_size` (320), `warp` (96), the lists and the radii are tuned there and in the
   post-wave look (#632); the optional in-game ring map stays a want, not a gate (`tools/ring_map.py` draws it).
4. **The Wake guarantees only what gates (#638).** On seed 2027 no Wake cell had ground for Sedgemere, Chalk Downs or
   flower forest, so each was forced onto a misfit cell. None gates content: flint also comes from gravel, cordage
   from plant fibre, a torch outlights a rushlight, chalk is decor, and bees nest in plains and meadows and live in
   the wayside apiary. They leave the Wake's `guaranteed` list and appear where the climate map puts them (they stay
   in its `land` list). Birch forest (birch wood) and Hazel Coppice (withies) stay guaranteed. Default applied.

## leads

1. **Closing a lead gates no verb** (#261). Closing a lead sets learned flags (`ExileLeads.knows(player, flag)`), and
   nothing reads them to allow or refuse a verb: no pit kiln waits on the Clay lead, no station hides recipes until its
   lead closes. Why: a player who learned by doing it another way would be blocked, and running ahead already ticks
   the steps, so the gate would rarely bite. The flags stay data for town folk dialogue and Notes. Default applied;
   Ian to confirm.

## Abiotic Factor ideas (#59)

Ian's verdicts of 2026-11-28, each tracked to where it landed or the issue that owns it:

- [x] **Starting backgrounds** with good and bad traits: landed as Exile Core data (`data/exile_core/exile/backgrounds/`)
  and talent nodes (#57).
- [ ] **Bench attachments** that unlock recipe families on a station: #20 (crafting overhaul).
- [ ] **Hazards**: radiation from fission, heat and cold from the one climate system, toxins from Hg/As pollution, with
  Tinkers armour modifiers as protection: #80 (body and sickness).
- [ ] **Sleep and fatigue**, folded into the home multiplier: no owner yet; issue to file.
- [ ] **Hygiene** (soap, sickness, service refusal): no owner yet; issue to file.
- [~] **Research by study and teardown**, one Ledger tech tree: research is #22; teardown's salvage landed (#37 broken
  items, #413 grindstone salvage).
- [ ] **Portal expeditions as themed maps** on the map device: no owner yet; issue to file (the atlas, #520, is the
  survey map, not this).
- [ ] **Base defence as pollution-drawn raids** with repairable breaches: #555 (invasion framework) and #556 (defence
  pieces).
- Dropped: continence. Folded: terminals and logs become phonograph logs in lore books (#45) at artificer ruins (#43).

## weave pass (#627)

The weave pass (c2eac840, every mod in the manifest woven into the ledger) made these calls. Each default is applied
in its family's ledger; the detail is in `families/<family>.md` under "Design calls". Ian to confirm all of them; his
playtest is the confirmation.

1. **Food and brewing.** Vinery's wine effects stay as ageing's payoff, minus Mojang Noir's experience effect (rule 8).
   Vinery's dark cherry cellar furniture stays, on vanilla cherry planks. Lilac stands in for lavender in Create Cafe's
   lavender tea.
2. **Fauna.** The feeding trough stays, with a breeding-cap hook. Species' limpets carry coal and amethyst only. Tamed
   wolves still turn into bewereagers at full moon. The Wicked Mask stays as a disguise. Spectralibur stays as the
   chamber's prize until its Tinkers modifier exists.
3. **Nature.** The pig iron crop is hidden (pig iron is merged into cast iron). Moth silk and spider silk share a
   `c:silk` tag instead of merging. The blue moon keeps its Luck and loses its XP and enchanting discounts.
4. **Depths (Alex's Caves).** Subterranodon flight stays at Act 2. AC's limestone stays as the Primordial palette. The
   submarine stays as the chasm's own vehicle. The nuclear furnace sits at Act 8. The Candy Cavity sits at Act 5.
5. **Structures.** Dungeons and Taverns' birch, jungle and swamp villages are cut with Trek's, under "villages off".
   Only emeralds and XP bottles become coins in structure loot; no new coin pools. Mob equipment in D&T's shrines,
   citadel and keep is emptied (rule 6). Trek's snowy pieces stay at Act 0, pending the Lens survey.
6. **Vehicles.** The AstikorCarts reaper is cut: Create's harvester and RightClickHarvest do the job (rule 1). Carts
   come in vanilla woods only.
7. **Pastimes.** Immersive Melodies' other nine instruments are pastimes with no Bard effect; the trumpet and lute are
   the Bard's instruments for now (#576). Exposure's interplanar projector sits at Act 4.

## SevTech wave (#473)

Defaults applied, Ian to confirm; the row-by-row table is in `docs/inspiration/2026-11-29-sevtech.md` § Verdicts.

1. **Take:** the know-how fog, changed so EMI always shows your act and the next (visibility only, never a verb gate);
   the act title card on the kill cam's letterbox (#441); surface ore samples from the ore table; spawners that run dry
   (rule 5).
2. **Fold or drop:** unfamiliar things fold into research by study and teardown (#22); the group sharing an act folds
   into #262.
3. **Mods:** Create Horse Power and AstikorCarts Redux are in (#338, #335). Ceramics is on trial for its clay bucket
   and fired blocks, its armour cut. Cooking for Blockheads is out (rules 1 and 4).


## microbiomes (#503)

Ian's call: build all twelve, each lean. Defaults applied:

1. **One feature, twelve data files.** Every microbiome is `exile_wilderness:landform` (six shapes: cone, bowl, shaft,
   boulders, log, vents) configured in data by `mods/exile-wilderness/tools/gen_microbiomes.py`, placed by a biome tag
   `exile_wilderness:has_microbiome/<name>` and held to its ring by the new `exile_wilderness:ring` placement filter.
   A new landform is a table row, not Java. The deadfall has a redwood-grove variant (thirteen placed features).
2. **One new block only:** the fumarole vent. It scalds whoever stands on it without sneaking and breaks into 1 to 3
   sulphur, so the fumarole field is a sulphur source beside roasting. Everything else is vanilla or ours already
   (rush on the kettle pond's shore, redwood log in the grove's deadfall).
3. **What each gives today, through what exists:** the cinder cone's throat is magma, already an alchemy heat source;
   the salt lick's pale floor is calcite, which already grinds to rock salt; the dry basin keeps water two blocks under
   its low point (dig there); the sinkhole is open to the caves; the warm spring melts the snow round it and runs after
   vanilla's freeze pass, so its pool stays open. Grazers at the salt lick, specimens in the tor, the crater lake's fish,
   the warm spring read warm by Core's climate and names from the named geography wait on their systems (follow-ups).
4. **Rarity:** one in 30 (redwood deadfall) to one in 200 (crater lake) chunks; rings: cinder cone and warm spring from
   the Settling, crater lake and sinkhole from the Frontier, fumarole field from the Hardlands, the rest everywhere.

## rubber trees (#7)

Defaults applied: the rubber tree is a jungle log under vanilla jungle leaves (no new leaves, no wood set: the log is
in `#minecraft:jungle_logs`, so it saws to jungle planks); tapped with a bowl (Act 0, no tap block); no sapling, so
rubber is wild-only and finite early, as rule 5 asks. The latex-to-rubber recipe stays the materials hook (#54).

## Immersive Engineering (#329)

Ian approved IE on 2026-11-29 for Acts 4 to 6: its coke oven, blast furnace, excavator and core samples, and wire
coils. Every other IE job already has an owner in the pack, so the audit below keeps those four and the tools that
build them, and cuts the rest by data once the jar is in (`immersiveengineering` 12.4.2-194, Modrinth, NeoForge
1.21.1). Defaults applied in the ledger when the family lands; the calls marked **Ian** are his.

| IE job | Owner today | Call |
| --- | --- | --- |
| Coke oven (coal to coke, creosote) | TFMG's coke oven and the kiln, Act 1 | **Ian** (call 1) |
| Blast furnace, improved blast furnace (iron and coke to steel) | Alloyed's steel in a superheated mixer, Act 4 | **Ian** (call 2) |
| Excavator, bucket wheel, core sample drill, mineral veins | Create: Ore Excavation (Hardmode), Oritech deep drill (Act 8) | Keep at Act 6, veins finite (rule 5); call 3 |
| Wire coils, connectors, relays, transformers, capacitors | CA connectors and overhead wire between buildings, Act 3 (create-power call 2) | **Ian** (call 4). Energy wires stay inside buildings either way |
| Engineer's hammer, wire cutters, voltmeter | none (forming and wire tools) | Keep: they build and read the kept multiblocks and wires (not gear, rule 6) |
| Treated wood, creosote | none | Keep: the posts and poles wires hang on (one verb: weatherproof wood) |
| Kinetic dynamo, thermoelectric, windmill, watermill, diesel generator | CA alternator, Create's sails and wheels, Diesel's engines | Cut (rule 1) |
| Crusher, arc furnace, alloy kiln | Create crushing to Act 6, Oritech from Act 7, Create mixer and Tinkers alloys | Cut (rule 1; design call 10, every tier starts from raw ore) |
| Metal press, assembler, auto workbench, bottling machine, mixer, sawmill | Create press, mechanical crafter, spout, mixer, saw | Cut (rule 1) |
| Squeezer, fermenter, refinery | Diesel Generators' oils and ethanol, Biomass | Cut (rule 1) |
| Silo, tank, fluid pipes and pump, conveyors, chutes, sorter, router | Create vaults, tanks, pipes, belts, funnels | Cut (rule 1) |
| Garden cloche | none before Act 7 (a farm in a box) | Cut (rule 5) |
| Revolver, railgun, chemical thrower, drill, buzzsaw, skyhook, tools, steel and faraday armor, turrets | Tinkers, the guns family, Big Cannons | Cut (rule 6); the gear family may take the faraday idea as a Tinkers modifier |
| Aluminum, lead, silver, nickel, uranium, constantan, electrum, steel; bauxite and other ores | One item per element (Almost Unified); ores from `exile-ores` | Merge; IE ore placement off (#7). Constantan has no role once the thermoelectric generator is cut: cut |
| Hemp, hemp fabric, rope | Farmer's Delight rope and canvas | Cut (rule 1) |
| Concrete, sheet metal, scaffolding, posts | Create, Chipped, TFMG concrete | Looks of their jobs in Chipped groups (the looks rule) |
| Engineer's manual | the Ledger | Hidden (rule 4) |

1. **Coke: IE's coke oven or TFMG's.** Both turn coal into coke and creosote (rule 1: one). (a) IE's coke oven
   replaces TFMG's at Act 1, so IE enters at Act 1 with the hammer; (b) TFMG's stays at Act 1 and IE's is cut; (c) IE's
   at Act 4 as the larger, faster oven over the same recipe (allowed by rule 1), TFMG's stays at Act 1.
   **Recommend (c)**: it keeps Ian's list and the Act 4 entry. Default applied: (c).
2. **Steel: IE's blast furnace or Alloyed's mixer.** Steel is Act 4 and has one recipe today (iron and coke in a
   superheated mixer). (a) IE's blast furnace is the one steel recipe at Act 4 and Alloyed's mixing recipe is cut; (b)
   Alloyed's stays and IE's blast furnace is cut; (c) both, as two machines over the same inputs. **Recommend (a)**:
   a brick multiblock you build is the skeuomorphic route (rule 4), and Alloyed's steel item stays the one steel
   (`#c:ingots/steel`). Default applied: (a), the mixer recipe off when the IE family lands.
3. **Three vein systems.** IE's excavator (Act 6, after this call), Create: Ore Excavation (Hardmode) and Oritech's
   deep drill (Act 8) all mine ore that is not placed in the world (design call 6 above). **Recommend:** IE's core
   samples and excavator are the one vein system, with finite veins (`immersiveengineering-server.toml`, mineral vein
   depletion on), and Ore Excavation is cut; the deep drill stays as Act 8's endless nodes. Default applied: as
   recommended, Ian to confirm.
4. **Wire between buildings.** CA's connectors and overhead wire do it from Act 3; IE's coils do the same job (rule 1).
   (a) IE's coils are the one overhead wire from Act 3, made from the rolling mill's copper wire, and CA's connectors
   and overhead wire are cut (IE's first piece then opens at Act 3); (b) CA's stays and IE's coils, connectors and
   transformers are cut; (c) CA's at Act 3 and IE's from Act 4 for higher ratings (two systems for one job).
   **Recommend (a)**: Ian named the coils, and it leaves one overhead wire system across the acts. Default applied:
   (a) when the IE family lands.

## table effects and flask verbs (#97)

Defaults applied 2026-11-29 (rule 2, verbs not numbers):

1. **Fury** is "your swings don't tire you": no stamina spent on melee while it lasts (`Stamina.freeSwings`). Nothing
   in the pack interrupts an attack, so "attacks can't be interrupted" had nothing to act on; the +10% damage row is gone.
2. **Taut line** is "a bite never gets away": the hook's bite holds until you reel. Vanilla's line never snaps and the
   pack has no fishing mod that breaks lines.
3. **Keen nose** shows forage (block tag `exile_core:scents`: mushrooms, wild crops, ripe berries) within ten blocks
   as scent motes only the diner sees, the six nearest every two seconds.
4. **Steady hands** was already wired (Exile Tinkers' assembly reads it: no wobble on a late strike).
5. **Sure foot** (and the Sure-Footed feat, same verb) waits: ice friction runs on the client, which doesn't know the
   diner's table effects or feats yet.
