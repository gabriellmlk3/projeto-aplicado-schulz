# MVP Final e Manual do Usuário

Nessa entrega o programa ficou pronto para o técnico usar sem abrir o VS Code ou o terminal. Ele escolhe a planilha que sai da MMC (Registro MMC.xlsx) e o programa limpa os dados, grava no banco, mostra o que foi aprovado e reprovado e gera o certificado.

## Arquitetura

![Fluxo do programa](docs/img/fluxo.png)

As classes da AV03 continuaram e entraram estas novas:

- **LeitorPlanilha:** abre o arquivo .xlsx e lê as células
- **Saneamento:** limpa os dados (espaços, número com vírgula, data etc.)
- **ImportadorPlanilha:** lê a planilha, confere as regras e grava no banco
- **GeradorCertificado:** gera o certificado em .txt
- **TelaPrincipal:** a janela do programa

O item 07 do roteiro ficou dividido nessas classes, porque no Java o nome do arquivo tem que ser igual ao nome da classe.

Usamos algumas regras de saneamento da AV01. As principais são: trocar vírgula por ponto nos números, tirar espaços sobrando, não importar se o equipamento ou o metrologista não estiver cadastrado ou se a MMC da planilha não for o padrão cadastrado e não deixar importar a mesma planilha duas vezes. Quando o programa corrige alguma coisa aparece um AVISO, e quando rejeita aparece um ERRO.

O cálculo é o mesmo da AV03: o valor obtido é a média das duas medições e a característica é aprovada se ficar entre os limites de tolerância. O certificado só é aprovado se todas as características forem aprovadas.

## Como gerar o executável

Precisa ter o JDK 11 ou mais novo. É só rodar o `build.bat` na pasta do projeto. O programa sai em `Schulz_Calibracao/Schulz_Calibracao.jar`, já com o driver do SQLite dentro.

Para usar, o computador precisa ter o Java 11 ou mais novo. É só abrir o `Executar.bat` que está na pasta Schulz_Calibracao.

## Manual do usuário

**1.** Abra o programa pelo `Executar.bat`.

![Tela inicial](docs/img/tela_1_inicial.png)

**2.** Clique em "Escolher planilha..." e escolha o relatório da MMC.

**3.** Confira o setor solicitante e clique em "Importar e sanear". A tabela mostra cada característica com o status APROVADO ou REPROVADO e embaixo aparecem o resultado e os avisos.

![Planilha importada](docs/img/tela_2_importado.png)

**4.** No campo "Mostrar" dá para ver só as aprovadas ou só as reprovadas, e no campo "Certificado" dá para abrir um certificado que já foi importado.

![Só as reprovadas](docs/img/tela_3_reprovadas.png)

**5.** Clique em "Gerar certificado". Ele é salvo em .txt na pasta certificados, ao lado do programa.

![Certificado](docs/img/certificado_00001.png)

Se a planilha tiver algum problema, o programa mostra o erro e não grava nada:

![Erro](docs/img/tela_5_erro.png)

## Testes

Testamos com o próprio .jar. As planilhas estão em `Schulz_Calibracao/planilhas_teste` e o resultado em `Schulz_Calibracao/resultados_testes`.

| Planilha | O que testa | Resultado |
|---|---|---|
| Registro MMC.xlsx | Caso real da Schulz | 8 aprovadas e 6 reprovadas, certificado REPROVADO |
| teste_aprovado.xlsx | Tudo dentro da tolerância | 14 aprovadas, certificado APROVADO |
| teste_saneamento.xlsx | Dados bagunçados | Dados corrigidos e 1 característica rejeitada |
| teste_equipamento_nao_cadastrado.xlsx | Equipamento que não existe | Não importou |
| teste_metrologista_nao_cadastrado.xlsx | Metrologista que não existe | Não importou |
| Registro MMC.xlsx de novo | Importar duas vezes | Não duplicou |
| teste_layout_errado.xlsx | Planilha errada | Mostrou erro |

Todos deram o resultado esperado. No caso real os valores bateram com o certificado 00091/2026 da Schulz.

## Conclusão

Com essa entrega o projeto ficou completo: o programa lê o relatório da MMC sem ninguém digitar nada e gera o certificado já dizendo se cada característica foi aprovada. Assim o técnico não precisa mais copiar números de uma planilha para outra.

Ficou para depois: calcular a incerteza pelo orçamento completo, ter uma tela de cadastro de equipamentos e metrologistas e gerar o certificado em PDF.
