"""Comprobacion del entorno local de autenticacion de SWNL."""

import json
from pathlib import Path
import re
import subprocess
import sys
import urllib.request


ROOT = Path(__file__).resolve().parents[1]

HTTP = urllib.request.build_opener(
    urllib.request.ProxyHandler({})
)


def run(adb, serial, *args):
    return subprocess.check_output(
        [adb, "-s", serial, *args],
        text=True,
    ).strip()


def check_device(adb, serial):
    output = subprocess.check_output(
        [adb, "devices"],
        text=True,
    )

    devices = [
        line.split()
        for line in output.splitlines()
    ]

    if [serial, "device"] not in devices:
        raise RuntimeError(
            f"El dispositivo {serial} no esta conectado."
        )

    print("PASS: dispositivo Android conectado")


def check_app(adb, serial):
    packages = run(
        adb,
        serial,
        "shell",
        "pm",
        "list",
        "packages",
        "com.app.swnl",
    )

    if "package:com.app.swnl" not in packages.splitlines():
        raise RuntimeError(
            "SWNL no esta instalada."
        )

    print("PASS: SWNL instalada")


def check_reverse(adb, serial):
    output = run(
        adb,
        serial,
        "reverse",
        "--list",
    )

    mappings = {}

    for line in output.splitlines():
        parts = line.split()

        if len(parts) >= 2:
            local, remote = parts[-2:]

            if local.startswith("tcp:") and remote.startswith("tcp:"):
                mappings[int(local[4:])] = int(remote[4:])

    api_port = mappings.get(54321)

    if api_port is None:
        raise RuntimeError(
            "No existe el tunel ADB hacia Supabase."
        )

    print(
        f"PASS: tunel API 54321 -> {api_port}"
    )

    expected_mailpit = api_port + 3

    for emulator_port in (45324, 54324, 55324):
        if mappings.get(emulator_port) == expected_mailpit:
            print(
                f"PASS: tunel Mailpit "
                f"{emulator_port} -> {expected_mailpit}"
            )

            return api_port, expected_mailpit

    raise RuntimeError(
        "No existe un tunel Mailpit valido."
    )


def public_key():
    configuration = (
        ROOT
        / "shared"
        / "src"
        / "core"
        / "auth"
        / "SupabaseConfiguration.kt"
    )

    content = configuration.read_text(
        encoding="utf-8"
    )

    match = re.search(
        r'publicKey\s*=\s*"(sb_publishable_[A-Za-z0-9_-]+)"',
        content,
    )

    if not match:
        raise RuntimeError(
            "No se encuentra una clave publica valida."
        )

    return match.group(1)


def check_services(api_port, mailpit_port, key):
    api_url = (
        f"http://127.0.0.1:{api_port}"
    )

    request = urllib.request.Request(
        api_url + "/auth/v1/health",
        headers={
            "apikey": key,
        },
    )

    with HTTP.open(request, timeout=10) as response:
        if response.status != 200:
            raise RuntimeError(
                "Supabase Auth no responde correctamente."
            )

    print(
        f"PASS: Supabase accesible en {api_url}"
    )

    mailpit_url = (
        f"http://127.0.0.1:{mailpit_port}"
    )

    with HTTP.open(
        mailpit_url + "/api/v1/messages",
        timeout=10,
    ) as response:

        data = json.load(response)

        if "messages" not in data:
            raise RuntimeError(
                "Respuesta de Mailpit no valida."
            )

    print(
        f"PASS: Mailpit accesible en {mailpit_url}"
    )


def main():
    if len(sys.argv) != 3:
        raise SystemExit(
            "Uso: check_authentication.py "
            "RUTA_ADB SERIAL_DISPOSITIVO"
        )

    adb = sys.argv[1]
    serial = sys.argv[2]

    print(
        "Comprobando entorno de autenticacion de SWNL..."
    )

    check_device(adb, serial)
    check_app(adb, serial)

    api_port, mailpit_port = check_reverse(
        adb,
        serial,
    )

    check_services(
        api_port,
        mailpit_port,
        public_key(),
    )

    print()
    print(
        "PASS: infraestructura local de autenticacion preparada"
    )


if __name__ == "__main__":
    try:
        main()

    except Exception as error:
        raise SystemExit(
            f"ERROR: {error}"
        )