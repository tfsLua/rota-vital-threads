# Projeto Integrador — AED Unidade 2 — Rota Vital

## 1. Entrega e correspondência entre linguagens

A U2 mantém a regra da U1: o raciocínio foi implementado primeiro em C e reimplementado em Java. A versão C está em `estruturas-c-u2/` (`include/rota_vital_u2.h`, `src/rota_vital_u2.c`, `tests/test_u2.c`); a versão Java está em `src/main/java/br/com/rotavital/unidade2/`. O topo de `rota_vital_u2.c` traz a tabela completa de tradução, e cada função C e cada método Java citam seu correspondente no comentário.

| Algoritmo | C | Java |
|---|---|---|
| Compatibilidade ABO/Rh | `MATRIZ[8][8]`, `compatibilidade_u2` | `CompatibilidadeAboRh.MATRIZ`, `compativel` |
| Índice por hash | `EstoqueHash`, `Balde`, `estoque_u2_indice` | `EstoqueSangueHash`, `Balde`, `indice` |
| Lista FEFO (inserção ordenada) | `NoBolsa`, `estoque_u2_inserir` | `NoFefo`, `inserir` |
| Alocação compatível + FEFO | `estoque_u2_retirar_compativel` | `retirarCompativel` |
| Vizinho mais próximo | `rota_vizinho_mais_proximo`, `rota_com_coleta` | `RoteirizadorVizinhoMaisProximo.calcular`, `calcularComColeta` |
| Integração | `sistema_u2_atender` | `SistemaRotaVital.atender` |

### Diferenças de linguagem (deliberadas)

| Em C | Em Java | Motivo |
|---|---|---|
| `malloc` / `free`, `estoque_u2_liberar` | `new` + coletor de lixo | Java tem gerência automática de memória |
| ponteiro de saída (`Bolsa *saida`) e retorno 0/1 | retorno da `Bolsa` ou `null` | Java devolve objetos |
| `NoBolsa **pos` (ponteiro para ponteiro) | variáveis `anterior` e `atual` | Java não tem ponteiros |
| `struct Bolsa {int validade; double x, y;}` | `record Bolsa(LocalDate validade, Ponto origem)` | tipos mais ricos na biblioteca Java |
| falha de parâmetro: `return 0` | `IllegalArgumentException` | convenção de erro de cada linguagem |
| estoque como parâmetro de cada função | estoque como atributo de `SistemaRotaVital` | orientação a objetos |

A estrutura do hash é a mesma nas duas linguagens: tabela de 11 baldes, função `(ordinal * 31) mod capacidade`, cada balde encadeado e apontando para a lista FEFO de um grupo. A capacidade pode ser trocada (`estoque_u2_iniciar_capacidade` em C, `new EstoqueSangueHash(int)` em Java).

## 2. Compatibilidade ABO/Rh

A matriz é indexada como `MATRIZ[doador][receptor]`. As oito linhas são O-, O+, A-, A+, B-, B+, AB- e AB+. A linha O- tem oito valores verdadeiros; a linha AB+ só tem verdadeiro na coluna AB+. Assim, A+ pode atender AB+, mas não B+; AB+ não pode atender O-; e O+ não pode atender O- (incompatibilidade só de Rh). A matriz tem 27 pares compatíveis em 64. A consulta acessa duas posições, portanto é `O(1)` em tempo e `O(1)` em memória, pois a matriz tem tamanho fixo 8×8.

Os testes (C e Java) comparam **as 64 células** com um oráculo independente, que não usa a matriz: o doador é compatível quando cada antígeno dele (A, B, Rh) também existe no receptor. Há ainda casos nomeados de doador universal, receptor universal, incompatibilidade ABO, incompatibilidade só de Rh e valor nulo/fora do domínio.

## 3. Hash do estoque e FEFO

O grupo sanguíneo é transformado em índice por `(grupo.ordinal() * 31) mod capacidade`, com capacidade padrão 11. Cada posição guarda uma cadeia de baldes (um por grupo que caiu ali) e cada balde guarda uma lista ligada de bolsas ordenada por validade (e, no empate, por código). Não há `HashMap`, `ArrayList` nem `PriorityQueue`: a estrutura fica visível para avaliação.

Com a capacidade 11, os oito grupos caem em oito índices diferentes (0, 9, 7, 5, 3, 1, 10, 8), então não há colisão. O encadeamento continua implementado e é testado com capacidade 3, em que O- e A+ colidem.

