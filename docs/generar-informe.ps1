#requires -Version 5.1
<#
    Genera docs\informe.pdf a partir de docs\informe.html.

    Los parámetros son opcionales: el informe ya contiene los datos definitivos.

    Ejemplo:
      powershell -ExecutionPolicy Bypass -File docs\generar-informe.ps1 `
        -Estudiante1 "Nombre Apellido" `
        -Curso "Programación" `
        -Docente "María Rodríguez" `
        -Institucion "Universidad Ejemplo" `
        -Programa "Ingeniería de Sistemas" `
        -Repo "https://github.com/ana/miniproyecto2-hangman" `
        -Video "https://youtu.be/abc123"
#>
param(
    [string]$Estudiante1 = "",
    [string]$Curso = "",
    [string]$Docente = "",
    [string]$Institucion = "",
    [string]$Programa = "",
    [string]$Repo = "",
    [string]$Video = "",
    [string]$Commit1 = "",
    [string]$Commit2 = ""
)

$ErrorActionPreference = "Stop"

$docs = Split-Path -Parent $MyInvocation.MyCommand.Path
$origen = Join-Path $docs "informe.html"
$destinoHtml = Join-Path $docs "informe-final.html"
$destinoPdf = Join-Path $docs "informe.pdf"

if (-not (Test-Path $origen)) {
    throw "No se encontró $origen"
}

$html = Get-Content -Path $origen -Raw -Encoding UTF8

function Reemplazar([string]$texto, [string]$marcador, [string]$valor) {
    if (-not [string]::IsNullOrWhiteSpace($valor)) {
        return $texto.Replace($marcador, $valor.Trim())
    }
    return $texto
}

$html = Reemplazar $html "[NOMBRE DEL ESTUDIANTE 1]" $Estudiante1
$html = Reemplazar $html "[NOMBRE DEL CURSO]" $Curso
$html = Reemplazar $html "[NOMBRE DEL DOCENTE]" $Docente
$html = Reemplazar $html "[NOMBRE DE LA INSTITUCIÓN]" $Institucion
$html = Reemplazar $html "[NOMBRE DEL PROGRAMA O FACULTAD]" $Programa

if (-not [string]::IsNullOrWhiteSpace($Repo)) {
    $repoLimpio = $Repo.Trim().TrimEnd("/")
    $html = $html.Replace("https://github.com/USUARIO/miniproyecto2-hangman", $repoLimpio)
}
if (-not [string]::IsNullOrWhiteSpace($Video)) {
    $html = $html.Replace("https://youtu.be/VIDEO_ID", $Video.Trim())
}
if (-not [string]::IsNullOrWhiteSpace($Commit1)) {
    $html = $html.Replace("HASH_CORRECCION_1", $Commit1.Trim())
}
if (-not [string]::IsNullOrWhiteSpace($Commit2)) {
    $html = $html.Replace("HASH_CORRECCION_2", $Commit2.Trim())
}

# Se escribe sin BOM para que el navegador detecte UTF-8 por el meta charset.
[System.IO.File]::WriteAllText($destinoHtml, $html, (New-Object System.Text.UTF8Encoding($false)))

$navegadores = @(
    "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
    "C:\Program Files\Microsoft\Edge\Application\msedge.exe",
    "C:\Program Files\Google\Chrome\Application\chrome.exe",
    "C:\Program Files (x86)\Google\Chrome\Application\chrome.exe"
)
$navegador = $navegadores | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $navegador) {
    throw "No se encontró Microsoft Edge ni Google Chrome para generar el PDF."
}

$uri = ([System.Uri]::new($destinoHtml)).AbsoluteUri
$perfil = Join-Path $env:TEMP ("informe-perfil-" + [Guid]::NewGuid().ToString("N"))

# Los argumentos se pasan como una sola cadena entrecomillada para que las
# rutas con espacios (por ejemplo "Proyecto predeterminado") no se separen.
$argumentos = "--headless=new --disable-gpu --no-first-run --no-pdf-header-footer " +
    "--allow-file-access-from-files --virtual-time-budget=5000 " +
    "--user-data-dir=`"$perfil`" --print-to-pdf=`"$destinoPdf`" `"$uri`""

$proceso = Start-Process -FilePath $navegador -ArgumentList $argumentos -PassThru -Wait -NoNewWindow

if (-not (Test-Path $destinoPdf)) {
    throw "El navegador no generó el PDF (código $($proceso.ExitCode)). Revise que la ruta no esté bloqueada."
}

$info = Get-Item $destinoPdf
"PDF generado: $($info.FullName)"
"Tamaño: $([Math]::Round($info.Length / 1MB, 2)) MB"
"HTML intermedio: $destinoHtml"
