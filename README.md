# LISS-4 Change Detection System

**Robust Change Detection & Alert System - Step 1: Development Environment**

This repository contains a fully Dockerized development environment for the LISS-4 satellite image change detection and alert system.

## 🏗️ Architecture

The system consists of the following microservices:

- **Spring Boot Backend** (port 8080) - Java-based REST API service
- **FastAPI ML Service** (port 8000) - Python-based machine learning service
- **React Frontend** (port 80 via nginx) - User interface with OpenLayers map integration
- **PostGIS Database** (port 5432) - PostgreSQL with PostGIS spatial extensions
- **GeoServer** (port 8081) - Geospatial data server
- **Nginx Reverse Proxy** (port 80) - Routes requests to backend services

## 📁 Project Structure

```
liss4-change-detection/
├── backend-spring/          # Spring Boot service
│   ├── src/
│   │   ├── main/java/com/liss4/backend/
│   │   │   ├── BackendApplication.java
│   │   │   └── HealthController.java
│   │   ├── main/resources/
│   │   │   └── application.properties
│   │   └── test/java/com/liss4/backend/
│   │       └── HealthControllerTest.java
│   ├── pom.xml
│   └── Dockerfile
├── ml-service/              # FastAPI service
│   ├── main.py
│   ├── test_main.py
│   ├── requirements.txt
│   └── Dockerfile
├── frontend/                # React + Vite frontend
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   ├── main.jsx
│   │   └── index.css
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   └── Dockerfile
├── infrastructure/
│   └── nginx.conf           # Nginx reverse proxy configuration
├── scripts/
│   ├── check-health.ps1     # Windows health check script
│   └── check-health.sh      # Linux/Mac health check script
├── docker-compose.yml
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (Windows/Mac) or Docker Engine (Linux)
- Docker Compose (included with Docker Desktop)
- At least 8GB of RAM available for Docker
- Ports 80, 5432, 8000, 8080, and 8081 must be available

### Quick Start

1. **Clone or navigate to the repository:**
   ```powershell
   cd liss4-change-detection
   ```

2. **Build and start all services:**
   ```powershell
   docker-compose up --build -d
   ```

   This will:
   - Build Docker images for Spring Boot, FastAPI, and React frontend
   - Pull PostgreSQL/PostGIS and GeoServer images
   - Start all services in detached mode
   - Set up networking between containers

3. **Wait for services to start** (approximately 2-3 minutes for first build)

4. **Check service health:**
   ```powershell
   # Windows PowerShell
   .\scripts\check-health.ps1

   # Linux/Mac/Git Bash
   bash scripts/check-health.sh
   ```

5. **Access the application:**
   - Frontend: http://localhost/
   - Spring Boot health: http://localhost/api/health
   - FastAPI health: http://localhost/ml/health
   - GeoServer console: http://localhost:8081/geoserver/web/
     - Username: `admin`
     - Password: `admin`

## 🔗 Service Endpoints

### Frontend (via Nginx Proxy)
- **URL**: http://localhost/
- **Description**: React application with health check buttons and OpenLayers map

### Spring Boot API (via Nginx Proxy)
- **URL**: http://localhost/api/health
- **Direct URL**: http://localhost:8080/health
- **Response**: `{"status": "OK", "service": "springboot"}`

### FastAPI ML Service (via Nginx Proxy)
- **URL**: http://localhost/ml/health
- **Direct URL**: http://localhost:8000/health
- **Response**: `{"status": "OK", "service": "fastapi"}`
- **API Docs**: http://localhost:8000/docs (direct access)

### PostGIS Database
- **Host**: localhost
- **Port**: 5432
- **Database**: `change_db`
- **Username**: `admin`
- **Password**: `admin`
- **Connection String**: `postgresql://admin:admin@localhost:5432/change_db`

### GeoServer
- **URL**: http://localhost:8081/geoserver/web/
- **Username**: `admin`
- **Password**: `admin`
- **Description**: Geospatial data server ready to connect to PostGIS

## 🧪 Testing

### Run Health Checks
```powershell
# Windows
.\scripts\check-health.ps1

# Linux/Mac
bash scripts/check-health.sh
```

### Run Unit Tests

**Spring Boot:**
```bash
cd backend-spring
mvn test
```

**FastAPI:**
```bash
cd ml-service
pip install -r requirements.txt
pytest test_main.py
```

## 🛠️ Development Commands

### View logs
```powershell
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f springboot
docker-compose logs -f fastapi
docker-compose logs -f frontend
```

### Check running containers
```powershell
docker-compose ps
```

### Stop all services
```powershell
docker-compose down
```

### Stop and remove volumes (reset database)
```powershell
docker-compose down -v
```

### Rebuild specific service
```powershell
docker-compose up --build -d springboot
docker-compose up --build -d fastapi
docker-compose up --build -d frontend
```

### Access container shell
```powershell
# Spring Boot
docker exec -it liss4-springboot sh

# FastAPI
docker exec -it liss4-fastapi sh

# PostgreSQL
docker exec -it liss4-postgres psql -U admin -d change_db
```

## 📊 Service Status Check

Run the following to see all services status:
```powershell
docker-compose ps
```

Expected output:
```
NAME                IMAGE                       STATUS
liss4-fastapi       liss4-change-detection-fastapi      Up
liss4-frontend      liss4-change-detection-frontend     Up
liss4-geoserver     kartoza/geoserver:2.24.0            Up
liss4-nginx         nginx:alpine                        Up
liss4-postgres      postgis/postgis:16-3.4              Up (healthy)
liss4-springboot    liss4-change-detection-springboot   Up
```

