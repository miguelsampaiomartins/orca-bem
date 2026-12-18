# OrçaBem

Aplicativo desktop de orçamento pessoal, feito em Java 17 e Swing. O OrçaBem reúne lançamentos, categorias, orçamentos e metas em um painel simples, com identidade própria em verde-floresta, marfim e âmbar. Os dados ficam no próprio computador; não há conta, servidor ou banco em nuvem.

## O que faz

- Registra receitas e despesas com data, categoria, descrição opcional e valor.
- Permite editar ou excluir um lançamento selecionado e pesquisar por descrição ou categoria.
- Apresenta quanto sobra depois dos gastos, receitas, despesas e o orçamento restante apenas nas categorias com limite definido; gastos sem limite não geram orçamento negativo.
- Mostra, na visão geral, o gasto e o limite de cada categoria, além do fluxo de caixa de receitas e despesas no mês de referência, nos últimos 3 ou 6 meses, ou em todo o período registrado.
- Permite definir limites mensais por categoria e comparar o limite com o gasto realizado, com alertas em linguagem simples quando está perto ou foi ultrapassado.
- Permite adicionar e remover categorias de receitas e despesas. Lançamentos antigos e orçamentos salvos são preservados quando uma categoria sai da lista.
- Inclui uma meta de economia por mês com uma barra de progresso baseada no saldo líquido do período.
- Mantém vários investimentos nomeados, cada um com saldo e meta de valor opcional. Permite registrar, editar ou remover aportes e resgates, escolher o investimento associado, acompanhar saldos individuais ou agregados no gráfico (Atual, 3 meses, 6 meses e Todo) e comparar o saldo à meta. Cada aporte pode usar receita registrada (reduz as receitas disponíveis daquele mês) ou ser externo (não entra como receita). Históricos antigos são migrados para “Investimento legado”, sem perder movimentos. O app não consulta preços de mercado nem estima rentabilidade.
- Permite criar, alternar e excluir perfis locais independentes pelos botões **Criar perfil** e **Gerenciar perfis** abaixo do seletor. A janela de gerenciamento abre ampliada; a exclusão pede confirmação e remove os dados do perfil inativo. O perfil ativo e o perfil Pessoal (que conserva os dados legados) são protegidos.
- Compara os gastos com o período equivalente do mês anterior e exibe observações na área de Insights.
- Importa e exporta lançamentos em CSV.
- Gera, em **Dados e privacidade**, um relatório financeiro geral em PDF com resumo do perfil ativo, receitas disponíveis, despesas por categoria, fluxo dos últimos 12 meses, limites e meta de economia do mês selecionado, além dos saldos/metas de investimentos. O arquivo é criado localmente; o usuário escolhe onde salvar e pode abrir o PDF ao terminar. A exportação não envia dados para a internet.
- Salva automaticamente os dados do perfil ativo somente neste computador.
- Organiza o conteúdo em Visão geral, Movimentações, Orçamentos, Investimentos, Categorias, Insights e Dados e privacidade.
- Usa ícones vetoriais desenhados em Java2D para essas áreas, sem depender de glifos especiais instalados no Windows.
- Permite abrir a pasta local dos dados e importar/exportar CSV na área de privacidade.
- Permite personalizar as cores do tema entre Branco, Verde (padrão), Vermelho, Rosa e Azul ou escolher uma cor livre pelo quadro de cores. A cor personalizada também tinge fundos, cartões, campos, bordas e gráficos; a preferência é salva para a próxima abertura.
- Filtra lançamentos por receita ou despesa e mantém o atalho de novo lançamento sempre visível.
- Sugere categorias personalizadas conforme o tipo do lançamento e atualiza planejado, gasto e restante enquanto você edita os orçamentos, sem incluir no restante gastos de categorias sem limite.
- Verifica automaticamente a versão estável mais recente ao abrir o app e a cada 6 horas enquanto ele permanece aberto; quando existe uma versão nova, avisa o usuário sem iniciar o download até ele confirmar. O botão de verificação manual também permanece disponível. Com confirmação, baixa `OrcaBem.exe` para a pasta de downloads após conferir automaticamente a integridade do arquivo. A partir da v1.0.4, é possível instalar e reiniciar pelo app; versões antigas exigem abrir manualmente a primeira atualização.

## Requisitos

- Java 17 ou superior instalado para abrir o executável do Windows.
- JDK 17 ou superior para compilar o código-fonte Java.

O aplicativo usa somente bibliotecas incluídas no JDK, sem Maven ou dependências externas.

## Executar

No Windows, dê dois cliques em `OrcaBem.exe` na raiz do repositório. O executável contém o aplicativo e não depende de um arquivo `.bat` para iniciar.

Para preservar os dados criados por cópias anteriores do executável público, o `OrcaBem.exe` usa `%USERPROFILE%\.bolso-claro`, o mesmo local padrão do código-fonte. O aplicativo não migra dados entre pastas.

## Atualizações

