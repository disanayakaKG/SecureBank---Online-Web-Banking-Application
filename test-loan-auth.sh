#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

BASE_URL="http://localhost:8080"
COOKIE_JAR="cookies.txt"

echo -e "${YELLOW}🔐 Testing Loan Product Creation with Authentication${NC}"
echo "=================================================="

# Clean up previous cookies
rm -f $COOKIE_JAR

# Step 1: Login as loan manager
echo -e "\n${YELLOW}Step 1: Logging in as Loan Manager${NC}"
LOGIN_RESPONSE=$(curl -s -c $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "loanmanager@bank.lk",
    "password": "TestPassword123!"
  }')

HTTP_CODE=$(echo "$LOGIN_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
RESPONSE_BODY=$(echo "$LOGIN_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✅ Login successful${NC}"
    echo "Response: $RESPONSE_BODY"
    
    # Check if we have valid session cookies
    if [ -f "$COOKIE_JAR" ]; then
        echo -e "${GREEN}✅ Session cookies saved${NC}"
        cat $COOKIE_JAR
    fi
else
    echo -e "${RED}❌ Login failed (HTTP: $HTTP_CODE)${NC}"
    echo "Response: $RESPONSE_BODY"
    exit 1
fi

# Step 2: Test session by accessing a protected endpoint
echo -e "\n${YELLOW}Step 2: Testing session with loan products list${NC}"
PRODUCTS_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X GET "$BASE_URL/api/loan/products")

HTTP_CODE=$(echo "$PRODUCTS_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
RESPONSE_BODY=$(echo "$PRODUCTS_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✅ Session valid - can access protected endpoints${NC}"
    echo "Products response: $RESPONSE_BODY"
else
    echo -e "${RED}❌ Session invalid (HTTP: $HTTP_CODE)${NC}"
    echo "Response: $RESPONSE_BODY"
fi

# Step 3: Create loan product with session
echo -e "\n${YELLOW}Step 3: Creating loan product with authenticated session${NC}"

LOAN_PRODUCT_DATA='{
  "productCode": "PL001",
  "productName": "Test Personal Loan Auth",
  "loanType": "PERSONAL_LOAN",
  "description": "Test personal loan product with authentication",
  "minAmount": 50000.00,
  "maxAmount": 500000.00,
  "interestRate": 12.50,
  "minInterestRate": 10.00,
  "maxInterestRate": 15.00,
  "minTenureMonths": 12,
  "maxTenureMonths": 60,
  "processingFee": 2.00,
  "isActive": true
}'

CREATE_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X POST "$BASE_URL/api/loan/products" \
  -H "Content-Type: application/json" \
  -d "$LOAN_PRODUCT_DATA")

HTTP_CODE=$(echo "$CREATE_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
RESPONSE_BODY=$(echo "$CREATE_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "201" ]; then
    echo -e "${GREEN}✅ Loan product created successfully${NC}"
    echo "Response: $RESPONSE_BODY"
else
    echo -e "${RED}❌ Loan product creation failed (HTTP: $HTTP_CODE)${NC}"
    echo "Response: $RESPONSE_BODY"
fi

# Step 4: Verify creation by listing products again
echo -e "\n${YELLOW}Step 4: Verifying creation by listing all products${NC}"
FINAL_PRODUCTS_RESPONSE=$(curl -s -b $COOKIE_JAR -w "HTTP_CODE:%{http_code}" \
  -X GET "$BASE_URL/api/loan/products")

HTTP_CODE=$(echo "$FINAL_PRODUCTS_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
RESPONSE_BODY=$(echo "$FINAL_PRODUCTS_RESPONSE" | sed 's/HTTP_CODE:[0-9]*$//')

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✅ Final products list retrieved${NC}"
    echo "Products: $RESPONSE_BODY"
else
    echo -e "${RED}❌ Failed to retrieve final products list (HTTP: $HTTP_CODE)${NC}"
    echo "Response: $RESPONSE_BODY"
fi

# Clean up
rm -f $COOKIE_JAR

echo -e "\n${YELLOW}🎯 Test completed!${NC}"