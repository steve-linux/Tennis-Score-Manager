#!/usr/bin/env python3
# SPDX-FileCopyrightText: 2026 Stefano Spagnolo
# SPDX-License-Identifier: GPL-3.0-or-later
"""Le schermate nuove del sito, in ogni lingua.

Prima: TSM_SITE=1 ./gradlew :app:testDebugUnitTest --tests '*SiteScreenshotsTest*' (in TennisScoreManager/).
Poi:   python3 deliver/make_site_images.py
Prende TennisScoreManager/app/build/site-screens/<lingua>/<nome>.png e scrive website/img/novita/<nome>-<lingua>.jpg,
larghe 540 pixel, come le altre foto della galleria.
"""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "TennisScoreManager/app/build/site-screens"
OUT = ROOT / "website/img/novita"
NAMES = ["gioca", "allenati", "raccolta", "esercizio", "arena", "allenatore", "allievo", "circolo", "planning"]
LANGS = ["it", "en", "fr", "de", "es", "pt"]
WIDTH = 540

OUT.mkdir(parents=True, exist_ok=True)
for lang in LANGS:
    for name in NAMES:
        src = SRC / lang / f"{name}.png"
        im = Image.open(src).convert("RGB")
        h = round(im.height * WIDTH / im.width)
        im.resize((WIDTH, h), Image.LANCZOS).save(OUT / f"{name}-{lang}.jpg", quality=84, optimize=True, progressive=True)
print(f"{len(LANGS) * len(NAMES)} immagini in {OUT.relative_to(ROOT)}")
