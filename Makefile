.PHONY: help build up down logs clean test lint

help:
	@echo "KrikBuzz - Live Cricket Streaming Platform"
	@echo ""
	@echo "Available commands:"
	@echo "  make build          - Build all Docker images"
	@echo "  make up             - Start all services (docker-compose up -d)"
	@echo "  make down           - Stop all services"
	@echo "  make logs           - Show logs from all containers"
	@echo "  make logs-backend   - Show backend logs"
	@echo "  make logs-frontend  - Show frontend logs"
	@echo "  make logs-db        - Show database logs"
	@echo "  make test-backend   - Run backend tests"
	@echo "  make lint-frontend  - Run frontend linter"
	@echo "  make type-check     - TypeScript type checking"
	@echo "  make dev-backend    - Start backend locally (requires Java 21, Postgres, Redis)"
	@echo "  make dev-frontend   - Start frontend locally (requires Node.js)"
	@echo "  make clean          - Clean up Docker containers, images, volumes"
	@echo "  make reset          - Full reset (stop + clean)"
	@echo ""

build:
	docker-compose build

up:
	docker-compose up -d
	@echo "Services started. Access:"
	@echo "  Frontend: http://localhost"
	@echo "  Backend:  http://localhost:8080"
	@echo ""

down:
	docker-compose down

logs:
	docker-compose logs -f

logs-backend:
	docker-compose logs -f backend

logs-frontend:
	docker-compose logs -f frontend

logs-db:
	docker-compose logs -f postgres

test-backend:
	cd backend && mvn test

test-backend-scoreboard:
	cd backend && mvn test -Dtest=ScoreboardMathTest

test-backend-predictions:
	cd backend && mvn test -Dtest=PredictionScoringTest

lint-frontend:
	cd frontend && npm run lint

type-check:
	cd frontend && npm run type-check

dev-backend:
	cd backend && mvn spring-boot:run

dev-frontend:
	cd frontend && npm run dev

clean:
	docker-compose down -v
	docker system prune -f

reset: clean
	rm -rf backend/target
	rm -rf frontend/node_modules frontend/dist
	@echo "Reset complete"

status:
	docker-compose ps

health-check:
	@echo "Checking services..."
	@curl -s http://localhost:8080/api/health | jq . || echo "Backend not responding"
	@echo ""

help-docker:
	@echo "Docker Compose Commands:"
	@echo "  docker-compose build        - Build images"
	@echo "  docker-compose up           - Start services"
	@echo "  docker-compose down         - Stop services"
	@echo "  docker-compose logs -f      - View logs"
	@echo "  docker-compose restart      - Restart services"
	@echo "  docker-compose ps           - Show status"
	@echo ""

.DEFAULT_GOAL := help
