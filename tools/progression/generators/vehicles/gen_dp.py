import json, os, copy
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ci import load, flat
R={}
for j in ['bellsandwhistles','create-aeronautics-bundled','createbigcannons','create_jetpack','createornithopter','pantographs','Create-Guardian','railways-']:
    for s_ in flat(load(j)): R.update(s_.get('recipes',{}))
DP='/home/user/friendsgiving-mc-27/datapacks/exile-progression/data'
written=[]
def path(rid, kind='recipe'):
    ns,p=rid.split(':',1)
    return f"{DP}/{ns}/{kind}/{p}.json"
def write(p,obj):
    os.makedirs(os.path.dirname(p),exist_ok=True)
    with open(p,'w') as f: json.dump(obj,f,indent=2); f.write('\n')
    written.append(p)
def remove(rid):
    assert rid in R, rid
    write(path(rid), {"neoforge:conditions":[{"type":"neoforge:false"}]})
def replace(rid, fn):
    assert rid in R, rid
    r=copy.deepcopy(R[rid]); fn(r); write(path(rid), r)
def key(k, ing):
    def f(r): 
        assert k in r['key'], (r, k)
        r['key'][k]=ing
    return f
def swaptag(old,new):
    def f(r):
        s=json.dumps(r); assert f'"{old}"' in s, (old, r); r.clear(); r.update(json.loads(s.replace(f'"{old}"', f'"{new}"')))
    return f

# --- removals (one way per job) ---
for rid in [
 'aeronautics:mechanical_crafting/mounted_potato_cannon',   # CBC autocannon is the mounted gun
 'aeronautics:aviators_goggles',                            # head armor: gear rule
 'aeronautics:steam_vent',                                  # one envelope heater: the hot-air burner
 'createornithopterglider:elytra',                          # makes vanilla elytra: gear rule
 'createornithopterglider:crushing/elytra_crushing',
 'createornithopterglider:elytra_piece',                    # wing mesh takes leather instead
 'createornithopterglider:rope',                            # one rope (#c:ropes)
 'create_jetpack:netherite_jetpack', 'create_jetpack:netherite_jetpack_upgrade',
 'create_jetpack:netherite_jetpack_upgrade_from_netherite', # stat tier only
 'railways:benchcart',                                      # no portable crafting grid
 'pantographsandwires:book_and_pencil',                     # second writable-book recipe
 'pantographsandwires:blasting/coal_coke', 'pantographsandwires:coal_coke', 'pantographsandwires:coal_coke_block',
 'pantographsandwires:milling/crushed_coal_coke',           # one coke (materials)
 'pantographsandwires:deploying/copper_wire',               # one copper wire (materials)
 'pantographsandwires:cutting/iron_rod',                    # one iron rod (materials)
 'creategbd:beam_reactor_helmet',                           # helmet: gear rule
 'createbigcannons:mixing/alloy_steel',                     # steel is Fe+C at Act 4, Blazing (materials)
 'createbigcannons:mixing/alloy_bronze_tin', 'createbigcannons:mixing/alloy_bronze_brass',
 'createbigcannons:mixing/alloy_bronze_tinless',            # one bronze recipe, Cu3Sn (materials)
 'createbigcannons:mixing/alloy_nethersteel_cast_iron',     # one nethersteel recipe
 'createbigcannons:compacting/iron_to_cast_iron_ingot',
 'createbigcannons:compacting/iron_to_cast_iron_block',     # cast iron from the smeltery (materials)
 'createbigcannons:cutting/spring_wire_iron',               # recoil springs need steel: autocannons at Act 4
 # wave 3 folds: one-recipe steps with no verb of their own
 'createbigcannons:empty_powder_charge',                    # folded into powder_charge
 'createbigcannons:hardened_nitro',                         # smelting step folded: millstone takes congealed nitro
 'createbigcannons:pair_of_cannon_wheels',                  # folded into cannon_carriage
]: remove(rid)

ABSENT=['biomesoplenty','byg','tfc','blue_skies','natures_spirit','hexcasting','create_dd']
for rid in sorted(R):
    if rid.startswith('railways:') and '/track_' in rid and any(f'_{m}_' in rid for m in ABSENT):
        remove(rid)  # tracks for wood mods not in the pack (wave 2 holes)

