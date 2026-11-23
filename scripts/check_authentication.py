"""Comprobación del entorno local de autenticación de SWNL.

Este script no automatiza la interfaz Compose.

Comprueba:
- dispositivo Android conectado;
- aplicación SWNL instalada;
- Supabase local accesible;
- Mailpit accesible;
- túnel ADB hacia la API;
- túnel ADB hacia Mailpit.

Uso en Windows:

py scripts/check_authentication.py RUTA_ADB emulator-5554
"""

import json
import os
import subprocess
import sys
import urllib.error
import urllib.request


if len(sys.argv) != 3:
    raise SystemExit(
        "Uso: check_authentication.py RUTA_ADB SERIAL_DISPOSITIVO"
    )


adb = sys.argv[1]
serial = sys.argv[2]


def run(*args):
    return subprocess.check_output(
        [
            adb,
            "-s",
            serial,
            *args,
        ],
        text=True,
    ).strip()


def check_device():
    output = subprocess.check_output(
        [
            adb,
            "devices",
        ],
        text=True,
    )

    expected = (
        serial
        + "\tdevice"
    )

    if expected not in output:
        raise AssertionError(
            f"El dispositivo {serial} no está disponible mediante ADB."
        )

    print(
        "PASS: dispositivo Android conectado"
    )


def check_app():
    packages = run(
        "shell",
        "pm",
        "list",
        "packages",
        "com.app.swnl",
    )

    if "package:com.app.swnl" not in packages:
        raise AssertionError(
            "SWNL no está instalada en el dispositivo."
        )

    print(
        "PASS: SWNL instalada"
    )


def check_reverse():
    output = run(
        "reverse",
        "--list",
    )

    if (
        "tcp:54321 tcp:55321"
        not in output
        and
        "tcp:54321 tcp:54321"
        not in output
    ):
        raise AssertionError(
            "No existe el túnel ADB hacia la API de Supabase."
        )

    print(
        "PASS: túnel ADB hacia Supabase"
    )

    if (
        "tcp:55324 tcp:55324"
        in output
        or
        "tcp:54324 tcp:54324"
        in output
    ):
        print(
            "PASS: túnel ADB hacia Mailpit"
        )
    else:
        print(
            "INFO: Mailpit no tiene túnel ADB. "
            "Solo es necesario si quieres abrirlo desde el emulador."
        )


def find_supabase():
    candidates = [
        "http://127.0.0.1:55321",
        "http://127.0.0.1:54321",
    ]

    for url in candidates:
        try:
            request = urllib.request.Request(
                url + "/auth/v1/health",
                method="GET",
            )

            with urllib.request.urlopen(
                request,
                timeout=3,
            ) as response:
                if response.status < 500:
                    print(
                        f"PASS: Supabase accesible en {url}"
                    )
                    return url

        except urllib.error.HTTPError as error:
            if error.code < 500:
                print(
                    f"PASS: Supabase accesible en {url}"
                )
                return url

        except (
            urllib.error.URLError,
            TimeoutError,
        ):
            pass

    raise AssertionError(
        "No se puede acceder a Supabase local."
    )


def find_mailpit():
    candidates = [
        "http://127.0.0.1:55324",
        "http://127.0.0.1:54324",
    ]

    for url in candidates:
        try:
            with urllib.request.urlopen(
                url + "/api/v1/messages",
                timeout=3,
            ) as response:

                data = json.load(
                    response
                )

                if "messages" in data:
                    print(
                        f"PASS: Mailpit accesible en {url}"
                    )
                    return url

        except (
            urllib.error.URLError,
            TimeoutError,
            json.JSONDecodeError,
        ):
            pass

    raise AssertionError(
        "No se puede acceder a Mailpit."
    )


def main():
    print(
        "Comprobando entorno de autenticación de SWNL..."
    )

    check_device()
    check_app()
    check_reverse()
    find_supabase()
    find_mailpit()

    print()
    print(
        "PASS: infraestructura local de autenticación preparada"
    )


if __name__ == "__main__":
    main()