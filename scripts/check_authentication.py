"""Real Android/Supabase-local smoke test. Creates one disposable local test user.

Requires configured/installed app, Supabase + Mailpit, and a signed-out app.
Usage: python3 scripts/check_authentication.py /path/to/adb emulator-5554
No administrative API keys; registration and password changes happen in the UI.
"""
import html
import json
import re
import secrets
import shlex
import subprocess
import sys
import time
import urllib.request
import xml.etree.ElementTree as ET

adb, serial = sys.argv[1:]
email = f'swnl-test-{secrets.token_hex(4)}@example.com'
password = 'Swnl-' + secrets.token_hex(8)
new_password = 'New-' + secrets.token_hex(8)


def run(*args):
    return subprocess.check_output([adb, '-s', serial, *args], text=True)


def tree():
    run('shell', 'uiautomator', 'dump', '/sdcard/swnl-auth-test.xml')
    return ET.fromstring(run('shell', 'cat', '/sdcard/swnl-auth-test.xml'))


def texts(snapshot):
    return [n.get('text') for n in snapshot.iter('node') if n.get('text')]


def wait(text):
    deadline = time.monotonic() + 25
    while time.monotonic() < deadline:
        snapshot = tree()
        if text in texts(snapshot):
            return snapshot
    # Do not print input values, mail tokens or passwords on failure.
    raise AssertionError(f'Expected screen: {text}')


def tap_node(node):
    left, top, right, bottom = map(int, re.findall(r'\d+', node.get('bounds')))
    run('shell', 'input', 'tap', str((left + right) // 2), str((top + bottom) // 2))


def tap(text):
    snapshot = wait(text)
    tap_node([n for n in snapshot.iter('node') if n.get('text') == text][-1])


def fill(label, value):
    snapshot = tree()
    fields = [n for n in snapshot.iter('node') if n.get('class') == 'android.widget.EditText'
              and label in texts(n)]
    assert len(fields) == 1, f'Missing field {label}'
    tap_node(fields[0])
    run('shell', 'input', 'keyevent', 'KEYCODE_MOVE_END')
    # Android's input keycombination does not reliably select all in Compose.
    # Delete the current (possibly masked) field length from its end instead.
    existing_length = len(fields[0].get('text', ''))
    if existing_length:
        run('shell', 'input', 'keyevent', *(['KEYCODE_DEL'] * existing_length))
    run('shell', 'input', 'text', value)
    run('shell', 'input', 'keyevent', 'KEYCODE_BACK')


def mail_link(kind):
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        with urllib.request.urlopen('http://127.0.0.1:54324/api/v1/messages') as response:
            messages = json.load(response)['messages']
        for item in messages:
            if not any(to['Address'] == email for to in item['To']):
                continue
            with urllib.request.urlopen('http://127.0.0.1:54324/api/v1/message/' + item['ID']) as response:
                message = json.load(response)
            links = re.findall(r'href="([^"]+)"', message['HTML'])
            for link in links:
                link = html.unescape(link)
                if f'type={kind}' in link:
                    return link
        time.sleep(0.5)
    raise AssertionError('Local email was not received')


def open_link(link, cold=False):
    if cold:
        run('shell', 'am', 'force-stop', 'com.app.swnl')
    run('shell', 'am', 'start', '-a', 'android.intent.action.VIEW', '-d', shlex.quote(link), 'com.app.swnl')


try:
    run('shell', 'am', 'force-stop', 'com.app.swnl')
    run('shell', 'am', 'start', '-n', 'com.app.swnl/.MainActivity')
    wait('Iniciar sesión')
    tap('Iniciar sesión'); wait('Introduce tu correo.')
    tap('Crear cuenta')
    fill('Correo electrónico', email)
    fill('Contraseña', password)
    fill('Repetir contraseña', password)
    tap('Crear cuenta'); wait('Confirma tu correo')
    assert 'Inicio' not in texts(tree())
    print('PASS: registration waits for confirmation', flush=True)
    confirmation = mail_link('signup')
    open_link(confirmation, cold=True); wait('Inicio')
    run('shell', 'am', 'force-stop', 'com.app.swnl')
    run('shell', 'am', 'start', '-n', 'com.app.swnl/.MainActivity')
    wait('Inicio')
    ciphertext = run('shell', 'run-as', 'com.app.swnl', 'cat', 'no_backup/auth-session')
    assert 'access_token' not in ciphertext and 'refresh_token' not in ciphertext
    assert email not in ciphertext and password not in ciphertext
    assert re.fullmatch(r'[A-Za-z0-9+/=]+:[A-Za-z0-9+/=]+', ciphertext)
    print('PASS: cold confirmation and encrypted session restoration', flush=True)
    subprocess.run([sys.executable, 'scripts/check_navigation.py', adb, serial], check=True)
    fill('Correo electrónico', email); fill('Contraseña', 'Incorrect-password')
    tap('Iniciar sesión'); wait('Correo o contraseña incorrectos.')
    tap('He olvidado mi contraseña'); fill('Correo electrónico', email)
    tap('Enviar enlace'); wait('Si existe una cuenta, recibirás instrucciones para recuperar tu contraseña.')
    recovery = mail_link('recovery')
    open_link(recovery); wait('Nueva contraseña')
    assert 'Inicio' not in texts(tree())
    fill('Contraseña', new_password); fill('Repetir contraseña', new_password)
    tap('Guardar contraseña'); wait('Contraseña actualizada. Ya puedes iniciar sesión.')
    print('PASS: recovery link opens password form, not Home', flush=True)
    fill('Correo electrónico', email); fill('Contraseña', password)
    tap('Iniciar sesión'); wait('Correo o contraseña incorrectos.')
    fill('Contraseña', new_password); tap('Iniciar sesión'); wait('Inicio')
    tap('Perfil'); tap('Cerrar sesión'); wait('Iniciar sesión')
    open_link(recovery); wait('El enlace ha caducado o ya se ha utilizado. Solicita otro.')
    assert 'Inicio' not in texts(tree())
    print('PASS: old password rejected, new login, sign-out, used link rejected', flush=True)
    print(f'Test account (local only): {email}')
finally:
    run('shell', 'rm', '-f', '/sdcard/swnl-auth-test.xml')
