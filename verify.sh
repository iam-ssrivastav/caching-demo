#!/bin/bash

echo "1. Fetching Product 1 (First Call - Cache Miss)..."
start=$(date +%s%N)
curl -s http://localhost:8081/api/products/1 | jq .
end=$(date +%s%N)
duration=$((($end - $start)/1000000))
echo "Time taken: ${duration} ms"
echo "--------------------------------------------------"

echo "2. Fetching Product 1 (Second Call - Cache Hit)..."
start=$(date +%s%N)
curl -s http://localhost:8081/api/products/1 | jq .
end=$(date +%s%N)
duration=$((($end - $start)/1000000))
echo "Time taken: ${duration} ms"
echo "--------------------------------------------------"

echo "3. Updating Product 1 (Write-Through)..."
curl -X PUT -H "Content-Type: application/json" -d '{"name":"Laptop Pro", "price":1500.0, "description":"Updated Laptop"}' http://localhost:8081/api/products/1 | jq .
echo "Update complete."
echo "--------------------------------------------------"

echo "4. Fetching Product 1 (After Update - Should be fast and updated)..."
start=$(date +%s%N)
curl -s http://localhost:8081/api/products/1 | jq .
end=$(date +%s%N)
duration=$((($end - $start)/1000000))
echo "Time taken: ${duration} ms"
echo "--------------------------------------------------"

echo "5. Deleting Product 1 (Eviction)..."
curl -X DELETE http://localhost:8081/api/products/1
echo "Delete complete."
echo "--------------------------------------------------"

echo "6. Fetching Product 1 (After Delete - Cache Miss & Not Found)..."
start=$(date +%s%N)
curl -s -w "%{http_code}" http://localhost:8080/api/products/1
end=$(date +%s%N)
duration=$((($end - $start)/1000000))
echo ""
echo "Time taken: ${duration} ms"
