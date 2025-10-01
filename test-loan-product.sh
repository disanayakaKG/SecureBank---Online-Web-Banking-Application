#!/bin/bash

echo "🧪 Testing Loan Product Creation System"
echo "======================================="

BASE_URL="http://localhost:8080"

echo "📋 1. Testing login page access..."
LOGIN_RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/auth/login")
if [ "$LOGIN_RESPONSE" = "200" ]; then
    echo "✅ Login page accessible"
else
    echo "❌ Login page not accessible (HTTP $LOGIN_RESPONSE)"
fi

echo "📋 2. Testing loan manager create page access..."
CREATE_PAGE_RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/staff/loan-manager/products/create")
if [ "$CREATE_PAGE_RESPONSE" = "200" ]; then
    echo "✅ Create page accessible"
else
    echo "❌ Create page not accessible (HTTP $CREATE_PAGE_RESPONSE)"
fi

echo "📋 3. Testing API endpoint (without auth - should fail)..."
API_RESPONSE=$(curl -s -X POST "$BASE_URL/api/loan/products" \
  -H "Content-Type: application/json" \
  -d '{
    "productCode": "TEST001",
    "productName": "Test Home Loan",
    "loanType": "HOME_LOAN",
    "interestRate": 12.5,
    "minAmount": 500000,
    "maxAmount": 10000000,
    "minTenureMonths": 12,
    "maxTenureMonths": 300,
    "processingFee": 5000,
    "isActive": true,
    "description": "Test loan product"
  }')

echo "📋 API Response (should show authentication error):"
echo "$API_RESPONSE" | jq '.' 2>/dev/null || echo "$API_RESPONSE"

echo "📋 4. Manual Testing Steps:"
echo "   1. Go to: $BASE_URL/auth/login"
echo "   2. Login with: loanmanager@bank.lk / TestPassword123!"
echo "   3. Go to: $BASE_URL/staff/loan-manager/products/create"
echo "   4. Fill the form and submit"

echo ""
echo "🔧 If there are issues, check:"
echo "   - Application is running on port 8080"
echo "   - Database is connected"
echo "   - User is logged in with LOAN_MANAGER role"
echo "   - Session is maintained across requests"