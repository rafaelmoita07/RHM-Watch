# RHM WATCH FACES v0.6.0 — estado da implementação

| Área | Estado |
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
| Validação WFF e tokens individuais | Pendente de execução local através de `BUILD_VALIDATE_ALL_FACES.ps1` |
| Compilação final e teste no Galaxy Watch 7 | Pendente no Android Studio do utilizador |
| Contas e compras Premium reais | Não implementadas |

## Notas importantes
- O ZIP não inclui `local.properties`, certificados ou palavras-passe. Copia o teu ficheiro local para a raiz do projeto.
- O package name do Red Phantom é `pt.rhm.watchfaces.watchfacepush.redphantom`; cada um dos outros módulos tem também um `applicationId` exclusivo.
- O script `BUILD_VALIDATE_ALL_FACES.ps1` compila e valida os 16 APKs, grava os tokens, incorpora os APKs na app e compila as duas aplicações. Só grava os tokens/assets depois de todas as validações passarem.
- Instala a nova componente `wear-debug.apk` uma vez no relógio e a nova `phone-debug.apk` no telemóvel. Depois podes enviar qualquer mostrador pela aplicação, sem instalar cada APK manualmente.
- Os indicadores de meteorologia, batimentos, passos e bateria nas pré-visualizações são ilustrativos; ainda não estão ligados como complicações em tempo real.
- O Wear OS 6 / API 36 suporta Watch Face Push; o marketplace tem um único slot RHM e a instalação de outro mostrador substitui o anterior nesse slot.
