"""Información para la prueba manual de navegación de SWNL.

La interfaz utiliza Compose Multiplatform. La navegación visual se valida
manualmente porque UIAutomator no expone de forma fiable todo el árbol
semántico de esta interfaz.

Uso:

py scripts/check_navigation.py
"""


def main():
    print("CHECKLIST MANUAL DE NAVEGACIÓN SWNL")
    print()
    print("1. Iniciar sesión.")
    print("2. Comprobar que aparece Inicio.")
    print("3. Abrir Entrenar.")
    print("4. Abrir Progreso.")
    print("5. Abrir Nutrición.")
    print("6. Abrir Perfil.")
    print("7. Volver a Inicio.")
    print("8. Cerrar sesión desde Perfil.")
    print("9. Pulsar Atrás.")
    print("10. Comprobar que no vuelve a una pantalla privada.")
    print()
    print("La prueba se considera correcta si se cumplen los 10 puntos.")


if __name__ == "__main__":
    main()