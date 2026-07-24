# Capturas requeridas

Guarda aqui, con el docker-compose corriendo, capturas de Postman/Thunder Client de:

1. `200` - GET paginado
2. `400` - POST con body invalido (lista de errores por campo)
3. `401` - GET sin token
4. `403` - POST/DELETE con token ROLE_USER
5. `404` - DELETE a un id inexistente
6. Cache hit/miss - logs de `docker compose logs -f app` mostrando que el segundo GET no repite el SELECT, y que tras un POST/DELETE si se repite
