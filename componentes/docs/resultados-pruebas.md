# Resultados de pruebas — 17/12/2026

Comando: :componentes:jvmTest :shared:jvmTest :androidApp:assembleDebug :desktopApp:compileKotlin

Resultado: BUILD SUCCESSFUL. Compilación Android y escritorio completada.

| Suite | Pruebas | Fallos | Errores |
|---|---:|---:|---:|
| BuscadorProductosTest[jvm] | 2 | 0 | 0 |
| LoginViewModelTest[jvm] | 5 | 0 | 0 |
| SessionManagerTest[jvm] | 4 | 0 | 0 |
| CatalogSessionTest[jvm] | 2 | 0 | 0 |
| ProductDtoTest[jvm] | 3 | 0 | 0 |
| CatalogFilterTest[jvm] | 2 | 0 | 0 |
| ProductSearchFilterTest[jvm] | 6 | 0 | 0 |

**Total: 24 pruebas, 0 fallos y 0 errores.**
La publicación del AAR y el workflow remoto quedan pendientes.

**Consumidor independiente:**
- Maven Local: compileKotlinJvm → BUILD SUCCESSFUL (raíz + JAR reales).
- includeBuild: compileKotlinJvm compileAndroidMain → BUILD SUCCESSFUL.
- GitHub Packages: comprobación remota automatizada pendiente de ejecución.
