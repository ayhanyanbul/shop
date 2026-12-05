# ShopCore

Spring Boot + Kafka ile mikroservis alisveris projesi (ogrenme amacli).

## Servisler

| Servis | Port | DB |
|---|---|---|
| ApiGateway | 8080 | - |
| UserService | 8081 | userdb |
| ProductService | 8082 | productdb |
| InventoryService | 8083 | inventorydb |
| OrderService | 8084 | orderdb |
| PaymentService | 8085 | paymentdb |
| NotificationService | 8086 | - |

`common-events`: servisler arasi paylasilan Kafka event siniflari ve topic isimleri.

## Calistirma

```bash
docker compose up -d        # Postgres, Kafka (KRaft), Kafka UI (http://localhost:8090)
mvn clean install           # tum modulleri derler
cd OrderService && mvn spring-boot:run
```

## Saga akisi

`order.created` -> Inventory (stok ayir) -> `stock.reserved` -> Payment -> `payment.completed` -> Order (onayla) -> `order.confirmed` -> Notification.
Hata durumunda `stock.failed` / `payment.failed` ile telafi (siparis iptal, stok iade) calisir.
