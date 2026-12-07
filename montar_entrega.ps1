$ErrorActionPreference = "Stop"

$raiz = $PSScriptRoot
$origemSrc = Join-Path $raiz "src"
$relatorio = Join-Path $raiz "Relatorio_Tecnico.md"
$temporario = Join-Path $raiz "_entrega_temporaria"
$zipFinal = Join-Path $raiz "SprintWise_Entrega_Final.zip"

if (-not (Test-Path $origemSrc -PathType Container)) {
    throw "A pasta src não foi encontrada. Coloque este script na pasta principal do SprintWise."
}

if (-not (Test-Path $relatorio -PathType Leaf)) {
    throw "Relatorio_Tecnico.md não foi encontrado. Coloque-o ao lado deste script."
}

if (Test-Path $temporario) {
    Remove-Item $temporario -Recurse -Force
}
New-Item -ItemType Directory -Path $temporario | Out-Null

$destinoSrc = Join-Path $temporario "src"
New-Item -ItemType Directory -Path $destinoSrc | Out-Null

$arquivosJava = Get-ChildItem -Path $origemSrc -Recurse -File -Filter "*.java"

if ($arquivosJava.Count -eq 0) {
    throw "Nenhum arquivo .java foi encontrado dentro de src."
}

foreach ($arquivo in $arquivosJava) {
    $relativo = $arquivo.FullName.Substring($origemSrc.Length).TrimStart('\')
    $destino = Join-Path $destinoSrc $relativo
    $pastaDestino = Split-Path $destino -Parent
    New-Item -ItemType Directory -Path $pastaDestino -Force | Out-Null
    Copy-Item $arquivo.FullName $destino
}

Copy-Item $relatorio (Join-Path $temporario "Relatorio_Tecnico.md")

if (Test-Path $zipFinal) {
    Remove-Item $zipFinal -Force
}

Compress-Archive -Path (Join-Path $temporario "*") -DestinationPath $zipFinal -CompressionLevel Optimal
Remove-Item $temporario -Recurse -Force

Write-Host ""
Write-Host "Pacote criado: $zipFinal"
Write-Host "Arquivos .java incluídos: $($arquivosJava.Count)"
Write-Host "Conteúdo: src/ (somente .java) + Relatorio_Tecnico.md"
