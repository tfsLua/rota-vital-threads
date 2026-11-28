CC ?= gcc
CFLAGS ?= -std=c11 -Wall -Wextra -Wpedantic -Werror -Iinclude
BUILD = build
TEST = $(BUILD)/test_u2
.PHONY: test clean
test: $(TEST)
	./$(TEST)
$(BUILD):
	mkdir -p $(BUILD)
$(TEST): src/rota_vital_u2.c tests/test_u2.c | $(BUILD)
	$(CC) $(CFLAGS) src/rota_vital_u2.c tests/test_u2.c -lm -o $(TEST)
clean:
	rm -rf $(BUILD)
