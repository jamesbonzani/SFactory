"""Builds the modpack: python build.py [update] [jar=our mod, if not the one in build/libs]

Reads mods.txt, and writes build/<name>.mrpack with our jar (build it first with gradlew build) and overrides/.
Versions are kept in lock.json, so that a tested pack stays as it is; "update" looks for newer ones.
Jars are downloaded to build/mods, to check them and to run the pack.
"""
import hashlib, json, subprocess, sys, urllib.parse, zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
PROPS = dict(line.split('=', 1) for line in (HERE.parent / 'gradle.properties').read_text('utf-8').splitlines()
             if '=' in line and not line.startswith('#'))
MC, NEO = PROPS['minecraft_version'], PROPS['neo_version']
NAME, VERSION = 'SFactory Pack', '0.1.0'
LOCK, OUT = HERE / 'lock.json', HERE / 'build'


def get(url):  # curl, because Python on Windows does not know every certificate root
    return subprocess.run(['curl', '-sSfL', '--retry', '3', '-A', 'sfactory-pack-builder', url], check=True, capture_output=True).stdout


def api(path, **query):
    return json.loads(get('https://api.modrinth.com/v2/' + path + ('?' + urllib.parse.urlencode(query) if query else '')))


def resolve():
    """The newest version of every mod, and of all the libraries they need."""
    wanted = [line.split() for line in (HERE / 'mods.txt').read_text('utf-8').splitlines() if line and line[0] != '#']
    queue = [(w[0], 'client' in w[1:], None) for w in wanted]
    mods = {}
    while queue:
        project, client, version_id = queue.pop(0)
        info = api('project/' + project)
        known = mods.get(info['id'])
        if known:
            if known['client'] and not client:  # a library both sides need
                known['client'] = False
                queue += [(d, False, None) for d in known['needs']]
            continue
        versions = [api('version/' + version_id)] if version_id else api(f'project/{project}/version', game_versions=json.dumps([MC]), loaders='["neoforge"]')
        if not versions:
            sys.exit(f'{project} has no version for {MC}')
        v = versions[0]
        file = next((f for f in v['files'] if f['primary']), v['files'][0])
        needs = [d for d in v['dependencies'] if d['dependency_type'] == 'required' and d['project_id']]
        mods[info['id']] = {'slug': info['slug'], 'version': v['version_number'], 'client': client, 'file': file['filename'], 'url': file['url'],
                            'size': file['size'], 'sha1': file['hashes']['sha1'], 'sha512': file['hashes']['sha512'], 'needs': [d['project_id'] for d in needs],
                            'incompatible': [d['project_id'] for d in v['dependencies'] if d['dependency_type'] == 'incompatible']}
        queue += [(d['project_id'], client, None) for d in needs]
    for m in mods.values():
        for other in m['incompatible']:
            if other in mods:
                sys.exit(f"{m['slug']} does not work with {mods[other]['slug']}")
    return sorted(mods.values(), key=lambda m: m['slug'])


if 'update' in sys.argv or not LOCK.exists():
    LOCK.write_text(json.dumps(resolve(), indent=1) + '\n', 'utf-8', newline='\n')
mods = json.loads(LOCK.read_text('utf-8'))

(OUT / 'mods').mkdir(parents=True, exist_ok=True)
for m in mods:
    jar = OUT / 'mods' / m['file']
    if not jar.exists():
        jar.write_bytes(get(m['url']))
    if hashlib.sha512(jar.read_bytes()).hexdigest() != m['sha512']:
        sys.exit(f'{jar.name} is not the file Modrinth lists')
for jar in (OUT / 'mods').iterdir():
    if jar.name not in {m['file'] for m in mods}:
        jar.unlink()

own = Path(next((a[4:] for a in sys.argv if a.startswith('jar=')), HERE.parent / 'build/libs' / f"{PROPS['mod_id']}-{PROPS['mod_version']}.jar"))
if not own.exists():
    sys.exit(f'{own} is missing: run gradlew build')
index = {'formatVersion': 1, 'game': 'minecraft', 'versionId': VERSION, 'name': NAME,
         'dependencies': {'minecraft': MC, 'neoforge': NEO},
         'files': [{'path': 'mods/' + m['file'], 'hashes': {'sha1': m['sha1'], 'sha512': m['sha512']}, 'fileSize': m['size'], 'downloads': [m['url']],
                    'env': {'client': 'required', 'server': 'unsupported' if m['client'] else 'required'}} for m in mods]}
pack = OUT / f'{NAME}-{VERSION}.mrpack'
with zipfile.ZipFile(pack, 'w', zipfile.ZIP_DEFLATED) as z:
    z.writestr('modrinth.index.json', json.dumps(index, indent=1))
    z.write(own, 'overrides/mods/' + own.name)
    for f in (HERE / 'overrides').rglob('*'):
        if f.is_file():
            z.write(f, f.relative_to(HERE).as_posix())
print(f"{pack}: {len(mods)} mods, {sum(m['size'] for m in mods) // 10**6} MB")
