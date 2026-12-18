# Entrega de componentes reutilizables — BuscadorProductos

Fecha límite: domingo 20/12/2026. Selección: componente n.º 9 del reparto (sin equipo asignado en la captura).
Proyecto: TapAndGo. Coordenadas: org.tapandgo:componentes:1.0.0.

## Checklist del guion de la profesora

### 1. Preparar
- [x] Independencia de marca: colores, tipografía y formas de MaterialTheme.
- [x] Datos controlados por consumidor y eventos lambda; sin ViewModel ni repositorios.
- [x] API: primero parámetros obligatorios, modifier y opcionales.
- [x] API pública explícita, auxiliares privados.
- [x] Código de producción común multiplataforma, dependencias Compose.
- [x] Descripción accesible, mínimo 48 dp, KDoc y Preview con variantes.
- [x] Buscador con icono, botón de borrar, sugerencias, selección, foco y teclado.

### 2. Crear módulo
- [x] `componentes/` y `src/commonMain/kotlin/org/tapandgo/componentes/`.
- [x] `include(":componentes")` en settings.
- [x] Plugins KMP, Android Library, Compose, compilador y maven-publish.
- [x] Grupo, namespace, versión inicial, targets JVM + Android, explicitApi.
- [x] Extraer la UI de ProductSearchBar a BuscadorProductos y mantener adaptador.

### 3. Probar en la app
- [x] shared depende del proyecto local y llama al buscador en móvil/escritorio.
- [x] Compila Android (assembleDebug), escritorio (compileKotlin) y librería en ambas plataformas.
- [x] 22 pruebas existentes de shared superadas.
- [x] Dos pruebas interactivas y captura: edición, sugerencias, selección, borrado, flechas/Enter/Escape, sin resultados y estado deshabilitado.
- [ ] Prueba manual en emulador/móvil y escritorio: escribir, elegir, borrar, teclado, sin resultados.

### 4. Empaquetar y publicar
- [x] Gradle maven-publish configurado; CHANGELOG 1.0.0.
- [x] Publicación Maven local de pruebas: raíz y JAR de escritorio.
- [x] AAR Android generado mediante la tarea estándar en GitHub Actions.
- [ ] Reservar componente 9 en la hoja del reparto (Equipo, Integrantes, Estado).
- [x] Workflow GitHub Actions preparado (pruebas, Maven Local, consumidor Android/JVM, publicación y evidencia).
- [x] Repositorio público dedicado creado y proyecto subido: https://github.com/adri-obs/buscador-productos-tapandgo.
- [x] Publicación automatizada con GITHUB_TOKEN de Actions (packages: write), sin secretos en Git. El PAT clásico del procedimiento manual queda como alternativa; los consumidores externos requieren credenciales de lectura.
- [x] Publicar las tres variantes en GitHub Packages y verificar dependencia remota.

### 5. Compartir e importar
- [x] README con API, coordenadas y ejemplo de uso.
- [x] Proyecto consumidor independiente con dependencia Maven.
- [x] Instrucciones mavenLocal, GitHub Packages e includeBuild.
- [x] Consumidor JVM compilado con la publicación Maven por coordenadas, sin dependencia al proyecto fuente.
- [x] Consumidor Android y JVM compilados con includeBuild como alternativa local.
- [x] Consumidor Android desde AAR: compilación desde Maven Local y resolución desde GitHub Packages verificadas.
- [x] Adjuntar captura real al README.
- [x] Documentar URL real del repositorio y coordenadas; lectores con token propio. Compartir con profesora/clase según el procedimiento de entrega.

## Verificación manual
1. Abrir la app de escritorio, entrar como lucia/1234 e ir a Catálogo.
2. Escribir 'té' o 'te'; comprobar lista de sugerencias y resultados.
3. Elegir una sugerencia con clic y con flechas + Enter; comprobar que el texto se actualiza.
4. Pulsar la X; comprobar que se restaura el listado de la categoría.
5. Buscar un nombre inexistente; comprobar el estado de búsqueda vacía existente.
6. Repetir tras seleccionar Bebidas y en Android.
7. Abrir el proyecto consumidor; comprobar que el componente tiene el tema oscuro sin cambios en su API.


