CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

SRC_OBJS  = $(patsubst src/%.s,build/src/%.o,$(wildcard src/*.s)) \
            $(patsubst src/%.c,build/src/%.o,$(wildcard src/*.c))
TEST_OBJS = $(patsubst tests/%.c,build/tests/%.o,$(wildcard tests/*.c)) \
            $(patsubst tests/%.s,build/tests/%.o,$(wildcard tests/*.s))

# make: builds every assembly function
all: $(SRC_OBJS)

tests.elf: $(SRC_OBJS) $(TEST_OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) $^ -o $@

build/src/%.o: src/%.s asm.h
	@mkdir -p $(dir $@)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -I . -c $< -o $@

build/src/%.o: src/%.c asm.h $(wildcard src/*.h)
	@mkdir -p $(dir $@)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -I . -c $< -o $@

build/tests/%.o: tests/%.c asm.h $(wildcard src/*.h)
	@mkdir -p $(dir $@)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -I . -I tests -c $< -o $@

build/tests/%.o: tests/%.s
	@mkdir -p $(dir $@)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -I . -I tests -c $< -o $@

run: tests.elf
	qemu-riscv32 -L $(LIBRV32) ./tests.elf

debug: tests.elf .gdbinit
	@echo "On other terminal window do:"
	@echo "cd $(CURDIR) ; riscv32-linux-gdb --tui ./tests.elf"
	qemu-riscv32 -L $(LIBRV32) -g 1234 tests.elf -S

define GDBINIT
target extended-remote localhost:1234
set sysroot ~/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot
break main
continue
endef
export GDBINIT

.gdbinit:
	@echo "$$GDBINIT" > .gdbinit

clean:
	rm -rf build tests.elf .gdbinit

.PHONY: all run debug clean
