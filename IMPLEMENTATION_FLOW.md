Step 1 (Infra): "Read PROJECT_SPEC.md. Generate a docker-compose.yml with 3 Postgres containers and a Kafka broker. Create a dedicated network called 'rift-network'."

Step 2 (The Catalog): "Generate the item-service. Use Java Records for the ItemDTO. Create a 'DataInitializer' that seeds the DB with 5 iconic Wild Rift items."

Step 3 (The Logic): "Build the stock-service and purchase-service. In purchase-service, use OpenFeign to call the stock-service. If the stock is zero, return a 400 'Not Enough Gold/Stock' error."

Step 4 (The Stream): "Implement the Kafka producer in purchase-service and the consumer in herald-service. When a purchase is finished, the Herald should log the announcement."