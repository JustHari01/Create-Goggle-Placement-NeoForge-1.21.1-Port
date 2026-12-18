"""Fetch the exact public compile-time artifacts and verify SHA-512."""
from pathlib import Path
from urllib.request import urlopen
import hashlib
ROOT = Path(__file__).resolve().parent / ".deps"
ROOT.mkdir(exist_ok=True)
DEPS = [('create-1.21.1-6.0.10.jar', 'https://cdn.modrinth.com/data/LNytGWDc/versions/UjX6dr61/create-1.21.1-6.0.10.jar', '11cc8fc049d2f67f6548c7abfada6b82a3adb5c7ca410a742de04bbca76e03862c518721b88d806f6e6d768a4d68531fdb903a85859b25d1484d550cc7bafd4b'), ('curios-neoforge-9.6.1+1.21.1.jar', 'https://cdn.modrinth.com/data/vvuO3ImH/versions/8lywiRts/curios-neoforge-9.6.1%2B1.21.1.jar', 'da2b98fac6c9c01cddbc37e35392f9ba4ef430b580549297bfbff2f04632d31b63da66f5db281e28bc7828f7a0f31672c0a71008ac8f2f530fe43e78ae0c4bc0')]
for name, url, expected in DEPS:
    path = ROOT / name
    if path.exists() and hashlib.sha512(path.read_bytes()).hexdigest() == expected:
        continue
    with urlopen(url, timeout=90) as response:
        data = response.read()
    if hashlib.sha512(data).hexdigest() != expected:
        raise SystemExit("Checksum mismatch: " + name)
    path.write_bytes(data)
    print("Verified", name)
