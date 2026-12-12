# Identificadores de Usuario Entre Autenticacao e Identidade

## Objetivo

Este documento registra a semantica dos identificadores usados entre
autenticacao, identidade/perfil, produtos e futuras licencas de assinatura.

## Regra

`sub`, `pessoaId` e `usuarioId/perfilSistemaId` nao devem ser tratados como a
mesma numeracao.

- `sub`: sujeito OIDC/Keycloak e identificador canonico da sessao autenticada.
- `subjectRemoto`: nome usado em alguns modelos para persistir o mesmo sujeito
  remoto da autenticacao.
- `pessoaId`: identificador da Pessoa canonica no dominio de identidade/perfil.
- `usuarioId` / `perfilSistemaId`: identificador do perfil do usuario em um
  produto ou sistema. Quando `usuarioId` aparecer em contrato legado, validar se
  ele representa `perfilSistemaId`.

## Evidencia no Modelo Atual

- `PessoaCanonicaConfirmada` carrega `pessoaId`, `sub` e `emailPrincipal` como
  campos separados.
- `CadastroConta` carrega `subjectRemoto`, `pessoaIdPerfil` e
  `perfilSistemaId` como campos separados.
- `VinculoOrganizacional` usa `pessoaIdPerfil` e `perfilSistemaId`, sem
  substituir o sujeito da sessao.
- A autenticacao usa o `sub` do JWT para resolver contexto; identidade/perfil
  pode resolver por `pessoaId`, `sub` ou e-mail conforme o contrato interno.

## Diretriz Para Novos Contratos

Contratos novos devem preferir nomes explicitos:

- `sub` para vinculo de sessao/autenticacao;
- `pessoaId` para Pessoa canonica;
- `perfilSistemaId` para perfil no produto/sistema;
- `usuarioId` somente quando for requisito de compatibilidade, documentando o
  que ele representa.

Licencas, auditoria de sessao e direitos offline devem usar `sub` como vinculo
primario e carregar `pessoaId`/`perfilSistemaId` apenas como contexto auxiliar
quando estiverem disponiveis.
