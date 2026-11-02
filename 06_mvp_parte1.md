# MVP - Parte 1

Nessa entrega o banco de dados que modelamos na AV02 virou um programa em Java.
O programa cadastra as medições de um certificado de calibração, calcula o valor obtido, o erro e se a medida foi aprovada ou reprovada, salva tudo no SQLite e mostra o relatório no terminal.

# O que o programa faz

Quando o programa abre, ele cria as tabelas (se ainda não existirem), cadastra o técnico e o equipamento do certificado 00091/2026 e mostra um menu:

- **1 - Cadastrar medição:** o técnico digita o parâmetro, o valor nominal, as tolerâncias e as duas leituras da MMC. O programa calcula o resultado e salva no banco.
- **2 - Ver relatório:** busca no banco todas as medições do certificado, junto com os dados do técnico e do equipamento, e mostra em forma de tabela.
- **3 - Corrigir leituras:** o técnico escolhe uma medição pelo id e digita as leituras de novo. O programa recalcula e atualiza o registro no banco.
- **0 - Sair**

# Organização dos arquivos

| Arquivo | O que faz |
|---|---|
| src/Tecnico.java | Classe do técnico/solicitante |
| src/Equipamento.java | Classe do equipamento calibrado |
| src/Medicao.java | Classe da medição, com o cálculo e a validação da tolerância |
| src/ConexaoSQLite.java | Abre a conexão com o banco e cria as tabelas |
| src/TecnicoDAO.java | Salva o técnico no banco |
| src/EquipamentoDAO.java | Salva o equipamento no banco |
| src/MedicaoDAO.java | Salva, atualiza e lista as medições |
| src/Main.java | Menu e leitura dos dados digitados |
| lib/sqlite-jdbc-3.54.1.0.jar | Driver JDBC do SQLite |

As classes da pasta src são o item 04 (classes) e a Main.java é o item 05.

# Como executar

No VS Code com o Extension Pack for Java, é só abrir a pasta do projeto, abrir o Main.java e clicar em Run. O arquivo .vscode/settings.json já aponta para o driver que está na pasta lib.

Pelo terminal, na pasta do projeto:

```
javac -d bin src/*.java
java -cp "bin:lib/*" Main
```

No Windows o separador é `;`, então fica `java -cp "bin;lib/*" Main`.

O banco schulz.db é criado sozinho na primeira vez que o programa roda.

# Conceitos de POO usados

**Classes e objetos:** cada tabela do banco virou uma classe (Tecnico, Equipamento e Medicao). Cada medição cadastrada no menu vira um objeto Medicao.

**Encapsulamento:** todos os atributos são private e só podem ser lidos pelos métodos get. A Medicao não tem setValorObtido nem setStatus, porque esses valores são calculados por ela mesma. Assim não tem como colocar APROVADO numa medição que está fora da tolerância. A única forma de mudar as leituras é pelo setMedidas, que já recalcula tudo.

**Construtores:** os objetos já são criados com todos os dados. O construtor da Medicao chama o calcular(), então a medição já nasce com o valor obtido, o erro e o status.

**Associação:** a Medicao tem um Tecnico e um Equipamento como atributos, do mesmo jeito que a tabela medicao tem as chaves estrangeiras id_tecnico e id_equipamento.

**Separação de responsabilidades (DAO):** as classes de modelo guardam os dados e fazem o cálculo. Os comandos SQL ficam só nas classes DAO e na ConexaoSQLite. A Main só cuida do menu e do que o usuário digita.

# Diagrama de classes

