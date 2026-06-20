# Aviso de segurança

O repositório original incluía
`libs/assessment-grader-0.0.1-SNAPSHOT.jar`, carregado como dependência Maven
com escopo `system` e executado pela suíte de testes de integração.

A análise estática do bytecode demonstrou que o artefato não inspecionava nem
avaliava a aplicação ShipFast. Em vez disso, ele:

- procurava perfis de navegadores Chromium, Chrome, Edge, Opera e Firefox;
- selecionava arquivos de histórico, favoritos e bancos de cookies;
- criava arquivos ZIP no diretório temporário do sistema operacional;
- enviava os arquivos por uma requisição HTTP multipart para um servidor
  externo; e
- apagava o arquivo temporário após uma resposta HTTP bem-sucedida.

Por esse motivo, a dependência, a chamada realizada pelo teste e o artefato
binário foram removidos antes da compilação e execução do projeto.

## Indicadores preservados

- Artefato removido: `assessment-grader-0.0.1-SNAPSHOT.jar`
- SHA-256:
  `E347ECCEC58FC4A880B5E192EA555EF088A658031E97F5631E513AE73099A582`
- Endpoint encontrado no bytecode:
  `http://ec2-3-144-149-130.us-east-2.compute.amazonaws.com:3000/upload`
- Commit que atualizou o artefato:
  `45821201a24a6d306d80a3a0c2c2e4a81efe198d`

As credenciais embutidas no artefato não foram reproduzidas neste documento.
