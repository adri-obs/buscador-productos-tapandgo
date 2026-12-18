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
La publicación del AAR y el workflow remoto finalizaron correctamente el 18/12/2026.

**Consumidor independiente:**
- Maven Local: compileKotlinJvm → BUILD SUCCESSFUL (raíz + JAR reales).
- includeBuild: compileKotlinJvm compileAndroidMain → BUILD SUCCESSFUL.
- GitHub Packages: comprobación remota automatizada completada (BUILD SUCCESSFUL).


## Evidencia remota
Ejecución [50254791683](https://github.com/adri-obs/buscador-productos-tapandgo/actions/runs/50254791683): todas las fases en success. Publicaciones Android, JVM y KMP confirmadas. Consumidor Maven Local compilado para ambas plataformas; consumidor remoto con Maven Local vacío y refresh-dependencies, tareas UP-TO-DATE después de verificar entradas.
