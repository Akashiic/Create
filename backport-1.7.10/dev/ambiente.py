#!/usr/bin/env python3
"""Partes do ambiente.sh que são mais fáceis em Python."""
import concurrent.futures
import json
import pathlib
import subprocess
import sys
import zipfile

MAVENS = ['https://libraries.minecraft.net/', 'https://repo1.maven.org/maven2/',
          'https://maven-central.storage-download.googleapis.com/maven2/',
          'https://nexus.gtnewhorizons.com/repository/public/', 'https://maven.minecraftforge.net/']


def extract(archive, target):
    """Tira do pacote só os mods, as bibliotecas e a descrição da instância."""
    root = pathlib.Path(target).resolve()
    with zipfile.ZipFile(archive) as z:
        for info in z.infolist():
            parts = pathlib.PurePosixPath(info.filename.replace('\\', '/')).parts
            if info.is_dir() or '.minecraft' not in parts:
                continue
            parts = parts[parts.index('.minecraft'):]
            if len(parts) < 3 or parts[1] not in ('mods', 'libraries', 'patches', 'config'):
                continue
            out = root.joinpath(*parts).resolve()
            if not out.is_relative_to(root):
                sys.exit(f'Caminho suspeito no zip: {info.filename}')
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_bytes(z.read(info))


def maven_path(name):
    group, artifact, version, *classifier = name.split(':')
    suffix = f'-{classifier[0]}' if classifier else ''
    return f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}{suffix}.jar"


def fetch(job):
    target, urls = job
    if target.exists():
        return None
    target.parent.mkdir(parents=True, exist_ok=True)
    part = target.with_suffix('.parte')
    for url in urls:
        if subprocess.run(['curl', '-fsSL', '-m', '90', '--retry', '2', '-o', part, url], capture_output=True).returncode == 0:
            part.rename(target)
            return None
    part.unlink(missing_ok=True)
    return str(target)


def libraries(dev):
    dev = pathlib.Path(dev)
    pack = dev / 'pacote/.minecraft'
    jobs, classpath = [], []
    for patch in ('org.lwjgl3', 'net.minecraftforge', 'net.minecraft'):
        for lib in json.loads((pack / f'patches/{patch}.json').read_text())['libraries']:
            name = lib['name']
            if lib.get('MMC-hint') == 'local' or 'natives' in name and not any(p.endswith('natives-linux') for p in name.split(':')):
                continue
            path = maven_path(name)
            url = lib.get('downloads', {}).get('artifact', {}).get('url')
            # O Maven Central às vezes recusa por excesso de acessos (429); o mesmo arquivo está nos espelhos.
            central = 'https://repo1.maven.org/maven2/'
            real = url.removeprefix(central) if url and url.startswith(central) else path
            jobs.append((dev / 'cliente/lib' / path, ([url] if url else []) + [m + real for m in MAVENS if m + real != url]))
            classpath.append(f'lib/{path}')
    # O servidor diz no próprio manifesto de que precisa.
    patches = next((pack / 'libraries').glob('lwjgl3ify-*-forgePatches.jar'))
    manifest = zipfile.ZipFile(patches).read('META-INF/MANIFEST.MF').decode().replace('\r\n', '\n').replace('\n ', '')
    for entry in next(l for l in manifest.splitlines() if l.startswith('Class-Path:')).split()[1:]:
        if entry.startswith('libraries/'):
            path = entry.removeprefix('libraries/')
            jobs.append((dev / 'servidor' / entry, [m + path for m in MAVENS]))
    with concurrent.futures.ThreadPoolExecutor(8) as pool:
        missing = [m for m in pool.map(fetch, jobs) if m]
    (dev / 'cliente/cp.txt').write_text('\n'.join(p for p in dict.fromkeys(classpath) if (dev / 'cliente' / p).exists()))
    if missing:
        print('Não encontradas (o jogo pode abrir sem elas):', *missing, sep='\n  ')


if __name__ == '__main__':
    {'extrair': extract, 'bibliotecas': libraries}[sys.argv[1]](*sys.argv[2:])
