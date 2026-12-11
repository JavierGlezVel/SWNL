"""Configure only public client values, never service-role/secret keys.

Local:
    py scripts/configure_supabase.py --local

Hosted:
    SUPABASE_URL=https://...
    SUPABASE_PUBLISHABLE_KEY=sb_publishable_...
    py scripts/configure_supabase.py
"""

import argparse
import json
import os
from pathlib import Path
import re
import shutil
import subprocess


parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--local", action="store_true")
args = parser.parse_args()

root = Path(__file__).resolve().parents[1]


def find_npx():
    """
    Busca el ejecutable de npx.

    En Windows normalmente es npx.cmd.
    En macOS y Linux normalmente es npx.
    """
    if os.name == "nt":
        executable = shutil.which("npx.cmd") or shutil.which("npx")
    else:
        executable = shutil.which("npx")

    if executable is None:
        raise SystemExit(
            "No se ha encontrado npx. Comprueba que Node.js y npm estén instalados."
        )

    return executable


if args.local:
    npx = find_npx()

    result = subprocess.run(
        [
            npx,
            "--yes",
            "supabase@3.2.0",
            "status",
            "--output",
            "json",
        ],
        cwd=root,
        capture_output=True,
        text=True,
        check=True,
    )

    config = json.loads(result.stdout)

    key = config["PUBLISHABLE_KEY"]

    # En local dejamos hostedUrl vacío.
    # La aplicación utilizará localSupabaseUrl().
    url = ""

else:
    key = os.environ.get(
        "SUPABASE_PUBLISHABLE_KEY",
        "",
    )

    url = os.environ.get(
        "SUPABASE_URL",
        "",
    ).rstrip("/")

    if not re.fullmatch(
        r"https://[a-zA-Z0-9.-]+(?::[0-9]+)?",
        url,
    ):
        raise SystemExit(
            "SUPABASE_URL debe ser un origen HTTPS válido."
        )


if not re.fullmatch(
    r"sb_publishable_[A-Za-z0-9_-]+",
    key,
):
    raise SystemExit(
        "Usa exclusivamente una clave pública sb_publishable_, "
        "nunca una clave secreta."
    )


configuration_file = (
    root
    / "shared"
    / "src"
    / "core"
    / "auth"
    / "SupabaseConfiguration.kt"
)


configuration_file.write_text(
    "package com.app.swnl.core.auth\n\n"
    "/** Public client configuration only. "
    "Generate with scripts/configure_supabase.py. */\n"
    "object SupabaseConfiguration {\n"
    f"    const val publicKey = {json.dumps(key)}\n"
    f"    const val hostedUrl = {json.dumps(url)}\n"
    "    val url: String get() = "
    "hostedUrl.ifBlank { localSupabaseUrl() }\n"
    "}\n",
    encoding="utf-8",
)

print(
    "Configuración pública actualizada. "
    "Vuelve a compilar la app."
)