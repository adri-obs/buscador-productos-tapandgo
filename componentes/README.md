# BuscadorProductos — TapAndGo

Componente reutilizable n.º 9 del reparto de **Desarrollo de Interfaces (2.º DAM)**.
Compatible con Compose Multiplatform para escritorio (JVM) y Android.

## Dependencia
Coordenadas: `org.tapandgo:componentes:1.0.0`.

### En TapAndGo
El módulo `shared` usa `implementation(project(":componentes"))`.
En **Venta > Catálogo**, escribe parte del nombre de un producto. El catálogo filtra
por categoría y nombre y ofrece hasta seis sugerencias. Pulsa una para completar la
búsqueda, o pulsa la X para volver a ver todos los resultados de la categoría.
Con teclado: flechas arriba/abajo, Enter para elegir y Escape para cerrar sugerencias.
El campo también responde a la acción Buscar del teclado en pantalla.

### En otro proyecto
En `settings.gradle.kts`, dentro de `dependencyResolutionManagement { repositories { ... } }`:

```kotlin
google()
mavenCentral()
mavenLocal() // para una publicación local
```

En `commonMain.dependencies`:

```kotlin
implementation("org.tapandgo:componentes:1.0.0")
```

Ejemplo de uso con estado elevado a la pantalla consumidora:

```kotlin
import androidx.compose.runtime.*
import org.tapandgo.componentes.BuscadorProductos

@Composable
fun CatalogoEjemplo() {
    val productos = listOf("Agua mineral", "Café solo", "Café con leche", "Té verde")
    var texto by remember { mutableStateOf("") }
    val coincidencias = productos.filter { it.contains(texto, ignoreCase = true) }
    BuscadorProductos(
        texto = texto,
        sugerencias = if (texto.isBlank()) emptyList() else coincidencias,
        onTextoCambia = { texto = it },
        onElegir = { texto = it },
    )
}
```

## API pública

| Parámetro | Tipo | Descripción |
|---|---|---|
| texto | String | Valor actual controlado por el consumidor. |
| sugerencias | List<String> | Opciones que el consumidor ya ha filtrado. |
| onTextoCambia | (String) -> Unit | Evento de edición y borrado (cadena vacía). |
| onElegir | (String) -> Unit | Evento con la sugerencia seleccionada. |
| modifier | Modifier = Modifier | Modificador base del contenedor. |
| etiqueta | String = "Buscar producto" | Etiqueta accesible y visible. |
| contentDescription | String = "Limpiar búsqueda" | Descripción del botón de borrar. |
| habilitado | Boolean = true | Control externo de disponibilidad. |

El componente es stateless respecto a los datos: solo conserva foco, cierre y
navegación de la lista, que son estado transitorio de interfaz. No usa ViewModel,
repositorios, modelos TapAndGo ni API específicas de plataforma. Los iconos son
decorativos salvo el botón de borrar, que tiene descripción accesible; las zonas
interactivas son de al menos 48 dp. Usa el tema Material 3 del consumidor.
La vista previa de IntelliJ está en el propio archivo fuente.
Las dependencias Compose son mínimas; se alinean las versiones transitivas de
Lifecycle con el catálogo de versiones de TapAndGo sin añadir lógica de negocio.

## Captura
![BuscadorProductos con sugerencias reales de Compose](docs/buscador-productos.png)

La prueba JVM de interacción genera la captura en
`build/screenshots/buscador-productos.png`.

## Compilar y publicar
Desde la raíz de la exportación autónoma o TapAndGo (JDK 21 y Android SDK 37.0):

```powershell
.\gradlew.bat :componentes:jvmTest
.\gradlew.bat :componentes:publishToMavenLocal
```

Si se trabaja dentro de TapAndGo, comprobar adicionalmente la app con `.\gradlew.bat :shared:jvmTest :androidApp:assembleDebug :desktopApp:compileKotlin`.

En Maven Local se esperan las publicaciones raíz, Android y JVM en
`%USERPROFILE%\.m2\repository\org\tapandgo\`.

**Estado de comprobación:** publicación Maven de raíz, JAR JVM y AAR Android completada en GitHub Actions. El consumidor independiente ha compilado para Android y JVM desde Maven Local, y ha verificado la resolución desde GitHub Packages con Maven Local vacío. [Ejecución exitosa](https://github.com/adri-obs/buscador-productos-tapandgo/actions/runs/50254791683).

El proyecto independiente [ejemplo-consumidor](ejemplo-consumidor/) ha compilado para JVM y Android usando los artefactos publicados en Maven local. Importa
exclusivamente las coordenadas Maven, sin referencia Gradle al módulo fuente:

```powershell
.\gradlew.bat -p componentes/ejemplo-consumidor compileKotlinJvm compileAndroidMain
.\gradlew.bat -p componentes/ejemplo-consumidor run
```

Configura el SDK en el proyecto consumidor mediante ANDROID_HOME o su propio
`local.properties` (no se versiona). La demo usa un tema oscuro distinto al de
TapAndGo para demostrar la independencia de la marca.

## GitHub Packages

### Publicación automatizada (opcional)
En la exportación autónoma, .github/workflows/publicar.yml prepara Android SDK 37.0,
ejecuta las pruebas, publica las tres variantes en Maven Local, compila el consumidor
para ambas plataformas y conserva los artefactos como evidencia. Tras publicar, repite la compilación del consumidor desde GitHub Packages con un Maven Local vacío. En GitHub > Actions,
selecciona «Verificar y publicar BuscadorProductos» > Run workflow y marca publicar.
También se ejecuta al subir una etiqueta v1.0.0. Usa GITHUB_TOKEN de Actions con
packages: write únicamente durante la publicación, sin token en el código.
El flujo se ejecutó correctamente el 18/12/2026 en la etiqueta v1.0.0-ci3. El procedimiento manual con PAT clásico
que indica el guion sigue disponible a continuación.
1. Crear el repositorio dedicado, por ejemplo `buscador-productos-tapandgo`.
2. Subir el proyecto fuente (puede exportarse con `Preparar-Repositorio.ps1`).
3. Crear un token clásico con `write:packages` y `read:packages`.
4. Guardar credenciales solo en `%USERPROFILE%\.gradle\gradle.properties`:

```properties
gpr.repository=adri-obs/buscador-productos-tapandgo
gpr.user=TU_USUARIO
gpr.key=TU_TOKEN_CLASICO
```

No incluir el token en Git ni compartirlo por chat.

```powershell
.\gradlew.bat :componentes:publishAllPublicationsToGitHubPackagesRepository
```

URL que se compartirá con la clase: `https://maven.pkg.github.com/adri-obs/buscador-productos-tapandgo`.
El repositorio público ya existe y la versión 1.0.0 está publicada y verificada por GitHub Actions.
Cada consumidor usa su propio token clásico con permiso `read:packages` en su
`gradle.properties` de usuario. Para importar remotamente:

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/adri-obs/buscador-productos-tapandgo")
    credentials {
        username = providers.gradleProperty("gpr.user").orNull
        password = providers.gradleProperty("gpr.key").orNull
    }
}
```

Como alternativa sin publicar, en un proyecto vecino se puede usar
`includeBuild("../buscador-productos-tapandgo")` con las mismas coordenadas.
En el consumidor de ejemplo se puede activar con `-PusarProyectoLocal=true`.
Esta alternativa se ha compilado con éxito en JVM y Android. No confundirla con una publicación Maven verificada.

Consultar [CHANGELOG.md](CHANGELOG.md) y [checklist de entrega](../docs/componentes-entrega.md).
