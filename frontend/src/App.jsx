import { useEffect, useRef, useState } from 'react'
import Map from 'ol/Map'
import View from 'ol/View'
import TileLayer from 'ol/layer/Tile'
import OSM from 'ol/source/OSM'
import 'ol/ol.css'
import './App.css'

function App() {
  const mapRef = useRef(null)
  const [springHealth, setSpringHealth] = useState(null)
  const [fastApiHealth, setFastApiHealth] = useState(null)

  useEffect(() => {
    // Initialize OpenLayers map
    const map = new Map({
      target: mapRef.current,
      layers: [
        new TileLayer({
          source: new OSM()
        })
      ],
      view: new View({
        center: [0, 0],
        zoom: 2
      })
    })

    return () => map.setTarget(null)
  }, [])

  const checkHealth = async (url, setter) => {
    try {
      const response = await fetch(url)
      const data = await response.json()
      setter(data)
    } catch (error) {
      setter({ status: 'ERROR', message: error.message })
    }
  }

  return (
    <div className="app">
      <header>
        <h1>LISS-4 Change Detection System</h1>
        <p>Robust Change Detection & Alert System</p>
      </header>

      <div className="health-checks">
        <h2>Service Health Checks</h2>
        <div className="buttons">
          <button onClick={() => checkHealth('/api/health', setSpringHealth)}>
            Check Spring Boot Health
          </button>
          <button onClick={() => checkHealth('/ml/health', setFastApiHealth)}>
            Check FastAPI Health
          </button>
        </div>
        
        <div className="status-display">
          {springHealth && (
            <div className="status">
              <strong>Spring Boot:</strong> {JSON.stringify(springHealth)}
            </div>
          )}
          {fastApiHealth && (
            <div className="status">
              <strong>FastAPI:</strong> {JSON.stringify(fastApiHealth)}
            </div>
          )}
        </div>
      </div>

      <div className="map-section">
        <h2>Map View</h2>
        <div ref={mapRef} className="map-container"></div>
      </div>

      <footer>
        <p>Additional endpoints:</p>
        <ul>
          <li><a href="http://localhost:8081" target="_blank">GeoServer Console</a></li>
          <li>PostGIS: localhost:5432 (admin/admin)</li>
        </ul>
      </footer>
    </div>
  )
}

export default App
