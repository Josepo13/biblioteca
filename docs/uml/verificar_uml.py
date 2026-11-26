#!/usr/bin/env python3
"""Comprueba que cada clase, método y atributo de los diagramas de clases (.puml) exista en el código.
Uso (desde la raíz del proyecto):  python3 docs/uml/verificar_uml.py
Requiere JDK (javac y javap)."""
import glob, os, re, subprocess, sys, tempfile

raiz = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
carpeta_puml = sys.argv[1] if len(sys.argv) > 1 else os.path.join(raiz, "docs", "uml")
salida = tempfile.mkdtemp()
fuentes = [os.path.join(d, f) for d, _, fs in os.walk(os.path.join(raiz, "src", "main", "java")) for f in fs if f.endswith(".java")]
subprocess.run(["javac", "--release", "17", "-encoding", "UTF-8", "-d", salida] + fuentes, check=True, capture_output=True)

clases = {}
for d, _, fs in os.walk(salida):
    for f in fs:
        if f.endswith(".class"):
            fq = os.path.relpath(os.path.join(d, f), salida)[:-6].replace(os.sep, ".")
            clases.setdefault(fq.split(".")[-1].split("$")[-1], fq)
cache = {}
def javap(fq):
    if fq not in cache:
        cache[fq] = subprocess.run(["javap", "-p", "-cp", salida, fq], capture_output=True, text=True).stdout
    return cache[fq]

decl = re.compile(r'^\s*(?:abstract\s+class|class|interface|enum)\s+(?:"([^"]+)"\s+as\s+(\w+)|(\w+))')
problemas, revisados = [], 0
for pf in sorted(glob.glob(os.path.join(carpeta_puml, "*.puml"))):
    if "casos_de_uso" in pf or "secuencia" in pf:
        continue
    actual = None
    for linea in open(pf, encoding="utf8"):
        m = decl.match(linea)
        if m:
            etiqueta, alias, simple = m.groups()
            if "<<grupo>>" in linea:      # caja que agrupa varias clases: se comprueba cada nombre de la etiqueta
                for n in re.split(r"[,\s]+", etiqueta.replace("\\n", " ")):
                    if n:
                        revisados += 1
                        if n not in clases:
                            problemas.append(f"{os.path.basename(pf)}: la clase {n} (caja agrupada) no existe en el código")
                actual = None
                continue
            nombre = etiqueta.split(".")[-1] if etiqueta else simple
            actual = nombre if "{" in linea else None
            revisados += 1
            if nombre not in clases:
                problemas.append(f"{os.path.basename(pf)}: la clase {nombre} no existe en el código")
            continue
        if linea.strip() == "}":
            actual = None
            continue
        if actual and re.match(r'^\s*[+\-#~]', linea) and actual in clases:
            cuerpo = re.sub(r'^\s*[+\-#~]\s*(\{static\}|\{abstract\})?\s*', '', linea.strip())
            salida_javap = javap(clases[actual])
            revisados += 1
            metodo = re.match(r'(\w+)\s*\(', cuerpo)
            if metodo:
                nom = metodo.group(1)
                ok = re.search(r'\b' + nom + r'\(', salida_javap) is not None
            else:
                nom = re.match(r'(\w+)', cuerpo).group(1)
                ok = re.search(r'\b' + nom + r'[;\s]', salida_javap) is not None
            if not ok:
                problemas.append(f"{os.path.basename(pf)}: {actual}.{nom} no está en el código")

print(f"Elementos comprobados: {revisados}")
if problemas:
    print("NO COINCIDE:")
    for p in problemas: print(" -", p)
    sys.exit(1)
print("Los diagramas coinciden con el código.")
