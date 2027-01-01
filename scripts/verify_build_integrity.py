#!/usr/bin/env python3
"""Verify official wrapper checksums and, optionally, the expected release certificate."""
import argparse
import hashlib
import os
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
# https://gradle.org/release-checksums/ — 9.6.1 distribution and matching wrapper.
DISTRIBUTION = '9c0f7faeeb306cb14e4279a3e084ca6b596894089a0638e68a07c945a32c9e14'
WRAPPER = '497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7'


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def wrapper():
    folder = ROOT / 'gradle/wrapper'
    require(hashlib.sha256((folder / 'gradle-wrapper.jar').read_bytes()).hexdigest() == WRAPPER,
            'Unexpected Gradle wrapper JAR checksum')
    properties = dict(line.split('=', 1) for line in (folder / 'gradle-wrapper.properties').read_text().splitlines() if '=' in line and not line.startswith('#'))
    require(properties.get('distributionUrl') == r'https\://services.gradle.org/distributions/gradle-9.6.1-bin.zip', 'Unexpected Gradle distribution URL')
    require(properties.get('distributionSha256Sum') == DISTRIBUTION, 'Unexpected Gradle distribution checksum')
    for workflow in (ROOT / '.github/workflows').glob('*.yml'):
        for action in re.findall(r'(?m)^\s*(?:-\s*)?uses:\s*(\S+)', workflow.read_text()):
            require(re.fullmatch(r'[^@]+@[a-f0-9]{40}', action) is not None, f'Unpinned action: {action}')
        # Artifact upload/download names are under "with:", unlike display labels.
        for name in re.findall(r'(?m)^ {10}name: (\S[^\n]*)$', workflow.read_text()):
            # Ignore GitHub expressions when checking literal name characters.
            literal = re.sub(r'\$\{\{.*?\}\}', '', name)
            require(literal == literal.lower(), f'Artifact name must be lowercase: {name}')
    print('OK: official Gradle wrapper, pinned distribution and action commits')
    print('OK: lowercase workflow artifact names')


def normalize(value):
    return re.sub(r'[:\s]', '', value).lower()


def certificate(path, expected):
    text = path.read_text(encoding='utf-8')
    digests = re.findall(r'(?m)^Signer #\d+ certificate SHA-256 digest:\s*([0-9A-Fa-f:]+)\s*$', text)
    require(len(digests) == 1, 'Expected exactly one APK signing certificate')
    actual = normalize(digests[0])
    require(re.fullmatch(r'[0-9a-f]{64}', actual) is not None, 'Invalid certificate digest')
    if expected:
        require(re.fullmatch(r'[0-9a-f]{64}', normalize(expected)) is not None, 'Invalid EXPECTED_APK_CERT_SHA256')
        require(actual == normalize(expected), 'Release signing certificate does not match the pinned fingerprint')
        print('OK: expected APK signing certificate matches')
    else:
        print('::warning::EXPECTED_APK_CERT_SHA256 not configured; APK signature verified, but identity not independently pinned.')
    print('APK certificate SHA-256: ' + actual)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--certificate', type=Path)
    args = parser.parse_args()
    if args.certificate:
        certificate(args.certificate, os.environ.get('EXPECTED_APK_CERT_SHA256', ''))
    else:
        wrapper()
