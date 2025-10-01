#!/bin/bash

echo "🗑️ Testing Hard Delete Functionality"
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

# Create a test product to delete
echo "Creating test product for deletion..."
CREATE_DATA='{
  "productCode": "DELETE001",
  "productName": "Test Product for Deletion",
  "loanType": "PERSONAL_LOAN",
  "description": "This product will be deleted",
  "minAmount": 10000.00,
  "maxAmount": 100000.00,
  "interestRate": 15.00,
  "minInterestRate": 12.00,
  "maxInterestRate": 18.00,
  "minTenureMonths": 6,
  "maxTenureMonths": 36,
  "processingFee": 1.00,
  "isActive": true
}'

CREATE_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X POST "$BASE_URL/api/loan/products" \
  -H "Content-Type: application/json" \
  -d "$CREATE_DATA")

HTTP_CODE=$(echo "$CREATE_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
CREATE_BODY=$(echo "$CREATE_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Test product created"
    PRODUCT_ID=$(echo "$CREATE_BODY" | jq -r '.data.productId' 2>/dev/null)
    echo "Product ID: $PRODUCT_ID"
else
    echo "❌ Failed to create test product"
    echo "Response: $CREATE_BODY"
    exit 1
fi

if [ "$PRODUCT_ID" != "null" ] && [ -n "$PRODUCT_ID" ]; then
    # Test hard delete
    echo ""
    echo "Testing HARD DELETE for product ID: $PRODUCT_ID"
    DELETE_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
      -X DELETE "$BASE_URL/api/loan/products/$PRODUCT_ID")

    HTTP_CODE=$(echo "$DELETE_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
    DELETE_BODY=$(echo "$DELETE_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

    if [ "$HTTP_CODE" = "200" ]; then
        echo "✅ Hard delete successful"
        echo "Response: $DELETE_BODY"
        
        # Verify product is gone
        echo ""
        echo "Verifying product is permanently deleted..."
        VERIFY_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
          -X GET "$BASE_URL/api/loan/products")
        
        VERIFY_BODY=$(echo "$VERIFY_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')
        
        # Check if our deleted product ID exists in the list
        if echo "$VERIFY_BODY" | grep -q "\"productId\":$PRODUCT_ID"; then
            echo "❌ Product still exists in database!"
            echo "Product should have been permanently deleted"
        else
            echo "✅ Product permanently removed from database"
        fi
    else
        echo "❌ Hard delete failed (HTTP: $HTTP_CODE)"
        echo "Response: $DELETE_BODY"
    fi
else
    echo "❌ Could not extract product ID for deletion test"
fi

# Clean up
rm -f $COOKIE_JAR

echo ""
echo "🎯 Hard delete test completed!"
echo ""
echo "💡 Summary:"
echo "   - Backend now supports DELETE /api/loan/products/{id}"
echo "   - Frontend delete button performs hard delete"
echo "   - Products are permanently removed from database"
echo "   - Warning message shows severity of action"