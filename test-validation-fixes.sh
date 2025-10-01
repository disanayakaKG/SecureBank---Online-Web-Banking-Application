#!/bin/bash

# Test validation fixes
echo "🔧 Testing Frontend Validation Fixes"
echo "===================================="

BASE_URL="http://localhost:8080"
COOKIE_JAR="cookies.txt"

# Clean up previous cookies
rm -f $COOKIE_JAR

# Login as loan manager
echo "Logging in..."
LOGIN_RESPONSE=$(curl -s -c $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "loanmanager@bank.lk",
    "password": "TestPassword123!"
  }')

HTTP_CODE=$(echo "$LOGIN_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Login successful"
else
    echo "❌ Login failed"
    exit 1
fi

# Test with valid data (fixed product code format and amounts)
echo "Testing with valid data..."
VALID_DATA='{
  "productCode": "HL7157",
  "productName": "Test Home Loan Fixed",
  "loanType": "HOME_LOAN",
  "description": "Test home loan with fixed validation",
  "minAmount": 100000.00,
  "maxAmount": 5000000.00,
  "interestRate": 8.50,
  "minInterestRate": 6.50,
  "maxInterestRate": 10.50,
  "minTenureMonths": 12,
  "maxTenureMonths": 240,
  "processingFee": 1.50,
  "isActive": true
}'

VALID_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X POST "$BASE_URL/api/loan/products" \
  -H "Content-Type: application/json" \
  -d "$VALID_DATA")

HTTP_CODE=$(echo "$VALID_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
RESPONSE_BODY=$(echo "$VALID_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "201" ]; then
    echo "✅ Valid data test passed"
else
    echo "❌ Valid data test failed (HTTP: $HTTP_CODE)"
    echo "Response: $RESPONSE_BODY"
fi

# Test with invalid minAmount (should fail)
echo "Testing with invalid minAmount (4000 - should fail)..."
INVALID_DATA='{
  "productCode": "HL7158",
  "productName": "Test Invalid Amount",
  "loanType": "HOME_LOAN",
  "description": "Test with invalid amount",
  "minAmount": 4000.00,
  "maxAmount": 5000000.00,
  "interestRate": 8.50,
  "minInterestRate": 6.50,
  "maxInterestRate": 10.50,
  "minTenureMonths": 12,
  "maxTenureMonths": 240,
  "processingFee": 1.50,
  "isActive": true
}'

INVALID_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X POST "$BASE_URL/api/loan/products" \
  -H "Content-Type: application/json" \
  -d "$INVALID_DATA")

HTTP_CODE=$(echo "$INVALID_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
RESPONSE_BODY=$(echo "$INVALID_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "400" ]; then
    echo "✅ Invalid minAmount properly rejected (400)"
    echo "Validation message: $(echo "$RESPONSE_BODY" | grep -o '"minAmount":"[^"]*"')"
else
    echo "❌ Invalid minAmount test failed - should have returned 400"
    echo "HTTP Code: $HTTP_CODE"
    echo "Response: $RESPONSE_BODY"
fi

# Clean up
rm -f $COOKIE_JAR

echo "🎯 Validation tests completed!"