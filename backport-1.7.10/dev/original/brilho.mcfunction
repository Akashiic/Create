gamemode creative @s
tp @s 0.5 -60 4.5 180 5
item replace entity @s hotbar.0 with minecraft:iron_sword
fill -5 -60 -2 -3 -58 -2 minecraft:stone
team add red
team modify red color red
summon minecraft:pig -3.5 -60 -4 {NoAI:1b,Rotation:[30f,0f],Glowing:1b}
summon minecraft:zombie -1 -60 -2 {NoAI:1b,Rotation:[30f,0f],Glowing:1b,Silent:1b,ArmorItems:[{},{},{},{id:"minecraft:iron_helmet",count:1}],active_effects:[{id:"minecraft:invisibility",duration:-1,show_particles:0b}]}
summon minecraft:creeper 1.2 -60 -4 {NoAI:1b,Rotation:[30f,0f],Glowing:1b,powered:1b,Tags:["r"]}
team join red @e[tag=r]
summon minecraft:sheep 1.6 -60 -2.5 {NoAI:1b,Rotation:[30f,0f],Glowing:1b}
summon minecraft:zombie 4 -60 -3 {NoAI:1b,Rotation:[30f,0f],Glowing:1b,Invulnerable:1b,HasVisualFire:1b}
summon minecraft:pig 5.6 -60 -2.5 {NoAI:1b,Rotation:[30f,0f],Glowing:1b,CustomName:'"Com nome"',CustomNameVisible:1b}
