#!/usr/bin/env python3
"""Escreve no resumo da execução do GitHub Actions a cobertura de linhas de cada módulo.

Uso: resumo-cobertura.py modulo=caminho/report.xml [modulo=caminho ...]
Aceita relatório XML do Kover (formato JaCoCo). Mínimo: 90% (design D6).
Sai com 0 sempre: quem reprova é o koverVerify; este script só informa.
"""
import os
import sys
import xml.etree.ElementTree as ET

MINIMO = 90.0


def linhas(caminho: str) -> tuple[int, int]:
    raiz = ET.parse(caminho).getroot()
    for contador in raiz.findall("counter"):
        if contador.get("type") == "LINE":
            return int(contador.get("covered")), int(contador.get("missed"))
    return 0, 0


def main(argumentos: list[str]) -> int:
    saida = ["| Módulo | Linhas cobertas | Cobertura | Mínimo 90% |", "|---|---|---|---|"]
    for argumento in argumentos:
        modulo, caminho = argumento.split("=", 1)
        if not os.path.isfile(caminho):
            saida.append(f"| {modulo} | — | relatório não gerado | ❌ |")
            continue
        cobertas, perdidas = linhas(caminho)
        total = cobertas + perdidas
        if total == 0:
            saida.append(f"| {modulo} | 0 de 0 | sem linhas medidas | — |")
            continue
        percentual = 100.0 * cobertas / total
        saida.append(f"| {modulo} | {cobertas} de {total} | {percentual:.1f}% | {'✅' if percentual >= MINIMO else '❌'} |")
    texto = "### Cobertura unitária\n\n" + "\n".join(saida) + "\n"
    print(texto)
    destino = os.environ.get("GITHUB_STEP_SUMMARY")
    if destino:
        with open(destino, "a", encoding="utf-8") as arquivo:
            arquivo.write(texto)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
