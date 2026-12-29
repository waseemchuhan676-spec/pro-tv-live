#!/usr/bin/env python3
"""Download verified official channel logos and bundle them into assets/logos/<id>.jpg.
Sources: official YouTube channel avatar (yt_ids.json / overrides below) or the
official site's own icon/og:image. Social/Videos cards keep own icons (no logo)."""
import io, json, os, urllib.request
from PIL import Image, ImageFilter, ImageEnhance

BASE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(BASE, "app/src/main/assets/logos")
os.makedirs(OUT, exist_ok=True)
H = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36"}

# id -> (logo_url, source_note) for channels without a YouTube avatar in yt_ids.json
OVERRIDES = {
 30: ("https://commons.wikimedia.org/wiki/Special:FilePath/Green%20Entertainment.jpg?width=554", "channel logo file (YT channel deleted Dec 2026)"),
 40: ("https://www.wavespb.com/assets/images/fav_wave.png", "official WAVES site icon"),
 41: ("https://www.google.com/s2/favicons?domain=mxplayer.in&sz=256", "official MX Player domain icon"),
 76: ("https://www.google.com/s2/favicons?domain=pinkfong.com&sz=256", "official Pinkfong domain icon (YT avatar 403)"),
 42: ("https://www.google.com/s2/favicons?domain=zee5.com&sz=256", "official ZEE5 domain icon"),
 43: ("https://www.google.com/s2/favicons?domain=sports.ptv.com.pk&sz=256", "official PTV Sports domain icon"),
 44: ("https://tamashaweb.com/images/fav.png?v=1", "official Tamasha site icon"),
 45: ("https://www.tapmad.com/favicon.ico", "official Tapmad site icon"),
 46: ("https://assets.myco.io/public/generic/myco-white.png", "official Myco og:image logo"),
 47: ("https://prasarbharati.gov.in/wp-content/uploads/2024/03/cropped-Logo-192x192.png", "Prasar Bharati (parent) official logo"),
 50: ("https://www.bcci.tv/cms/images/gtykgr9m2ngt/6EwCnz0pWt7S6UJ13Uiuxi/05ac62da7af4593e023bc0ded912f79d/og_image_1200x630PX.png", "official BCCI og:image"),
 52: ("https://live.aryqtv.tv/assets/images/ary-qtv-logo.png", "official ARY Qtv logo file"),
 53: ("https://yt3.googleusercontent.com/ytc/AIdro_mDDP7Sz8CXDdWL2zO1KIPL5viwCeIsfNWgCRkZI8tCkaA=s900-c-k-c0x00ffffff-no-rj", "official Madani Channel YT avatar"),
 55: ("https://www.thenoor.tv/wp-content/uploads/2020/08/cropped-Noor-TV-Logo-New-192x192.png", "official Noor TV logo"),
 57: ("https://explore.org/apple-icon.png?apple-icon.3ppnw1gpyukub.png?dpl=5fd9aaf", "official explore.org icon"),
 58: ("https://www.montereybayaquarium.org/apple-touch-icon.png", "official aquarium icon"),
 59: ("https://nationalzoo.si.edu/themes/custom/tailwind_nzp/favicon.ico", "official Smithsonian Zoo icon"),
 66: ("https://www.google.com/s2/favicons?domain=learn.khanacademy.org&sz=256", "official Khan Academy Kids domain icon"),
 69: ("https://pbskids.org/_next/image?url=%2Fpuma%2Fimages%2Fpwa%2FPBSKidsLogo.png&w=1024&q=75", "official PBS KIDS logo"),
 81: ("https://yt3.googleusercontent.com/LETCke5ULI4rYpy5XgYAWVv2ecCbAFWTr-JB5UTaekLBaTjuFjDEx0FaJR67TqZ5fwN7DTtt=s900-c-k-c0x00ffffff-no-rj", "official NESCAFE Basement YT avatar"),
 89: ("https://yt3.googleusercontent.com/7rN5zt2T-HeajELujPl3Qt1mJRvxW2RBWnDw2Ch6gCKfYex-UwtURH1i1RTGk62XLKU0LiKO1w=s900-c-k-c0x00ffffff-no-rj", "official Euronews Travel YT avatar"),
108: ("https://yt3.googleusercontent.com/T0ySJfWZTjsxvPUZcRKYBtlzv-dSPH_Pg_RugwOXjEsBtsdAFZWTsraIyV0IMqmGSc0SbveV=s900-c-k-c0x00ffffff-no-rj", "official HUM Telefilms YT avatar"),
110: ("https://archive.org/offshoot_assets/apple-touch-icon.png", "official Internet Archive icon"),
111: ("https://www.plex.tv/wp-content/themes/plex/assets/img/favicons/plex-192.png", "official Plex icon"),
}
SKIP = {112, 113, 114, 115}  # Videos/Songs + Social: own icons, no third-party logo

