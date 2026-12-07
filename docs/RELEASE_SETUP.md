# Preparar a publicação validada RHM WATCH FACES

O workflow `Validated Watch Face Release` gera os 16 APKs WFF assinados, valida cada um com a ferramenta oficial do Google, inclui os APKs e tokens na app Android e compila as apps para telemóvel e Wear OS.

## Porque são necessárias estas chaves

- `rhm-watchface-push.jks`: chave privada usada para assinar os pacotes Watch Face Push. Tem de ser exatamente a chave que já foi usada para o Red Phantom; não criar uma substituta.
- `debug.keystore`: chave de depuração Android da máquina onde a app de telemóvel/Wear já foi instalada. Preserva a assinatura necessária para atualizar a instalação existente.
- As duas passwords do keystore WFF são lidas do `local.properties` local. Não as colocar no código nem em ficheiros versionados.

## Configurar uma única vez

Para evitar introduzir passwords ou chaves manualmente, o repositório inclui o assistente `scripts/Configure-RHM-Release.ps1`. Executa-o no Windows, no computador onde existem as duas chaves e o `local.properties` original. O script confirma os ficheiros, autentica com o GitHub CLI, cria os quatro secrets de forma privada e inicia o workflow. Requer o GitHub CLI instalado; obter em https://cli.github.com/.

Em alternativa, podes criar manualmente os quatro secrets em **Settings → Secrets and variables → Actions → New repository secret**:

| Nome do secret | Conteúdo |
|---|---|
| `RHM_WFF_KEYSTORE_BASE64` | Keystore original `%USERPROFILE%\\.android\\rhm-watchface-push.jks`, convertido para Base64 |
| `RHM_WFF_STORE_PASSWORD` | Valor local de `rhmWatchFaceStorePassword` |
| `RHM_WFF_KEY_PASSWORD` | Valor local de `rhmWatchFaceKeyPassword` |
| `RHM_ANDROID_DEBUG_KEYSTORE_BASE64` | Keystore `%USERPROFILE%\\.android\\debug.keystore`, convertido para Base64 |

Para converter cada ficheiro no PowerShell (executar localmente no PC onde as chaves existem):

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$env:USERPROFILE\\.android\\rhm-watchface-push.jks"))
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$env:USERPROFILE\\.android\\debug.keystore"))
```

Copiar cada resultado diretamente para o secret correspondente no GitHub. **Não enviar keystores, passwords ou os valores Base64 nesta conversa, nem os guardar no repositório.**

As passwords podem ser consultadas no `local.properties` privado do projeto original. Não publicar esse ficheiro.

## Executar

Depois de os quatro secrets existirem, abrir **Actions → Validated Watch Face Release → Run workflow**.

O workflow só publica um artefacto se:
1. Todos os 16 módulos WFF compilarem com a chave original.
2. O validador oficial gerar um token válido para cada APK.
3. Os APKs validados forem incorporados como assets da app.
4. As aplicações phone e Wear compilarem com a chave debug original.

O artefacto final contém `phone-debug.apk`, `wear-debug.apk` e os 16 APKs Release validados. O ficheiro `local.properties` e as chaves nunca são publicados.
