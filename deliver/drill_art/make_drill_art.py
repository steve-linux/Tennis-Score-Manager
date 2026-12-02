#!/usr/bin/env python3
# SPDX-FileCopyrightText: 2026 Stefano Spagnolo
# SPDX-License-Identifier: GPL-3.0-or-later
"""Le immagini realistiche dei disegni degli esercizi, pronte per l'app.

    python3 deliver/drill_art/make_drill_art.py <cartella sorgenti>

Nella cartella sorgenti (es. ~/Immagini/esercizi-tsm):
  - figure/<chiave>.png: le persone su sfondo trasparente, 1024x1400, piedi in basso (vedi FIGURES);
  - campo-intero.(webp|jpg|png): il campo intero con linee e rete, in qualsiasi prospettiva;
  - campo-mezzo.(webp|jpg|png): una foto con la metà vicina ben visibile e la rete;
  - campo-mezzo.json: {"fondo": y, "servizio": y, "da": y, "rete": [[x,y] cima sin, base sin, cima des, base des]}.
Scrive in TennisScoreManager/app/src/main/assets/drills/art/:
  - campo-intero.webp, campo-mezzo.webp: lo sfondo già nella prospettiva dei disegni (1440 px di larghezza);
  - <chiave>.webp e figure.json: le figure ritagliate e le loro misure (dove poggiano i piedi, quanto sono alte,
    dove sta la racchetta o la palla).
Le linee del campo nelle foto devono essere giuste: lo script le misura e si ferma se non tornano.
"""
import json, subprocess, sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
OUT = ROOT / "TennisScoreManager/app/src/main/assets/drills/art"
HALF_W, BASE, MX, MY = 5.485, 11.885, 1.8, 2.0
WIDTH = 1440

# chiave: (vista, racchetta a destra di chi guarda, chi) -> altezza vera in metri
FIGURES = {
    "vicino-destra-giallo": 1.55, "vicino-sinistra-giallo": 1.55,
    "lontano-sinistra-giallo": 1.55, "lontano-destra-giallo": 1.55,
    "vicino-destra-rosso": 1.55, "vicino-sinistra-rosso": 1.55,
    "lontano-sinistra-rosso": 1.55, "lontano-destra-rosso": 1.55,
    "lontano-lancia": 1.78, "vicino-lancia": 1.78,
}


def proj(half, W):
    minY = -1.2 if half else -BASE - MY - 4.4
    maxY = BASE + MY + 0.6
    span = 2 * (HALF_W + MX); k = W / span; d0 = 1.38 * (maxY - minY); d1 = d0 + (maxY - minY)
    H = (maxY - minY) * k * 0.62
    d = lambda y: d0 + (maxY - y)
    sc = lambda y: d0 / d(y)
    def at(x, y, z=0):
        u = (1 / d(y) - 1 / d1) / (1 / d0 - 1 / d1)
        return (W / 2 + x * k * sc(y), u * H - z * k * sc(y) * 1.5)
    return at, int(round(H))


def homog(src, dst):
    A = []
    for (x, y), (u, v) in zip(src, dst):
        A += [[x, y, 1, 0, 0, 0, -u * x, -u * y, -u], [0, 0, 0, x, y, 1, -v * x, -v * y, -v]]
    _, _, Vt = np.linalg.svd(np.array(A))
    return Vt[-1].reshape(3, 3)


def pad_sides(a, pad, strip=90):
    """Sopra e sotto a specchio; ai lati una fascia di cemento vuoto dal bordo della foto, ripetuta a specchio
    (così non entrano righe del campo né strisce)."""
    a = np.pad(a, ((pad, pad), (0, 0), (0, 0)), mode="reflect")
    left = np.pad(a[:, :strip], ((0, 0), (pad, 0), (0, 0)), mode="symmetric")[:, :pad]
    right = np.pad(a[:, -strip:], ((0, 0), (0, pad), (0, 0)), mode="symmetric")[:, -pad:]
    return np.concatenate([left, a, right], axis=1)


