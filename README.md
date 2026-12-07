# RHM WATCH FACES

Projeto Android + Wear OS para gerir e instalar mostradores RHM num relógio compatível.

- Versão de referência: v0.6.0
- Mostradores previstos: 16
- Relógio de teste: Samsung Galaxy Watch 7

## Estado

O repositório foi inicializado. O código-fonte e os APKs da versão v0.6.0 ainda serão importados e verificados antes de qualquer publicação.

## Canal de atualizações

O objetivo é publicar um manifesto em `updates/stable.json`. A aplicação Android consultará esse manifesto, descarregará os pacotes e encaminhá-los-á para o relógio através do Wearable Data Layer. A componente Wear executará a operação Watch Face Push.

O telemóvel tem de estar emparelhado e ligado ao relógio. Não será necessário ligar o relógio a um computador para receber atualizações.

## Segurança

Não publicar chaves de assinatura, passwords, tokens privados, `local.properties` ou credenciais pessoais.
