# RHM WATCH FACES v0.6.0 — estado da implementação

Estado transcrito do pacote de origem analisado em 7 de dezembro de 2026.

| Área | Estado declarado no projeto |
|---|---|
| Home premium black/red | Mantido |
| Catálogo em grelha de 2 colunas | Atualizado |
| Pesquisa e filtros | Mantidos |
| Pré-visualizações de 16 estilos | Integradas no catálogo |
| Cartões e detalhes | Imagens maiores, proporcionais e sem deformação |
| Favoritos persistidos | Mantidos |
| Descoberta e seleção de relógios | Mantidas |
| Transferência dinâmica por ID de mostrador | Implementada no telemóvel e na componente Wear |
| Módulos Watch Face Format | 16 módulos próprios criados |
| Mostradores digitais | Hora dinâmica e data |
| Mostradores analógicos | Ponteiros horários/minutos/segundos dinâmicos |
| Red Phantom | Dial ampliado, hora maior e data dinâmica |
| Validação WFF e tokens individuais | Pendente de execução local |
| Compilação final e teste no Galaxy Watch 7 | Pendente no Android Studio |
| Contas e compras Premium reais | Não implementadas |

## Processo de validação indicado pelo projeto

O script `docs/BUILD_VALIDATE_ALL_FACES.ps1` compila os 16 pacotes Release, valida cada um com o respetivo applicationId, grava os tokens em `local.properties`, incorpora os APKs nos assets da aplicação e compila as aplicações phone e wear.

O script só atualiza tokens e assets depois de todas as validações passarem.

## Requisitos locais

- Android Studio e Android SDK.
- Ficheiro `local.properties` do utilizador, não incluído no ZIP.
- Chave de assinatura em `%USERPROFILE%\\.android\\rhm-watchface-push.jks`.
- Validador `validator-push-cli-1.1.0-alpha01.jar` em Downloads.

## Instalação inicial

O README de origem indica que é necessário instalar uma vez a componente `wear-debug.apk` no relógio e `phone-debug.apk` no telemóvel. Depois disso, os mostradores são enviados pela app através do Wearable Data Layer e Watch Face Push.

## Limitações declaradas

- A validação oficial dos 16 pacotes e a geração dos tokens estão pendentes.
- A compilação e os testes de execução desta revisão ainda não foram feitos no ambiente Android Studio do utilizador.
- Os indicadores de meteorologia, batimentos, passos e bateria nas pré-visualizações são ilustrativos.
- O Wear OS 6 / API 36 é indicado no projeto como requisito para Watch Face Push.
- O Watch Face Push utiliza um único slot RHM; instalar outro mostrador RHM substitui o anterior.
