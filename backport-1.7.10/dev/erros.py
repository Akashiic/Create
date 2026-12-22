#!/usr/bin/env python3
"""Compila o código convertido inteiro, mesmo com erros, e resume o que falta.

Uso:
  dev/erros.py                      # total por parte do mod
  dev/erros.py content/kinetics     # erros de uma parte, um por linha
  dev/erros.py --tipos | --metodos  # o que mais falta na camada de compatibilidade
  dev/erros.py --resumo [parte]     # mensagens mais comuns
  dev/erros.py --ultimo ...         # qualquer uma das de cima, lendo o resultado da última compilação
  dev/erros.py --classes            # classes modernas que ainda não existem, por pacote, com o número de arquivos

Usa o compilador do Eclipse, que gera as classes mesmo com erros: um método com problema só falha quando é chamado.
Rode antes `./gradlew createClasspath`, e de novo quando mexer na camada.
"""
import argparse
import collections
import pathlib
import re
import shutil
import subprocess
import sys
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
ECJ = ROOT / 'build/ecj/ecj-3.40.0.jar'
URL = 'https://repo1.maven.org/maven2/org/eclipse/jdt/ecj/3.40.0/ecj-3.40.0.jar'
SRC = ROOT / 'src/create/java'
MANUAL = ROOT / 'src/create/manual'
OUT = ROOT / 'build/create-classes'
LOG = ROOT / 'build/erros.txt'


def compile_all():
    if not ECJ.exists():
        ECJ.parent.mkdir(parents=True, exist_ok=True)
        urllib.request.urlretrieve(URL, ECJ)
    # Sem isto sobrariam classes de arquivos que não existem mais.
    shutil.rmtree(OUT, ignore_errors=True)
    OUT.mkdir(parents=True)
    cp = (ROOT / 'build/create-classpath.txt').read_text()
    run = subprocess.run(
        ['java', '-Xmx3g', '-jar', str(ECJ), '--release', '21', '-encoding', 'UTF-8', '-proc:none', '-proceedOnError',
         '-nowarn', '-maxProblems', '100000', '-g', '-cp', cp, '-d', str(OUT), str(SRC), str(MANUAL)],
        capture_output=True, text=True)
    # Quando o compilador quebra ele para no meio, e contar os erros até ali daria um número baixo e falso.
    if crash := re.search(r'^Internal (?:compiler )?[Ee]rror.*', run.stderr, re.M):
        sys.exit(f'O compilador quebrou antes do fim; a contagem não valeria nada.\n{crash.group(0)}')
    LOG.write_text(run.stderr)
    return run.stderr


def sources():
    return [f for base in (SRC, MANUAL) for f in base.rglob('*.java')]


def relative(path):
    path = pathlib.Path(path)
    return str(path.relative_to(MANUAL if path.is_relative_to(MANUAL) else SRC))


def parse(log):
    for block in re.split(r'^-{10}$', log, flags=re.M):
        m = re.search(r'^\d+\. ERROR in (\S+) \(at line (\d+)\)\n(.*)', block, re.S | re.M)
        if m:
            yield relative(m.group(1)), int(m.group(2)), m.group(3).strip().splitlines()[-1]


def missing_classes():
    wanted, have = collections.Counter(), set()
    for f in sources():
        for m in re.finditer(r'^import (?:static )?(com\.akashic\.modern(?:\.[a-z_0-9]+)*\.[A-Z]\w*)', f.read_text('utf-8'), re.M):
            wanted[m.group(1)] += 1
    for base in ('src/modern/java', 'src/main/java'):
        have |= {str(f.relative_to(ROOT / base))[:-5].replace('/', '.') for f in (ROOT / base).rglob('*.java')}
    groups = collections.defaultdict(list)
    for name, n in wanted.most_common():
        if name not in have:
            package, simple = name.rsplit('.', 1)
            groups[package.removeprefix('com.akashic.modern.')].append(f'{simple} {n}')
    return groups


def part(path):
    p = path.replace('com/simibubi/create/', '').replace('net/createmod/', '').split('/')
    return '/'.join(p[:-1][:2]) or '(raiz)'


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('filtro', nargs='?')
    ap.add_argument('--tipos', action='store_true')
    ap.add_argument('--metodos', action='store_true')
    ap.add_argument('--resumo', action='store_true', help='as mensagens de erro mais comuns')
    ap.add_argument('--classes', action='store_true')
    ap.add_argument('--ultimo', action='store_true', help='não compila de novo')
    ap.add_argument('-n', type=int, default=80)
    args = ap.parse_args()
    if args.classes:
        groups = missing_classes()
        for package in sorted(groups):
            print(f'{package}: ' + ', '.join(groups[package]))
        print(sum(map(len, groups.values())), 'classes')
        return
    errors = list(parse(LOG.read_text() if args.ultimo else compile_all()))
    if args.resumo:
        wanted = [e for e in errors if not args.filtro or args.filtro in e[0]]
        for text, n in collections.Counter(e[2] for e in wanted).most_common(args.n):
            print(f'{n:5} {text}')
        return
    if args.filtro:
        for path, line, text in errors:
            if args.filtro in path:
                print(f'{path}:{line}: {text}')
        return
    if args.tipos or args.metodos:
        count = collections.Counter()
        for _, _, text in errors:
            if args.tipos and (m := re.match(r'(?:The import (\S+) cannot|(\S+) cannot be resolved to a type)', text)):
                count[m.group(1) or m.group(2)] += 1
            if args.metodos and (m := re.match(r'The method (\w+)\(.*\) (?:is undefined|in the type|from the type)(.*)', text)):
                count[m.group(1) + ' ' + text[text.index(')') + 1:].split('is not applicable')[0]] += 1
        for name, n in count.most_common(args.n):
            print(f'{n:5} {name}')
        return
    total, broken = collections.Counter(), collections.defaultdict(set)
    files = collections.Counter(part(relative(f)) for f in sources())
    for path, _, _ in errors:
        total[part(path)] += 1
        broken[part(path)].add(path)
    for name in sorted(files):
        print(f'{total[name]:6} erros  {files[name] - len(broken[name]):4}/{files[name]:<4} arquivos limpos  {name}')
    print(f'{sum(total.values()):6} erros  {sum(files.values()) - sum(map(len, broken.values())):4}/{sum(files.values())}'
          ' arquivos limpos  no total')


if __name__ == '__main__':
    main()
