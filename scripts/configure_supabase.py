"""Configure only public client values, never service-role/secret keys.

Local: python3 scripts/configure_supabase.py --local
Hosted: SUPABASE_URL=https://... SUPABASE_PUBLISHABLE_KEY=sb_publishable_... python3 scripts/configure_supabase.py
"""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--local', action='store_true')
args = parser.parse_args()
root = Path(__file__).resolve().parents[1]
if args.local:
    result = subprocess.run(['npx', '--yes', 'supabase@3.2.0', 'status', '--output', 'json'],
                            cwd=root, capture_output=True, text=True, check=True)
    config = json.loads(result.stdout)
    key = config['PUBLISHABLE_KEY']
    url = ''
else:
    key = os.environ.get('SUPABASE_PUBLISHABLE_KEY', '')
    url = os.environ.get('SUPABASE_URL', '').rstrip('/')
    if not re.fullmatch(r'https://[a-zA-Z0-9.-]+(?::[0-9]+)?', url):
        raise SystemExit('SUPABASE_URL debe ser un origen HTTPS válido.')
if not re.fullmatch(r'sb_publishable_[A-Za-z0-9_-]+', key):
    raise SystemExit('Usa exclusivamente una clave pública sb_publishable_, nunca una clave secreta.')
# Values are validated above to exclude Kotlin interpolation and source injection.
(root / 'shared/src/core/auth/SupabaseConfiguration.kt').write_text(
    'package com.app.swnl.core.auth\n\n'
    '/** Public client configuration only. Generate with scripts/configure_supabase.py. */\n'
    'object SupabaseConfiguration {\n'
    f'    const val publicKey = {json.dumps(key)}\n'
    f'    const val hostedUrl = {json.dumps(url)}\n'
    '    val url: String get() = hostedUrl.ifBlank { localSupabaseUrl() }\n'
    '}\n')
print('Configuración pública actualizada. Vuelve a compilar la app.')
