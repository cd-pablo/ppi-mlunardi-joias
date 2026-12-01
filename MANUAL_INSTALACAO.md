# Manual de instalação do MLunardi Jóias

Você precisa de um computador com Windows 10 ou 11, do XAMPP instalado e dos arquivos deste projeto. O pacote do programa já inclui o Java.

## 1. Inicie o Apache e o MySQL

![Painel do XAMPP com Apache e MySQL em verde](docs/manual/01-xampp-iniciado.jpg)

Abra o **XAMPP Control Panel**. Clique em **Start** nas linhas **Apache** e **MySQL**. Quando os dois estiverem em verde e os botões mostrarem **Stop**, os serviços já estão rodando.

## 2. Abra o phpMyAdmin

![Página inicial do phpMyAdmin com a guia Importar no menu superior](docs/manual/02-abrir-phpmyadmin.jpg)

Em um navegador, abra [localhost/phpmyadmin](http://localhost/phpmyadmin/). Na página inicial do servidor, clique na guia **Importar**, no menu superior.

## 3. Abra o seletor de arquivos

![Guia Importar com o botão Escolher arquivo](docs/manual/03-guia-importar.jpg)

Na seção **Arquivo a importar**, clique em **Escolher arquivo**. Na janela que abrir, vá até a pasta `banco` do projeto.

## 4. Selecione o arquivo SQL

![Campo de arquivo do phpMyAdmin mostrando instalacao.sql selecionado](docs/manual/04-arquivo-selecionado.jpg)

Escolha apenas um arquivo e clique em **Abrir**:

- [instalacao.sql](banco/instalacao.sql) para começar com as tabelas vazias, como no print.
- [mlunardi_joias.sql](banco/mlunardi_joias.sql) para restaurar os cadastros e as vendas do backup privado.

Os dois arquivos criam a base `mlunardi_joias`. Se ela já existir e estiver pronta para uso, pule para o passo 8. Para restaurar um backup, use uma instalação sem essa base. Exporte uma cópia das informações atuais antes de qualquer substituição.

## 5. Importe o arquivo

![Formato SQL selecionado e botão Importar no fim da página](docs/manual/05-enviar-importacao.jpg)

Role até o fim da página, confira que o formato está como **SQL** e clique no botão **Importar**.

## 6. Confira a confirmação

![Mensagem verde de importação finalizada com sucesso](docs/manual/06-importacao-concluida.jpg)

Aguarde a mensagem verde **Importação finalizada com sucesso**. Em seguida, confira as tabelas para confirmar que a base está pronta.

## 7. Confira as tabelas

![Aba Estrutura do phpMyAdmin mostrando as cinco tabelas na base de demonstração](docs/manual/07-tabelas-importadas.jpg)

Clique no banco **mlunardi_joias** no painel esquerdo. Se ele estiver agrupado, expanda **mlunardi** primeiro. Na aba **Estrutura**, confira as tabelas `administrador`, `banho`, `cliente`, `produto` e `venda`. O print mostra uma base temporária usada para a demonstração.

## 8. Abra a opção Extrair Tudo

![Menu do Explorador de Arquivos com a opção Extrair Tudo](docs/manual/08-extrair-tudo.jpg)

No Explorador de Arquivos, abra `dist/atual` e clique com o botão direito no pacote [MLunardiJoiasV2.zip](dist/atual/MLunardiJoiasV2.zip). Escolha **Extrair Tudo…**.

## 9. Escolha onde extrair

![Janela do Windows para escolher o destino e clicar em Extrair](docs/manual/09-escolher-destino.jpg)

Escolha a pasta de destino, deixe marcada a opção **Mostrar arquivos extraídos quando concluído** e clique em **Extrair**.

## 10. Abra o executável

![Pasta extraída com MLunardiJoiasV2.exe, app e runtime](docs/manual/10-abrir-executavel.jpg)

Na pasta que abriu após a extração, dê dois cliques em **MLunardiJoiasV2.exe**. Mantenha as pastas `app` e `runtime` junto do executável.

## 11. Faça o login

![Tela real de acesso com campos Login e Senha e botão Entrar](docs/manual/11-fazer-login.jpg)

Digite `admin` em **Login** e `1234` em **Senha**. Clique em **Entrar**.

## 12. Confira o menu do programa

![Menu Gestão da loja com os botões Produtos, Clientes e Vendas](docs/manual/12-menu-do-programa.jpg)

Quando aparecer a tela **Gestão da loja**, você pode acessar **Produtos**, **Clientes** e **Vendas**.

## 13. Abra a configuração de banho se instalou uma base vazia

![Menu Produtos com o botão Atualizar valor do banho](docs/manual/13-atualizar-banho.jpg)

Se você importou `instalacao.sql`, os valores dos banhos começam em zero. No menu **Gestão da loja**, clique em **Produtos** e depois em **Atualizar valor do banho**.

## 14. Informe o valor por grama

![Formulário com o código do banho, o valor por grama e o botão Atualizar](docs/manual/14-formulario-banho.jpg)

Digite um dos códigos (`P5`, `O3` ou `O7`) e informe o valor por grama em reais. Clique em **Atualizar** e repita para os outros códigos que você usa antes de cadastrar os produtos.

## Se algo não funcionar

- **O phpMyAdmin não abre.** Veja se o Apache está rodando no XAMPP e tente abrir o endereço de novo.
- **O programa não conecta ao banco.** Confira se o MySQL está em execução e se a base `mlunardi_joias` tem as tabelas do passo 7. O pacote usa `localhost:3306` com `root` e senha vazia. Se sua instalação usa outra porta ou credenciais, ajuste a configuração em [ConexaoBanco.java](src/mlunardi/ConexaoBanco.java) e gere o pacote novamente.
- **O executável dá erro ao abrir.** Extraia o ZIP por completo e rode o arquivo na pasta extraída, junto de `app` e `runtime`.
