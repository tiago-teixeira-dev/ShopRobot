// Hardware test: blinks the LEDs and reads the DHT11 (temperature and humidity).
// Open the Serial Monitor at 9600 baud.
#include "DHT.h"

#define DHTPIN 16          // DOUT of the DHT11 on GPIO 16
#define DHTTYPE DHT11
#define BLINK_MS 500       // LED on/off time
#define READ_MS 2000       // the DHT11 needs at least 1 s between reads

// LEDs to test: the builtin one; add the GPIO of the external LEDs here, e.g. {LED_BUILTIN, 15, 14}
const int LED_PINS[] = {LED_BUILTIN};
const int NR_LEDS = sizeof(LED_PINS) / sizeof(LED_PINS[0]);

DHT dht(DHTPIN, DHTTYPE);

unsigned long lastBlink = 0;
unsigned long lastRead = 0;
bool ledOn = false;

void setup() {
  Serial.begin(9600);
  for (int i = 0; i < NR_LEDS; i++) {
    pinMode(LED_PINS[i], OUTPUT);
    digitalWrite(LED_PINS[i], LOW);
  }
  dht.begin();
  delay(2000);             // gives time to open the Serial Monitor
  Serial.println("Test started: LEDs blinking, DHT11 read every 2 s.");
}

void loop() {
  unsigned long now = millis();

  if (now - lastBlink >= BLINK_MS) {
    lastBlink = now;
    ledOn = !ledOn;
    for (int i = 0; i < NR_LEDS; i++) {
      digitalWrite(LED_PINS[i], ledOn ? HIGH : LOW);
    }
  }

  if (now - lastRead >= READ_MS) {
    lastRead = now;
    float humidity = dht.readHumidity();
    float temperature = dht.readTemperature();   // Celsius
    if (isnan(humidity) || isnan(temperature)) {
      Serial.println("DHT11: read failed (check the wiring and the pin)");
    } else {
      Serial.print("Temperature: ");
      Serial.print(temperature);
      Serial.print(" C | Humidity: ");
      Serial.print(humidity);
      Serial.println(" %");
    }
  }
}