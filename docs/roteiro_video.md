# Roteiro do vídeo (até 5 min)

1. **(0:00-0:30) Contexto.** Sistema de biblioteca, trilha Java, regra "o código deriva do modelo".
2. **(0:30-1:30) Diagrama de classes.** Mostrar a Figura 1. Explicar: herança de Membro (abstrata, `getTipo()`), composição Livro-Exemplar (construtor restrito ao pacote), associações de Emprestimo e Reserva, `RegrasBiblioteca` como ponto único de regras (RNF05), `Biblioteca` como fachada dos casos de uso.
3. **(1:30-2:30) Sequência e comunicação.** Abrir UC02 (sequência e comunicação lado a lado) e mostrar que as mensagens são os métodos do código. Citar rapidamente UC03 e UC04.
4. **(2:30-4:00) Programa em execução.** Rodar `Main`: consultar acervo; empréstimo; empréstimo do mesmo exemplar (erro); devolução com data atrasada (ex.: 30/12/2027 para ver a multa); reserva com exemplar disponível (erro); entrada inválida ("abc").
5. **(4:00-4:40) Código.** Mostrar `Membro` e `Aluno` (polimorfismo), `Biblioteca.registrarEmprestimo` (exceções checadas) e a coleção `Map<String, Queue<Reserva>>` (fila FIFO).
6. **(4:40-5:00) Rastreabilidade.** Seção 4 do PDF: tabela classe-arquivo e as divergências D1 e D2 (o que mudou no código e o que mudou no diagrama, e por quê).

Perguntas que a banca pode fazer: por que Membro é abstrata se o prazo é igual para todos? Por que exceções checadas? Por que Queue e não List? Por que RegrasBiblioteca é separada?
