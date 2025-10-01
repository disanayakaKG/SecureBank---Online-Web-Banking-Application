#!/bin/bash

echo "🔍 Testing Loan Products Display Fix"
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

# Get products list to see structure
echo "Getting products list..."
PRODUCTS_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X GET "$BASE_URL/api/loan/products")

HTTP_CODE=$(echo "$PRODUCTS_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
RESPONSE_BODY=$(echo "$PRODUCTS_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Products retrieved successfully"
    echo ""
    echo "📊 API Response Structure:"
    echo "$RESPONSE_BODY" | jq '.' 2>/dev/null || echo "$RESPONSE_BODY"
    echo ""
    
    # Extract key fields to verify they match what frontend expects
    echo "🔍 Key Fields Analysis:"
    echo "$RESPONSE_BODY" | jq '.data[0] | {productId, productName, isActive, loanType, currentInterestRate, maxTenureMonths}' 2>/dev/null || echo "Could not parse JSON"
else
    echo "❌ Failed to get products (HTTP: $HTTP_CODE)"
    echo "Response: $RESPONSE_BODY"
fi

# Test activation/deactivation API
if [ "$HTTP_CODE" = "200" ]; then
    # Get first product ID
    PRODUCT_ID=$(echo "$RESPONSE_BODY" | jq -r '.data[0].productId' 2>/dev/null)
    
    if [ "$PRODUCT_ID" != "null" ] && [ -n "$PRODUCT_ID" ]; then
        echo ""
        echo "Testing activate/deactivate API with product ID: $PRODUCT_ID"
        
        # Test deactivation
        DEACTIVATE_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
          -X PUT "$BASE_URL/api/loan/products/$PRODUCT_ID" \
          -H "Content-Type: application/json" \
          -d '{"isActive": false}')
        
        HTTP_CODE=$(echo "$DEACTIVATE_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
        
        if [ "$HTTP_CODE" = "200" ]; then
            echo "✅ Deactivation API works"
        else
            echo "❌ Deactivation failed (HTTP: $HTTP_CODE)"
            echo "Response: $(echo "$DEACTIVATE_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')"
        fi
        
        # Test reactivation
        ACTIVATE_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
          -X PUT "$BASE_URL/api/loan/products/$PRODUCT_ID" \
          -H "Content-Type: application/json" \
          -d '{"isActive": true}')
        
        HTTP_CODE=$(echo "$ACTIVATE_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
        
        if [ "$HTTP_CODE" = "200" ]; then
            echo "✅ Activation API works"
        else
            echo "❌ Activation failed (HTTP: $HTTP_CODE)"
            echo "Response: $(echo "$ACTIVATE_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')"
        fi
    fi
fi

# Clean up
rm -f $COOKIE_JAR

echo ""
echo "🎯 Testing completed!"
echo ""
echo "💡 Frontend should now display:"
echo "   - Product names (not 'undefined')"
echo "   - Correct active/inactive status"
echo "   - Working activate/deactivate buttons"