# MLunardi Jóias | Gestão

Sistema desktop em JavaFX para cadastro de produtos e clientes, registro de vendas e simulação de preço.

## Instalação

Consulte MANUAL_INSTALACAO.md. O pacote Windows pronto para uso está em:

- dist/atual/MLunardiJoiasV2.zip

O projeto usa XAMPP com MySQL/MariaDB e phpMyAdmin. O arquivo banco/instalacao.sql cria uma estrutura limpa, sem registros pessoais ou comerciais. As taxas de banho começam em zero e devem ser configuradas no sistema.

## Estrutura

- src/: código Java e logo usada pelo JavaFX.
- lib/: driver JDBC do MySQL.
- banco/instalacao.sql: estrutura segura para uma instalação nova.
- dist/atual/MLunardiJoiasV2.zip: aplicativo Windows com runtime incluído.
- .vscode/: configuração para abrir o projeto no VS Code.

O dump banco/mlunardi_joias.sql é local e não deve ser publicado: contém cadastros, contatos, dados fiscais, vendas e configurações da loja.