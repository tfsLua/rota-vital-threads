CC ?= gcc
CFLAGS ?= -std=c11 -Wall -Wextra -Wpedantic -Werror -Iinclude
BUILD = build
SRC = src/rota_vital_u2.c src/busca_ordenacao.c
TEST = $(BUILD)/test_u2
TEST_BO = $(BUILD)/test_busca_ordenacao
.PHONY: test sanitize clean
test: $(TEST) $(TEST_BO)
	./$(TEST)
	./$(TEST_BO)
$(BUILD):
	mkdir -p $(BUILD)
$(TEST): $(SRC) tests/test_u2.c | $(BUILD)
	$(CC) $(CFLAGS) $(SRC) tests/test_u2.c -lm -o $(TEST)
$(TEST_BO): $(SRC) tests/test_busca_ordenacao.c | $(BUILD)
	$(CC) $(CFLAGS) $(SRC) tests/test_busca_ordenacao.c -lm -o $(TEST_BO)
# Mesmos testes com AddressSanitizer e UBSan (vazamento, acesso inválido, comportamento indefinido).
sanitize: | $(BUILD)
	$(CC) $(CFLAGS) -g -fsanitize=address,undefined -fno-omit-frame-pointer $(SRC) tests/test_u2.c -lm -o $(BUILD)/test_u2_san
	$(CC) $(CFLAGS) -g -fsanitize=address,undefined -fno-omit-frame-pointer $(SRC) tests/test_busca_ordenacao.c -lm -o $(BUILD)/test_bo_san
	./$(BUILD)/test_u2_san
	./$(BUILD)/test_bo_san
clean:
	rm -rf $(BUILD)