def court(src, Hm, half, pad_mode, net=None, W=2048, pad=400):
    at, H = proj(half, W)
    a = np.asarray(Image.open(src).convert("RGB"))
    big = Image.fromarray(pad_sides(a, pad) if pad_mode == "lati" else np.pad(a, ((pad, pad), (pad, pad), (0, 0)), mode=pad_mode))
    T = np.array([[1, 0, pad], [0, 1, pad], [0, 0, 1.0]])
    pts = [(-5.485, 0.0 if half else -11.885), (5.485, 0.0 if half else -11.885), (-5.485, 11.885), (5.485, 11.885)]
    M = (T @ Hm) @ np.linalg.inv(homog(pts, [at(*p) for p in pts])); M /= M[2, 2]
    img = big.transform((W, H), Image.PERSPECTIVE, tuple(M.flatten()[:8]), Image.BICUBIC).convert("RGBA")
    if net:
        # Dietro la rete il terreno della foto non torna con le linee davanti (la rete della foto non sta mai
        # esattamente sulla sua linea): si usa il terreno davanti a specchio rispetto alla rete, così le linee
        # (tutte parallele all'asse y) proseguono dritte.
        Mm = (T @ Hm @ np.diag([1.0, -1.0, 1.0])) @ np.linalg.inv(homog(pts, [at(*p) for p in pts])); Mm /= Mm[2, 2]
        back = big.transform((W, H), Image.PERSPECTIVE, tuple(Mm.flatten()[:8]), Image.BICUBIC).convert("RGBA")
        row = int(round(at(0, 0)[1]))
        img.paste(back.crop((0, 0, W, row)), (0, 0))
        # La rete è un piano verticale: dai pali della foto (cima e base) ai pali del disegno.
        lt, lb, rt, rb = net
        dst = [at(-6.385, 0, 1.07), at(-6.385, 0, 0), at(6.385, 0, 1.07), at(6.385, 0, 0)]
        Hn = homog(dst, [lt, lb, rt, rb]); Hn /= Hn[2, 2]
        n = Image.fromarray(a).transform((W, H), Image.PERSPECTIVE, tuple(Hn.flatten()[:8]), Image.BICUBIC).convert("RGBA")
        mask = Image.new("L", (W, H), 0)
        ImageDraw.Draw(mask).polygon([dst[0], dst[2], dst[3], dst[1]], fill=255)
        # Della rete si tiene solo il più scuro del terreno (maglie, pali, bordo in basso): quello che si vede
        # attraverso le maglie (terreno e linee della foto) lascia vedere il terreno qui sotto. Il nastro bianco
        # in cima resta intero.
        lum = np.asarray(n.convert("L")).astype(float)
        ground = float(np.median(lum[np.asarray(mask) > 0]))
        alpha = np.clip((ground + 6 - lum) / 45, 0, 1)
        top = max(dst[0][1], dst[2][1]); tape = top + 0.12 * (dst[1][1] - dst[0][1])
        alpha[:max(0, int(round(tape))), :] = 1
        alpha = Image.fromarray((alpha * 255).astype(np.uint8))
        img.paste(n, (0, 0), Image.fromarray(np.minimum(np.asarray(mask), np.asarray(alpha))))
    w, h = WIDTH, round(img.height * WIDTH / img.width)
    return img.convert("RGB").resize((w, h), Image.LANCZOS)


def find(base):
    for ext in (".webp", ".jpg", ".jpeg", ".png"):
        if (base.parent / (base.name + ext)).exists():
            return base.parent / (base.name + ext)
    sys.exit(f"manca {base}.*")


def figure(src, height_m, ball_side=None):
    """La figura ritagliata e le sue misure, in metri rispetto ai piedi (x verso destra di chi guarda, z in su)."""
    im = Image.open(src).convert("RGBA")
    al = np.asarray(im.getchannel("A")) > 40
    ys, xs = np.where(al)
    x0, x1, y0, y1 = xs.min(), xs.max() + 1, ys.min(), ys.max() + 1
    im = im.crop((x0, y0, x1, y1)); al = al[y0:y1, x0:x1]
    h = al.shape[0]
    # Il centro del corpo: la mediana della fascia del busto (dal 30 al 55% dell'altezza, dall'alto).
    band = al[int(h * 0.30):int(h * 0.55)]
    cx = float(np.median(np.where(band)[1]))
    # La racchetta (o la palla di chi lancia): i pixel più lontani dal corpo, sopra le ginocchia, dalla parte del colpo.
    # Per chi lancia la palla è in mano, sopra la vita: il cesto (in basso, dall'altra parte) non conta.
    upper = al[:int(h * (0.55 if ball_side else 0.75))]
    uy, ux = np.where(upper)
    side = ball_side or (1 if (ux.max() - cx) > (cx - ux.min()) else -1)
    far = ux > cx + 0.82 * (ux.max() - cx) if side > 0 else ux < cx - 0.82 * (cx - ux.min())
    hx, hy = float(ux[far].mean()), float(uy[far].mean())
    m = height_m / h
    return im, {
        "anchor": round(cx / im.width, 4), "height": height_m,
        "hitDx": round((hx - cx) * m * 1.5, 3), "hitZ": round((h - hy) * m, 3),
    }


def main():
    src = Path(sys.argv[1]).expanduser()
    OUT.mkdir(parents=True, exist_ok=True)
    # Il campo intero: le linee misurate danno la prospettiva della foto.
    full = find(src / "campo-intero")
    Hf = src / "campo-intero.npy"
    subprocess.run([sys.executable, "-I", str(HERE / "fit2.py"), str(full), str(Hf)], check=True)
    court(full, np.load(Hf), False, "edge").save(OUT / "campo-intero.webp", quality=82, method=6)
    # Il mezzo campo: la metà vicina e la rete rimessa al suo posto.
    half = find(src / "campo-mezzo")
    cfg = json.loads((src / "campo-mezzo.json").read_text())
    Hh = src / "campo-mezzo.npy"
    subprocess.run([sys.executable, "-I", str(HERE / "fit_mezzo.py"), str(half), str(Hh),
                    str(cfg["fondo"]), str(cfg["servizio"]), str(cfg["da"])], check=True)
    court(half, np.load(Hh), True, "lati", net=[tuple(p) for p in cfg["rete"]]).save(OUT / "campo-mezzo.webp", quality=82, method=6)
    # Le figure.
    meta = {}
    for key, hm in FIGURES.items():
        # Chi lancia: visto di fronte ha la palla a sinistra di chi guarda, visto da dietro a destra (come nel disegno).
        ball = (-1 if key.startswith("lontano") else 1) if key.endswith("lancia") else None
        im, info = figure(src / "figure" / f"{key}.png", hm, ball)
        w = 384; im = im.resize((w, round(im.height * w / im.width)), Image.LANCZOS)
        im.save(OUT / f"{key}.webp", quality=85, method=6)
        meta[key] = info
        print(key, info)
    (OUT / "figure.json").write_text(json.dumps(meta, indent=1) + "\n")
    total = sum(f.stat().st_size for f in OUT.iterdir())
    print(f"{OUT.relative_to(ROOT)}: {total // 1024} KB")


if __name__ == "__main__":
    main()
