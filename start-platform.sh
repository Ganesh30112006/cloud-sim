#!/bin/bash

echo "============================================"
echo "Cloud Load Testing Platform - Quick Start"
echo "============================================"
echo ""

# Check if PostgreSQL is running
echo "[1/4] Checking PostgreSQL..."
if ! pg_isready -h localhost -p 5432 > /dev/null 2>&1; then
    echo "ERROR: PostgreSQL is not running!"
    echo "Please start PostgreSQL service first:"
    echo "  sudo systemctl start postgresql"
    exit 1
fi
echo "PostgreSQL is running ✓"
echo ""

# Start Backend
echo "[2/4] Starting Backend (Spring Boot)..."
cd backend
./mvnw spring-boot:run > ../backend.log 2>&1 &
BACKEND_PID=$!
echo "Backend starting on http://localhost:8080 (PID: $BACKEND_PID)"
cd ..
echo ""

# Wait for backend
echo "[3/4] Waiting for backend to initialize (30 seconds)..."
sleep 30

# Start Frontend
echo "[4/4] Starting Frontend (React)..."
cd cloud-simulator-ui
npm run dev > ../frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend starting on http://localhost:5173 (PID: $FRONTEND_PID)"
cd ..
echo ""

echo "============================================"
echo "✅ Platform Started Successfully!"
echo "============================================"
echo ""
echo "Backend API:  http://localhost:8080/api"
echo "Frontend UI:  http://localhost:5173"
echo ""
echo "Backend PID:  $BACKEND_PID"
echo "Frontend PID: $FRONTEND_PID"
echo ""
echo "Logs:"
echo "  Backend:  backend.log"
echo "  Frontend: frontend.log"
echo ""
echo "To stop the servers:"
echo "  kill $BACKEND_PID $FRONTEND_PID"
echo ""

# Open browser (optional)
if command -v xdg-open > /dev/null; then
    xdg-open http://localhost:5173
elif command -v open > /dev/null; then
    open http://localhost:5173
fi

echo "Press Ctrl+C to stop watching logs..."
tail -f backend.log frontend.log
