$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$Repo = "rafaelmoita07/RHM-Watch"
$WffKeyPath = Join-Path $env:USERPROFILE ".android\rhm-watchface-push.jks"
$DebugKeyPath = Join-Path $env:USERPROFILE ".android\debug.keystore"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$LocalProperties = Join-Path $ProjectRoot "local.properties"

function Read-LocalProperty([string]$Path, [string]$Name) {
    $content = [System.IO.File]::ReadAllText($Path)
    $pattern = "(?m)^" + [regex]::Escape($Name) + "=(.*)$"
    $match = [regex]::Match($content, $pattern)
    if (-not $match.Success -or [string]::IsNullOrWhiteSpace($match.Groups[1].Value)) {
        throw "A propriedade '$Name' não foi encontrada ou está vazia em local.properties."
    }
    return $match.Groups[1].Value.Trim()
}

function Set-GitHubSecret([string]$Name, [string]$Value) {
    $Value | & $GhExe secret set $Name --repo $Repo
    if ($LASTEXITCODE -ne 0) { throw "Falhou a criação do secret $Name." }
    Write-Host "Secret configurado: $Name" -ForegroundColor Green
}

Write-Host "RHM WATCH FACES - configuração privada do GitHub Actions" -ForegroundColor Cyan
Write-Host "As chaves e passwords serão enviadas diretamente para GitHub Secrets. Não serão mostradas no ecrã nem enviadas para o ChatGPT." -ForegroundColor Yellow

$GhCommand = (Get-Command gh -ErrorAction SilentlyContinue)
if ($GhCommand) {
    $GhExe = $GhCommand.Source
} else {
    # Portable GitHub CLI: unpack to TEMP, without requiring administrator rights.
    $GhTemp = Join-Path $env:TEMP "rhm-github-cli"
    $GhZip = Join-Path $env:TEMP "rhm-github-cli.zip"
    New-Item -ItemType Directory -Force -Path $GhTemp | Out-Null
    Write-Host "A localizar a versão estável mais recente do GitHub CLI..." -ForegroundColor Cyan
    $release = Invoke-RestMethod -UseBasicParsing -Uri "https://api.github.com/repos/cli/cli/releases/latest" -Headers @{ "User-Agent" = "RHM-WATCH-Setup" }
    $asset = $release.assets | Where-Object { $_.name -match '^gh_.*_windows_amd64\.zip
}

if (-not (Test-Path $WffKeyPath)) {
    throw "Não encontrei a chave WFF original: $WffKeyPath. Não cries outra chave; é necessária a que já usaste no Red Phantom."
}
if (-not (Test-Path $DebugKeyPath)) {
    throw "Não encontrei a chave Android debug: $DebugKeyPath. É necessária para atualizar a app sem conflito de assinatura."
}
if (-not (Test-Path $LocalProperties)) {
    $LocalProperties = Read-Host "Indica o caminho completo para o teu local.properties privado"
    if (-not (Test-Path $LocalProperties)) { throw "O ficheiro local.properties não foi encontrado." }
}

& $GhExe auth status
if ($LASTEXITCODE -ne 0) {
    Write-Host "É necessário iniciar sessão no GitHub CLI. Vou abrir a autenticação pelo browser." -ForegroundColor Yellow
    & $GhExe auth login --hostname github.com --git-protocol https --web
    if ($LASTEXITCODE -ne 0) { throw "A autenticação GitHub não foi concluída." }
}

Write-Host "A confirmar permissões de repositório e GitHub Actions..." -ForegroundColor Cyan
& $GhExe auth refresh --hostname github.com --scopes repo,workflow
if ($LASTEXITCODE -ne 0) { throw "Não foi possível autorizar os âmbitos repo e workflow." }

$storePassword = Read-LocalProperty $LocalProperties "rhmWatchFaceStorePassword"
$keyPassword = Read-LocalProperty $LocalProperties "rhmWatchFaceKeyPassword"
$wffBase64 = [Convert]::ToBase64String([System.IO.File]::ReadAllBytes($WffKeyPath))
$debugBase64 = [Convert]::ToBase64String([System.IO.File]::ReadAllBytes($DebugKeyPath))

Set-GitHubSecret "RHM_WFF_KEYSTORE_BASE64" $wffBase64
Set-GitHubSecret "RHM_WFF_STORE_PASSWORD" $storePassword
Set-GitHubSecret "RHM_WFF_KEY_PASSWORD" $keyPassword
Set-GitHubSecret "RHM_ANDROID_DEBUG_KEYSTORE_BASE64" $debugBase64

Write-Host "A iniciar a validação e compilação de Release no GitHub..." -ForegroundColor Cyan
& $GhExe workflow run watchface-release.yml --repo $Repo --ref main
if ($LASTEXITCODE -ne 0) { throw "Os secrets foram configurados, mas não foi possível iniciar o workflow." }

Write-Host ""
Write-Host "Configuração concluída. Abre Actions no GitHub para acompanhar 'Validated Watch Face Release'." -ForegroundColor Green
Write-Host "Não partilhes os ficheiros .jks, local.properties, passwords ou os valores Base64." -ForegroundColor Yellow
 } | Select-Object -First 1
    if (-not $asset) { throw "Não foi encontrado o pacote Windows x64 do GitHub CLI na release mais recente." }
    Invoke-WebRequest -UseBasicParsing -Uri $asset.browser_download_url -OutFile $GhZip
    if (-not (Test-Path $GhZip) -or (Get-Item $GhZip).Length -lt 1000000) { throw "O download do GitHub CLI ficou incompleto." }
    Expand-Archive -Path $GhZip -DestinationPath $GhTemp -Force
    $GhExe = (Get-ChildItem -Path $GhTemp -Filter "gh.exe" -Recurse | Select-Object -First 1).FullName
    if (-not $GhExe -or -not (Test-Path $GhExe)) { throw "Não foi possível preparar o GitHub CLI." }
}

