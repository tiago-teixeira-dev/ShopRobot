CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

SRC_OBJS  = $(patsubst src/%.s,build/src/%.o,$(wildcard src/*.s)) \
            $(patsubst src/%.c,build/src/%.o,$(wildcard src/*.c))
TEST_OBJS = $(patsubst tests/%.c,build/tests/%.o,$(wildcard tests/*.c)) \
            $(patsubst tests/%.s,build/tests/%.o,$(wildcard tests/*.s))

# #480: the Robot Control App with its menu (make app)
APP_OBJS      = build/app/robot_control_main.o
# Programs that run one story each until the story is linked to the menu
# USAC08: trip simulation (with the Pico); USAC09: trip replay (lights on the Pico)
TRIP_SIM_OBJS = build/app/trip_sim_main.o
REPLAY_OBJS   = build/app/trip_replay_main.o
# USAC10: batch simulation (simulated sensor readings, no input between trips)
BATCH_OBJS    = build/app/batch_sim_main.o

# make: builds every assembly function
all: $(SRC_OBJS)

robot_control.elf: $(SRC_OBJS) $(APP_OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) $^ -o $@

trip_sim.elf: $(SRC_OBJS) $(TRIP_SIM_OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) $^ -o $@

trip_replay.elf: $(SRC_OBJS) $(REPLAY_OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) $^ -o $@

batch_sim.elf: $(SRC_OBJS) $(BATCH_OBJS)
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

# #480: the Robot Control App menu
app: robot_control.elf
	qemu-riscv32 -L $(LIBRV32) ./robot_control.elf

# USAC08: simulate a trip (option 1 uses the Pico on /dev/ttyACM0, see doc/PICO)
trip: trip_sim.elf
	qemu-riscv32 -L $(LIBRV32) ./trip_sim.elf

# USAC09: replay a trip from its log (lights on the Pico on /dev/ttyACM0)
replay: trip_replay.elf
	qemu-riscv32 -L $(LIBRV32) ./trip_replay.elf

# USAC10: run a batch simulation of a set of trips with statistics
batch: batch_sim.elf
	qemu-riscv32 -L $(LIBRV32) ./batch_sim.elf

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
	rm -rf build tests.elf robot_control.elf trip_sim.elf trip_replay.elf batch_sim.elf .gdbinit

.PHONY: all run app trip replay batch debug clean