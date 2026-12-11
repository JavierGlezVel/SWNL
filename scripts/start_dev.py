"""Arranque del entorno Android local de SWNL (Python 3.11+)."""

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


def configured_ports(path, base_port=None):
    """Use the same literal ports as Supabase; environment offsets do not override TOML."""
    import tomllib
    with Path(path).open("rb") as source:
        config = tomllib.load(source)
    ports = {}
    for section in ("api", "db", "studio", "local_smtp", "analytics"):
        settings = config.get(section, {})
        if section != "db" and not settings.get("enabled", False):
            if section in ("api", "studio", "local_smtp"):
                raise RuntimeError(f"Activa [{section}] en supabase/config.toml para el entorno de desarrollo.")
            continue
        value = settings.get("port")
        if type(value) is not int or not 1024 <= value <= 65535:
            raise RuntimeError(f"Puerto invalido en [{section}] de supabase/config.toml.")
        ports[section] = value
    pooler = config.get("db", {}).get("pooler", {})
    if pooler.get("enabled", False):
        value = pooler.get("port")
        if type(value) is not int or not 1024 <= value <= 65535:
            raise RuntimeError("Puerto invalido en [db.pooler].")
        ports["pooler"] = value
    if len(set(ports.values())) != len(ports):
        raise RuntimeError("Hay puertos repetidos en supabase/config.toml.")
    if base_port is not None:
        offsets = {"api": 1, "db": 2, "studio": 3, "local_smtp": 4, "analytics": 7, "pooler": 9}
        if not 1024 <= base_port <= 65526 or any(ports[name] != base_port + offsets[name] for name in ports):
            raise RuntimeError("--base-port no coincide con supabase/config.toml. Edita el TOML o elimina esa opcion; no cambia los puertos del servidor.")
    return ports


def check_ports(ports):
    for port in ports.values():
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as connection:
            if hasattr(socket, "SO_EXCLUSIVEADDRUSE"):
                connection.setsockopt(socket.SOL_SOCKET, socket.SO_EXCLUSIVEADDRUSE, 1)
            try:
                connection.bind(("0.0.0.0", port))
            except OSError:
                raise RuntimeError(f"El puerto {port} no esta disponible. Libera el puerto o modifica supabase/config.toml de forma coherente.")
    print("PASS: puertos locales disponibles")


def find_adb():
    executable = shutil.which("adb")
    if executable:
        return executable
    filename = "adb.exe" if os.name == "nt" else "adb"
    roots = [os.environ.get("ANDROID_HOME"), os.environ.get("ANDROID_SDK_ROOT")]
    if os.environ.get("LOCALAPPDATA"):
        roots.append(str(Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
    roots.extend([str(Path.home() / "Android" / "Sdk"), str(Path.home() / "Library" / "Android" / "sdk")])
    for root in filter(None, roots):
        candidate = Path(root) / "platform-tools" / filename
        if candidate.is_file():
            return str(candidate)
    raise RuntimeError("No se ha encontrado ADB. Configura ANDROID_HOME o incluye platform-tools en PATH.")


def main():
    parser = argparse.ArgumentParser()

    parser.add_argument(
        "--base-port",
        type=int,
        default=None,
        help="Valida una base contra el TOML; no cambia la configuracion del servidor.",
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

    os.chdir(ROOT)
    ports = configured_ports(ROOT / "supabase" / "config.toml", args.base_port)
    api_port = ports["api"]
    studio_port = ports["studio"]
    mailpit_port = ports["local_smtp"]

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
        check_ports(ports)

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
                "Revisa supabase/config.toml y el proyecto en ejecucion."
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
        r"Ejecuta: .\kotlin.bat run -m androidApp" if os.name == "nt" else "Ejecuta: ./kotlin run -m androidApp"
    )


if __name__ == "__main__":
    try:
        main()

    except Exception as error:
        raise SystemExit(
            f"ERROR: {error}"
        )