O botão **Verificar atualização** consulta a última Release estável de `miguelsampaiomartins/orca-bem`. Se houver uma versão mais nova, o app pede confirmação, mostra as notas e baixa o asset `OrcaBem.exe` para `Downloads`, conferindo automaticamente a integridade antes de salvar. **Instalar e reiniciar** aguarda o encerramento de todas as instâncias do executável, tenta novamente a substituição atômica quando o Windows mantém um bloqueio temporário e abre o arquivo instalado atualizado. A janela de gerenciamento de perfis tem ações textuais visíveis. Se a troca falhar, o app mantém o download e informa onde consultar o registro de diagnóstico, em vez de abrir silenciosamente uma cópia paralela. As versões anteriores à v1.0.4 não têm essa etapa de instalação: para fazer essa primeira atualização, abra manualmente o `.exe` baixado; as próximas poderão usar o botão de instalação.

Para publicar uma versão futura, atualize `APP_VERSION` em `OrcaBemApp.java`, compile o executável correspondente e publique uma Release estável com uma tag semântica, por exemplo `v1.0.7`, anexando o arquivo exatamente como `OrcaBem.exe`. O executável deve receber a propriedade Launch4j `-Dlaunch4j.exefile="%EXEFILE%"` para identificar o caminho de instalação. Releases em rascunho ou pré-lançamento não são consideradas pelo verificador.

## Ícone

O mesmo ícone é usado na barra de título, na barra de tarefas e na marca do app. A imagem de 512 × 512 está em `favicon.png` e em `src/main/resources/orcabem-icon.png`; `AppIcon` gera os tamanhos necessários para a interface.

## Armazenamento local

Os dados ficam em `%USERPROFILE%\.bolso-claro`. O perfil **Pessoal** usa diretamente os arquivos legados para preservar os dados existentes; cada perfil adicional recebe uma subpasta exclusiva em `profiles`. O catálogo guarda o nome e o perfil ativo:

```text
%USERPROFILE%\.bolso-claro\transacoes.csv
%USERPROFILE%\.bolso-claro\orcamentos.properties
%USERPROFILE%\.bolso-claro\categorias.properties
%USERPROFILE%\.bolso-claro\metas.properties
%USERPROFILE%\.bolso-claro\investimentos.properties
%USERPROFILE%\.bolso-claro\profiles.properties
%USERPROFILE%\.bolso-claro\profiles\<id-do-perfil>\transacoes.csv
%USERPROFILE%\.bolso-claro\profiles\<id-do-perfil>\orcamentos.properties
%USERPROFILE%\.bolso-claro\profiles\<id-do-perfil>\categorias.properties
%USERPROFILE%\.bolso-claro\profiles\<id-do-perfil>\metas.properties
%USERPROFILE%\.bolso-claro\profiles\<id-do-perfil>\investimentos.properties
```

O nome legado `.bolso-claro` é mantido intencionalmente para que usuários que atualizem a partir da versão anterior continuem vendo os mesmos dados. Para fazer backup, copie toda essa pasta. Remover os arquivos apaga os dados locais dos perfis. Para testar em outro local sem tocar nos dados normais, passe `-Dorcabem.data.dir=<caminho>` ao iniciar o Java.

## CSV

A importação aceita cabeçalho opcional e cinco colunas, nesta ordem: `data`, `tipo`, `categoria`, `descricao`, `valor`. A descrição pode ficar vazia. Datas em `AAAA-MM-DD` ou `DD/MM/AAAA`; tipo `receita` ou `despesa`. São aceitos arquivos separados por vírgula ou ponto e vírgula, com valores decimais usando ponto ou vírgula. Campos que contenham o separador devem estar entre aspas. Exemplo no formato brasileiro:

```csv
data;tipo;categoria;descricao;valor
2026-10-03;receita;Salário;Pagamento mensal;5200,00
2026-10-05;despesa;Restaurantes;"Almoço, sábado";74,50
```

A importação acrescenta os lançamentos aos dados existentes. A exportação inclui todos os lançamentos.

## Estrutura

```text
src/main/java/br/com/bolsoclaro/
  OrcaBemApp.java     interface Swing do OrçaBem e fluxo principal
  FinancialReportPdf.java gera e pagina o relatório PDF local usando apenas o JDK
  UpdateService.java  consulta Releases públicas e baixa o executável com conferência de integridade
  UpdateInstaller.java substitui e reinicia o executável após o processo atual encerrar
  AppIcon.java        ícone vetorial do aplicativo, renderizado em vários tamanhos
  Transaction.java    modelo de receita/despesa
  CsvStore.java       armazenamento e leitura/escrita CSV
  BudgetStore.java    persistência de limites por mês e categoria
  CategoryStore.java  categorias pessoais de receitas e despesas
  SavingsGoalStore.java metas de economia mensais
  ProfileStore.java   catálogo e exclusão segura de perfis locais independentes
  InvestmentStore.java histórico local de aportes e resgates
  TrendChart.java     gráfico Java2D de fluxo de caixa mensal
src/main/resources/
  orcabem-icon.png    ícone PNG do aplicativo
```
