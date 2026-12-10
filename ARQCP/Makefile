CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

SRC_OBJS  = $(patsubst src/%.s,build/src/%.o,$(wildcard src/*.s)) \
            $(patsubst src/%.c,build/src/%.o,$(wildcard src/*.c))
TEST_OBJS = $(patsubst tests/%.c,build/tests/%.o,$(wildcard tests/*.c)) \
            $(patsubst tests/%.s,build/tests/%.o,$(wildcard tests/*.s))

# Programs that run one story each until the menu of the app exists
# USAC08: trip simulation (with the Pico); USAC09: trip replay (lights on the Pico)
TRIP_SIM_OBJS = build/app/trip_sim_main.o
REPLAY_OBJS   = build/app/trip_replay_main.o

# make: builds every assembly function
all: $(SRC_OBJS)

trip_sim.elf: $(SRC_OBJS) $(TRIP_SIM_OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) $^ -o $@

trip_replay.elf: $(SRC_OBJS) $(REPLAY_OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) $^ -o $@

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

build/app/%.o: app/%.c asm.h $(wildcard src/*.h)
	@mkdir -p $(dir $@)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -I . -c $< -o $@

build/tests/%.o: tests/%.s
	@mkdir -p $(dir $@)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -I . -I tests -c $< -o $@

run: tests.elf
	qemu-riscv32 -L $(LIBRV32) ./tests.elf

# USAC08: simulate a trip (option 1 uses the Pico on /dev/ttyACM0, see doc/PICO)
trip: trip_sim.elf
	qemu-riscv32 -L $(LIBRV32) ./trip_sim.elf

# USAC09: replay a trip from its log (lights on the Pico on /dev/ttyACM0)
replay: trip_replay.elf
	qemu-riscv32 -L $(LIBRV32) ./trip_replay.elf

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
	rm -rf build tests.elf trip_sim.elf trip_replay.elf .gdbinit

.PHONY: all run trip replay debug clean