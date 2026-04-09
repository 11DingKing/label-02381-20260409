.PHONY: build up down logs clean

build:
	docker-compose build

up:
	docker-compose up -d

up-build:
	docker-compose up --build -d

down:
	docker-compose down

logs:
	docker-compose logs -f

logs-app:
	docker-compose logs -f app

logs-mysql:
	docker-compose logs -f mysql

clean:
	docker-compose down -v
	docker rmi -f label-02381-20260409-app 2>/dev/null || true
	docker rmi -f welfare-app 2>/dev/null || true

restart:
	docker-compose restart

ps:
	docker-compose ps

exec-app:
	docker-compose exec app sh

exec-mysql:
	docker-compose exec mysql mysql -uroot -proot123456 welfare_shopping
