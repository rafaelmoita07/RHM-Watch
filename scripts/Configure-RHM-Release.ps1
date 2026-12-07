$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$Repo = "rafaelmoita07/RHM-Watch"
$WffKeyPath = Join-Path $env:USERPROFILE ".android\rhm-watchface-push.jks"
$DebugKeyPath = Join-Path $env:USERPROFILE ".android\debug.keystore"

function Read-LocalProperty([string]$Path, [string]$Name) {
    $text = [System.IO.File]::ReadAllText($Path)
    $prefix = $Name + "="
    $line = $text.Split([char]10) | Where-Object { $_.TrimEnd([char]13).StartsWith($prefix) } | Select-Object -First 1
    if (-not $line) { throw "A propriedade '$Name' não foi encontrada em local.properties." }
    $value = $line.TrimEnd([char]13).Substring($prefix.Length).Trim()
    if ([string]::IsNullOrWhiteSpace($value)) { throw "A propriedade '$Name' está vazia em local.properties." }
    return $value
}

function Set-GitHubSecret([string]$Name, [string]$Value) {
    $Value | & $script:GhExe secret set $Name --repo $script:Repo
    if ($LASTEXITCODE -ne 0) { throw "Falhou a criação do secret $Name." }
    Write-Host "Secret configurado: $Name" -ForegroundColor Green
}

Write-Host "RHM WATCH FACES - configuração privada do GitHub Actions" -ForegroundColor Cyan
Write-Host "As chaves e passwords serão enviadas diretamente para GitHub Secrets." -ForegroundColor Yellow
Write-Host "Não as envies nesta conversa nem as guardes no repositório." -ForegroundColor Yellow

# Locate GitHub CLI, or download its latest Windows x64 archive.
$GhCmd = Get-Command gh -ErrorAction SilentlyContinue
if ($GhCmd) {
    $GhExe = $GhCmd.Source
} else {
    $GhTemp = Join-Path $env:TEMP "rhm-github-cli"
    New-Item -ItemType Directory -Force -Path $GhTemp | Out-Null
    $release = Invoke-RestMethod -UseBasicParsing -Uri "https://api.github.com/repos/cli/cli/releases/latest" -Headers @{ "User-Agent" = "RHM-WATCH-Setup" }
    $asset = $release.assets | Where-Object { $_.name.StartsWith("gh_") -and $_.name.EndsWith("_windows_amd64.zip") } | Select-Object -First 1
    if (-not $asset) { throw "Não foi encontrado o pacote Windows x64 do GitHub CLI." }
    $GhZip = Join-Path $env:TEMP "rhm-github-cli.zip"
    Invoke-WebRequest -UseBasicParsing -Uri $asset.browser_download_url -OutFile $GhZip
    Expand-Archive -Path $GhZip -DestinationPath $GhTemp -Force
    $GhExeItem = Get-ChildItem -Path $GhTemp -Filter "gh.exe" -Recurse | Select-Object -First 1
    if (-not $GhExeItem) { throw "Não foi possível preparar o GitHub CLI." }
    $GhExe = $GhExeItem.FullName
}
$script:GhExe = $GhExe
$script:Repo = $Repo

# gh auth refresh configures Git credential support and requires git.exe.
# Download temporary portable MinGit if Git for Windows is not already available.
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    Write-Host "A preparar Git portátil (não será instalado no Windows)..." -ForegroundColor Cyan
    $GitTemp = Join-Path $env:TEMP "rhm-portable-git"
    $GitZip = Join-Path $env:TEMP "rhm-portable-git.zip"
    New-Item -ItemType Directory -Force -Path $GitTemp | Out-Null

    $gitRelease = Invoke-RestMethod -UseBasicParsing -Uri "https://api.github.com/repos/git-for-windows/git/releases/latest" -Headers @{ "User-Agent" = "RHM-WATCH-Setup" }
    $gitAsset = $gitRelease.assets | Where-Object {
        $_.name.StartsWith("MinGit-") -and $_.name.EndsWith("-64-bit.zip") -and ($_.name -notlike "*busybox*")
    } | Select-Object -First 1
    if (-not $gitAsset) { throw "Não foi encontrada uma versão portátil de Git para Windows x64." }

    Invoke-WebRequest -UseBasicParsing -Uri $gitAsset.browser_download_url -OutFile $GitZip
    if (-not (Test-Path $GitZip) -or (Get-Item $GitZip).Length -lt 10000000) {
        throw "O download do Git portátil ficou incompleto."
    }
    Expand-Archive -Path $GitZip -DestinationPath $GitTemp -Force

    $GitExeItem = Get-ChildItem -Path $GitTemp -Filter "git.exe" -Recurse |
        Where-Object { $_.Directory.Name -eq "cmd" } | Select-Object -First 1
    if (-not $GitExeItem) {
        $GitExeItem = Get-ChildItem -Path $GitTemp -Filter "git.exe" -Recurse | Select-Object -First 1
    }
    if (-not $GitExeItem) { throw "Não foi possível localizar git.exe no pacote portátil." }

    $GitCmdDir = Split-Path -Parent $GitExeItem.FullName
    $GitRoot = Split-Path -Parent $GitCmdDir
    $env:PATH = $GitCmdDir + ";" + (Join-Path $GitRoot "mingw64\bin") + ";" + $env:PATH
    & $GitExeItem.FullName --version
    if ($LASTEXITCODE -ne 0) { throw "O Git portátil não arrancou corretamente." }
    Write-Host "Git portátil preparado. Não foi instalado no Windows." -ForegroundColor Green
}

if (-not (Test-Path $WffKeyPath)) {
    throw "Não encontrei a chave WFF original: $WffKeyPath. Não cries uma nova; é necessária a chave que assinou o Red Phantom."
}
if (-not (Test-Path $DebugKeyPath)) {
    throw "Não encontrei a chave Android debug: $DebugKeyPath. É necessária para atualizar a app existente sem conflito de assinatura."
}

$LocalProperties = Read-Host "Indica o caminho completo para o local.properties privado do projeto"
if (-not (Test-Path $LocalProperties)) { throw "O ficheiro local.properties não foi encontrado nesse caminho." }

# Confirm the current account and request only the scopes required by this workflow.
& $GhExe auth status --hostname github.com
if ($LASTEXITCODE -ne 0) {
    Write-Host "A iniciar autenticação no GitHub..." -ForegroundColor Yellow
    & $GhExe auth login --hostname github.com --git-protocol https --scopes repo,workflow --web
    if ($LASTEXITCODE -ne 0) { throw "A autenticação GitHub não foi concluída." }
}

Write-Host "A confirmar permissões repo e workflow..." -ForegroundColor Cyan
& $GhExe auth refresh --hostname github.com --scopes repo,workflow
if ($LASTEXITCODE -ne 0) { throw "Não foi possível autorizar os âmbitos repo e workflow." }

# Read private values locally. Never print passwords or Base64 data.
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
if ($LASTEXITCODE -ne 0) { throw "Os segredos foram configurados, mas não foi possível iniciar o workflow." }

Write-Host "Configuração concluída. Consulta Actions > Validated Watch Face Release." -ForegroundColor Green
Write-Host "Não partilhes ficheiros .jks, local.properties, passwords ou valores Base64." -ForegroundColor Yellow
