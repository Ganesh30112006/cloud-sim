#!/bin/bash

# Quick Start Script for Cloud Load Testing Platform
# This script helps you get started quickly

echo "╔════════════════════════════════════════════════════════════╗"
echo "║  Cloud Load Testing Platform - Quick Start                 ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check Prerequisites
echo "📋 Checking prerequisites..."

# Check Java
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
    echo -e "${GREEN}✓${NC} Java found: $JAVA_VERSION"
else
    echo -e "${RED}✗${NC} Java not found. Please install Java 17 or higher."
    exit 1
fi

# Check Maven
if command -v mvn &> /dev/null; then
    echo -e "${GREEN}✓${NC} Maven found"
else
    echo -e "${RED}✗${NC} Maven not found. Please install Maven."
    exit 1
fi

# Check PostgreSQL
if command -v psql &> /dev/null; then
    echo -e "${GREEN}✓${NC} PostgreSQL found"
else
    echo -e "${YELLOW}⚠${NC} PostgreSQL not found. Please install PostgreSQL."
fi

# Check Node.js
if command -v node &> /dev/null; then
    NODE_VERSION=$(node --version)
    echo -e "${GREEN}✓${NC} Node.js found: $NODE_VERSION"
else
    echo -e "${RED}✗${NC} Node.js not found. Please install Node.js."
    exit 1
fi

echo ""
echo "═══════════════════════════════════════════════════════════"
echo "🗄️  DATABASE SETUP"
echo "═══════════════════════════════════════════════════════════"
echo ""
echo "Please ensure PostgreSQL is running and create the database:"
echo ""
echo "  psql -U postgres"
echo "  CREATE DATABASE cloudloadtest;"
echo "  \\q"
echo ""
read -p "Press Enter when database is ready..."

echo ""
echo "═══════════════════════════════════════════════════════════"
echo "🔧 BUILDING BACKEND"
echo "═══════════════════════════════════════════════════════════"
echo ""
cd backend
echo "Running: mvn clean install"
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓${NC} Backend built successfully"
else
    echo -e "${RED}✗${NC} Backend build failed"
    exit 1
fi

echo ""
echo "═══════════════════════════════════════════════════════════"
echo "📦 INSTALLING FRONTEND DEPENDENCIES"
echo "═══════════════════════════════════════════════════════════"
echo ""
cd ../cloud-simulator-ui
echo "Running: npm install"
npm install

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓${NC} Frontend dependencies installed"
else
    echo -e "${RED}✗${NC} Frontend installation failed"
    exit 1
fi

echo ""
echo "═══════════════════════════════════════════════════════════"
echo "✅ SETUP COMPLETE!"
echo "═══════════════════════════════════════════════════════════"
echo ""
echo "To start the application:"
echo ""
echo "1. Start Backend (in terminal 1):"
echo "   cd backend"
echo "   mvn spring-boot:run"
echo ""
echo "2. Start Frontend (in terminal 2):"
echo "   cd cloud-simulator-ui"
echo "   npm run dev"
echo ""
echo "3. Open browser: http://localhost:5173"
echo ""
echo "Default login credentials:"
echo "  Admin    - username: admin,  password: admin123"
echo "  Tester   - username: tester, password: tester123"
echo "  Viewer   - username: viewer, password: viewer123"
echo ""
echo "📚 Documentation:"
echo "  - BACKEND_INTEGRATION_GUIDE.md"
echo "  - IMPLEMENTATION_SUMMARY.md"
echo "  - backend/README.md"
echo ""
echo "Happy Testing! 🚀"
