"""Generate small synthetic SAF fixtures. Uses Pillow on the build host only."""
import io
import sys
import zipfile
from pathlib import Path
from PIL import Image, ImageDraw

def image_bytes(letter, n, fmt, size):
    backgrounds = {"a": [(28, 40, 67), (18, 83, 91), (80, 31, 74)],
                   "b": [(87, 42, 23), (38, 63, 23), (37, 46, 99)]}
    img = Image.new("RGB", size, backgrounds[letter][n-1])
    d = ImageDraw.Draw(img)
    w, h = size
    d.rectangle((w//8, h//8, w*7//8, h*7//8), outline=(250, 204, 21), width=7)
    d.ellipse((w//4, h//4, w*3//4, h*3//4), fill=(240, 240, 240))
    d.polygon([(w//2,h//6), (w*5//6,h*5//6), (w//6,h*5//6)], fill=(12, 12, 15))
    d.text((w//9, h//9), f"VRSTK TEST {letter.upper()}-{n}", fill=(255,255,255))
    data = io.BytesIO()
    img.save(data, format=fmt)
    img.close()
    return data.getvalue()

def main():
    out = Path(sys.argv[1])
    out.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(out, "w", compression=zipfile.ZIP_DEFLATED) as z:
        for letter in ("a","b"):
            prefix = "VRSTK-SAF-" + letter.upper() + "/"
            for n, (extension, fmt, size) in enumerate(
                [("jpg","JPEG",(480,320)), ("png","PNG",(320,480)), ("webp","WEBP",(360,360))], 1):
                z.writestr(prefix+f"fixture-{letter}-{n:02d}.{extension}", image_bytes(letter,n,fmt,size))
            z.writestr(prefix+f"fixture-{letter}-note.txt", "Non-image SAF fixture.\n")
            z.writestr(prefix+f".fixture-{letter}-hidden.jpg", image_bytes(letter,1,"JPEG",(192,128)))
            z.writestr(prefix+f".trashed-1700000000-fixture-{letter}.jpg", image_bytes(letter,2,"JPEG",(192,128)))
    with zipfile.ZipFile(out) as z:
        assert len(z.namelist()) == 12 and z.testzip() is None
        for n in z.namelist():
            if n.endswith((".jpg",".png",".webp")):
                with Image.open(io.BytesIO(z.read(n))) as pic:
                    pic.load()
                    assert pic.width > 0 and pic.height > 0
    print(out, out.stat().st_size, "bytes; 12 files, 10 valid synthetic images")

if __name__ == "__main__":
    main()
