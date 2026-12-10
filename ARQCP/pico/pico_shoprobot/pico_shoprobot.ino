// ShopRobot - Raspberry Pi Pico firmware (Sensors + LightIndicators), ARQCP Sprint 3.
// Receives one 8-bit command over serial: bits 7-6 = command, bits 5-0 = arguments.
//   01 = gth: replies with {"hum":xx, "temp":xx}
//   10 = sli: sets the LEDs (bit4 YB, bit3 GS, bit2 GB, bit1 RS, bit0 RB)

#include <DHT.h>

#define DHTPIN 16
#define DHTTYPE DHT11

#define LED_RED 2
#define LED_GREEN 3
#define LED_YELLOW 4

#define CMD_GTH 0x01
#define CMD_SLI 0x02

#define BIT_RB 0x01  // Red blinking
#define BIT_RS 0x02  // Red steady
#define BIT_GB 0x04  // Green blinking
#define BIT_GS 0x08  // Green steady
#define BIT_YB 0x10  // Yellow blinking

const unsigned long BLINK_INTERVAL_MS = 500;

DHT dht(DHTPIN, DHTTYPE);

byte ledArgs = 0;              // Last LED arguments received (0 = all off)
bool blinkOn = false;          // Current phase of the blinking LEDs
unsigned long lastBlink = 0;   // Time of the last phase change

// Reads the DHT11 and sends {"hum":xx, "temp":xx}. On failure sends {"error":1}.
void sendSensorData() {
  float hum = dht.readHumidity();
  float temp = dht.readTemperature();

  if (isnan(hum) || isnan(temp)) {
    Serial.println("{\"error\":1}");
    return;
  }

  Serial.print("{\"hum\":");
  Serial.print((int)round(hum));
  Serial.print(", \"temp\":");
  Serial.print((int)round(temp));
  Serial.println("}");
}

// Splits the received byte into command and arguments and runs it.
void handleCommand(byte command) {
  byte cmd = command >> 6;
  byte args = command & 0x3F;

  if (cmd == CMD_GTH) {
    sendSensorData();
  } else if (cmd == CMD_SLI) {
    ledArgs = args;
  }
  // Any other command is ignored.
}

// Turns the LEDs on or off according to ledArgs. Steady wins over blinking.
void updateLeds() {
  unsigned long now = millis();
  if (now - lastBlink >= BLINK_INTERVAL_MS) {
    lastBlink = now;
    blinkOn = !blinkOn;
  }

  bool red = (ledArgs & BIT_RS) || ((ledArgs & BIT_RB) && blinkOn);
  bool green = (ledArgs & BIT_GS) || ((ledArgs & BIT_GB) && blinkOn);
  bool yellow = (ledArgs & BIT_YB) && blinkOn;

  digitalWrite(LED_RED, red ? HIGH : LOW);
  digitalWrite(LED_GREEN, green ? HIGH : LOW);
  digitalWrite(LED_YELLOW, yellow ? HIGH : LOW);
}

void setup() {
  Serial.begin(115200);

  pinMode(LED_RED, OUTPUT);
  pinMode(LED_GREEN, OUTPUT);
  pinMode(LED_YELLOW, OUTPUT);

  pinMode(DHTPIN, INPUT_PULLUP);
  dht.begin();
}

void loop() {
  if (Serial.available() > 0) {
    handleCommand((byte)Serial.read());
  }
  updateLeds();
}