"""Regression smoke test against an installed Android app (requires ADB).

Requires a real signed-in test account in the installed app.
Usage: python3 scripts/check_navigation.py /path/to/adb emulator-5554
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

adb, serial = sys.argv[1:]


def run(*args):
    return subprocess.check_output([adb, "-s", serial, *args], text=True)


def snapshot():
    run("shell", "uiautomator", "dump", "/sdcard/swnl-navigation.xml")
    return ET.fromstring(run("shell", "cat", "/sdcard/swnl-navigation.xml"))


def wait_for(predicate):
    deadline = time.monotonic() + 15
    while time.monotonic() < deadline:
        tree = snapshot()
        if predicate(tree):
            return tree
    raise AssertionError("The expected navigation state was not reached")


def has_text(tree, text):
    return any(node.get("text") == text for node in tree.iter("node"))


def selected(tree):
    return [child.get("text") for node in tree.iter("node")
            if node.get("selected") == "true" for child in node.iter("node")
            if child.get("text")]


def tap(tree, text):
    node = [node for node in tree.iter("node") if node.get("text") == text][-1]
    left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
    run("shell", "input", "tap", str((left + right) // 2), str((top + bottom) // 2))


try:
    run("shell", "am", "force-stop", "com.app.swnl")
    run("shell", "am", "start", "-n", "com.app.swnl/.MainActivity")
    tree = wait_for(lambda t: selected(t) == ["Inicio"])
    for title in ["Entrenar", "Progreso", "Nutrición", "Perfil"]:
        tap(tree, title)
        tree = wait_for(lambda t: selected(t) == [title])
        assert sum(node.get("text") == title for node in tree.iter("node")) == 2
    # Repeated taps must not create more copies of the same destination.
    for _ in range(3):
        tap(tree, "Perfil")
    run("shell", "input", "keyevent", "KEYCODE_BACK")
    tree = wait_for(lambda t: selected(t) == ["Inicio"])
    assert has_text(tree, "Aquí aparecerá tu resumen deportivo y el entrenamiento de hoy.")
    tap(tree, "Perfil")
    tree = wait_for(lambda t: selected(t) == ["Perfil"])
    tap(tree, "Cerrar sesión")
    tree = wait_for(lambda t: has_text(t, "Iniciar sesión"))
    run("shell", "input", "keyevent", "KEYCODE_BACK")
    run("shell", "am", "start", "-n", "com.app.swnl/.MainActivity")
    tree = wait_for(lambda t: has_text(t, "Iniciar sesión"))
    assert selected(tree) == []
    assert not has_text(tree, "Nutrición")
    print("PASS: five tabs, repeated taps, Back to Home, sign-out and protected Back stack")
finally:
    run("shell", "rm", "-f", "/sdcard/swnl-navigation.xml")