## Registro técnico de esta implementación
- Compilación inicial corregida: la anotación Preview de esta versión se importa desde androidx.compose.ui.tooling.preview.Preview.
- El sandbox impide escribir en .gradle y .m2 del usuario; se ha usado Gradle Home y repositorio Maven de pruebas en C:\workspace.
- La prueba de UI se ejecutó sin manipular el escritorio del usuario; usa ImageComposeScene y Semantics. La captura resultante es real.
- La publicación estándar se bloqueó al descargar lint-gradle:32.1.1 en Google Maven (red no disponible). No se considera publicada la versión Android.
- No se ha hecho commit/push a main ni se ha editado la hoja de reparto (solo se dispone de una captura).



## Segunda comprobación
- 22/22 pruebas de shared y 2/2 pruebas de BuscadorProductos; 24 pruebas, cero fallos.
- Recompilación Android y JVM: BUILD SUCCESSFUL.
- El usuario conectado en GitHub es adri-obs; el repositorio dedicado propuesto no existe aún. El conector no permite crearlo, y el navegador pide iniciar sesión.
- Se ha preparado publicación automática en GitHub Actions, sin guardar secretos en el repositorio: checkout, JDK 21, SDK 37.0, pruebas, Maven Local, compilación del consumidor, artefactos y publicación con GITHUB_TOKEN.
- ADB no pudo iniciar el daemon; no se ha verificado el comportamiento en emulador.
- No se ha simulado un AAR ni falseado la publicación. La tarea estándar se mantiene.

- Consumidor Android y JVM: BUILD SUCCESSFUL con includeBuild. El workflow incluye una segunda compilación desde GitHub Packages con Maven Local vacío después de publicar.


## Procedimiento de publicación realizado (histórico)
1. Crear un repositorio vacío en https://github.com/new, propietario adri-obs, nombre buscador-productos-tapandgo. No inicializar README ni .gitignore.
2. En la copia autónoma, ejecutar git push -u origin main y git push origin v1.0.0.
3. Revisar Actions: el tag dispara las pruebas, el empaquetado y la publicación. No marcar ninguna fase como completada hasta ver el resultado.
4. Si la profesora exige el procedimiento manual del PDF, usar token clásico propio conforme al README para publicar y leer; nunca compartirlo.
5. Reservar componente 9 en la hoja con los integrantes reales.

## 18/12/2026 — Primera ejecución remota
- Rama main y etiqueta v1.0.0 subidas correctamente.
- GitHub Actions, ejecución 50254314946: falló en la preparación del SDK, antes de compilar, porque ubuntu-latest seleccionó Ubuntu 26.04 sin sdkmanager en PATH.
- Corrección: runner ubuntu-24.04, instalación explícita de Android SDK mediante setup-android y comprobación de sdkmanager. Se conserva la versión Maven 1.0.0; la etiqueta de reintento v1.0.0-ci2 apunta al commit corregido.
- Publicación pendiente de verificar tras el reintento.

- Segundo intento, ejecución 50254594496: SDK encontrado y actualizado; setup-android@v3 falló al pedir su paquete predeterminado obsoleto tools. Se configura packages: platform-tools expresamente para evitarlo, manteniendo instalación de android-37.0 y versión Maven 1.0.0. Reintento v1.0.0-ci3.

## 18/12/2026 — Tercer intento: PUBLICACIÓN VERIFICADA
- Ejecución GitHub Actions n.º 3, tag v1.0.0-ci3, resultado success: https://github.com/adri-obs/buscador-productos-tapandgo/actions/runs/50254791683
- Pruebas JVM y publishToMavenLocal: BUILD SUCCESSFUL; raíz KMP, JAR JVM y AAR Android comprobados.
- Consumidor Maven Local: compileKotlinJvm y compileAndroidMain ejecutados, BUILD SUCCESSFUL.
- Artefacto descargable: https://github.com/adri-obs/buscador-productos-tapandgo/actions/runs/50254791683/artifacts/17207643659
- GitHub Packages: publishAndroidPublicationToGitHubPackagesRepository, publishJvmPublicationToGitHubPackagesRepository y publishKotlinMultiplatformPublicationToGitHubPackagesRepository completados; BUILD SUCCESSFUL.
- Consumo remoto: Maven Local vacío, --refresh-dependencies, compileKotlinJvm y compileAndroidMain UP-TO-DATE (entradas verificadas, no recompilación desde cero); BUILD SUCCESSFUL.
- Coordenadas org.tapandgo:componentes:1.0.0. URL https://maven.pkg.github.com/adri-obs/buscador-productos-tapandgo.
- Queda pendiente exclusivamente la comprobación manual en dispositivos, la reserva en hoja de reparto y la entrega al profesorado. No se ha generado un PAT clásico personal, pues la publicación automatizada se realizó mediante GITHUB_TOKEN; no se ha enviado nada a la profesora.
