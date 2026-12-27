#!/usr/bin/env python3
"""Resolves the upstream sources' multi-version comments for one Minecraft version.

Entity Texture Features and Entity Model Features keep every Minecraft version in one source tree, with
`//#if MC >= 12109` / `//#else` / `//#endif` blocks; code for other versions is commented out with `//$$`.
This script writes the tree as it reads for one version (26.4 here), so files can be compared with, or
carried over from, a newer upstream commit. It does not rename classes between versions.

Usage: python -I tools/preprocess.py <upstream src dir> <out dir> [mc version, default 26.4]
"""
import os
import re
import sys


def version_number(text):
    parts = [int(p) for p in text.split(".")]
    while len(parts) < 3:
        parts.append(0)
    return parts[0] * 10000 + parts[1] * 100 + parts[2]


def evaluate(condition, mc):
    expr = re.sub(r"\b\d+\.\d+(?:\.\d+)?\b", lambda m: str(version_number(m.group(0))), condition)
    expr = expr.replace("&&", " and ").replace("||", " or ")
    expr = re.sub(r"!(?!=)", " not ", expr)
    names = {"MC": mc}

    def name(m):
        word = m.group(0)
        if word in ("and", "or", "not"):
            return word
        return str(names.get(word, 0))  # other mods' flags (IRIS, SODIUM...) are off

    expr = re.sub(r"[A-Za-z_][A-Za-z_0-9]*", name, expr)
    expr = re.sub(r"\b0+(\d)", r"\1", expr)
    return bool(eval(expr, {"__builtins__": {}}, {}))  # only digits, comparisons and and/or/not are left


def process(text, mc):
    out = []
    stack = []  # (parent active, this branch active, a branch was taken)
    active = True
    for line in text.split("\n"):
        stripped = line.strip()
        if stripped.startswith("//#if"):
            taken = active and evaluate(stripped[5:], mc)
            stack.append((active, taken))
            active = taken
        elif stripped.startswith("//#elseif"):
            parent, taken = stack.pop()
            now = parent and not taken and evaluate(stripped[9:], mc)
            stack.append((parent, taken or now))
            active = now
        elif stripped.startswith("//#else"):
            parent, taken = stack.pop()
            active = parent and not taken
            stack.append((parent, True))
        elif stripped.startswith("//#endif"):
            parent, _ = stack.pop()
            active = parent
        elif active:
            if stripped.startswith("//$$"):
                indent = line[: len(line) - len(line.lstrip())]
                line = indent + stripped[4:].lstrip(" ") if stripped != "//$$" else ""
            out.append(line)
    return "\n".join(out)


def main():
    src, dst = sys.argv[1], sys.argv[2]
    mc = version_number(sys.argv[3] if len(sys.argv) > 3 else "26.4")
    for root, _, files in os.walk(src):
        for f in files:
            if not f.endswith(".java"):
                continue
            path = os.path.join(root, f)
            target = os.path.join(dst, os.path.relpath(path, src))
            os.makedirs(os.path.dirname(target), exist_ok=True)
            with open(path, encoding="utf-8") as fh:
                text = fh.read()
            with open(target, "w", encoding="utf-8", newline="\n") as fh:
                fh.write(process(text, mc))


if __name__ == "__main__":
    main()
