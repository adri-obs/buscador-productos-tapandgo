param(
    [Parameter(Mandatory = $true)]
    [string]$Destino
)
$ErrorActionPreference = 'Stop'
$raiz = Split-Path $PSScriptRoot -Parent
$destinoAbsoluto = [IO.Path]::GetFullPath($Destino)
if (Test-Path -LiteralPath $destinoAbsoluto) {
    throw "La carpeta de destino ya existe. Elige una nueva para no sobrescribir archivos."
}
New-Item -ItemType Directory -Path $destinoAbsoluto | Out-Null
Copy-Item -LiteralPath "$raiz/gradlew","$raiz/gradlew.bat","$raiz/build.gradle.kts","$raiz/.gitignore","$raiz/gradle.properties" -Destination $destinoAbsoluto
Copy-Item -LiteralPath "$raiz/gradle" -Destination $destinoAbsoluto -Recurse
$wrapper = Get-Content -LiteralPath "$destinoAbsoluto/gradlew" -Raw -Encoding utf8
[IO.File]::WriteAllText("$destinoAbsoluto/gradlew", $wrapper.Replace([string][char]13, ""), [Text.UTF8Encoding]::new($false))
@"
gradlew text eol=lf
*.sh text eol=lf
*.yml text eol=lf
"@ | Set-Content -LiteralPath "$destinoAbsoluto/.gitattributes" -Encoding utf8
$settings = Get-Content "$raiz/settings.gradle.kts" -Raw -Encoding utf8
$settings = $settings -replace 'rootProject.name = "TapAndGo"','rootProject.name = "buscador-productos-tapandgo"'
$settings = $settings -replace '(?m)^include\(":(androidApp|desktopApp|shared|server)"\)\r?\n',''
Set-Content -LiteralPath "$destinoAbsoluto/settings.gradle.kts" -Value $settings -Encoding utf8
$modulo = New-Item -ItemType Directory -Path "$destinoAbsoluto/componentes"
foreach ($nombre in 'build.gradle.kts','README.md','CHANGELOG.md','Preparar-Repositorio.ps1','src') {
    Copy-Item -LiteralPath "$PSScriptRoot/$nombre" -Destination $modulo.FullName -Recurse
}
if (Test-Path -LiteralPath "$PSScriptRoot/docs") {
    Copy-Item -LiteralPath "$PSScriptRoot/docs" -Destination $modulo.FullName -Recurse
}
$ejemplo = New-Item -ItemType Directory -Path "$destinoAbsoluto/componentes/ejemplo-consumidor"
foreach ($nombre in 'build.gradle.kts','settings.gradle.kts','.gitignore','gradle','src') {
    Copy-Item -LiteralPath "$PSScriptRoot/ejemplo-consumidor/$nombre" -Destination $ejemplo.FullName -Recurse
}
if (Test-Path -LiteralPath "$PSScriptRoot/ci/publicar.yml") {
    New-Item -ItemType Directory -Path "$destinoAbsoluto/.github/workflows" -Force | Out-Null
    Copy-Item -LiteralPath "$PSScriptRoot/ci/publicar.yml" -Destination "$destinoAbsoluto/.github/workflows/publicar.yml"
    Copy-Item -LiteralPath "$PSScriptRoot/ci" -Destination $modulo.FullName -Recurse
}
New-Item -ItemType Directory -Path "$destinoAbsoluto/docs" | Out-Null
if (Test-Path -LiteralPath "$raiz/docs/componentes-entrega.md") {
    Copy-Item -LiteralPath "$raiz/docs/componentes-entrega.md" -Destination "$destinoAbsoluto/docs/componentes-entrega.md"
}
@"
# BuscadorProductos — TapAndGo
Librería Kotlin Multiplatform, versión 1.0.0.
Consulta [la documentación, parámetros y ejemplo de uso](componentes/README.md).
"@ | Set-Content -Encoding utf8 "$destinoAbsoluto/README.md"
Write-Host "Proyecto de librería exportado a $destinoAbsoluto. No se han copiado credenciales ni local.properties."
