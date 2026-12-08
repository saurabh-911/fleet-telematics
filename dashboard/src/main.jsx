import { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  MapContainer,
  TileLayer,
  CircleMarker,
  Popup,
  useMap,
} from "react-leaflet";
import {
  Activity,
  AlertTriangle,
  Bell,
  ChevronDown,
  CircleGauge,
  Clock3,
  Fuel,
  LayoutDashboard,
  MapPinned,
  RefreshCw,
  Route,
  Settings2,
  ShieldCheck,
  Truck,
  Wifi,
} from "lucide-react";
import "leaflet/dist/leaflet.css";
import "./styles.css";

const REFRESH_MS = 5000;

function formatTime(value) {
  return new Intl.DateTimeFormat("en", {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  }).format(new Date(value));
}

function formatAge(value) {
  const seconds = Math.max(
    0,
    Math.round((Date.now() - new Date(value).getTime()) / 1000),
  );
  if (seconds < 60) return `${seconds}s ago`;
  return `${Math.round(seconds / 60)}m ago`;
}

function MapViewport({ records }) {
  const map = useMap();
  useEffect(() => {
    if (records.length > 0) {
      map.fitBounds(
        records.map((record) => [
          record.coordinates.lat,
          record.coordinates.lng,
        ]),
        {
          padding: [36, 36],
          maxZoom: 11,
        },
      );
    }
  }, [map, records]);
  return null;
}

function StatCard({ icon: Icon, label, value, detail, tone }) {
  return (
    <article className="stat-card">
      <div className={`stat-icon ${tone}`}>
        <Icon size={18} strokeWidth={2.2} />
      </div>
      <div className="stat-copy">
        <span>{label}</span>
        <strong>{value}</strong>
        <small>{detail}</small>
      </div>
    </article>
  );
}

