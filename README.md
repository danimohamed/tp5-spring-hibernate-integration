# TP 5 — Intégration de Spring et Hibernate dans une Architecture Microservices

Microservice `microservice-product` : persistance **Hibernate** pilotée par le conteneur **Spring 5.3**
(`LocalSessionFactoryBean`, `HibernateTransactionManager`), **DAO générique `IDao<T>`** et transactions
déclaratives `@Transactional`.

## Application Execution

![Application Running](screenshots/01-application-execution.png)

## Database — MySQL Persistence

![MySQL Persistence](screenshots/02-mysql-persistence.png)

## Architecture

```
com.microservice.product
├── entity/     Product
├── dao/        IDao<T> · ProductDaoImpl (SessionFactory.getCurrentSession())
├── service/    ProductServiceImpl (@Transactional + validation métier)
├── config/     AppConfig · HibernateConfig · TransactionConfig
└── MainApp     Scénario CRUD complet
```

## Exécution

```bash
docker run -d --name mlia-mysql -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=product_db mysql:8.0

mvn clean package
run.cmd
```

| Composant | Version |
|---|---|
| Spring Framework | 5.3.30 |
| Hibernate Core | 5.6.15.Final |
| MySQL | 8.0 |
| JUnit 5 | 5.10.2 |