if (-not (Test-Path $WffKeyPath)) {
    throw "Não encontrei a chave WFF original: $WffKeyPath. Não cries outra chave; é necessária a que já usaste no Red Phantom."
}
if (-not (Test-Path $DebugKeyPath)) {
    throw "Não encontrei a chave Android debug: $DebugKeyPath. É necessária para atualizar a app sem conflito de assinatura."
}
if (-not (Test-Path $LocalProperties)) {
    $LocalProperties = Read-Host "Indica o caminho completo para o teu local.properties privado"
    if (-not (Test-Path $LocalProperties)) { throw "O ficheiro local.properties não foi encontrado." }
}

& $GhExe auth status
if ($LASTEXITCODE -ne 0) {
    Write-Host "É necessário iniciar sessão no GitHub CLI. Vou abrir a autenticação pelo browser." -ForegroundColor Yellow
    & $GhExe auth login --hostname github.com --git-protocol https --web
    if ($LASTEXITCODE -ne 0) { throw "A autenticação GitHub não foi concluída." }
}

Write-Host "A confirmar permissões de repositório e GitHub Actions..." -ForegroundColor Cyan
& $GhExe auth refresh --hostname github.com --scopes repo,workflow
if ($LASTEXITCODE -ne 0) { throw "Não foi possível autorizar os âmbitos repo e workflow." }

$storePassword = Read-LocalProperty $LocalProperties "rhmWatchFaceStorePassword"
$keyPassword = Read-LocalProperty $LocalProperties "rhmWatchFaceKeyPassword"
$wffBase64 = [Convert]::ToBase64String([System.IO.File]::ReadAllBytes($WffKeyPath))
$debugBase64 = [Convert]::ToBase64String([System.IO.File]::ReadAllBytes($DebugKeyPath))

Set-GitHubSecret "RHM_WFF_KEYSTORE_BASE64" $wffBase64
Set-GitHubSecret "RHM_WFF_STORE_PASSWORD" $storePassword
Set-GitHubSecret "RHM_WFF_KEY_PASSWORD" $keyPassword
Set-GitHubSecret "RHM_ANDROID_DEBUG_KEYSTORE_BASE64" $debugBase64

Write-Host "A iniciar a validação e compilação de Release no GitHub..." -ForegroundColor Cyan
& $GhExe workflow run watchface-release.yml --repo $Repo --ref main
if ($LASTEXITCODE -ne 0) { throw "Os secrets foram configurados, mas não foi possível iniciar o workflow." }

Write-Host ""
Write-Host "Configuração concluída. Abre Actions no GitHub para acompanhar 'Validated Watch Face Release'." -ForegroundColor Green
Write-Host "Não partilhes os ficheiros .jks, local.properties, passwords ou os valores Base64." -ForegroundColor Yellow
