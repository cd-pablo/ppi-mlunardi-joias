# Manual de instalação — MLunardi Jóias

## Requisitos

- Windows 10 ou 11.
- XAMPP instalado.
- Espaço para extrair o pacote do aplicativo.
- O executável já inclui o runtime Java; não é necessário instalar Java para usar esta versão.

## 1. Iniciar o banco pelo XAMPP

1. Abra o XAMPP Control Panel.
2. Inicie **Apache** para acessar o phpMyAdmin.
3. Inicie **MySQL** (MariaDB).
4. Confirme que os dois serviços estão ativos.

![XAMPP Control Panel com Apache e MySQL iniciados](docs/manual/01-xampp-iniciado.png)

*No painel, os serviços iniciados aparecem destacados em verde.*

## 2. Criar o banco pelo phpMyAdmin

1. Acesse http://localhost/phpmyadmin.
2. Abra a guia **Importar** na página inicial do servidor.
3. Escolha o arquivo banco/instalacao.sql deste projeto.
4. Clique em **Importar**.

![Ilustração do caminho de importação no phpMyAdmin](docs/manual/02-importacao-banco.svg)

*Ilustração do caminho na tela; os botões podem mudar um pouco conforme a versão do phpMyAdmin.*

Para restaurar o banco com os dados existentes, selecione `banco/mlunardi_joias.sql`. Para criar uma base vazia, selecione `banco/instalacao.sql`. Importe apenas um desses arquivos. A instalação vazia inclui os tipos de banho P5, O3 e O7 com valor inicial de R$ 0,00; atualize esses valores em **Produtos > Atualizar valor do banho** antes de cadastrar produtos.

Faça um backup antes de importar sobre um banco que já tenha dados. O arquivo `banco/mlunardi_joias.sql` contém dados reais da loja e está incluído neste repositório privado. Mantenha o repositório privado e não compartilhe esse arquivo publicamente.

## 3. Abrir o aplicativo

1. Extraia dist/atual/MLunardiJoiasV2.zip para uma pasta.
2. Abra essa pasta e execute MLunardiJoiasV2.exe.
3. Entre com o usuário admin e senha 1234.

![Ilustração das etapas para abrir e entrar no aplicativo](docs/manual/03-abrir-aplicativo.svg)

*Ilustração orientativa; o visual da tela pode variar conforme a resolução do computador.*

O aplicativo conecta ao banco mlunardi_joias em localhost:3306 usando o usuário root sem senha, que é a configuração padrão do XAMPP.

## 4. Configuração diferente do padrão

Se o MySQL estiver em outra porta, ou se o usuário root tiver senha, ajuste os campos usuario, senha e url em src/mlunardi/ConexaoBanco.java e gere novamente o pacote. Não publique senhas reais no repositório.

## Solução de problemas

- **Falha ao conectar:** verifique se MySQL está ativo no XAMPP, se o banco mlunardi_joias foi importado e se a porta e as credenciais correspondem ao arquivo de conexão.
- **phpMyAdmin não abre:** inicie Apache no XAMPP e tente novamente.
- **Valores de banho zerados:** configure P5, O3 e O7 pela tela de atualização de banho antes de cadastrar produtos.
- **O executável não inicia:** extraia o ZIP completamente e execute o EXE dentro da pasta extraída; não execute de dentro da visualização do ZIP.
