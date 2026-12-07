# Pico firmware: Sensors and LightIndicators

Firmware for the Raspberry Pi Pico W that implements the **Sensors** and **LightIndicators** components of the ShopRobot Robot Control App (ARQCP, Sprint 3, section 5.2.5 of the project statement).

The Pico receives one 8-bit command over the USB serial port, and either replies with the temperature and humidity or sets the three indicator LEDs.

- Code: `pico_shoprobot.ino` (C/C++ for Arduino, as required by section 5.2.2; unit tests are not required for this code).
- Used by: USAC08 (sensor readings during a trip) and USAC09 (light indicators in the visual simulation).

## 1. Hardware

| Component | Quantity | Notes |
|---|---|---|
| Raspberry Pi Pico W | 1 | Powered and programmed over USB |
| DHT11 temperature and humidity sensor | 1 | 3-pin module |
| LED (red, green, yellow) | 3 | Long leg is the anode (+), short leg is the cathode (-) |
| Resistor 220 ohm (red, red, brown, gold) | 3 | One in series with each LED |
| Resistor 1 kohm | 1 | Pull-up between DATA and 3V3 |
| Breadboard and jumper wires | | |

### 1.1 Wiring

| Signal | Pico pin | Connection |
|---|---|---|
| DHT11 VCC | 3V3(OUT), physical pin 36 | Sensor supply |
| DHT11 GND | Any GND pin | Sensor ground |
| DHT11 DATA | GP16, physical pin 21 | Also connected to 3V3 through the 1 kohm pull-up |
| Red LED | GP2 | GP2, 220 ohm, LED anode, LED cathode, GND |
| Green LED | GP3 | GP3, 220 ohm, LED anode, LED cathode, GND |
| Yellow LED | GP4 | GP4, 220 ohm, LED anode, LED cathode, GND |

Notes:

- The DHT11 module pin order is VCC, GND, DATA, but check the labels on your module.
- The pull-up keeps the DATA line at 1 while nobody is talking. The sensor and the Pico only pull the line down for short moments. Without it, the line floats and the readings fail.
- If an LED does not light up, check its polarity first (long leg towards the resistor and the Pico pin).

## 2. Command protocol

The Pico receives **one byte** per command (figures 6 and 7 of the statement):

```
bit:   7   6 | 5   4   3   2   1   0
       CMD   |      ARGS
```

| CMD (bits 7-6) | Name | Meaning |
|---|---|---|
| `01` | `gth` (get temperature and humidity) | No arguments. The Pico replies with one JSON line |
| `10` | `sli` (set light indicators) | The arguments select the LEDs |
| `00`, `11` | | Ignored |

### 2.1 `sli` arguments

| Bit | Name | Meaning | LED |
|---|---|---|---|
| 0 | RB | Red blinking | Red (GP2) |
| 1 | RS | Red steady | Red (GP2) |
| 2 | GB | Green blinking | Green (GP3) |
| 3 | GS | Green steady | Green (GP3) |
| 4 | YB | Yellow blinking | Yellow (GP4) |
| 5 | | Not used | |

A bit set to 1 turns the corresponding LED on. A bit set to 0 turns it off. Each `sli` command replaces the previous LED state.

- If both the steady and the blinking bit of the same colour are set, **steady wins**.
- Blinking LEDs toggle every 500 ms, without blocking the serial reading.

### 2.2 Command bytes

| Command | Byte | Effect |
|---|---|---|
| `gth` | `0x40` (ASCII `@`) | Sends the JSON reading |
| `sli` RB | `0x81` | Red blinking |
| `sli` RS | `0x82` | Red steady |
| `sli` GB | `0x84` | Green blinking |
| `sli` GS | `0x88` | Green steady |
| `sli` YB | `0x90` | Yellow blinking |
| `sli` none | `0x80` | All LEDs off |

### 2.3 `gth` reply

One line, ending with a newline, in this format (the format expected by `extract_data`, NFR12AC09):

