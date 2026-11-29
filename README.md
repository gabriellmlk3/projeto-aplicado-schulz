# Projeto Aplicado I - Certificados de Calibração da Schulz

Projeto da unidade curricular Projeto Aplicado I, feito com a Schulz S.A. O laboratório de metrologia da Schulz emite os certificados de calibração copiando os resultados da MMC para planilhas do Excel, o que dá erro de digitação e toma tempo conferindo linha por linha.

O nosso MVP lê o relatório que sai da MMC, limpa os dados, grava no SQLite, mostra o que foi aprovado ou reprovado e gera o certificado.

**Integrantes:** André Cândido Garcia, Elaine Klug, Gabriel Olbrisch de Souza, Pietro Eike Marques dos Santos, Caique

**Curso:** Superior de Tecnologia em Análise e Desenvolvimento de Sistemas - UniSENAI ADS - 120727 GR ADSI 2026/2

**Docentes:** Hugo Menezes Barra e Rodrigo Losina

## Entregas

| Entrega | Tema | Arquivos |
|---|---|---|
| AV01 | Identificação do problema e levantamento de requisitos | [docs/AV01](docs/AV01%20-%20Identificacao%20do%20Problema%20e%20Levantamento%20de%20Requisitos.pdf) |
| AV02 | Modelagem do banco de dados | [01_estrutura.md](01_estrutura.md), [02_dicionario.md](02_dicionario.md), [03_banco.sql](03_banco.sql), [docs/AV02](docs/AV02%20-%20Modelagem%20e%20estrutura%C3%A7%C3%A3o%20do%20banco%20de%20dados.pdf) |
| AV03 | Classes em Java e conexão com o SQLite | [src](src), [06_mvp_parte1.md](06_mvp_parte1.md), [docs/AV03](docs/AV03%20-%20Constru%C3%A7%C3%A3o%20do%20MVP.pdf) |
| AV04 | MVP final e executável | [src](src), [Schulz_Calibracao](Schulz_Calibracao), [build.bat](build.bat), [08_mvp_final_manual.md](08_mvp_final_manual.md) |

## Pastas

```
src/                 código em Java
lib/                 driver do SQLite
Schulz_Calibracao/   programa pronto, planilhas de teste e resultados dos testes
docs/                documentos das entregas e imagens do manual
```

## Como usar

Precisa ter o Java 11 ou mais novo (https://adoptium.net). Depois é só abrir a pasta Schulz_Calibracao e dar dois cliques no Executar.bat. O passo a passo com imagens está no [manual](08_mvp_final_manual.md#manual-do-usuário).

## Como gerar o .jar

Com o JDK 11 ou mais novo, rodar o `build.bat` na pasta do projeto. O programa sai em `Schulz_Calibracao/Schulz_Calibracao.jar`.

Para rodar pelo VS Code, abrir a pasta do projeto com o Extension Pack for Java, abrir o src/Main.java e clicar em Run.

## Tecnologias

Java 11 com Swing, SQLite (sqlite-jdbc 3.54.1.0), VS Code e DBeaver.