def download(url):
    req = urllib.request.Request(url, headers=H)
    with urllib.request.urlopen(req, timeout=25) as r:
        return r.read()

def make_tile(data):
    im = Image.open(io.BytesIO(data))
    if getattr(im, "n_frames", 1) > 1:  # ico: pick largest frame
        best = None
        for i in range(im.n_frames):
            im.seek(i)
            if best is None or im.size[0] > best.size[0]:
                best = im.copy()
        im = best
    im = im.convert("RGBA")
    W, Hh = 384, 288
    # background: blurred fill of the logo itself, darkened
    bg = im.copy().convert("RGB")
    scale = max(W / bg.width, Hh / bg.height)
    bg = bg.resize((max(1, int(bg.width * scale)), max(1, int(bg.height * scale))))
    x = (bg.width - W) // 2; y = (bg.height - Hh) // 2
    bg = bg.crop((x, y, x + W, y + Hh)).filter(ImageFilter.GaussianBlur(18))
    bg = ImageEnhance.Brightness(bg).enhance(0.55)
    # mostly-white transparent logo (e.g. Myco) needs dark bg
    alpha = im.getchannel("A")
    if alpha.getextrema()[0] < 250:
        px = [p for p in im.getdata() if p[3] > 128]
        if px and sum(sum(p[:3]) / 3 for p in px) / len(px) > 200:
            bg = Image.new("RGB", (W, Hh), (10, 25, 60))
    fg = im.copy()
    scale = min(W / fg.width, Hh / fg.height)
    fg = fg.resize((max(1, int(fg.width * scale)), max(1, int(fg.height * scale))), Image.LANCZOS)
    bg.paste(fg, ((W - fg.width) // 2, (Hh - fg.height) // 2), fg)
    out = io.BytesIO()
    bg.save(out, "JPEG", quality=80)
    return out.getvalue(), im.size

def main():
    d = json.load(open(os.path.join(BASE, "app/src/main/assets/channels.json")))
    report = []
    for c in d["channels"]:
        cid = c["id"]
        if cid in SKIP:
            report.append((cid, c["name"], "skip-own-icon", ""))
            continue
        url, note = OVERRIDES.get(cid, (c.get("avatar", ""), "official YouTube avatar"))
        if not url:
            report.append((cid, c["name"], "NO-SOURCE", ""))
            continue
        try:
            data = download(url)
            jpg, src_size = make_tile(data)
            with open(os.path.join(OUT, f"{cid}.jpg"), "wb") as f:
                f.write(jpg)
            report.append((cid, c["name"], f"ok src={src_size} jpg={len(jpg)}", note))
        except Exception as e:
            report.append((cid, c["name"], f"FAIL {e}", note))
    for r in report:
        print(r)
    ok = sum(1 for r in report if r[2].startswith("ok"))
    print(f"TOTAL ok={ok} skip={sum(1 for r in report if r[2].startswith('skip'))} fail={sum(1 for r in report if not r[2].startswith(('ok','skip')))}")
    with open(os.path.join(BASE, "logo-sources.json"), "w") as f:
        json.dump([{"id": r[0], "name": r[1], "result": r[2], "source": r[3]} for r in report], f, indent=1)

if __name__ == "__main__":
    main()
