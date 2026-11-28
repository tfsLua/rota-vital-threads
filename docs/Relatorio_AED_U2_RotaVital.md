# Projeto Integrador — AED Unidade 2 — Rota Vital

## 1. Entrega e correspondência entre linguagens

A U2 mantém a regra da U1: o raciocínio foi implementado primeiro em C e reimplementado em Java. A versão C está em `estruturas-c-u2/`; a versão Java está em `src/main/java/br/com/rotavital/unidade2/`. Os comentários no código indicam a correspondência: `struct NoBolsa` vira a classe interna `NoFefo`, `malloc/free` viram `new` e coleta de lixo, e a enumeração C ocupa o mesmo papel do `enum GrupoSanguineo`.

| Algoritmo | C | Java |
|---|---|---|
| Compatibilidade ABO/Rh | `MATRIZ[8][8]` | `CompatibilidadeAboRh.MATRIZ` |
| Índice por hash + FEFO | `EstoqueHash` e `NoBolsa` | `EstoqueSangueHash`, `Balde` e `NoFefo` |
| Vizinho mais próximo | `rota_vizinho_mais_proximo` | `RoteirizadorVizinhoMaisProximo.calcular` |
| Integração POO | composição das funções no teste | `SistemaRotaVital.atender` |

## 2. Compatibilidade ABO/Rh

A matriz é indexada como `MATRIZ[doador][receptor]`. As oito linhas são O-, O+, A-, A+, B-, B+, AB- e AB+. Por exemplo, a linha O- possui oito valores verdadeiros; a linha AB+ só possui verdadeiro na coluna AB+. Assim, A+ pode atender AB+, mas não B+; AB+ não pode atender O-. A consulta acessa diretamente duas posições, portanto é `O(1)` em tempo e `O(1)` em memória, pois a matriz tem tamanho fixo 8×8.

Os testes cobrem doador universal, receptor universal, casos ABO/Rh compatíveis e incompatíveis.

## 3. Hash do estoque e FEFO

O estoque Java possui uma tabela de 11 baldes. O grupo sanguíneo é transformado em índice por `grupo.ordinal() * 31 % 11`; cada balde possui uma cadeia de grupos e cada grupo possui uma lista ligada de bolsas. A implementação não usa `HashMap`, `ArrayList` ou `PriorityQueue`, pois a estrutura de hashing precisa ficar visível para avaliação.

A inserção FEFO percorre a lista do grupo enquanto a validade atual é menor ou igual à nova validade. Depois liga o novo nó antes do primeiro vencimento posterior. Portanto, para `n_g` bolsas daquele grupo, a inserção é `O(n_g)` no pior caso e `O(1)` para o caso de inserir antes da cabeça. A memória usada por `n` bolsas é `O(n)`.

A consulta de grupo localiza o balde em tempo `O(1)` médio (a tabela tem apenas oito grupos) e percorre a cadeia daquele grupo. A alocação integrada verifica os oito grupos possíveis e compara somente suas cabeças FEFO; como cada cabeça é a menor validade de seu grupo, a escolha global custa `O(8)`, isto é, `O(1)` considerando o domínio ABO/Rh fixo. A remoção da cabeça é `O(1)`. A busca didática por código percorre as bolsas armazenadas e custa `O(n)`; ela é usada para impedir duplicidade, não para alocar.

## 4. Roteirização por vizinho mais próximo

A rota começa no ponto de partida. Em cada iteração, o algoritmo compara o ponto atual com todos os destinos ainda não visitados, guarda o menor e o marca como visitado. O laço externo executa `n` vezes e o interno executa, no máximo, `n` comparações em cada passo. A complexidade real é `O(n²)` em tempo. Os vetores `visitado`, `todos` e `rota` ocupam `O(n)` memória. O desempate é determinístico porque o primeiro menor índice é preservado.

Esse algoritmo é uma heurística: ele não promete a rota ótima global, mas produz uma rota em tempo polinomial simples e reproduzível, adequada ao objetivo da entrega.

## 5. Integração completa em POO

`SistemaRotaVital` recebe um `EstoqueSangueHash`. Ao atender um `Pedido`, chama `retirarCompativel`, que consulta o índice, aplica a matriz e escolhe a validade mais antiga. Se não existir bolsa compatível, retorna `null` e o estoque não é alterado. Se existir, a bolsa é removida e `RoteirizadorVizinhoMaisProximo` calcula a rota que parte do centro, visita a origem da bolsa e o destino do hospital.

O fluxo é, portanto: **hash → compatibilidade → FEFO → remoção → vizinho mais próximo**. Os testes comprovam que uma bolsa incompatível permanece no estoque, que a bolsa O- é preferida para um receptor A+ quando vence antes e que uma segunda chamada não reutiliza a mesma bolsa.

## 6. Execução

```bash
cd estruturas-c-u2
make test
cd ..
./mvnw test
```

A suíte Java inclui os testes anteriores da U1 e Threads II, além de `Unidade2AlgoritmosTest`. O projeto exige JDK 25, conforme o `pom.xml` e o uso de virtual threads já existente na U1/Threads II.
