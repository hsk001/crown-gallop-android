import os, sys, math
from PIL import Image, ImageDraw

P = sys.argv[1]
BG_TOP = (14, 34, 28, 255)
BG_BOT = (6, 14, 12, 255)
GOLD   = (240, 190, 84, 255)
GOLD_D = (122, 77, 18, 255)
TEAL   = (49, 201, 163, 255)
TEAL_D = (30, 130, 106, 255)
GEM    = (120, 255, 214, 255)

CROWN = [(0.08,0.30),(0.30,0.55),(0.50,0.15),(0.70,0.55),(0.92,0.30),(0.84,0.72),(0.16,0.72)]
GEMS  = [(0.08,0.30),(0.50,0.15),(0.92,0.30)]

def draw_crown(img, cx, cy, s, ss):
    d = ImageDraw.Draw(img)
    def P_(x, y): return ((cx + (x-0.5)*s)*ss, (cy + (y-0.5)*s)*ss)
    d.polygon([P_(x,y) for x,y in CROWN], fill=GOLD, outline=GOLD_D, width=max(1,int(0.012*s*ss)))
    a, b = P_(0.16,0.72), P_(0.84,0.86)
    d.rounded_rectangle([a[0],a[1],b[0],b[1]], radius=int(0.03*s*ss), fill=GOLD_D)
    r = 0.055*s*ss
    for gx,gy in GEMS:
        x,y = P_(gx,gy)
        d.ellipse([x-r,y-r,x+r,y+r], fill=GEM, outline=GOLD_D, width=max(1,int(0.01*s*ss)))

def hop_arc(img, size, ss, k, p0=(0.14,0.80), p2=(0.86,0.80), apex=0.60):
    """Knight-hop parabola in unit coords, scaled by k about the centre. Dashed, with dots and tour squares."""
    d = ImageDraw.Draw(img)
    T = lambda u, v: ((0.5 + (u-0.5)*k)*size*ss, (0.5 + (v-0.5)*k)*size*ss)
    ctrl = (0.5, 2*apex - p0[1])
    def bez(t):
        x = (1-t)**2*p0[0] + 2*(1-t)*t*ctrl[0] + t*t*p2[0]
        y = (1-t)**2*p0[1] + 2*(1-t)*t*ctrl[1] + t*t*p2[1]
        return x, y
    N = 90
    w = max(2, int(0.022*size*k*ss))
    for i in range(N):
        if i % 2: continue                      # dashed
        a = T(*bez(i/N)); b = T(*bez((i+1)/N))
        d.line([a[0], a[1], b[0], b[1]], fill=TEAL, width=w)
    for kk in range(1,6):                         # dots tapering along the hop
        x,y = T(*bez(kk/6))
        r = (0.020 - 0.0022*kk)*size*k*ss
        d.ellipse([x-r, y-r, x+r, y+r], fill=TEAL_D)
    q = 0.045*size*k*ss
    for u in (p0, p2):
        x,y = T(*u)
        d.rounded_rectangle([x-q, y-q, x+q, y+q], radius=q*0.25, fill=TEAL)

def gradient_bg(img, ss):
    W, H = img.size
    d = ImageDraw.Draw(img)
    for y in range(H):
        t = y / (H-1)
        c = tuple(int(BG_TOP[i]*(1-t)+BG_BOT[i]*t) for i in range(3)) + (255,)
        d.line([0,y,W,y], fill=c)

def render(size, painter, bg=False):
    ss = 4
    img = Image.new("RGBA", (size*ss, size*ss), (0,0,0,0))
    if bg:
        gradient_bg(img, ss)
    painter(img, size, ss)
    return img.resize((size,size), Image.LANCZOS)

def legacy_paint(size):
    def paint(img, size_, ss):
        hop_arc(img, size, ss, 1.0)
        draw_crown(img, size/2, size*0.40, size*0.40, ss)
    return paint

def foreground_paint(size):
    def paint(img, size_, ss):
        # content kept inside the 66/108 safe zone
        # inside the 66dp safe circle: every point, including the tour squares, stays within radius 0.31
        hop_arc(img, size, ss, 1.0, p0=(0.30,0.66), p2=(0.70,0.66), apex=0.53)
        draw_crown(img, size/2, size*0.36, size*0.34, ss)
    return paint

def round_of(sq):
    n = sq.size[0]
    m = Image.new("L", (n*4,n*4), 0)
    ImageDraw.Draw(m).ellipse([0,0,n*4-1,n*4-1], fill=255)
    m = m.resize((n,n), Image.LANCZOS)
    out = sq.copy(); out.putalpha(m); return out

dens = {"mdpi":(48,108),"hdpi":(72,162),"xhdpi":(96,216),"xxhdpi":(144,324),"xxxhdpi":(192,432)}
res = os.path.join(P, "app/src/main/res")
for name,(leg,fg) in dens.items():
    d = os.path.join(res, f"mipmap-{name}"); os.makedirs(d, exist_ok=True)
    sq = render(leg, legacy_paint(leg), bg=True)
    sq.convert("RGB").save(os.path.join(d,"ic_launcher.png"), optimize=True)
    round_of(sq).save(os.path.join(d,"ic_launcher_round.png"), optimize=True)
    render(fg, foreground_paint(fg), bg=False).save(os.path.join(d,"ic_launcher_foreground.png"), optimize=True)
store = render(512, legacy_paint(512), bg=True).convert("RGB")
os.makedirs(os.path.join(P,"store"), exist_ok=True)
store.save(os.path.join(P,"store/play_icon_512.png"), optimize=True)
print("written")