# --- rewrites to pack materials at their act ---
replace('simulated:physics_assembler', lambda r: (r.__setitem__('pattern',[" B "," N ","ARA"]), r['key'].__setitem__('B',{"tag":"c:plates/bronze"})))
replace('offroad:tire', key('K',{"tag":"c:ingots/rubber"}))
replace('offroad:small_tire', lambda r: r.__setitem__('ingredients',[{"item":"create:shaft"},{"tag":"c:ingots/rubber"}]))
replace('offroad:monstrous_tire', key('K',{"tag":"c:ingots/rubber"}))
replace('offroad:borehead_bearing', key('S',{"tag":"c:plates/steel"}))
replace('offroad:rockcutting_wheel', key('S',{"tag":"c:plates/steel"}))
replace('aeronautics:adjustable_burner', key('S',{"tag":"c:plates/steel"}))
def jet(r):
    # create-core cut the copper backtank (gear rule): the jetpack holds its own air, so a fluid tank is its tank
    r['type']='create:mechanical_crafting'
    r['key']['E']={"item":"create:propeller"}; r['key']['P']={"tag":"c:plates/steel"}; r['key']['X']={"item":"create:fluid_tank"}
replace('create_jetpack:jetpack', jet)
replace('createornithopterglider:wing_mesh', key('P',{"tag":"c:leathers"}))
for rid in ['createbigcannons:cannon_mount','createbigcannons:fixed_cannon_mount']:
    replace(rid, swaptag('c:plates/iron','c:plates/bronze'))
for rid in ['createbigcannons:he_shell','createbigcannons:ap_shell','createbigcannons:ap_shot','createbigcannons:shrapnel_shell','createbigcannons:fluid_shell']:
    replace(rid, swaptag('c:ingots/iron','c:ingots/steel'))
for m in ['steel','nethersteel']:
    for f in ['ingot','block','nugget']:
        replace(f'createbigcannons:melting/melt_{m}_{f}', lambda r: r.__setitem__('heat_requirement','superheated'))
replace('pantographsandwires:mechanical_crafting/pantograph', key('I',{"tag":"c:ingots/nickel"}))
replace('pantographsandwires:mechanical_crafting/tensioning_device', key('S',{"tag":"c:ingots/nickel"}))
# wave 3 folds
replace('createbigcannons:powder_charge', lambda r: r.__setitem__('ingredients',[{"item":"createbigcannons:packed_gunpowder"},{"item":"minecraft:string"},{"item":"minecraft:string"},{"tag":"minecraft:wool"}]))
replace('createbigcannons:milling/nitropowder', lambda r: r.__setitem__('ingredients',[{"item":"createbigcannons:congealed_nitro"}]))
def carriage(r):
    r['pattern']=[" SP","PPP","BLB"]; del r['key']['W']
    r['key']['B']={"tag":"c:plates/bronze"}; r['key']['L']={"tag":"minecraft:logs"}
replace('createbigcannons:cannon_carriage', carriage)
def eng(r):
    r['results']=[x if x['id']!='minecraft:iron_helmet' else {"id":"minecraft:iron_ingot"} for x in r['results']]
replace('simulated:sequenced_assembly/engine_assembly', eng)

# TFMG's jar disables CBC's only nethersteel recipe (and its forge and steel-melt recipes); bring nethersteel back
write(path('createbigcannons:mixing/alloy_nethersteel_steel'), R['createbigcannons:mixing/alloy_nethersteel_steel'])

# #c:glass is the pre-1.21 tag and is empty: metro windows take #c:glass_blocks
replace('bellsandwhistles:metro/metro_window', swaptag('c:glass','c:glass_blocks'))

# --- tags ---
write(f"{DP}/createornithopterglider/tags/item/ropes.json", {"replace":False,"values":[{"id":"#c:ropes","required":False}]})
write(f"{DP}/createbigcannons/tags/item/nitro_acidifiers.json", {"replace":True,"values":[{"id":"#c:dusts/saltpeter","required":False},{"id":"#c:dusts/niter","required":False}]})
write(f"{DP}/aeronautics/tags/item/burner_fire.json", {"replace":False,"values":[{"id":"#c:storage_blocks/coal_coke","required":False}]})
print(len(written)); 

