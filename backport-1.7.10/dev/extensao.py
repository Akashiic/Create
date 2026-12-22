#!/usr/bin/env python3
"""Acrescenta métodos modernos a uma classe do 1.7.10.

Uso: dev/extensao.py '{"net.minecraft.inventory.Slot": "SlotExt"}'
Escreva antes a interface com.akashic.modern.ext.SlotExt; isto cria o mixin e registra os dois lados.
"""
import json
import os
import pathlib
import sys

os.chdir(pathlib.Path(__file__).resolve().parent.parent)
ext=json.load(open('src/modern/extensions.json'))
new=json.loads(sys.argv[1])
core=pathlib.Path('src/main/java/com/akashic/modern/core/ModernCore.java'); s=core.read_text()
CLIENT='.client.'
for t,e in new.items():
    if t in ext: continue
    ext[t]='com.akashic.modern.ext.'+e
    simple=t.split('.')[-1]; m=e[:-3]+'Mixin'
    extra=''
    f=pathlib.Path(f'src/main/java/com/akashic/modern/mixin/ext/{m}.java')
    if not f.exists(): f.write_text(f'''package com.akashic.modern.mixin.ext;

import {t};

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.{e};

/** Acrescenta {{@link {e}}} à classe do jogo. */
@Mixin({simple}.class)
public abstract class {m} implements {e} {{}}
''')
    if CLIENT in t: s=s.replace('                    "ext.ContainerScreenMixin",\n',f'                    "ext.ContainerScreenMixin",\n                    "ext.{m}",\n')
    else: s=s.replace('                "ext.ItemMixin",\n',f'                "ext.ItemMixin",\n                "ext.{m}",\n')
json.dump(ext,open('src/modern/extensions.json','w'),indent=2); open('src/modern/extensions.json','a').write('\n')
core.write_text(s)
