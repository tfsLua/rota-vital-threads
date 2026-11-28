# Rota Vital

Projeto da disciplina de Algoritmos e Estruturas de Dados / Threads II. Reúne três entregas no mesmo repositório:

| Entrega | O que é | Onde está |
|---|---|---|
| **Threads II** | Cruzamento requisições × estoque, sequencial e com threads, exposto por uma API Spring Boot | `src/main/java/.../cruzamento`, `servico`, `web`, `scripts/`, `resultados/` |
| **AV1** | Lista, fila e pilha implementadas à mão, em C e em Java | `estruturas-c/`, `src/main/java/.../estruturas` |
| **Unidade 2** | Matriz ABO/Rh, índice hash, lista FEFO, roteirização, busca (sequencial e binária) e ordenação (bolha, seleção, inserção, shell, merge, quick), em C e em Java | `estruturas-c-u2/`, `src/main/java/.../unidade2` |

## Estrutura

```
estruturas-c/       AV1 em C (lista, fila, pilha) + testes
estruturas-c-u2/    Unidade 2 em C + testes
src/main/java/br/com/rotavital/
  cruzamento/       motor de cruzamento (sequencial, threads de plataforma, virtual threads)
  dominio/          geração e modelo de dados do cruzamento
  estruturas/       AV1 em Java
  unidade2/         Unidade 2 em Java
  servico/ web/     camada Spring Boot (serviços e controllers)
src/test/java/      testes JUnit das três entregas
scripts/            benchmark.py e gerar_relatorio.py
resultados/         medições e gráficos do benchmark
docs/               relatórios (AV1, U2 e Threads II)
```

## Pré-requisitos

- JDK **25 completo** (o `javac` precisa estar disponível; só o JRE não basta).
- GCC e `make`, para as implementações em C.
- Python 3, para os scripts de benchmark e relatório (`pip install matplotlib reportlab` para gerar o PDF).

Se o Java 25 estiver em outro caminho, defina o `JAVA_HOME` antes de rodar o Maven:

```bash
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
```

## Rodar os testes

```bash
bash ./mvnw test                 # testes JUnit (cruzamento, AV1 e Unidade 2)
(cd estruturas-c && make test)       # AV1 em C
(cd estruturas-c-u2 && make test)    # Unidade 2 em C
(cd estruturas-c-u2 && make sanitize) # idem, com AddressSanitizer e UBSan
```

## Threads II — API e benchmark

Subir o servidor (porta 8080, heap de 1 a 2 GB):

```bash
bash ./mvnw spring-boot:run
```

Endpoints:

- `POST /api/dados/gerar?requisicoes=100000` gera a base de dados em memória.
- `GET /api/cruzamento?modo=sequencial|plataforma|virtual|inseguro&threads=N&requisicoes=100000` executa o cruzamento (o modo `inseguro` é a versão sem sincronização, usada para demonstrar condição de corrida).
- `GET /api/info` informa núcleos, JVM, heap e bases carregadas.

Com o servidor rodando, o benchmark e o relatório saem de:

```bash
python3 scripts/benchmark.py
python3 scripts/gerar_relatorio.py --entrada resultados --pdf docs/Relatorio_Threads_II_RotaVital.pdf
```

Os resultados ficam em `resultados/` e o relatório em `docs/Relatorio_Threads_II_RotaVital.pdf`.

## AV1 — estruturas básicas

- `estruturas-c/`: lista encadeada de estoque, fila de requisições e pilha de histórico, com `malloc`, `free` e ponteiros.
- `src/main/java/br/com/rotavital/estruturas/`: versão equivalente em Java, sem usar Collections.
- `docs/Relatorio_AED_AV1_RotaVital.md`: modelagem, equivalência C/Java e complexidade.

Endpoints de demonstração:

- `POST /api/av1/estoque`, `GET /api/av1/estoque`, `GET /api/av1/estoque/{codigo}` e `DELETE /api/av1/estoque/{codigo}`
- `POST`, `GET` e `DELETE /api/av1/requisicoes`
- `POST`, `GET` e `DELETE /api/av1/historico`

## Unidade 2 — inteligência do Rota Vital

Quatro algoritmos, em C e em Java: matriz de compatibilidade ABO/Rh, índice de estoque por hash, lista FEFO (menor validade primeiro) e roteirização por vizinho mais próximo. A classe `SistemaRotaVital` integra hash, compatibilidade, validade e rota.

- `estruturas-c-u2/`: implementação em C.
- `src/main/java/br/com/rotavital/unidade2/`: tradução em Java.
- `docs/Relatorio_AED_U2_RotaVital.md`: correspondência C → Java e complexidade.
