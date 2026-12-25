#!/bin/bash

# KrikBuzz - Setup Verification Script
# This script verifies that your configuration is correct

echo "🏏 KrikBuzz - Setup Verification"
echo "=================================="
echo ""

# Check if .env exists
echo "1️⃣  Checking .env file..."
if [ -f .env ]; then
    echo "   ✅ .env file found"
    
    # Check for required variables
    required_vars=("DB_HOST" "DB_USER" "DB_PASSWORD" "GEMINI_API_KEY" "GROQ_API_KEY" "JWT_SECRET" "REDIS_HOST")
    
    for var in "${required_vars[@]}"; do
        if grep -q "^$var=" .env; then
            echo "   ✅ $var configured"
        else
            echo "   ❌ $var NOT found in .env"
        fi
    done
else
    echo "   ❌ .env file NOT found"
    echo "   📝 Run: cp .env.example .env"
    exit 1
fi

echo ""
echo "2️⃣  Checking Docker..."
if command -v docker &> /dev/null; then
    echo "   ✅ Docker installed: $(docker --version)"
else
    echo "   ❌ Docker not found"
    echo "   📥 Install from: https://www.docker.com"
    exit 1
fi

if command -v docker-compose &> /dev/null; then
    echo "   ✅ Docker Compose installed"
else
    echo "   ❌ Docker Compose not found"
    exit 1
fi

echo ""
echo "3️⃣  Checking docker-compose.yml..."
if [ -f docker-compose.yml ]; then
    echo "   ✅ docker-compose.yml found"
    
    # Check if it references Neon
    if grep -q "SPRING_DATASOURCE_URL" docker-compose.yml; then
        echo "   ✅ Using environment variable for database"
    fi
else
    echo "   ❌ docker-compose.yml NOT found"
    exit 1
fi

echo ""
echo "4️⃣  Checking directories..."
for dir in backend frontend; do
    if [ -d "$dir" ]; then
        echo "   ✅ $dir/ directory found"
    else
        echo "   ❌ $dir/ directory NOT found"
        exit 1
    fi
done

echo ""
echo "5️⃣  Checking backend files..."
if [ -f "backend/pom.xml" ]; then
    echo "   ✅ pom.xml found"
else
    echo "   ❌ pom.xml NOT found"
fi

if [ -f "backend/Dockerfile" ]; then
    echo "   ✅ Dockerfile found"
else
    echo "   ❌ Dockerfile NOT found"
fi

echo ""
echo "6️⃣  Checking frontend files..."
if [ -f "frontend/package.json" ]; then
    echo "   ✅ package.json found"
else
    echo "   ❌ package.json NOT found"
fi

if [ -f "frontend/vite.config.ts" ]; then
    echo "   ✅ vite.config.ts found"
else
    echo "   ❌ vite.config.ts NOT found"
fi

echo ""
echo "=================================="
echo "✅ Setup verification complete!"
echo ""
echo "🚀 Ready to start? Run:"
echo "   docker-compose up --build"
echo ""
echo "📍 Then visit:"
echo "   Frontend: http://localhost"
echo "   API: http://localhost:8080/api"
echo ""
echo "🔐 Demo login:"
echo "   Email: admin@krikbuzz.com"
echo "   Password: admin123"
