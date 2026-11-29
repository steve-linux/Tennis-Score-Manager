#!/usr/bin/env python3
# SPDX-FileCopyrightText: 2026 Stefano Spagnolo
# SPDX-License-Identifier: GPL-3.0-or-later
"""
Le immagini "da vetrina" per F-Droid, in ogni lingua: una scritta grande sopra la schermata dell'app.
Prima si fanno le schermate (nomi di prova, dati finti, niente telefono):
    cd TennisScoreManager && TSM_SCREENS=1 ./gradlew testDebugUnitTest --tests '*StoreScreenshotsTest*'
poi: python3 deliver/make_store_images.py
Scrive fastlane/metadata/android/<lingua>/images/phoneScreenshots/00N-vetrina.png (le altre immagini restano).
"""
import pathlib

from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parent.parent
SHOTS = ROOT / "TennisScoreManager" / "app" / "build" / "store-screens"
FASTLANE = ROOT / "fastlane" / "metadata" / "android"
LOCALES = {"it": "it-IT", "en": "en-US", "fr": "fr-FR", "de": "de-DE", "es": "es-ES", "pt": "pt-BR"}
SHOTS_ORDER = ["1-gioca", "2-partita", "3-riepilogo", "4-progressi"]
CAPTIONS = {
    "it": ["Tutto a portata di tocco", "Segna con un tocco o col braccialetto", "Risultato, statistiche e cronologia", "I tuoi progressi e il rating TSM"],
    "en": ["Everything one tap away", "Score with a tap or a wristband", "Result, stats and point history", "Your progress and TSM rating"],
    "fr": ["Tout à portée de doigt", "Comptez d'un toucher ou au bracelet", "Résultat, stats et chronologie", "Vos progrès et le classement TSM"],
    "de": ["Alles mit einem Tipp", "Zählen per Tipp oder Armband", "Ergebnis, Statistik und Verlauf", "Deine Fortschritte und die TSM-Wertung"],
    "es": ["Todo a un toque", "Marca con un toque o con la pulsera", "Resultado, estadísticas e historial", "Tu progreso y el rating TSM"],
    "pt": ["Tudo a um toque", "Marque com um toque ou com a pulseira", "Resultado, estatísticas e histórico", "Seu progresso e o rating TSM"],
}
W, H = 1080, 2160
BG_TOP, BG_BOTTOM = (30, 41, 64), (11, 18, 32)
LIME = (198, 244, 50)
FONT = "/usr/share/fonts/dejavu-sans-fonts/DejaVuSans-Bold.ttf"


def wrap(draw, text, font, width):
    """Le parole su più righe, ognuna larga al massimo [width]."""
    lines, cur = [], ""
    for w in text.split():
        t = (cur + " " + w).strip()
        if draw.textlength(t, font=font) <= width:
            cur = t
        else:
            lines.append(cur)
            cur = w
    lines.append(cur)
    return lines


def frame(shot: Image.Image, caption: str) -> Image.Image:
    img = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(img)
    for y in range(H):  # sfumatura dall'alto in basso
        k = y / H
        d.line([(0, y), (W, y)], fill=tuple(int(a + (b - a) * k) for a, b in zip(BG_TOP, BG_BOTTOM)))
    font = ImageFont.truetype(FONT, 76)
    lines = wrap(d, caption, font, W - 140)
    y = 110
    for ln in lines:
        d.text(((W - d.textlength(ln, font=font)) / 2, y), ln, font=font, fill=(241, 245, 251))
        y += 96
    d.rounded_rectangle([(W / 2 - 60, y + 14), (W / 2 + 60, y + 24)], radius=5, fill=LIME)
    # La schermata, coi bordi arrotondati, fin quasi in fondo.
    top = y + 80
    sw = W - 160
    sh = int(shot.height * sw / shot.width)
    if top + sh > H - 40:
        sh = H - 40 - top
        sw = int(shot.width * sh / shot.height)
    s = shot.convert("RGB").resize((sw, sh), Image.LANCZOS)
    mask = Image.new("L", (sw, sh), 0)
    ImageDraw.Draw(mask).rounded_rectangle([(0, 0), (sw - 1, sh - 1)], radius=44, fill=255)
    x = (W - sw) // 2
    d.rounded_rectangle([(x - 6, top - 6), (x + sw + 5, top + sh + 5)], radius=50, fill=(51, 65, 92))
    img.paste(s, (x, top), mask)
    return img


def main():
    for lang, loc in LOCALES.items():
        out = FASTLANE / loc / "images" / "phoneScreenshots"
        out.mkdir(parents=True, exist_ok=True)
        for i, (name, cap) in enumerate(zip(SHOTS_ORDER, CAPTIONS[lang]), 1):
            src = SHOTS / lang / f"{name}.png"
            if not src.exists():
                raise SystemExit(f"manca {src}: prima TSM_SCREENS=1 ./gradlew testDebugUnitTest --tests '*StoreScreenshotsTest*'")
            dest = out / f"00{i}-vetrina.png"
            frame(Image.open(src), cap).save(dest, optimize=True)
            print(dest.relative_to(ROOT))


if __name__ == "__main__":
    main()
