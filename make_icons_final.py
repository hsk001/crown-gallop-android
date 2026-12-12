"""Final icon set for R1 (Regal Emerald, rounded square) generated from the game's theme colours."""
import os, sys
from PIL import Image, ImageDraw
from variants import gradient
from bg_queen_variants import place
from game_glyph_variants import QUEEN_SOLID, KNIGHT_SOLID
from theme_icons import theme_vars, palette, HTML
from pathlib import Path

PAL = palette(theme_vars(open(HTML, encoding="utf-8").read())["emerald"])
SS = 3

def background(S, shape):
    W = S*SS
    img = Image.new("RGBA", (W, W), (0,0,0,0))
    gradient(img, PAL)
    d = ImageDraw.Draw(img)
    if shape == "circle":
        d.ellipse([0.03*W,0.03*W,W-0.03*W,W-0.03*W], outline=PAL["acc"], width=int(0.05*W))
    else:
        m = 0.04*W
        d.rounded_rectangle([m,m,W-m,W-m], radius=0.20*W, outline=PAL["acc"], width=int(0.05*W))
    return img

def content(img, S, scale=1.0):
    place(img, S, SS, QUEEN_SOLID, 0.5, 0.50, 0.82*scale, PAL["gold"], alpha=0.40)
    place(img, S, SS, KNIGHT_SOLID, 0.5, 0.58, 0.56*scale, PAL["gold"], shadow=PAL["goldd"])

def finish(img, S):
    return img.resize((S,S), Image.LANCZOS).convert("RGBA")

def full(S, shape):
    """Complete icon: background, queen, knight, border, with the mask for the shape."""
    img = background(S, shape)
    content(img, S)
    W = S*SS
    mask = Image.new("L", (W,W), 0)
    if shape == "circle":
        ImageDraw.Draw(mask).ellipse([0,0,W-1,W-1], fill=255)
    elif shape == "rounded":
        ImageDraw.Draw(mask).rounded_rectangle([0,0,W-1,W-1], radius=int(0.22*W), fill=255)
    else:
        mask.paste(255, [0,0,W,W])
    img.putalpha(mask)
    return finish(img, S)

def adaptive_bg(S):
    """Full-bleed background layer: the system masks it to the launcher's shape."""
    img = background(S, "rounded")
    return finish(img, S)

def adaptive_fg(S):
    """Foreground layer: queen and knight kept inside the 66/108 safe circle."""
    img = Image.new("RGBA", (S*SS, S*SS), (0,0,0,0))
    content(img, S, scale=0.60)
    return finish(img, S)

if __name__ == "__main__":
    root = Path(sys.argv[1])
    res = root/"app/src/main/res"
    dens = {"mdpi":(48,108),"hdpi":(72,162),"xhdpi":(96,216),"xxhdpi":(144,324),"xxxhdpi":(192,432)}
    for name,(leg,fg) in dens.items():
        d = res/f"mipmap-{name}"; d.mkdir(parents=True, exist_ok=True)
        full(leg, "square").save(d/"ic_launcher.png", optimize=True)
        full(leg, "circle").save(d/"ic_launcher_round.png", optimize=True)
        adaptive_bg(fg).save(d/"ic_launcher_background.png", optimize=True)
        adaptive_fg(fg).save(d/"ic_launcher_foreground.png", optimize=True)
    store = root/"store"; store.mkdir(parents=True, exist_ok=True)
    full(512, "square").convert("RGB").save(store/"play_icon_512.png", optimize=True)
    web = root/"web"; web.mkdir(parents=True, exist_ok=True)
    for s in (16,32,48,180,192,512):
        full(s, "rounded").save(web/f"icon-{s}.png", optimize=True)
    full(512, "rounded").save(web/"icon-512-rounded.png", optimize=True)
    print("done")
