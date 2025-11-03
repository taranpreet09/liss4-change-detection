#!/bin/bash
# Health check script for LISS-4 services

echo "LISS-4 Service Health Check"
echo "============================"
echo ""

ALL_OK=true

check_endpoint() {
    local name=$1
    local url=$2
    
    echo -n "Checking $name..."
    
    response=$(curl -s -w "\n%{http_code}" "$url" 2>/dev/null)
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" = "200" ]; then
        echo " OK"
        if [ "$name" != "GeoServer" ]; then
            echo "  Response: $body"
        fi
    else
        echo " FAILED (Status: $http_code)"
        ALL_OK=false
    fi
    
    echo ""
}

check_endpoint "Spring Boot" "http://localhost/api/health"
check_endpoint "FastAPI" "http://localhost/ml/health"
check_endpoint "GeoServer" "http://localhost:8081/geoserver/web/"

echo "============================"
if [ "$ALL_OK" = true ]; then
    echo "All services are healthy!"
    exit 0
else
    echo "Some services failed health checks!"
    exit 1
fi