## 🐛 Troubleshooting

### Port Conflicts
If you get port binding errors, check if ports are already in use:
```powershell
# Windows
netstat -ano | findstr "80 8080 8000 5432 8081"

# Linux/Mac
lsof -i :80,8080,8000,5432,8081
```

### Services Not Starting
1. Check Docker Desktop is running
2. Ensure you have enough memory allocated (8GB+ recommended)
3. Check logs: `docker-compose logs [service-name]`

### Database Connection Issues
- Ensure PostgreSQL is healthy: `docker-compose ps postgres`
- Check logs: `docker-compose logs postgres`
- Test connection: `docker exec -it liss4-postgres psql -U admin -d change_db -c "SELECT version();"`

### Frontend Not Loading
- Check if nginx is running: `docker-compose ps nginx`
- Verify frontend build: `docker-compose logs frontend`
- Clear browser cache and try again

## 📝 Notes and Assumptions

1. **Security**: Default credentials (`admin/admin`) are used for development. Change these for production.
2. **Data Persistence**: PostgreSQL and GeoServer data are stored in Docker volumes and persist across restarts.
3. **Build Times**: First build takes 5-10 minutes depending on internet speed and system resources.
4. **GeoServer**: The GeoServer container is configured to connect to PostGIS but no datastores or layers are configured yet (Step 2).
5. **React Dev Mode**: The frontend is built for production and served via nginx. For development mode with hot reload, see Development section below.

## 📘 Step 2: AOI Management + PostGIS Integration

## 🛰️ Step 3: Imagery Ingestion & Storage

## 🌿 Step 4: Preprocessing & NDVI/NDBI Change Detection

- ML endpoint: POST http://localhost/ml/process/ndvi (JSON: aoi_id, before_path, after_path, aoi_polygon)
- Spring endpoint: POST http://localhost/api/process/change (JSON: aoiId, beforeImageId, afterImageId)
- Outputs saved to /data/processed/{aoi_id}/ and recorded in change_event.

Verify:
```bash
curl -H "Content-Type: application/json" -d '{"aoiId":1,"beforeImageId":1,"afterImageId":1}' http://localhost/api/process/change
```
DB:
```bash
docker exec -it liss4-postgres psql -U admin -d change_db -c "\d change_event"
```

- Shared volume: `/data/liss4` mounted to Spring and FastAPI.
- FastAPI endpoint: `POST http://localhost/ml/ingest` (form-data: aoiId, capture_date, file)
- Register image: `POST http://localhost/api/image` with JSON `{ aoiId, captureDate, filePath, source, cloudCover?, bbox? }`.
- List images: `GET http://localhost/api/image?aoiId={id}`

Test via curl (upload):
```bash
curl -X POST -F "aoiId=1" -F "capture_date=2025-10-01" -F "file=@sample_liss4.tif" http://localhost/ml/ingest
```
Register in DB:
```bash
curl -H "Content-Type: application/json" -d '{"aoiId":1,"captureDate":"2025-10-01","filePath":"/data/liss4/1/2025-10-01.tif","source":"LISS-4"}' http://localhost/api/image
```
DB check:
```bash
docker exec -it liss4-postgres psql -U admin -d change_db -c "select id,aoi_id,capture_date,file_path from satellite_image;"
```
Frontend: use the Imagery Upload section on http://localhost/.

Endpoints (via Nginx):
- Create AOI: POST http://localhost/api/aoi
- List AOIs: GET http://localhost/api/aoi
- Get AOI: GET http://localhost/api/aoi/{id}
- Delete AOI: DELETE http://localhost/api/aoi/{id}

Sample create request:
```bash
curl -X POST http://localhost/api/aoi \
  -H "Content-Type: application/json" \
  -d '{"name":"Test AOI","description":"Demo polygon","geometry":{"type":"Polygon","coordinates":[[[77.0,28.6],[77.1,28.6],[77.1,28.7],[77.0,28.7],[77.0,28.6]]]}}'
```
Expected response contains id:
```json
{"status":"success","data":{"id":1, "name":"Test AOI"},"message":""}
```

Database check:
```bash
docker exec -it liss4-postgres psql -U admin -d change_db -c "\\d aoi"
docker exec -it liss4-postgres psql -U admin -d change_db -c "select id, name, ST_AsText(geometry) from aoi;"
```

Frontend:
- Open http://localhost/ and use the AOI form to create and list AOIs.

## 🔄 Next Steps (Future Iterations)

- Configure GeoServer datastores and layers
- Add database migrations and schema setup
- Implement authentication and authorization
- Add satellite image processing endpoints
- Implement change detection algorithms
- Add alerting and notification system

## 📦 Technology Stack

- **Backend**: Spring Boot 3.2.0, Java 17, Maven
- **ML Service**: FastAPI 0.104.1, Python 3.11
- **Frontend**: React 18, Vite 5, OpenLayers 8
- **Database**: PostgreSQL 16 + PostGIS 3.4
- **GeoServer**: Kartoza GeoServer 2.24.0
- **Proxy**: Nginx (Alpine)

## 🤝 Contributing

This is Step 1 of the LISS-4 project. Contributions for the next phases are welcome!

## 📄 License

TBD

---

**Version**: 0.0.1 (Step 1 - Development Environment)  
**Last Updated**: 2025-11-03