```
{"hum":55, "temp":22}
```

Both values are integers (rounded). If the DHT11 cannot be read, the Pico replies `{"error":1}`, so `extract_data` fails and returns 0.

## 3. Setup from scratch

Follow these steps in order the first time you set up a Pico. The commands are for Linux Mint and must be run in a terminal on the PC.

### 3.1 Install the Arduino IDE

1. Download the **Linux AppImage 64 bits** of the Arduino IDE 2.x from the Arduino website.
2. Move it to a fixed folder and make it executable:

```bash
mkdir -p ~/Applications
mv ~/Downloads/arduino-ide_*_Linux_64bit.AppImage ~/Applications/arduino-ide.AppImage
chmod +x ~/Applications/arduino-ide.AppImage
```

3. Start it. The `--no-sandbox` option is needed on some systems, where the AppImage does not start without it:

```bash
~/Applications/arduino-ide.AppImage --no-sandbox
```

4. Optional: create a menu launcher (replace `USERNAME` with your user name):

```bash
mkdir -p ~/.local/share/applications
cat > ~/.local/share/applications/arduino-ide.desktop <<'EOF'
[Desktop Entry]
Type=Application
Name=Arduino IDE
Exec=/home/USERNAME/Applications/arduino-ide.AppImage --no-sandbox
Terminal=false
Categories=Development;
EOF
```

### 3.2 Allow access to the serial port

Without this step the IDE and the terminal tests fail with `Permission denied` on `/dev/ttyACM0`.

```bash
sudo usermod -aG dialout $USER
```

Then **log out and log in again** (or run `newgrp dialout` in the current terminal only).

### 3.3 Install the board package and the library

1. In the Arduino IDE open **File > Preferences** and add this URL to **Additional boards manager URLs**:
   `https://github.com/earlephilhower/arduino-pico/releases/download/global/package_rp2040_index.json`
2. Open **Tools > Board > Boards Manager**, search for **Raspberry Pi Pico/RP2040** (by Earle F. Philhower) and install it.
3. Open **Tools > Manage Libraries**, search for **DHT sensor library** (by Adafruit) and install it together with **Adafruit Unified Sensor**.

### 3.4 Assemble the circuit on the breadboard

1. Plug the Pico **across the central gap** of the breadboard, so the pins on each side are in different rows. Do this with the USB cable **unplugged**.
2. Place the three LEDs on the free area of the breadboard. For each one: long leg (anode) on the same row as a 220 ohm resistor that goes to the signal pin, and short leg (cathode) towards the GND rail or a GND row.
3. Connect the signal wires: red LED to **GP2**, green LED to **GP3**, yellow LED to **GP4**.
4. Connect the LED grounds to a **GND** pin of the Pico.
5. Place the DHT11 and connect **VCC** to **3V3(OUT)** (pin 36), **GND** to a GND pin, and **DATA** to **GP16** (pin 21).
6. Add the 1 kohm pull-up resistor between the **DATA row** and the **3V3 row** (not GND).
7. Check the whole circuit against the table in section 1.1 before plugging in the USB cable.

The rows used on the breadboard depend on where the Pico is placed, so identify each Pico pin by its label and not by a fixed row number.

### 3.5 First upload

1. Open `pico_shoprobot.ino` in the Arduino IDE (the file must be inside a folder with the same name).
2. Select **Tools > Board > Raspberry Pi Pico/RP2040 > Raspberry Pi Pico W**.
3. A new Pico is not yet in upload mode: unplug it, hold the **BOOTSEL** button, plug the USB cable, and release the button when the `RPI-RP2` drive appears.
4. Select the serial port in **Tools > Port** and click **Upload**.
5. Later uploads normally work without BOOTSEL.

Then run the tests from section 5.

## 4. Build and upload

