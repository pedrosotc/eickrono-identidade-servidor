# Eickrono Identidade Servidor

Projeto canônico e independente do serviço de identidade e contexto canônico da
Eickrono.

O nome do repositório agora é `eickrono-identidade-servidor`, mas o
identificador lógico do serviço em runtime continua sendo
`api-identidade-eickrono` por compatibilidade com o ecossistema atual
(Keycloak, audiences e compose local).

## Diretriz de nomenclatura

No contexto de identidade, modelos, contratos, tabelas, enums e documentação
devem evitar nomes específicos de produto quando o conceito for compartilhado
por vários sistemas do ecossistema.

Regra prática:

- preferir nomes gerais como `cliente`, `sistema`, `vinculo`, `perfilSistema`
  e equivalentes;
- evitar carregar nomes como `Thimisu` para conceitos que pertencem ao
  ecossistema inteiro;
- usar o nome de um produto só quando a regra for realmente exclusiva dele.

## Papel

### Alvo arquitetural aprovado

- concentrar a leitura e a escrita da `Pessoa` canônica;
- expor contexto de identidade compartilhado para os demais serviços internos;
- responder por vínculos, dados e contexto canônico que a autenticação ainda
  precise consultar por backchannel;
- deixar de ser a borda pública final do app para cadastro, login, refresh e
  recuperação de senha.

### Estado atual do runtime

- este serviço ainda carrega contratos públicos transitórios usados pelo app em
  parte do runtime atual;
- essa exposição pública atual deve ser lida como estado de migração, não como
  fronteira final aprovada.

## Build e teste

```bash
make test
```

A suíte completa usa `Testcontainers` em parte dos testes de integração. Se o
ambiente local não tiver Docker funcional para o Maven, rode primeiro os
unitários ou a suíte parcial representativa, por exemplo:

```bash
make test-rapido
```

Para empacotar:

```bash
make package
```

## Consulta de versão em runtime

O serviço expõe duas formas de consulta operacional:

- `GET /api/v1/estado`
- `GET /actuator/info`

O endpoint `/api/v1/estado` devolve:

- `servico`
- `status`
- `versao`
- `buildTime`

## Docker

O `Dockerfile` deste projeto espera que o `jar` ja tenha sido empacotado em
`target/`.

## Segredos de assinatura

Antes de iniciar a aplicacao, configure `IDENTIDADE_DEVICE_TOKEN_SECRET` e
`IDENTIDADE_CODIGO_TOKEN_SECRET` no ambiente. Os perfis nao incluem valores
padrao para essas chaves HMAC.

## Relação com os demais serviços

- `eickrono-autenticacao-servidor`: servidor central de autenticação/autorização
  baseado em Keycloak e futura borda pública final do app
- `eickrono-contas-servidor`: domínio separado de contas, fora da fronteira
  interna da autenticação

## Consulta interna de pessoa canônica

`POST /identidade/pessoas/interna/resolver-id-central` resolve o `sub` OIDC
validado pelo serviço chamador e responde somente com `pessoaIdCentral`. A rota
exige JWT de serviço com `azp=eickrono-pagamento-servidor`, o segredo interno e
HTTPS pelo listener mTLS interno configurado no ambiente. O `sub` deve vir do
backend depois da validação da sessão do usuário; o app móvel não deve escolher
esse valor.

Esta consulta fornece apenas a referência da pessoa pagadora. Ela não lista
organizações nem concede permissão para cobrar, reembolsar, transferir ou
administrar contas de gateway. O serviço de Pagamentos ainda precisa integrar
seu cliente de saída e provisionar o cliente OAuth específico nos ambientes.

## Documentação operacional

- [Identificadores de Usuario Entre Autenticacao e Identidade](/Users/thiago/Desenvolvedor/flutter/eickrono-identidade-servidor/documentacao/identificadores_usuario_autenticacao_identidade.md)
- [Checklist Técnico: Vínculos Sociais Plurais no Cadastro](/Users/thiago/Desenvolvedor/flutter/eickrono-identidade-servidor/checklist_tecnico_vinculos_sociais_plural_cadastro.md)
