#!/usr/bin/env python3
"""Traz arquivos do código original para o port, trocando o que muda de forma mecânica no 1.7.10.

Uso:
  dev/port.py <arquivo ou pasta>...        # caminhos dentro de um dos repositórios originais
  dev/port.py --check <arquivo ou pasta>...  # só mostra os imports que ainda não têm equivalente

O resultado vai para src/main/java, no mesmo pacote. Arquivos que já existem no port não são sobrescritos sem --force.
O que o script não resolve aparece no fim como "sem equivalente" e precisa de decisão à mão.
"""
import argparse
import collections
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / 'src/main/java'
MODERN = [ROOT / 'src/modern/java/com/akashic/modern', OUT / 'com/akashic/modern']

# Classes modernas que existem no 1.7.10 com outro nome ou pacote.
CLASSES = {
    'net.minecraft.world.level.Level': 'net.minecraft.world.World',
    'net.minecraft.world.level.LevelAccessor': 'net.minecraft.world.World',
    'net.minecraft.world.level.LevelReader': 'net.minecraft.world.World',
    'net.minecraft.world.level.BlockGetter': 'net.minecraft.world.IBlockAccess',
    'net.minecraft.world.level.BlockAndTintGetter': 'net.minecraft.world.IBlockAccess',
    'net.minecraft.server.level.ServerLevel': 'net.minecraft.world.WorldServer',
    'net.minecraft.client.multiplayer.ClientLevel': 'net.minecraft.client.multiplayer.WorldClient',
    'net.minecraft.world.entity.Entity': 'net.minecraft.entity.Entity',
    'net.minecraft.world.entity.LivingEntity': 'net.minecraft.entity.EntityLivingBase',
    'net.minecraft.world.entity.Mob': 'net.minecraft.entity.EntityLiving',
    'net.minecraft.world.entity.item.ItemEntity': 'net.minecraft.entity.item.EntityItem',
    'net.minecraft.world.entity.player.Player': 'net.minecraft.entity.player.EntityPlayer',
    'net.minecraft.world.entity.player.Inventory': 'net.minecraft.entity.player.InventoryPlayer',
    'net.minecraft.server.level.ServerPlayer': 'net.minecraft.entity.player.EntityPlayerMP',
    'net.minecraft.client.player.LocalPlayer': 'net.minecraft.client.entity.EntityClientPlayerMP',
    'net.minecraft.world.item.ItemStack': 'net.minecraft.item.ItemStack',
    'net.minecraft.world.item.Item': 'net.minecraft.item.Item',
    'net.minecraft.world.level.block.Block': 'net.minecraft.block.Block',
    'net.minecraft.world.level.block.Blocks': 'net.minecraft.init.Blocks',
    'net.minecraft.world.item.Items': 'net.minecraft.init.Items',
    'net.minecraft.world.level.block.entity.BlockEntity': 'net.minecraft.tileentity.TileEntity',
    'net.minecraft.nbt.CompoundTag': 'net.minecraft.nbt.NBTTagCompound',
    'net.minecraft.nbt.ListTag': 'net.minecraft.nbt.NBTTagList',
    'net.minecraft.nbt.Tag': 'net.minecraft.nbt.NBTBase',
    'net.minecraft.nbt.StringTag': 'net.minecraft.nbt.NBTTagString',
    'net.minecraft.nbt.IntTag': 'net.minecraft.nbt.NBTTagInt',
    'net.minecraft.nbt.FloatTag': 'net.minecraft.nbt.NBTTagFloat',
    'net.minecraft.nbt.DoubleTag': 'net.minecraft.nbt.NBTTagDouble',
    'net.minecraft.resources.ResourceLocation': 'net.minecraft.util.ResourceLocation',
    'net.minecraft.util.RandomSource': 'java.util.Random',
    'net.minecraft.client.Minecraft': 'net.minecraft.client.Minecraft',
    'net.minecraft.client.gui.Font': 'net.minecraft.client.gui.FontRenderer',
    'net.minecraft.client.gui.screens.Screen': 'net.minecraft.client.gui.GuiScreen',
    'net.minecraft.client.KeyMapping': 'net.minecraft.client.settings.KeyBinding',
    'net.minecraft.client.particle.Particle': 'net.minecraft.client.particle.EntityFX',
    'net.minecraft.client.renderer.texture.TextureAtlasSprite':
        'net.minecraft.client.renderer.texture.TextureAtlasSprite',
    'net.minecraft.client.renderer.texture.TextureAtlas': 'net.minecraft.client.renderer.texture.TextureMap',
    'net.minecraft.world.Container': 'net.minecraft.inventory.IInventory',
    'net.minecraft.world.inventory.AbstractContainerMenu': 'net.minecraft.inventory.Container',
    'net.minecraft.world.inventory.Slot': 'net.minecraft.inventory.Slot',
    'net.minecraft.world.damagesource.DamageSource': 'net.minecraft.util.DamageSource',
    'net.minecraft.ChatFormatting': 'net.minecraft.util.EnumChatFormatting',
    'net.minecraft.server.MinecraftServer': 'net.minecraft.server.MinecraftServer',
    'net.neoforged.api.distmarker.Dist': 'cpw.mods.fml.relauncher.Side',
    'net.neoforged.api.distmarker.OnlyIn': 'cpw.mods.fml.relauncher.SideOnly',
    'org.jetbrains.annotations.Nullable': 'javax.annotation.Nullable',
}
# Imports que somem, com as anotações correspondentes.
DROPPED = {
    'net.minecraft.MethodsReturnNonnullByDefault',
    'javax.annotation.ParametersAreNonnullByDefault',
    'net.minecraft.FieldsAreNonnullByDefault',
    'org.jetbrains.annotations.NotNull',
    'org.jetbrains.annotations.ApiStatus',
    'com.mojang.serialization.MapCodec',
}
# Prefixos espelhados em com.akashic.modern.
SHIMS = [
    ('net.minecraft.', ''),
    ('com.mojang.blaze3d.', 'blaze3d.'),
    ('net.neoforged.neoforge.', 'neoforge.'),
]
# Trocas dentro do código, depois dos nomes de classe.
CODE = [
    (r'\bResourceLocation\.fromNamespaceAndPath\(', 'new ResourceLocation('),
    (r'\bResourceLocation\.(?:parse|tryParse|withDefaultNamespace)\(', 'new ResourceLocation('),
    (r'\.isClientSide\(\)', '.isRemote'),
    (r'\.isClientSide\b', '.isRemote'),
    (r'\blevel\.random\b', 'level.rand'),
    (r'\blevel\.getRandom\(\)', 'level.rand'),
    (r'\bworld\.random\b', 'world.rand'),
    (r'\bworld\.getRandom\(\)', 'world.rand'),
    (r'\bRandom\.create\(', 'new Random('),
    (r'\bItemStack\.EMPTY\b', 'ItemStacks.EMPTY'),
    (r'\bItemStack\.(isSameItemSameComponents|isSameItem|matches)\(', r'ItemStacks.\1('),
    (r'\bBlock\.box\(', 'Shapes.box16('),
    (r'\bWorld\.isInSpawnableBounds\(', 'LevelExt.isInWorldBounds('),
    (r'\bBlock\.(UPDATE_\w+)', r'LevelExt.\1'),
    # Registros: o 1.7.10 não precisa deles para ler ou gravar NBT.
    (r',\s*(?:final\s+)?HolderLookup\.Provider\s+\w+', ''),
    (r'\bHolderLookup\.Provider\s+\w+,\s*', ''),
    (r'\(HolderLookup\.Provider\s+\w+\)', '()'),
    (r',\s*(?:registries|(?:\w+\.)?registryAccess\(\))(?=\s*[,)])', ''),
    (r'\((?:registries|(?:\w+\.)?registryAccess\(\)),\s*', '('),
    (r'\((?:registries|(?:\w+\.)?registryAccess\(\))\)', '()'),
    (r'\b(\w+)\s*->\s*null\b', r'\1 -> null'),
    (r'@OnlyIn\(Dist\.CLIENT\)', '@SideOnly(Side.CLIENT)'),
    (r'\bSide\.DEDICATED_SERVER\b', 'Side.SERVER'),
    (r'^\s*@(?:MethodsReturnNonnullByDefault|ParametersAreNonnullByDefault|FieldsAreNonnullByDefault)\s*\n', ''),
    (r'@NotNull\s+', ''),
    (r'^\s*@ApiStatus\.\w+(?:\([^)]*\))?\s*\n', ''),
    # Codec de bloco: existe só para o formato de dados moderno.
    (r'\n[ \t]*public static final MapCodec<[^;]*;\n', '\n'),
    (r'\n[ \t]*@Override\n[ \t]*(?:protected|public)[^\n]*MapCodec<[^{]*codec\(\)\s*\{[^}]*\}\n', '\n'),
]


