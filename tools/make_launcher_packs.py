"""Makes the two files that a launcher imports: a profile with Minecraft, Fabric Loader, Fabric API, and the mod.

- originofspawns-modrinth.mrpack: for the Modrinth App, and for other launchers that read this format.
- originofspawns-curseforge.zip: for the CurseForge app.

Both files hold the jars of the mod and of Fabric API, so an import does not need a page of the mod on a store. The
versions come from gradle.properties. The script gets Fabric API from the Fabric Maven and checks its SHA-1.

The names have no version, so that a link to the latest release always works.

Run it from the root of the repository, after the build:

    python3 tools/make_launcher_packs.py            # writes the files to build/packs
    python3 tools/make_launcher_packs.py --test     # tests the writer with small jars, with no network
"""

import argparse
import hashlib
import io
import json
import os
import tempfile
import urllib.parse
import urllib.request
import zipfile

NAME = "On the Origin of Spawns"
AUTHOR = "Stiven Gjekaj"
SUMMARY = "Mobs evolve from how you kill them. This profile holds the mod and Fabric API."
MAVEN = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api"
MODRINTH_FILE = "originofspawns-modrinth.mrpack"
CURSEFORGE_FILE = "originofspawns-curseforge.zip"


def properties(path):
    values = {}
    with open(path, encoding="utf-8") as file:
        for line in file:
            key, found, value = line.strip().partition("=")
            if found and not key.startswith("#"):
                values[key.strip()] = value.strip()
    return values


def modrinth_index(versions):
    """Returns the index of the .mrpack format, version 1."""
    return {
        "formatVersion": 1,
        "game": "minecraft",
        "versionId": versions["mod_version"],
        "name": NAME,
        "summary": SUMMARY,
        "files": [],
        "dependencies": {
            "minecraft": versions["minecraft_version"],
            "fabric-loader": versions["loader_version"],
        },
    }


def curseforge_manifest(versions):
    """Returns the manifest of the CurseForge modpack format, version 1."""
    return {
        "minecraft": {
            "version": versions["minecraft_version"],
            "modLoaders": [{"id": "fabric-" + versions["loader_version"], "primary": True}],
        },
        "manifestType": "minecraftModpack",
        "manifestVersion": 1,
        "name": NAME,
        "version": versions["mod_version"],
        "author": AUTHOR,
        "files": [],
        "overrides": "overrides",
    }


def write_pack(path, index_name, index, jars):
    """Writes a pack: the index, and each jar in the mods folder of the overrides. The same input gives the same file."""
    entries = [(index_name, json.dumps(index, indent=2).encode())]
    entries += [("overrides/mods/" + name, data) for name, data in sorted(jars.items())]
    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as pack:
        for name, data in entries:
            pack.writestr(zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0)), data, zipfile.ZIP_DEFLATED)


def check_mod(data, version):
    """Stops when the jar is not the mod at this version."""
    with zipfile.ZipFile(io.BytesIO(data)) as jar:
        mod = json.loads(jar.read("fabric.mod.json"))
    if (mod["id"], mod["version"]) != ("originofspawns", version):
        raise SystemExit(f"The jar holds {mod['id']} {mod['version']}, not originofspawns {version}.")


def get(url):
    with urllib.request.urlopen(url, timeout=60) as answer:
        return answer.read()


def fabric_api(version):
    """Returns the name and the bytes of the Fabric API jar."""
    name = f"fabric-api-{version}.jar"
    url = f"{MAVEN}/{urllib.parse.quote(version)}/{urllib.parse.quote(name)}"
    data = get(url)
    if hashlib.sha1(data).hexdigest() != get(url + ".sha1").decode().split()[0]:
        raise SystemExit("The Fabric API jar does not agree with its SHA-1.")
    return name, data


def write_packs(out, versions, jars):
    os.makedirs(out, exist_ok=True)
    write_pack(os.path.join(out, MODRINTH_FILE), "modrinth.index.json", modrinth_index(versions), jars)
    write_pack(os.path.join(out, CURSEFORGE_FILE), "manifest.json", curseforge_manifest(versions), jars)


def test():
    versions = {"mod_version": "9.8.7", "minecraft_version": "1.2", "loader_version": "3.4"}
    jars = {"mod.jar": b"mod", "api.jar": b"api"}
    with tempfile.TemporaryDirectory() as out:
        write_packs(out, versions, jars)
        contents = []
        for name in (MODRINTH_FILE, CURSEFORGE_FILE):
            with zipfile.ZipFile(os.path.join(out, name)) as pack:
                assert pack.testzip() is None
                contents.append({entry: pack.read(entry) for entry in pack.namelist()})
    for content in contents:
        assert content["overrides/mods/mod.jar"] == b"mod" and content["overrides/mods/api.jar"] == b"api"
        assert len(content) == 3
    index = json.loads(contents[0]["modrinth.index.json"])
    assert index["versionId"] == "9.8.7" and index["dependencies"] == {"minecraft": "1.2", "fabric-loader": "3.4"}
    manifest = json.loads(contents[1]["manifest.json"])
    assert manifest["version"] == "9.8.7" and manifest["minecraft"]["version"] == "1.2"
    assert manifest["minecraft"]["modLoaders"] == [{"id": "fabric-3.4", "primary": True}]
    jar = io.BytesIO()
    with zipfile.ZipFile(jar, "w") as file:
        file.writestr("fabric.mod.json", json.dumps({"id": "originofspawns", "version": "1.0.0"}))
    check_mod(jar.getvalue(), "1.0.0")
    try:
        check_mod(jar.getvalue(), "1.0.1")
    except SystemExit:
        pass
    else:
        raise AssertionError("a jar of another version goes through")
    print("The test passed.")


def main():
    parser = argparse.ArgumentParser(description="Makes the launcher files of the mod.")
    parser.add_argument("--jar", help="the jar of the mod; the default is the jar of this version in build/libs")
    parser.add_argument("--out", default="build/packs", help="the folder for the files")
    parser.add_argument("--test", action="store_true", help="test the writer and make no file")
    args = parser.parse_args()
    if args.test:
        test()
        return
    versions = properties("gradle.properties")
    jar = args.jar or f"build/libs/originofspawns-{versions['mod_version']}.jar"
    with open(jar, "rb") as file:
        mod = file.read()
    check_mod(mod, versions["mod_version"])
    api_name, api = fabric_api(versions["fabric_api_version"])
    write_packs(args.out, versions, {os.path.basename(jar): mod, api_name: api})
    for name in (MODRINTH_FILE, CURSEFORGE_FILE):
        path = os.path.join(args.out, name)
        print(f"{path}: {os.path.getsize(path)} bytes")


if __name__ == "__main__":
    main()
