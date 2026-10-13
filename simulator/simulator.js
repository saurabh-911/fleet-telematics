// Node.js simulator for the Spring Boot API. Requires Node.js 18+ (built-in fetch).
const TARGET_URL = process.env.TARGET_URL || "http://localhost:8080/api/telemetry";
const VEHICLES = ["TRUCK-01", "VAN-02", "SEDAN-03", "TRUCK-04", "EV-05"];

function generateTelemetry(vehicleId) {
  const anomaly = Math.random() < 0.05;
  return {
    vehicleId,
    speed: Math.floor(Math.random() * 81) + 40,
    engineTemp: anomaly ? Math.floor(Math.random() * 15) + 106 : Math.floor(Math.random() * 16) + 85,
    fuelLevel: Math.floor(Math.random() * 101),
    status: anomaly && Math.random() < 0.5 ? "CRASHED" : "OPERATIONAL",
    coordinates: {
      lat: Number((21.1458 + (Math.random() - 0.5) * 0.1).toFixed(4)),
      lng: Number((79.0882 + (Math.random() - 0.5) * 0.1).toFixed(4))
    }
  };
}

async function sendOne() {
  const vehicleId = VEHICLES[Math.floor(Math.random() * VEHICLES.length)];
  try {
    const response = await fetch(TARGET_URL, {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(generateTelemetry(vehicleId))
    });
    const body = await response.text();
    console.log(new Date().toISOString(), vehicleId, response.status, body);
  } catch (error) {
    console.error("Request failed:", error.message);
  }
}

// One request per second, without overlapping requests.
async function run() {
  console.log(`Sending telemetry to ${TARGET_URL}`);
  while (true) {
    await sendOne();
    await new Promise(resolve => setTimeout(resolve, 1000));
  }
}
run();
