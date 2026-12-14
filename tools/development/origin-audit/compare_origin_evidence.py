#!/usr/bin/env python3
"""Offline cross-check of the two historical VRSTK foundation evidence archives.
Does not contact repositories, execute dependencies, or grant build admission.
"""
import argparse
import collections
import hashlib
import json
from pathlib import Path
from zipfile import ZipFile

REPLAY_SHA = '6036b48385869db0cb84411e4dcd699d1d342f065b52a96cded56ae2ff971209'
ORIGIN_SHA = '3cb1c5ba85e7a5a7bfc2562727988a888ab4b7fe22a441f96c78c731685eabfa'
REPLAY_COMMIT = '2433421a31bbfa27223ec7c011d5442e667e3439'
ORIGIN_COMMIT = '653c331a9289e2e26ed69e72611abc2a57d45d28'


def require(condition, message):
    if not condition:
        raise ValueError(message)


def checked_archive(path, expected):
    with Path(path).open('rb') as stream:
        require(hashlib.file_digest(stream, 'sha256').hexdigest() == expected,
                'Archive hash mismatch: ' + str(path))
    return ZipFile(path)


def load(z, name):
    return json.loads(z.read(name))


def audit(replay, origin):
    require(replay.read('commit.txt').decode().strip() == REPLAY_COMMIT, 'Replay commit mismatch')
    require(origin.read('commit.txt').decode().strip() == ORIGIN_COMMIT, 'Origin commit mismatch')
    rows = load(origin, 'repository-origin.json')
    inventory = {r['coordinate'] + '/' + r['file']: r for r in rows}
    require(len(rows) == len(inventory) == 841, 'Origin inventory mismatch')
    require(all(r['status'] != 'MATCH' or r['expected'] == r.get('observed') for r in rows),
            'Inconsistent origin match')
    counts = collections.Counter(r['status'] for r in rows)
    require(dict(counts) == {'MATCH': 780, 'NOT_FOUND': 60, 'ERROR': 1}, 'Unexpected origin status')
    summary = {'origin': dict(counts), 'build_admitted': False, 'replay': {}}
    for scope, expected in [('baseline', 109), ('probe', 271)]:
        prefix = 'locked-replay/' + scope + '/'
        digests = load(replay, prefix + 'replay-sha256.json')
        require(len(digests) == expected, 'Unexpected replay inventory size')
        require(all(k in inventory and inventory[k]['expected'] == v for k, v in digests.items()),
                'Replay digest differs from origin inventory')
        artifacts = load(replay, prefix + 'external-artifacts.json')
        scoped_keys = {r['coordinate'] + '/' + r['name'] for group in artifacts.values() for r in group}
        require(scoped_keys == set(digests), 'Scope inventory differs from digest inventory')
        blocked = {k for k in digests if inventory[k]['status'] != 'MATCH'}
        summary['replay'][scope] = {
            'files': len(digests), 'origin_matched': len(digests) - len(blocked),
            'blocked_files': len(blocked),
            'blocked_by_scope': {s: len({r['coordinate'] + '/' + r['name'] for r in group} & blocked)
                                 for s, group in artifacts.items()
                                 if {r['coordinate'] + '/' + r['name'] for r in group} & blocked},
            'unresolved_inventory_outside_replay': sorted(k for k, r in inventory.items()
                if r['status'] != 'MATCH' and k not in digests and (scope == 'probe' or r['baseline']))
        }
    return summary


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('replay_zip')
    parser.add_argument('origin_zip')
    args = parser.parse_args()
    with checked_archive(args.replay_zip, REPLAY_SHA) as replay, checked_archive(args.origin_zip, ORIGIN_SHA) as origin:
        print(json.dumps(audit(replay, origin), indent=2, sort_keys=True))


if __name__ == '__main__':
    main()