function App() {
  const [records, setRecords] = useState([]);
  const [lastUpdated, setLastUpdated] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [range, setRange] = useState("100");

  async function loadTelemetry() {
    try {
      const response = await fetch(`/api/telemetry/recent?limit=${range}`);
      if (!response.ok) throw new Error("Telemetry feed unavailable");
      const nextRecords = await response.json();
      setRecords(nextRecords);
      setLastUpdated(new Date());
      setError("");
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadTelemetry();
    const interval = window.setInterval(loadTelemetry, REFRESH_MS);
    return () => window.clearInterval(interval);
  }, [range]);

  const stats = useMemo(() => {
    const vehicles = new Set(records.map((record) => record.vehicleId));
    const emergencies = records.filter((record) => record.emergency).length;
    const averageSpeed = records.length
      ? Math.round(
          records.reduce((sum, record) => sum + record.speed, 0) /
            records.length,
        )
      : 0;
    const averageFuel = records.length
      ? Math.round(
          records.reduce((sum, record) => sum + record.fuelLevel, 0) /
            records.length,
        )
      : 0;
    return { vehicles: vehicles.size, emergencies, averageSpeed, averageFuel };
  }, [records]);

  const emergencyRecords = records
    .filter((record) => record.emergency)
    .slice(0, 4);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">
            <Route size={19} />
          </div>
          <div>
            <strong>
              FLEET<span>OS</span>
            </strong>
            <small>TELEMATICS CONTROL</small>
          </div>
        </div>
        <div className="workspace-switcher">
          <span className="workspace-dot" />
          <div>
            <small>WORKSPACE</small>
            <strong>Northstar Logistics</strong>
          </div>
          <ChevronDown size={15} />
        </div>
        <nav className="nav-list" aria-label="Main navigation">
          <span className="nav-label">OPERATIONS</span>
          <a className="nav-item active" href="#overview">
            <LayoutDashboard size={17} />
            Overview
          </a>
          <a className="nav-item" href="#map">
            <MapPinned size={17} />
            Live map
          </a>
          <a className="nav-item" href="#telemetry">
            <Activity size={17} />
            Telemetry feed
          </a>
          <span className="nav-label nav-label-spaced">MANAGEMENT</span>
          <a className="nav-item" href="#reports">
            <Clock3 size={17} />
            Reports <span className="nav-soon">Soon</span>
          </a>
          <a className="nav-item" href="#settings">
            <Settings2 size={17} />
            Settings
          </a>
        </nav>
        <div className="sidebar-footer">
          <div className="security-badge">
            <ShieldCheck size={16} />
            <span>
              <strong>Data protected</strong>
              <small>AWS connection secured</small>
            </span>
          </div>
          <small className="version">FLEETOS 0.1.0</small>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div>
            <p className="eyebrow">OPERATIONS CENTER / LIVE VIEW</p>
            <h1>Fleet overview</h1>
          </div>
          <div className="topbar-actions">
            <div className="live-status">
              <span className="live-dot" />
              Live{" "}
              <small>
                {lastUpdated
                  ? `updated ${formatAge(lastUpdated)}`
                  : "connecting"}
              </small>
            </div>
            <button
              className="icon-button"
              title="Refresh telemetry"
              onClick={loadTelemetry}
            >
              <RefreshCw size={17} className={loading ? "spin" : ""} />
            </button>
            <div className="avatar">NL</div>
          </div>
        </header>

        <section className="content-grid" id="overview">
          <div className="intro-row">
            <div>
              <p className="section-kicker">WEDNESDAY, 15 OCTOBER 2026</p>
              <h2>Good morning, Nila.</h2>
            </div>
            <div className="range-control">
              <span>Window</span>
              <select
                value={range}
                onChange={(event) => setRange(event.target.value)}
              >
                <option value="50">Last 50 signals</option>
                <option value="100">Last 100 signals</option>
                <option value="200">Last 200 signals</option>
              </select>
            </div>
          </div>
          <div className="stats-grid">
            <StatCard
              icon={Truck}
              label="Reporting vehicles"
              value={stats.vehicles}
              detail="Unique units in window"
              tone="cyan"
            />
            <StatCard
              icon={AlertTriangle}
              label="Emergency alerts"
              value={stats.emergencies}
              detail={
                stats.emergencies ? "Requires attention" : "No active incidents"
              }
              tone="coral"
            />
            <StatCard
              icon={CircleGauge}
              label="Average speed"
              value={`${stats.averageSpeed} km/h`}
              detail="Across recent signals"
              tone="lime"
            />
            <StatCard
              icon={Fuel}
              label="Average fuel"
              value={`${stats.averageFuel}%`}
              detail="Current fleet average"
              tone="amber"
            />
          </div>

          <div className="primary-grid">
            <section className="panel map-panel" id="map">
              <div className="panel-header">
                <div>
                  <p className="section-kicker">GEO-TELEMETRY</p>
                  <h3>Live fleet map</h3>
                </div>
                <span className="panel-meta">
                  <span className="signal-bars">
                    <i />
                    <i />
                    <i />
                  </span>
                  {records.length
                    ? `${stats.vehicles} units visible`
                    : "Awaiting signals"}
                </span>
              </div>
              <div className="map-wrap">
                <MapContainer
                  center={[21.1458, 79.0882]}
                  zoom={5}
                  scrollWheelZoom
                  className="fleet-map"
                >
                  <TileLayer
                    attribution="&copy; OpenStreetMap contributors"
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                  />
                  <MapViewport records={records} />
                  {records.map((record) => (
                    <CircleMarker
                      key={`${record.vehicleId}-${record.receivedAt}`}
                      center={[record.coordinates.lat, record.coordinates.lng]}
                      radius={record.emergency ? 10 : 7}
                      pathOptions={{
                        color: record.emergency ? "#f26d63" : "#55d6c2",
                        fillColor: record.emergency ? "#f26d63" : "#55d6c2",
                        fillOpacity: 0.9,
                        weight: 3,
                      }}
                    >
                      {
                        <Popup>
                          <strong>{record.vehicleId}</strong>
                          <br />
                          {record.status} · {record.speed} km/h
                          <br />
                          {formatTime(record.receivedAt)}
                        </Popup>
                      }
                    </CircleMarker>
                  ))}
                </MapContainer>
                {!records.length && (
                  <div className="map-empty">
                    <MapPinned size={22} />
                    <strong>Waiting for fleet signals</strong>
                    <span>
                      Telemetry will appear here as vehicles report in.
                    </span>
                  </div>
                )}
                <div className="map-legend">
                  <span>
                    <i className="legend-dot normal" />
                    Operational
                  </span>
                  <span>
                    <i className="legend-dot emergency" />
                    Emergency
                  </span>
                </div>
              </div>
            </section>
            <section className="panel attention-panel">
              <div className="panel-header">
                <div>
                  <p className="section-kicker">PRIORITY QUEUE</p>
                  <h3>Needs attention</h3>
                </div>
                <Bell size={18} className="muted-icon" />
              </div>
              {emergencyRecords.length ? (
                <div className="attention-list">
                  {emergencyRecords.map((record) => (
                    <div
                      className="attention-item"
                      key={`${record.vehicleId}-${record.receivedAt}`}
                    >
                      <div className="alert-symbol">
                        <AlertTriangle size={16} />
                      </div>
                      <div className="attention-copy">
                        <strong>{record.vehicleId}</strong>
                        <span>
                          {record.engineTemp}°C engine temp · {record.status}
                        </span>
                        <small>{formatAge(record.receivedAt)}</small>
                      </div>
                      <span className="priority-tag">HIGH</span>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="empty-attention">
                  <div className="clear-icon">
                    <ShieldCheck size={22} />
                  </div>
                  <strong>All clear</strong>
                  <span>No emergency events in the current window.</span>
                </div>
              )}
              <button className="panel-link" onClick={loadTelemetry}>
                Refresh alert queue <span>→</span>
              </button>
            </section>
          </div>

          <section className="panel telemetry-panel" id="telemetry">
            <div className="panel-header">
              <div>
                <p className="section-kicker">INGESTION STREAM</p>
                <h3>Recent telemetry</h3>
              </div>
              <span className="feed-status">
                <Wifi size={14} /> Auto-refreshing
              </span>
            </div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Vehicle</th>
                    <th>Status</th>
                    <th>Speed</th>
                    <th>Engine</th>
                    <th>Fuel</th>
                    <th>Received</th>
                  </tr>
                </thead>
                <tbody>
                  {records.slice(0, 8).map((record) => (
                    <tr key={`${record.vehicleId}-${record.receivedAt}`}>
                      <td>
                        <span className="vehicle-cell">
                          <span className="vehicle-icon">
                            <Truck size={14} />
                          </span>
                          <strong>{record.vehicleId}</strong>
                        </span>
                      </td>
                      <td>
                        <span
                          className={`status-pill ${record.emergency ? "danger" : "ok"}`}
                        >
                          <i />
                          {record.emergency ? "Emergency" : record.status}
                        </span>
                      </td>
                      <td>
                        {record.speed} <small>km/h</small>
                      </td>
                      <td
                        className={record.engineTemp > 105 ? "hot-value" : ""}
                      >
                        {record.engineTemp}°C
                      </td>
                      <td>{record.fuelLevel}%</td>
                      <td className="time-cell">
                        {formatTime(record.receivedAt)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {!records.length && (
                <div className="table-empty">
                  <Activity size={19} />
                  <span>{error || "No telemetry has arrived yet."}</span>
                </div>
              )}
            </div>
          </section>
          {error && (
            <div className="connection-note">
              <AlertTriangle size={15} /> {error}. Start Spring Boot on port
              8080 to connect the live feed.
            </div>
          )}
        </section>
      </main>
    </div>
  );
}

export default App;

createRoot(document.getElementById("root")).render(<App />);
