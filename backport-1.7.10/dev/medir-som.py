#!/usr/bin/env python3
"""Mede o volume de cada ouvido nos trechos da gravação que a SoundScene anotou no registro do jogo."""
import re
import sys

import numpy as np

registro, gravacao = sys.argv[1:3]
marcas = re.findall(r'CREATEDEV som (\d+) (.+)', open(registro, errors='replace').read())
dados = open(gravacao, 'rb').read()
inicio = dados.index(b'data') + 8
amostras = np.frombuffer(dados[inicio:inicio + (len(dados) - inicio) // 4 * 4], '<i2').reshape(-1, 2).astype(np.float32)
pontos = [max(0, (int(p) - inicio) // 4) for p, _ in marcas] + [len(amostras)]
print(f'gravação: {len(amostras) / 44100:.0f} s')
for (_, nome), a, b in zip(marcas, pontos, pontos[1:]):
    trecho = amostras[a:b]
    if not len(trecho):
        print(f'{nome}: nada gravado')
        continue
    esquerda, direita = np.sqrt((trecho ** 2).mean(0))
    print(f'{nome}: {len(trecho) / 44100:.1f} s, esquerda {esquerda:.0f}, direita {direita:.0f}, pico {abs(trecho).max():.0f}')
