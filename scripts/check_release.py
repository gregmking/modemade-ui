"""Check an app's built APKs (each of its skins, debug and release) before a release.

Run it from the app's folder:

    python3 modemade-ui/scripts/check_release.py com.gregmking.modemade.example

It checks what is actually inside the APKs:

- the application ID, version and Android versions, and that all releases have the same version
- the exact license texts of the skin, and none that only another skin has
- the permissions each release asks for, against tools/permissions.txt, plus tools/permissions-<skin>.txt for
  one skin's own. A library update can add one without any change in the app. If one is meant to be added or
  removed, change the list in the same change.

The skins are the ones in modemade.skins, in the app's gradle.properties. The app names the rest it ships: --notice for
a license text in every skin (<skin>:<file> for one skin), and --same <source>=<path in the APK> for a file that must
arrive unchanged.
"""
import argparse
import json
import os
import re
import subprocess
from pathlib import Path
from zipfile import ZipFile

LICENSES = Path(__file__).resolve().parent.parent / "licenses"
OWN = {
    "material": ("GoogleSansFlex-OFL.txt",),
    "nothing": ("Geist-OFL.txt", "Geist-Legacy-OFL.txt", "Lucide-ISC-MIT.txt"),
    "oneui": ("Figtree-OFL.txt",),
}
# Libraries can carry these texts too, so they are never counted as another skin's.
SHARED = {"material": ("Apache-2.0.txt", "MaterialKolor-MIT.txt"), "nothing": (), "oneui": ()}


def app_skins() -> list[str]:
    found = re.search(r"^modemade\.skins\s*=(.*)$", Path("gradle.properties").read_text(encoding="utf-8"), re.M)
    skins = [name.strip() for name in found.group(1).split(",") if name.strip()] if found else []
    if not skins:
        raise SystemExit("gradle.properties: no modemade.skins")
    for skin in skins:
        if skin not in OWN or skin not in SHARED:
            raise SystemExit(f"{skin}: add its license texts to OWN and SHARED in check_release.py")
    return skins


def aapt2() -> str:
    tools = [p for p in Path(os.environ["ANDROID_HOME"], "build-tools").glob("*/aapt2*") if p.stem == "aapt2"]
    if not tools:
        raise SystemExit("No aapt2 under ANDROID_HOME/build-tools")
    return str(max(tools, key=lambda p: [int(n) if n.isdigit() else 0 for n in p.parent.name.replace("-", ".").split(".")]))


def permission_list(skin: str) -> set[str]:
    files = [Path("tools/permissions.txt"), Path(f"tools/permissions-{skin}.txt")]
    if not files[0].is_file():
        raise SystemExit("Missing tools/permissions.txt")
    return {line.strip() for f in files if f.is_file() for line in f.read_text(encoding="utf-8").splitlines() if line.strip()}


def badging(tool: str, apk: Path) -> str:
    return subprocess.run([tool, "dump", "badging", str(apk)], check=True, capture_output=True, text=True, encoding="utf-8").stdout


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("application_id")
    parser.add_argument("--min-sdk", default="33")
    parser.add_argument("--notice", action="append", default=[])
    parser.add_argument("--same", action="append", default=[])
    args = parser.parse_args()
    tool = aapt2()
    versions = set()
    for skin in app_skins():
        others = {name: other for other in OWN if other != skin for name in OWN[other] if name not in OWN[skin] + SHARED[skin]}
        required = [LICENSES / name for name in OWN[skin] + SHARED[skin]]
        for notice in args.notice:
            only, _, name = notice.rpartition(":")
            if only and only not in OWN:
                raise SystemExit(f"--notice {notice}: no such skin")
            if only in ("", skin):
                required.append(Path(name))
        for build_type in ("debug", "release"):
            folder = Path("app/build/outputs/apk") / skin / build_type
            metadata = json.loads((folder / "output-metadata.json").read_text(encoding="utf-8"))
            expected = f"{args.application_id}.{skin}.debug" if build_type == "debug" else args.application_id
            if metadata["applicationId"] != expected:
                raise SystemExit(f"{folder}: expected {expected}, got {metadata['applicationId']}")
            if len(metadata["elements"]) != 1:
                raise SystemExit(f"{folder}: expected one APK, found {len(metadata['elements'])}")
            element = metadata["elements"][0]
            apk = folder / element["outputFile"]

            info = badging(tool, apk)
            package = re.search(r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", info, re.M)
            if package is None or package.group(1) != expected or int(package.group(2)) != element["versionCode"]:
                raise SystemExit(f"{apk}: its application ID or version isn't the one in output-metadata.json")
            if not re.search(rf"^(minSdkVersion|sdkVersion):'{args.min_sdk}'", info, re.M) or "targetSdkVersion:'37'" not in info:
                raise SystemExit(f"{apk}: unexpected Android versions")

            with ZipFile(apk) as archive:
                small = {archive.read(entry) for entry in archive.infolist() if entry.file_size < 100_000}
                for notice in required:
                    if notice.read_bytes() not in small:
                        raise SystemExit(f"{apk}: missing exact notice {notice.name}")
                # A text the app itself names for this skin belongs there, whoever else has it.
                named = {notice.read_bytes() for notice in required}
                for name, other in others.items():
                    text = (LICENSES / name).read_bytes()
                    if text in small and text not in named:
                        raise SystemExit(f"{apk}: has the {other} skin's notice {name}")
                for pair in args.same:
                    source, _, inside = pair.partition("=")
                    if archive.read(inside) != Path(source).read_bytes():
                        raise SystemExit(f"{apk}: {inside} differs from {source}")

            if build_type == "release":
                versions.add(package.groups()[1:])
                actual = set(re.findall(r"^uses-permission(?:-sdk-\d+)?: name='([^']+)'", info, re.M))
                wanted = permission_list(skin)
                if actual != wanted:
                    raise SystemExit(f"{apk}: permissions added {sorted(actual - wanted)}, removed {sorted(wanted - actual)}")
            print(f"{skin} {build_type}: {expected} {package.group(3)} ({package.group(2)}), {len(required)} notices")
    if len(versions) != 1:
        raise SystemExit(f"The releases have different versions: {versions}")


if __name__ == "__main__":
    main()
