param(
    [string]$ValidatorJar = "$env:USERPROFILE\Downloads\validator-push-cli-1.1.0-alpha01.jar"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot

$localProperties = Join-Path $projectRoot "local.properties"
$assetDir = Join-Path $projectRoot "phone\src\main\assets\watchfaces"

if (-not (Test-Path $ValidatorJar)) { throw "Não encontrei o validador: $ValidatorJar" }
if (-not (Test-Path $localProperties)) { throw "Copia o teu local.properties habitual para a raiz do projeto." }

$faces = @(
    @{ Id="redphantom"; Package="pt.rhm.watchfaces.watchfacepush.redphantom"; Property="rhmRedPhantomValidationToken" },
    @{ Id="carbonrace"; Package="pt.rhm.watchfaces.watchfacepush.carbonrace"; Property="rhmCarbonRaceValidationToken" },
    @{ Id="royalgold"; Package="pt.rhm.watchfaces.watchfacepush.royalgold"; Property="rhmRoyalGoldValidationToken" },
    @{ Id="marineblue"; Package="pt.rhm.watchfaces.watchfacepush.marineblue"; Property="rhmMarineBlueValidationToken" },
    @{ Id="forestgreen"; Package="pt.rhm.watchfaces.watchfacepush.forestgreen"; Property="rhmForestGreenValidationToken" },
    @{ Id="titaniumpro"; Package="pt.rhm.watchfaces.watchfacepush.titaniumpro"; Property="rhmTitaniumProValidationToken" },
    @{ Id="pulserunner"; Package="pt.rhm.watchfaces.watchfacepush.pulserunner"; Property="rhmPulseRunnerValidationToken" },
    @{ Id="midnightclassic"; Package="pt.rhm.watchfaces.watchfacepush.midnightclassic"; Property="rhmMidnightClassicValidationToken" },
    @{ Id="puretime"; Package="pt.rhm.watchfaces.watchfacepush.puretime"; Property="rhmPureTimeValidationToken" },
    @{ Id="monoline"; Package="pt.rhm.watchfaces.watchfacepush.monoline"; Property="rhmMonoLineValidationToken" },
    @{ Id="cyberblue"; Package="pt.rhm.watchfaces.watchfacepush.cyberblue"; Property="rhmCyberBlueValidationToken" },
    @{ Id="aurora"; Package="pt.rhm.watchfaces.watchfacepush.aurora"; Property="rhmAuroraValidationToken" },
    @{ Id="diamondblack"; Package="pt.rhm.watchfaces.watchfacepush.diamondblack"; Property="rhmDiamondBlackValidationToken" },
    @{ Id="fieldops"; Package="pt.rhm.watchfaces.watchfacepush.fieldops"; Property="rhmFieldOpsValidationToken" },
    @{ Id="neongrid"; Package="pt.rhm.watchfaces.watchfacepush.neongrid"; Property="rhmNeonGridValidationToken" },
    @{ Id="tacticalpro"; Package="pt.rhm.watchfaces.watchfacepush.tacticalpro"; Property="rhmTacticalProValidationToken" }
)

$tasks = $faces | ForEach-Object { ":$($_.Id):assembleRelease" }
Write-Host "[1/4] A compilar os 16 pacotes Watch Face Format..." -ForegroundColor Cyan
& .\gradlew.bat @tasks
if ($LASTEXITCODE -ne 0) { throw "A compilação de um ou mais pacotes WFF falhou." }

# Validate every signed APK first. Do not update local.properties or copy assets
# unless all 16 packages pass validation.
$validated = @()
$tokens = @{}
foreach ($face in $faces) {
    $apk = Join-Path $projectRoot "$($face.Id)\build\outputs\apk\release\$($face.Id)-release.apk"
    if (-not (Test-Path $apk)) { throw "APK não encontrado: $apk" }

    Write-Host "[2/4] A validar $($face.Id)..." -ForegroundColor Cyan
    $output = & java -jar $ValidatorJar "--apk_path=$apk" "--package_name=$($face.Package)" 2>&1
    $exitCode = $LASTEXITCODE
    $text = ($output | Out-String)
    $output | ForEach-Object { Write-Host $_ }

    if ($exitCode -ne 0 -or $text -notmatch "Validation is successful" -or $text -match "(?m)^\s*[1-9][0-9]*\s+failing checks detected") {
        throw "Validação falhou em $($face.Id). Nenhum token foi alterado."
    }
    $match = [regex]::Match($text, '(?i)generated token:\s*([A-Za-z0-9+/=_:-]+)')
    if (-not $match.Success) { throw "Não foi possível extrair o token de $($face.Id). Nenhum token foi alterado." }

    $tokens[$face.Property] = $match.Groups[1].Value
    $validated += @{ Face=$face; Apk=$apk }
}

Write-Host "[3/4] Todas as validações passaram. A guardar tokens e APKs..." -ForegroundColor Cyan
$propertiesText = [System.IO.File]::ReadAllText($localProperties)
foreach ($key in $tokens.Keys) {
    $line = "$key=$($tokens[$key])"
    $pattern = "(?m)^" + [regex]::Escape($key) + "=.*$"
    if ($propertiesText -match $pattern) {
        $propertiesText = [regex]::Replace($propertiesText, $pattern, [System.Text.RegularExpressions.MatchEvaluator]{ param($m) $line })
    } else {
        if (-not $propertiesText.EndsWith("`n")) { $propertiesText += "`r`n" }
        $propertiesText += $line + "`r`n"
    }
}
[System.IO.File]::WriteAllText($localProperties, $propertiesText, (New-Object System.Text.UTF8Encoding($false)))

New-Item -ItemType Directory -Force -Path $assetDir | Out-Null
foreach ($item in $validated) {
    Copy-Item -LiteralPath $item.Apk -Destination (Join-Path $assetDir "$($item.Face.Id)-release.apk") -Force
}

Write-Host "[4/4] A compilar a app do telemóvel e a componente Wear..." -ForegroundColor Cyan
& .\gradlew.bat :phone:assembleDebug :wear:assembleDebug
if ($LASTEXITCODE -ne 0) { throw "Os mostradores foram validados, mas a compilação das apps falhou." }

Write-Host ""
Write-Host "SUCESSO: 16/16 mostradores validados, tokens guardados e APKs incorporados na app." -ForegroundColor Green
Write-Host "Telemóvel: phone\build\outputs\apk\debug\phone-debug.apk" -ForegroundColor Green
Write-Host "Componente Wear (instalar uma vez após esta atualização): wear\build\outputs\apk\debug\wear-debug.apk" -ForegroundColor Green
Write-Host "Não partilhes local.properties: contém tokens e credenciais de assinatura." -ForegroundColor Yellow