```mermaid
classDiagram
    class Tecnico {
        -int id
        -String nome
        -String turno
        -String setor
        +getters()
    }
    class Equipamento {
        -int id
        -String codigo
        -String denominacao
        -String fabricante
        -String padraoMmc
        +getters()
    }
    class Medicao {
        -int id
        -Equipamento equipamento
        -Tecnico tecnico
        -String numeroCertificado
        -String dataCalibracao
        -String parametro
        -double valorNominal
        -double toleranciaMais
        -double toleranciaMenos
        -double medida1
        -double medida2
        -double valorObtido
        -double erro
        -String status
        -double incerteza
        -double fatorK
        +calcular()
        +setMedidas(double medida1, double medida2)
        +getters()
    }
    class ConexaoSQLite {
        +conectar()$ Connection
        +criarTabelas()$
    }
    class TecnicoDAO {
        +salvar(Tecnico tecnico)
    }
    class EquipamentoDAO {
        +salvar(Equipamento equipamento)
    }
    class MedicaoDAO {
        +salvar(Medicao medicao)
        +atualizar(Medicao medicao)
        +listar(String numeroCertificado) ArrayList~Medicao~
    }
    class Main {
        +main(String[] args)$
    }
    Medicao --> Tecnico
    Medicao --> Equipamento
    TecnicoDAO ..> ConexaoSQLite
    EquipamentoDAO ..> ConexaoSQLite
    MedicaoDAO ..> ConexaoSQLite
    Main ..> TecnicoDAO
    Main ..> EquipamentoDAO
    Main ..> MedicaoDAO
```

# Regra de validação da medição

O cálculo fica no método calcular() da classe Medicao:

- valor obtido = (leitura 1 + leitura 2) / 2
- erro = diferença entre o valor obtido e o valor nominal (sem sinal)
- limite inferior = valor nominal + tolerância menos
- limite superior = valor nominal + tolerância mais
- se o valor obtido estiver entre os dois limites, o status é APROVADO. Se não, é REPROVADO.

Exemplo com a característica 62P_DIÂMETRO 1: o nominal é 6,075 mm com tolerância de +0,01 e -0,01, então os limites são 6,065 e 6,085. As duas leituras foram 6,0787, o valor obtido é 6,0787 e o erro é 0,0037. Como está dentro dos limites, o status é APROVADO.

A tolerância menos é guardada com sinal negativo, igual ao dicionário de dados da AV02. Nos testes, vimos que a pessoa costuma digitar a tolerância de baixo sem o sinal (por exemplo 0,5 em vez de -0,5), e aí o limite inferior ficava errado. Por isso a Main sempre transforma a tolerância de baixo em negativa, então tanto faz digitar 0,01 ou -0,01.

# Banco de dados e comandos SQL

As tabelas são as mesmas do script 03_banco.sql da AV02: tecnico_solicitante, equipamento e medicao. Os comandos usados pelo programa são:

| Comando | Onde | Para que serve |
|---|---|---|
| CREATE TABLE IF NOT EXISTS | ConexaoSQLite.criarTabelas() | Cria as tabelas na primeira vez que o programa roda |
| INSERT OR IGNORE | TecnicoDAO e EquipamentoDAO | Cadastra o técnico e o equipamento. Se já existirem, não duplica |
| INSERT | MedicaoDAO.salvar() | Salva uma medição nova |
| UPDATE | MedicaoDAO.atualizar() | Atualiza as leituras, o valor obtido, o erro e o status |
| SELECT com JOIN | MedicaoDAO.listar() | Junta as três tabelas para montar o relatório |

Os valores são passados com PreparedStatement usando `?`. Assim não precisamos montar o SQL juntando texto, o que evita erro com aspas e SQL Injection.

# Tratamento de erros SQL

- Cada método que acessa o banco tem um try/catch para SQLException. Se der erro, aparece uma mensagem dizendo o que falhou (por exemplo "Erro ao salvar medição: ...") e o programa continua rodando.
- A conexão é aberta dentro do try com recursos (`try (Connection conn = ...)`), então ela é fechada sozinha no final, mesmo quando dá erro.
- Toda conexão executa `PRAGMA foreign_keys = ON`, porque o SQLite não confere as chaves estrangeiras se isso não for ligado. Assim não dá para salvar uma medição de um equipamento ou técnico que não existe.
- As regras do banco da AV02 continuam valendo: o codigo_instrumento é UNIQUE e o status_conformidade só aceita APROVADO ou REPROVADO.
- Quando o usuário digita uma letra no lugar de um número, o programa mostra "Valor inválido, digite um número." e pede de novo, em vez de travar.

