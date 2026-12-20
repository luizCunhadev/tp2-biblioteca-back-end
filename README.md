# TP2 - Sistema de Gestão de Biblioteca Universitária (OO)

Projeto de Bloco: Desenvolvimento Back-End [26E4_5] - Luiz Cunha - Java 21, sem frameworks.

## Estrutura
- `docs/` - diagramas UML (PNG), fontes dos diagramas (`docs/fontes/`: PlantUML e Graphviz), log de execução e o PDF do TP2.
- `src/` - código-fonte (pacotes `biblioteca.dominio`, `biblioteca.servico`, `biblioteca.excecoes`, `biblioteca`).

## Como executar
```
mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')   # Linux/macOS
java -cp out biblioteca.Main          # programa de console
java -cp out biblioteca.Verificacao   # 23 verificações automáticas
```
No IntelliJ: marque `src` como Sources Root e execute `biblioteca.Main`.

Dados de exemplo carregados na inicialização: membros A001 (aluno), P001 (professor), F001 (funcionário); patrimônios PAT-001 a PAT-004; ISBN 9780132350884, 9788577808076, 9788582601976.

## Regenerar os diagramas
```
plantuml -tpng docs/fontes/*.puml
dot -Tpng docs/fontes/comunicacao_uc02.dot -o docs/comunicacao_uc02.png
```
