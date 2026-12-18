# II-4 : genere le schema (diagramme entite-association) d une base MySQL avec Graphviz
# Utilisation : python3 generer_schema.py gestion_boutiques schema.dot
#               dot -Tpng -Gdpi=130 schema.dot -o schema_gestion_boutiques.png
#               dot -Tpdf schema.dot -o schema_gestion_boutiques.pdf
# Les tables, colonnes et cles etrangeres sont lues dans information_schema.
import subprocess, sys, html
db, out = sys.argv[1], sys.argv[2]
def q(sql):
    r = subprocess.run(["mysql","-u","root","-N","-B","-e",sql], capture_output=True, text=True, check=True)
    return [l.split("\t") for l in r.stdout.strip().split("\n") if l]
cols = q(f"select table_name, column_name, column_type, column_key, is_nullable from information_schema.columns where table_schema='{db}' order by table_name, ordinal_position")
fks = q(f"select table_name, column_name, referenced_table_name from information_schema.key_column_usage where table_schema='{db}' and referenced_table_name is not null")
fkset = {(t,c) for t,c,_ in fks}
tables = {}
for t,c,ty,k,n in cols: tables.setdefault(t,[]).append((c,ty,k,n))
def rang(x):
    t,(c,ty,k,n)=x
    if k=="PRI": return 0
    if (t,c) in fkset: return 1
    if c.startswith("date_creation") or c.startswith("date_modification"): return 3
    return 2
for t in tables: tables[t]=[cc for _,cc in sorted(((t,cc) for cc in tables[t]), key=rang)]
L = ['digraph ER {', 'graph [rankdir=LR, splines=spline, nodesep=0.4, ranksep=1.4, concentrate=false, fontname="Helvetica", label="Base gestion_boutiques (generee par Hibernate)", labelloc=t, fontsize=20];',
     'node [shape=plaintext, fontname="Helvetica", fontsize=10];', 'edge [color="#555555", arrowhead=tee, arrowtail=crow, dir=both];']
for t, cs in tables.items():
    rows = "".join(
        f'<TR><TD ALIGN="LEFT" PORT="{c}_g">{"&#128273; " if k=="PRI" else ("&#8594; " if (t,c) in fkset else "")}'
        f'{"<B>" if k=="PRI" else ""}{html.escape(c)}{"</B>" if k=="PRI" else ""}</TD>'
        f'<TD ALIGN="LEFT" PORT="{c}_d"><FONT COLOR="#666666">{html.escape(ty)}{"" if n=="YES" else " NN"}</FONT></TD></TR>'
        for c,ty,k,n in cs)
    L.append(f'"{t}" [label=<<TABLE BORDER="0" CELLBORDER="1" CELLSPACING="0" CELLPADDING="4"><TR><TD COLSPAN="2" BGCOLOR="#4A78B5"><FONT COLOR="white"><B>{t}</B></FONT></TD></TR>{rows}</TABLE>>];')
for t,c,rt in fks:
    L.append(f'"{t}":"{c}_d":e -> "{rt}":"id_g":w;')
L.append('}')
open(out,"w").write("\n".join(L))