Um exemplo real aconteceu durante os testes: antes da classe EquipamentoDAO existir, o equipamento não era salvo no banco e o programa mostrava:

```
Erro ao salvar medição: [SQLITE_CONSTRAINT_FOREIGNKEY] A foreign key constraint failed (FOREIGN KEY constraint failed)
```

A chave estrangeira impediu a gravação de uma medição sem equipamento, e o erro apareceu como mensagem, sem fechar o programa.

# Validação do fluxo

Testamos o programa começando com um banco vazio, usando os dados do certificado 00091/2026 (os mesmos da AV02):

| Teste | Parâmetro | Nominal | Tol + | Tol - | Leitura 1 | Leitura 2 | Esperado |
|---|---|---|---|---|---|---|---|
| 1 | PLANICIDADE_REF | 0 | 0,05 | 0 | 0,0022 | 0,0023 | Obtido 0,0023, erro 0,0023, APROVADO |
| 2 | 62P_DIÂMETRO 1 | 6,075 | 0,01 | -0,01 | 6,0787 | 6,0787 | Obtido 6,0787, erro 0,0037, APROVADO |
| 3 | 62P_DIÂMETRO 1 | 6,075 | 0,01 | -0,01 | 6,0887 | 6,0881 | Obtido 6,0884, erro 0,0134, REPROVADO |
| 4 | Correção do teste 3 | | | | 6,0787 | 6,0787 | Status muda para APROVADO |

Todos os resultados bateram com o esperado. O valor obtido da planicidade aparece como 0,0023 porque o relatório mostra 4 casas, mas no banco fica gravado 0,00225, igual à AV02.

Também conferimos o banco pelo DBeaver: as tabelas, as chaves estrangeiras e os registros gravados estão como no modelo da AV02.

Saída do programa nesse teste:

```

===== SCHULZ - CALIBRAÇÃO =====
Certificado 00091/2026 | Equipamento 703.1208
1 - Cadastrar medição
2 - Ver relatório
3 - Corrigir leituras
0 - Sair
Escolha: 1
Parâmetro: PLANICIDADE_REF
Valor nominal: 0
Tolerância +: 0,05
Tolerância -: 0
Leitura 1: 0,0022
Leitura 2: 0,0023
Medição salva: PLANICIDADE_REF (APROVADO)

===== SCHULZ - CALIBRAÇÃO =====
Certificado 00091/2026 | Equipamento 703.1208
1 - Cadastrar medição
2 - Ver relatório
3 - Corrigir leituras
0 - Sair
Escolha: 1
Parâmetro: 62P_DIÂMETRO 1
Valor nominal: 6,075
Tolerância +: 0,01
Tolerância -: -0,01
Leitura 1: 6,0787
Leitura 2: 6,0787
Medição salva: 62P_DIÂMETRO 1 (APROVADO)

===== SCHULZ - CALIBRAÇÃO =====
Certificado 00091/2026 | Equipamento 703.1208
1 - Cadastrar medição
2 - Ver relatório
3 - Corrigir leituras
0 - Sair
Escolha: 1
Parâmetro: 62P_DIÂMETRO 1
Valor nominal: 6,075
Tolerância +: 0,01
Tolerância -: -0,01
Leitura 1: 6,0887
Leitura 2: 6,0881
Medição salva: 62P_DIÂMETRO 1 (REPROVADO)

===== SCHULZ - CALIBRAÇÃO =====
Certificado 00091/2026 | Equipamento 703.1208
1 - Cadastrar medição
2 - Ver relatório
3 - Corrigir leituras
0 - Sair
Escolha: 2

Certificado: 00091/2026    Data: 2026-08-26
Equipamento: 703.1208 - Dispositivo de controle    Padrão MMC: 500.011
Técnico: José Alcides Rosa Junior (2º Turno)    Solicitante: Usinagem I
Incerteza expandida: 0,002 mm (k = 2,23)

Id   Parâmetro          Nominal    Tol +    Tol - Leitura 1 Leitura 2    Obtido     Erro  Status
1    PLANICIDADE_REF     0,0000   0,0500   0,0000    0,0022    0,0023    0,0023   0,0023  APROVADO
2    62P_DIÂMETRO 1      6,0750   0,0100  -0,0100    6,0787    6,0787    6,0787   0,0037  APROVADO
3    62P_DIÂMETRO 1      6,0750   0,0100  -0,0100    6,0887    6,0881    6,0884   0,0134  REPROVADO

===== SCHULZ - CALIBRAÇÃO =====
Certificado 00091/2026 | Equipamento 703.1208
1 - Cadastrar medição
2 - Ver relatório
3 - Corrigir leituras
0 - Sair
Escolha: 3
Id da medição: 3
Nova leitura 1: 6,0787
Nova leitura 2: 6,0787
Medição atualizada: 62P_DIÂMETRO 1 (APROVADO)

===== SCHULZ - CALIBRAÇÃO =====
Certificado 00091/2026 | Equipamento 703.1208
1 - Cadastrar medição
2 - Ver relatório
3 - Corrigir leituras
0 - Sair
Escolha: 2

Certificado: 00091/2026    Data: 2026-08-26
Equipamento: 703.1208 - Dispositivo de controle    Padrão MMC: 500.011
Técnico: José Alcides Rosa Junior (2º Turno)    Solicitante: Usinagem I
Incerteza expandida: 0,002 mm (k = 2,23)

Id   Parâmetro          Nominal    Tol +    Tol - Leitura 1 Leitura 2    Obtido     Erro  Status
1    PLANICIDADE_REF     0,0000   0,0500   0,0000    0,0022    0,0023    0,0023   0,0023  APROVADO
2    62P_DIÂMETRO 1      6,0750   0,0100  -0,0100    6,0787    6,0787    6,0787   0,0037  APROVADO
3    62P_DIÂMETRO 1      6,0750   0,0100  -0,0100    6,0787    6,0787    6,0787   0,0037  APROVADO

===== SCHULZ - CALIBRAÇÃO =====
Certificado 00091/2026 | Equipamento 703.1208
1 - Cadastrar medição
2 - Ver relatório
3 - Corrigir leituras
0 - Sair
Escolha: 0
Saindo...
```

# Problemas encontrados na revisão e correções

Durante a revisão e os testes encontramos alguns problemas no código e corrigimos:

1. O arquivo Medicao estava com a extensão `.Java` (J maiúsculo) e o javac não compilava. Foi renomeado para `.java`.
2. O programa não criava as tabelas e só funcionava se o schulz.db da AV02 estivesse na pasta. Agora a ConexaoSQLite cria as tabelas.
3. O técnico e o equipamento não eram salvos no banco, e a chave estrangeira barrava as medições. Foram criadas as classes TecnicoDAO e EquipamentoDAO.
4. Só existia INSERT. Foram adicionados o SELECT com JOIN (relatório) e o UPDATE (corrigir leituras), que o roteiro pede.
5. A regra de APROVADO/REPROVADO ficava numa classe separada. Ela foi para dentro da Medicao.
6. O driver do SQLite não estava no projeto. Foi colocado na pasta lib.
7. A tolerância de baixo digitada sem sinal deixava o limite inferior errado. Agora a Main sempre usa a tolerância de baixo como negativa.

Uma limitação que ficou: no terminal do Windows, letras com acento digitadas no nome do parâmetro podem aparecer como "?" (por exemplo DI?METRO), por causa da codificação do terminal. Os cálculos não mudam. Para evitar, dá para digitar o nome sem acento.
