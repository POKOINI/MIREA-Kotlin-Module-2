#!/usr/bin/env python3
"""Check explicitly declared M2 theme pairs; not an Android accessibility test."""
from pathlib import Path
import re
import sys

SOURCE = Path(__file__).resolve().parents[1] / "app/src/main/kotlin/ru/mirea/kotlin/module2/Theme.kt"
PAIRS = [
    ("onPrimary", "primary", 4.5),
    ("onPrimaryContainer", "primaryContainer", 4.5),
    ("onSecondary", "secondary", 4.5),
    ("onSecondaryContainer", "secondaryContainer", 4.5),
    ("onBackground", "background", 4.5),
    ("onSurface", "surface", 4.5),
    ("onSurfaceVariant", "surfaceVariant", 4.5),
    ("onSurfaceVariant", "surface", 4.5),
    ("onSurfaceVariant", "background", 4.5),
    ("outline", "surface", 3.0),
    ("outline", "background", 3.0),
]


def luminance(rgb: str) -> float:
    values = [int(rgb[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    linear = [x / 12.92 if x <= 0.04045 else ((x + 0.055) / 1.055) ** 2.4 for x in values]
    return sum(a * b for a, b in zip(linear, (0.2126, 0.7152, 0.0722)))


def contrast(foreground: str, background: str) -> float:
    a, b = sorted((luminance(foreground), luminance(background)))
    return (b + 0.05) / (a + 0.05)


def main() -> int:
    text = SOURCE.read_text(encoding="utf-8")
    passed, total = 0, 0
    for theme in ("Light", "Dark"):
        block = re.search(fr"val {theme}Scheme = \w+ColorScheme\((.*?)\n\)", text, re.S)
        if not block:
            print(f"ERROR: {theme} scheme missing", file=sys.stderr)
            return 2
        roles = {
            name: rgb or "FFFFFF"
            for name, rgb in re.findall(r"(\w+)\s*=\s*Color(?:\(0xFF([0-9A-Fa-f]{6})\)|\.White)", block.group(1))
        }
        for fg, bg, minimum in PAIRS:
            if fg not in roles or bg not in roles:
                print(f"ERROR: {theme} pair {fg}/{bg} missing", file=sys.stderr)
                return 2
            ratio = contrast(roles[fg], roles[bg])
            ok = ratio >= minimum
            passed += ok
            total += 1
            print(f"{theme:5} {fg}/{bg}: {ratio:.2f}:1 (minimum {minimum:.1f}) {'PASS' if ok else 'FAIL'}")
    print(f"Declared source pairs: {passed}/{total}; no Android render, TalkBack or full WCAG certification")
    return 0 if passed == total else 1


if __name__ == "__main__":
    raise SystemExit(main())