1. Install the **Arduino IDE 2.x**.
2. Add the board package **Raspberry Pi Pico/RP2040** by Earle F. Philhower (in **File > Preferences > Additional boards manager URLs** add `https://github.com/earlephilhower/arduino-pico/releases/download/global/package_rp2040_index.json`, then install it from **Tools > Board > Boards Manager**).
3. Install the library **DHT sensor library** by Adafruit (**Tools > Manage Libraries**), together with its dependency **Adafruit Unified Sensor**.
4. Open `pico_shoprobot.ino` (the file must be inside a folder with the same name).
5. Select **Tools > Board > Raspberry Pi Pico/RP2040 > Raspberry Pi Pico W** and the serial port.
6. Click **Upload**.

If the upload fails with `No drive to deploy`, put the Pico in upload mode: unplug it, hold the **BOOTSEL** button, plug the USB cable, and release the button when the `RPI-RP2` drive appears. Then upload again.

## 5. Testing

Only one program can open the serial port at a time, so close the Arduino Serial Monitor before using the terminal tests.

### 5.1 `gth` with the Serial Monitor

1. Open the **Serial Monitor** at **115200** baud with **No Line Ending**.
2. Type `@` and click **Send**.
3. A line like `{"hum":55, "temp":22}` must appear.

### 5.2 `sli` and `gth` from a Linux terminal

The `sli` bytes are above 127, so the Serial Monitor cannot send them. Use a terminal on the PC:

```bash
ls /dev/ttyACM*                              # find the port (usually /dev/ttyACM0)
stty -F /dev/ttyACM0 115200 raw -echo
cat /dev/ttyACM0                             # terminal 1: shows the replies
```

In a second terminal:

```bash
printf '\x40' > /dev/ttyACM0   # gth: JSON appears in terminal 1
printf '\x81' > /dev/ttyACM0   # red blinking
printf '\x82' > /dev/ttyACM0   # red steady
printf '\x84' > /dev/ttyACM0   # green blinking
printf '\x88' > /dev/ttyACM0   # green steady
printf '\x90' > /dev/ttyACM0   # yellow blinking
printf '\x80' > /dev/ttyACM0   # all off
```

Send them one at a time and look at the LEDs after each one.

### 5.3 Test results

| Test | Result |
|---|---|
| Red, green and yellow blinking | Pass |
| `gth` returns the JSON line | Pass |

## 6. Troubleshooting

| Problem | Cause and fix |
|---|---|
| `Permission denied` on `/dev/ttyACM0` | The user is not in the `dialout` group. Run `sudo usermod -aG dialout $USER` and log in again |
| `No drive to deploy` | Use the BOOTSEL procedure from section 3.5 |
| `{"error":1}` or no reply to `gth` | Check the DHT11 wiring (DATA on GP16, VCC on 3V3, GND) and the pull-up between DATA and 3V3 |
| LED does not light up | Check the LED polarity, the 220 ohm resistor, the GND connection and the signal wire |
| Serial port busy | Close the Serial Monitor or any other program using the port |
| Nothing is printed on the Serial Monitor | Normal: the firmware only replies to commands |

## 7. Known limitations

- The DHT11 supports about one reading per second, and the Adafruit library returns the previous values if it is called again in less than 2 seconds. Several `gth` commands sent in a row (for example the 5 readings of the Moving Median in USAC08) can therefore return the same value. The Robot Control App should leave enough time between readings.
- The Pico does not store the LED state across resets. After a restart all LEDs are off until a new `sli` command arrives.

## 8. Relation to the project

| Item | Relation |
|---|---|
| Section 5.2.5, figures 5 to 7 | Hardware and command format implemented by this firmware |
| NFR12AC08 `format_command` | Builds the command byte sent to the Pico |
| NFR12AC09 `extract_data` | Parses the `gth` JSON reply |
| NFR12AC10 and AC11 `sort_array` and `median` | Compute the Moving Median of the readings on the PC side |
| USAC08 | Takes 5 readings at the start of each step and uses the median |
| USAC09 | Shows the light indicators during the visual simulation |