# Autenticación: flujo y propuesta de proveedor

Fecha: 22 de noviembre de 2026.
Fase 3 del plan. Supabase aceptado por el usuario; implementación local en curso.
La propuesta original se conserva debajo como referencia del alcance.
Consulta [la integración y sus pruebas](../desarrollo/supabase-local.md).

## Propuesta: Supabase Auth con correo y contraseña

Se propone Supabase Auth por disponer de un cliente Kotlin Multiplatform que
permite compartir la integración. El cliente `supabase-kt` es comunitario,
no un SDK oficial: habrá que comprobar su compatibilidad con la versión de Kotlin
Toolchain del repositorio antes de fijar versiones o añadir dependencias.
[Referencia Kotlin de Supabase](https://supabase.com/docs/reference/kotlin/introduction).

Firebase Authentication es una alternativa con SDKs para Android e iOS. La
integración compartida requeriría evaluar adaptadores de plataforma o un wrapper.
Para este proyecto se propone empezar evaluando Supabase y mantener el dominio
independiente del proveedor mediante un repositorio.
[Firebase Authentication](https://firebase.google.com/docs/auth).

La elección no modifica Room ni DataStore previstos para otros tipos de datos.
No se propone sincronizar todavía entrenamientos ni crear tablas remotas.

## Qué cubre la fase

- Crear cuenta con correo y contraseña y confirmar el correo.
- Iniciar sesión y mantener/restaurar una sesión válida.
- Solicitar recuperación, abrir el enlace y establecer una contraseña nueva.
- Cerrar sesión y volver al acceso sin poder regresar al contenido por Atrás.
- Errores comprensibles y reintentos sin solicitudes duplicadas.

Google, Apple, teléfono, MFA y acceso anónimo quedan fuera de este primer bloque.
Los datos deportivos y personales se pedirán durante onboarding, no en el registro.

## Pantallas y transiciones propuestas

| Situación | Pantalla y acciones |
| --- | --- |
| Abrir la app | Estado de comprobación de sesión, sin mostrar brevemente el dashboard |
| Sin sesión | Bienvenida con «Iniciar sesión» y «Crear cuenta» |
| Iniciar sesión | Correo, contraseña, Mostrar/Ocultar, acceso y enlace de recuperación |
| Crear cuenta | Correo, contraseña y confirmación de contraseña |
| Registro pendiente de confirmación | Instrucciones para revisar el correo, reenviar y volver al acceso |
| Correo confirmado | Resolver el enlace con el proveedor; acceder solo si hay una sesión válida |
| Solicitar recuperación | Correo y respuesta neutra: «Si existe una cuenta, recibirás instrucciones» |
| Abrir recuperación válida | Formulario de contraseña nueva y confirmación, sin entrar en Inicio |
| Recuperación caducada o inválida | Explicación y opción de solicitar otro enlace |
| Acceso correcto y perfil pendiente | Onboarding, cuando esté implementado en fase 4 |
| Acceso correcto y perfil completo | Inicio |
| Cerrar sesión | Limpiar estado local de sesión y navegación; volver al acceso |

El acceso provisional actual se sustituirá cuando exista el recorrido real. No
se considerará implementado el login por navegar a Inicio con cualquier texto.
La fase 3 se validará por la autenticación y sus estados; el onboarding real es
una dependencia de la fase 4, no se simulará un perfil completado.

## Estado y validación

- Correo y contraseña obligatorios. Se eliminan espacios exteriores del correo;
  no se recortan ni transforman contraseñas.
- Comprobar formato básico del correo para detectar errores de escritura, sin
  intentar demostrar con una expresión regular que la dirección existe.
- La contraseña de registro debe cumplir la política configurada en el proveedor;
  esa política se fijará antes de implementar. El acceso no debe rechazar una
  contraseña existente solo porque no cumpla una política nueva de registro.
- Mostrar errores junto a los campos. Ante credenciales inválidas, usar un mensaje
  general que no identifique si el correo está registrado.
- En carga, deshabilitar el envío y mostrar progreso. Cancelar o abandonar una
  pantalla no debe permitir que una respuesta tardía navegue desde otra pantalla.
- Mantener entradas en memoria durante errores recuperables. Vaciar contraseñas
  al completar o abandonar el flujo; no persistirlas en estados guardados ni logs.
- Distinguir comprobando sesión, sin sesión, sesión válida, recuperación de
  contraseña y error de comprobación. Un fallo de red no equivale por sí mismo a
  credenciales inválidas ni autoriza crear una sesión local ficticia.

## Separación por capas

- Presentation: pantallas que reutilizan los componentes del sistema visual y
  ViewModels con estados de formulario y eventos.
- Domain: identidad del usuario, estados de sesión, resultados de operaciones y
  contrato `AuthRepository`; sin dependencias del SDK ni de Compose.
- Data: adaptador del proveedor, conversión de errores, restauración de sesión
  y gestión de enlaces de confirmación/recuperación.
- App: navegación basada en la sesión real. No decidir el acceso desde un booleano
  que el formulario pueda marcar sin consultar al proveedor.

Los dobles de prueba se usarán exclusivamente en tests/vistas previas. El acceso
real requerirá un proyecto configurado y llamadas verificadas al servicio.

## Preparación necesaria antes de conectar

1. Revisar y elegir proveedor con el usuario. Todavía no se ha creado un proyecto.
2. Verificar dependencias compatibles en Android e iOS usando los wrappers del
   repositorio; no copiar configuraciones Gradle sin adaptarlas a Kotlin Toolchain.
   [Instalación del cliente](https://supabase.com/docs/reference/kotlin/installing).
3. Configurar correo/contraseña, confirmación y política de contraseña.
4. Preparar los enlaces de retorno y su manejo tanto al arrancar como con la app
   abierta. Confirmación y recuperación necesitan regresar a la pantalla correcta.
   [Enlaces móviles](https://supabase.com/docs/guides/auth/native-mobile-deep-linking).
5. Preparar el envío de correo de prueba. El SMTP incorporado de Supabase está
   restringido a direcciones del equipo y no está pensado para producción; para
   otros destinatarios hará falta configurar un servicio SMTP. No contratarlo ni
   activar facturación en este bloque.
   [Configuración SMTP](https://supabase.com/docs/guides/auth/auth-smtp).
6. Guardar sesión con mecanismos adecuados de plataforma (Keychain/Keystore o
   almacenamiento cifrado respaldado por ellos); evaluar el comportamiento del
   SDK elegido antes de habilitar su persistencia automática. No guardar tokens
   en el DataStore de preferencias generales sin protección.
7. Solo configuración pública del cliente en la app; nunca claves administrativas
   ni credenciales SMTP. La configuración sensible no se versiona.

## Criterios de aceptación de la implementación futura

| Caso | Resultado verificable |
| --- | --- |
| Enviar formulario vacío | Errores locales, ninguna solicitud de red |
| Contraseñas distintas al registrarse | Error de confirmación, ninguna solicitud |
| Pulsar enviar repetidamente | Una sola operación en curso |
| Credenciales incorrectas | Mensaje general y posibilidad de corregir |
| Registro requiere confirmación | Se muestra la espera; no se accede a Inicio |
| Confirmación correcta | Se procesa el enlace y se comprueba la sesión con el proveedor |
| Reiniciar tras acceder | Se restaura una sesión válida sin volver a introducir contraseña |
| Fallo de red | Mensaje y reintento, sin inventar éxito ni borrar sesión automáticamente |
| Solicitar recuperación | Misma respuesta visible exista o no la cuenta |
| Enlace de recuperación válido | Solo permite el flujo de cambio de contraseña |
| Enlace caducado | Error recuperable, sin acceso autenticado |
| Cerrar sesión y pulsar Atrás | No reaparecen pantallas del usuario anterior |

Se requerirán tests de validaciones/estados con repositorio falso y pruebas reales
con cuentas de prueba en Android e iOS. Abrir un enlace no verifica por sí solo la
identidad: el proveedor debe validar el código y el estado de la sesión.

## Incrementos siguientes

1. Revisar esta propuesta de flujo/proveedor (bloque actual).
2. Preparar el contrato de autenticación y validaciones, con tests compartidos.
3. Conectar el proveedor y validar el ciclo de sesión con cuentas de prueba.
4. Integrar pantallas de acceso/registro y estados de confirmación.
5. Completar recuperación por enlaces y cierre/restauración de sesión.

La fase 3 no está terminada hasta validar todos los recorridos en ambas plataformas.
La implementación añade supabase-kt y un servidor de desarrollo local; no crea
cuentas ni recursos alojados en la nube. iOS queda pendiente de validación en macOS.
