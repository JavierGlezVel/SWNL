"""Arranque del entorno local de SWNL en Windows."""

import argparse
import json
import os
from pathlib import Path
import shutil
import socket
import subprocess
import sys
from urllib.parse import urlparse

from check_authentication import check_device
from check_authentication import check_services


ROOT = Path(__file__).resolve().parents[1]

SUPABASE_VERSION = "supabase@3.2.0"

PORT_OFFSETS = {
    "SUPABASE_DB_SHADOW_PORT": 0,
    "SUPABASE_API_PORT": 1,
    "SUPABASE_DB_PORT": 2,
    "SUPABASE_STUDIO_PORT": 3,
    "SUPABASE_LOCAL_SMTP_PORT": 4,
    "SUPABASE_ANALYTICS_PORT": 7,
    "SUPABASE_DB_POOLER_PORT": 9,
}


def execute(command):
    return subprocess.run(
        command,
        cwd=ROOT,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )


def require_success(command, message):
    result = execute(command)

    if result.returncode != 0:
        raise RuntimeError(message)

    return result.stdout


def configure_ports(base_port):
    for name, offset in PORT_OFFSETS.items():
        os.environ[name] = str(
            base_port + offset
        )


def check_ports(base_port):
    for offset in PORT_OFFSETS.values():
        port = base_port + offset

        with socket.socket(
            socket.AF_INET,
            socket.SOCK_STREAM,
        ) as connection:

            if hasattr(socket, "SO_EXCLUSIVEADDRUSE"):
                connection.setsockopt(
                    socket.SOL_SOCKET,
                    socket.SO_EXCLUSIVEADDRUSE,
                    1,
                )

            try:
                connection.bind(
                    ("0.0.0.0", port)
                )

            except OSError:
                raise RuntimeError(
                    f"El puerto {port} no esta disponible. "
                    "Comprueba los puertos reservados "
                    "o utiliza --base-port 44320."
                )

    print(
        "PASS: puertos locales disponibles"
    )


def find_adb():
    local_app_data = os.environ.get(
        "LOCALAPPDATA",
        "",
    )

    adb = (
        Path(local_app_data)
        / "Android"
        / "Sdk"
        / "platform-tools"
        / "adb.exe"
    )

    if adb.is_file():
        return str(adb)

    executable = shutil.which("adb")

    if executable:
        return executable

    raise RuntimeError(
        "No se ha encontrado ADB."
    )


def main():
    parser = argparse.ArgumentParser()

    parser.add_argument(
        "--base-port",
        type=int,
        default=45320,
    )

    parser.add_argument(
        "--device",
        default="emulator-5554",
    )

    parser.add_argument(
        "--stop",
        action="store_true",
    )

    args = parser.parse_args()

    if not 1024 <= args.base_port <= 65526:
        raise RuntimeError(
            "El puerto base no es valido."
        )

    os.chdir(ROOT)

    configure_ports(
        args.base_port
    )

    api_port = args.base_port + 1
    studio_port = args.base_port + 3
    mailpit_port = args.base_port + 4

    npx = (
        shutil.which("npx.cmd")
        or shutil.which("npx")
    )

    if not npx:
        raise RuntimeError(
            "No se ha encontrado npx."
        )

    docker = shutil.which("docker")

    if not docker:
        raise RuntimeError(
            "No se ha encontrado Docker."
        )

    supabase = [
        npx,
        "--yes",
        SUPABASE_VERSION,
    ]

    require_success(
        [
            docker,
            "info",
            "--format",
            "{{.ServerVersion}}",
        ],
        "Docker no esta preparado. Abre Docker Desktop.",
    )

    print("PASS: Docker funcionando")

    if args.stop:
        require_success(
            supabase + ["stop"],
            "No se ha podido detener Supabase.",
        )

        print(
            "Supabase detenido. "
            "Los datos locales se conservan."
        )

        return

    adb = find_adb()

    check_device(
        adb,
        args.device,
    )

    status_command = supabase + [
        "status",
        "--output",
        "json",
    ]

    status = execute(
        status_command
    )

    if status.returncode != 0:
        check_ports(
            args.base_port
        )

        print("Iniciando Supabase...", flush=True)

        require_success(
            supabase + ["start"],
            "Supabase no ha podido arrancar. "
            "Revisa Docker Desktop y los puertos.",
        )

    status_output = require_success(
        status_command,
        "No se ha podido consultar Supabase.",
    )

    configuration = json.loads(
        status_output
    )

    current_api = configuration.get(
        "API_URL",
        "",
    )

    if current_api:
        if urlparse(current_api).port != api_port:
            raise RuntimeError(
                "Supabase esta usando otros puertos. "
                "Detenlo y vuelve a iniciar "
                "con el puerto base elegido."
            )

    print("PASS: Supabase iniciado")

    check_services(
        api_port,
        mailpit_port,
        configuration["PUBLISHABLE_KEY"],
    )

    require_success(
        [
            sys.executable,
            str(
                ROOT
                / "scripts"
                / "configure_supabase.py"
            ),
            "--local",
        ],
        "No se ha podido configurar SWNL.",
    )

    print(
        "PASS: configuracion publica actualizada"
    )

    require_success(
        [
            adb,
            "-s",
            args.device,
            "reverse",
            "tcp:54321",
            f"tcp:{api_port}",
        ],
        "No se ha podido crear el tunel API.",
    )

    require_success(
        [
            adb,
            "-s",
            args.device,
            "reverse",
            "tcp:45324",
            f"tcp:{mailpit_port}",
        ],
        "No se ha podido crear el tunel Mailpit.",
    )

    print(
        "PASS: tuneles ADB configurados"
    )

    mappings = require_success(
        [
            adb,
            "-s",
            args.device,
            "reverse",
            "--list",
        ],
        "No se han podido consultar los tuneles.",
    )

    if f"tcp:54321 tcp:{api_port}" not in mappings:
        raise RuntimeError(
            "El tunel API no coincide."
        )

    if f"tcp:45324 tcp:{mailpit_port}" not in mappings:
        raise RuntimeError(
            "El tunel Mailpit no coincide."
        )

    print()
    print("=" * 45)
    print("ENTORNO SWNL PREPARADO")
    print("=" * 45)

    print(
        f"API: http://127.0.0.1:{api_port}"
    )

    print(
        f"Studio: http://127.0.0.1:{studio_port}"
    )

    print(
        f"Mailpit: http://127.0.0.1:{mailpit_port}"
    )

    print(
        "Mailpit desde Android: "
        "http://127.0.0.1:45324"
    )

    print()
    print(
        r"Ejecuta: .\kotlin.bat run -m androidApp"
    )


if __name__ == "__main__":
    try:
        main()

    except Exception as error:
        raise SystemExit(
            f"ERROR: {error}"
        )