**Inserção FEFO (`inserir`).** Tem três passos: (1) rejeitar código repetido em qualquer grupo, varrendo todo o estoque, `O(n)`; (2) achar o balde do grupo, `O(1)` médio; (3) percorrer a lista do grupo até a primeira validade posterior e ligar o novo nó antes dela, `O(n_g)` para `n_g` bolsas do grupo. O custo total é **`O(n)`**, dominado pela checagem de duplicidade. Mesmo que a bolsa entre na cabeça da lista, a checagem já custou `O(n)`. A memória usada por `n` bolsas é `O(n)`.

**Consulta de grupo (`quantidadeDoGrupo`).** Localiza o balde em `O(1)` médio e percorre a lista do grupo: `O(n_g)`.

**Alocação (`retirarCompativel`).** Percorre as 11 posições da tabela (e as cadeias de baldes, no máximo 8 baldes no total) e compara somente as **cabeças** das listas FEFO dos grupos compatíveis. Como cada cabeça é a menor validade do seu grupo, a menor entre elas é a menor validade global entre os compatíveis. O custo depende apenas da capacidade da tabela e do número de grupos, ambos constantes (11 e 8): `O(1)`. A remoção da cabeça é `O(1)`.

**Busca por código (`buscarCodigo`).** Percorre todos os baldes e listas: `O(n)`. É usada para impedir duplicidade, não para alocar.

## 4. Roteirização por vizinho mais próximo

A rota começa no ponto de partida. Em cada iteração, o algoritmo compara o ponto atual com todos os destinos ainda não visitados, guarda o menor e o marca como visitado. O laço externo executa `n` vezes e o interno executa, no máximo, `n` comparações em cada passo. A complexidade real é `O(n²)` em tempo. Os vetores `visitado`, `todos` e `rota` ocupam `O(n)` de memória. O desempate é determinístico: o primeiro menor índice é preservado (comparação estrita `<`). É uma heurística: não promete a rota ótima, mas é simples, polinomial e reproduzível.

**Coleta antes da entrega.** Aplicar o vizinho mais próximo direto sobre `[origem da bolsa, hospital]` pode visitar o hospital antes de buscar a bolsa quando o hospital está mais perto da partida. Por isso `calcularComColeta` (`rota_com_coleta` em C) fixa a coleta como primeira parada e usa o vizinho mais próximo só para ordenar as entregas a partir dela. A rota é sempre **partida → origem da bolsa → hospital**. O custo é `O(m²)` para `m` entregas; no pedido atual `m = 1`.

## 5. Integração completa em POO

`SistemaRotaVital` recebe um `EstoqueSangueHash`. Ao atender um `Pedido`, valida os parâmetros (antes de mexer no estoque), chama `retirarCompativel`, que consulta o índice, aplica a matriz e escolhe a validade mais antiga, remove a bolsa e chama `calcularComColeta`. Se não existir bolsa compatível, retorna `null` e o estoque não é alterado. O fluxo é: **hash → compatibilidade → FEFO → remoção → vizinho mais próximo**. Com `m = 1` entrega, a alocação e a rota juntas custam `O(1)`.

Em C, `sistema_u2_atender` faz o mesmo e, se a rota falhar por falta de memória, devolve a bolsa ao estoque.

## 6. Testes

| Cobertura | C (`test_u2.c`) | Java (`Unidade2AlgoritmosTest`) |
|---|---|---|
| Matriz: 64 células contra oráculo de antígenos | sim | sim |
| Incompatibilidade só de Rh, doador/receptor universal | sim | sim |
| Hash: 8 grupos sem colisão na capacidade padrão | sim | sim |
| Hash: colisão forçada (capacidade 3), busca atrás da cabeça da cadeia | sim | sim |
| FEFO por grupo e entre grupos compatíveis | sim | sim |
| Código repetido rejeitado (mesmo em outro grupo) | sim | sim |
| Rota: ordem dos pontos e desempate | sim | sim |
| Rota: coleta antes da entrega | sim | sim |
| Integração: bolsa FEFO + rota, sem reuso, incompatível não aloca | sim | sim |
| Entrada inválida não consome bolsa | (n/a: sem exceções em C) | sim |

O teste C é compilado também com AddressSanitizer e UBSan, sem vazamento nem acesso inválido.

## 7. Execução

```bash
cd estruturas-c-u2
make test
cd ..
./mvnw test
```

A suíte Java inclui os testes anteriores da U1 e Threads II, além de `Unidade2AlgoritmosTest`. O projeto exige JDK 21, conforme o `pom.xml` e o uso de virtual threads já existente na U1/Threads II.