def shim(fqn):
    """Nome da classe na camada moderna, se ela já foi escrita."""
    for prefix, sub in SHIMS:
        if fqn.startswith(prefix):
            parts = (sub + fqn[len(prefix):]).split('.')
            for base in MODERN:
                for n in range(len(parts), 0, -1):
                    if (base / '/'.join(parts[:n])).with_suffix('.java').exists() and parts[n - 1][0].isupper():
                        return 'com.akashic.modern.' + '.'.join(parts)
    return None


def package_path(source):
    m = re.search(r'^package\s+([\w.]+);', source, re.M)
    return m.group(1).replace('.', '/') if m else None


def port(source):
    missing, renames, extra = [], {}, set()

    def on_import(m):
        static, fqn = m.group(1) or '', m.group(2)
        if fqn in DROPPED:
            return ''
        base, member = (fqn.rsplit('.', 1) if static else (fqn, None))
        if base in CLASSES:
            new = CLASSES[base]
            old_name, new_name = base.rsplit('.', 1)[1], new.rsplit('.', 1)[1]
            if old_name != new_name:
                renames[old_name] = new_name
            return f'import {static}{new}{"." + member if member else ""};\n'
        for outer, new in CLASSES.items():
            if fqn.startswith(outer + '.') and not static:
                missing.append(fqn)
                return m.group(0)
        if fqn.startswith(tuple(p for p, _ in SHIMS)) or fqn.startswith('net.neoforged.'):
            new = shim(fqn)
            if new is None:
                if fqn != 'net.minecraft.core.HolderLookup':
                    missing.append(fqn)
                    return m.group(0)
                return ''
            return f'import {static}{new};\n'
        return m.group(0)

    out = re.sub(r'^import\s+(static\s+)?([\w.*]+);[ \t]*\n', on_import, source, flags=re.M)
    head = list(re.finditer(r'^import .*\n', out, re.M))
    cut = head[-1].end() if head else re.search(r'^package .*\n', out, re.M).end()
    imports, body = out[:cut], out[cut:]
    for old, new in sorted(renames.items(), key=lambda kv: -len(kv[0])):
        body = re.sub(rf'(?<![\w.]){old}\b(?!\s*\()|(?<=new ){old}\b', new, body)
    for pattern, new in CODE:
        body = re.sub(pattern, new, body, flags=re.M)
    needs = {
        'ItemStacks': 'com.akashic.modern.world.item.ItemStacks',
        'LevelExt': 'com.akashic.modern.ext.LevelExt',
        'Shapes': 'com.akashic.modern.world.phys.shapes.Shapes',
    }
    for name, fqn in needs.items():
        if re.search(rf'\b{name}\.', body) and fqn not in imports:
            extra.add(f'import {fqn};\n')
    lines = [l for l in imports.splitlines(True)]
    seen, kept = set(), []
    for l in lines:
        if l.startswith('import '):
            if l in seen:
                continue
            seen.add(l)
        kept.append(l)
    imports = re.sub(r'\n{3,}', '\n\n', ''.join(kept) + ''.join(sorted(extra)))
    return imports + body, missing


def files(paths):
    for p in map(pathlib.Path, paths):
        yield from sorted(p.rglob('*.java')) if p.is_dir() else [p]


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('paths', nargs='+')
    ap.add_argument('--check', action='store_true')
    ap.add_argument('--force', action='store_true')
    args = ap.parse_args()
    missing = collections.defaultdict(list)
    for f in files(args.paths):
        source = f.read_text('utf-8').replace('\r\n', '\n')
        folder = package_path(source)
        if folder is None or f.name == 'package-info.java':
            continue
        text, absent = port(source)
        for a in absent:
            missing[a].append(f.stem)
        if args.check:
            continue
        target = OUT / folder / f.name
        if target.exists() and not args.force:
            print(f'já existe, mantido: {target.relative_to(ROOT)}')
            continue
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(text, 'utf-8')
        print(target.relative_to(ROOT))
    if missing:
        print('\nsem equivalente:', file=sys.stderr)
        for name, users in sorted(missing.items(), key=lambda kv: -len(kv[1])):
            print(f'  {len(users):3} {name}  ({", ".join(users[:4])})', file=sys.stderr)


if __name__ == '__main__':
    main()
