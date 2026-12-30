#!/usr/bin/env python3
"""Validate the production-jar dedicated server E2E log and GameTest report."""
import sys
import xml.etree.ElementTree as ET

EXPECTED_TESTS = 78


def main():
    if len(sys.argv) < 3:
        print("Usage: check_e2e_report.py <server-console.log> <junit.xml>", file=sys.stderr)
        return 2
    log_path, report_path = sys.argv[1], sys.argv[2]
    errors = []

    try:
        log = open(log_path, encoding="utf-8", errors="replace").read()
    except OSError as exc:
        print(f"FAIL: could not read server log {log_path}: {exc}")
        return 1

    required = [
        "Loading Minecraft 1.21.1 with Fabric Loader",
        "create 6.0.10.0+mc1.21.1",
        "Create 6.0.10.0 initializing!",
        "Started game test server",
        "GAME TESTS COMPLETE",
        f"All {EXPECTED_TESTS} required tests passed :)",
    ]
    for marker in required:
        if marker not in log:
            errors.append(f"missing expected log line: {marker}")

    forbidden = [
        "Mixin apply failed",
        "MixinTransformerError",
        "InjectionError",
        "Missing test structure",
        "Could not execute entrypoint",
        "Failed to start the minecraft server",
        "Game test server crashed",
        "NoClassDefFoundError",
    ]
    for marker in forbidden:
        if marker in log:
            errors.append(f"forbidden failure marker in log: {marker}")

    try:
        root = ET.parse(report_path).getroot()
    except (OSError, ET.ParseError) as exc:
        print(f"FAIL: could not read GameTest report {report_path}: {exc}")
        return 1

    cases = root.findall(".//testcase")
    failures = root.findall(".//failure") + root.findall(".//error")
    if len(cases) != EXPECTED_TESTS:
        errors.append(f"expected {EXPECTED_TESTS} GameTests, got {len(cases)}")
    if failures:
        names = ", ".join(case.attrib.get("name", "?") for case in cases if case.find("failure") is not None or case.find("error") is not None)
        errors.append(f"{len(failures)} failing GameTest(s): {names}")

    if errors:
        for error in errors:
            print(f"FAIL: {error}")
        return 1

    print("Production E2E check passed:")
    print(f"  jar tests: {len(cases)}/{EXPECTED_TESTS} GameTests on a clean Fabric dedicated server")
    print(f"  log: {log_path}")
    print(f"  report: {report_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
