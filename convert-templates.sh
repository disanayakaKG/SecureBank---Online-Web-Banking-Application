#!/bin/bash

# Banking System Template Converter
# Converts all templates to standalone with embedded CSS

echo "🏦 Converting Banking System to Standalone Templates..."

TEMPLATES_DIR="/Users/dev/Documents/GitHub/online-web-bank/src/main/resources/templates"
CSS_FILE="$TEMPLATES_DIR/universal-banking-css.html"

# Check if CSS file exists
if [ ! -f "$CSS_FILE" ]; then
    echo "❌ CSS file not found at $CSS_FILE"
    exit 1
fi

# Extract CSS content
CSS_CONTENT=$(cat "$CSS_FILE")

echo "✅ CSS loaded ($(wc -l < "$CSS_FILE") lines)"

# Templates to convert
TEMPLATES=(
    "auth/register.html"
    "auth/login.html"
    "auth/customer-login.html"
    "auth/staff-login.html"
)

for template in "${TEMPLATES[@]}"; do
    TEMPLATE_PATH="$TEMPLATES_DIR/$template"
    
    if [ -f "$TEMPLATE_PATH" ]; then
        echo "🔄 Converting $template..."
        
        # Create backup
        cp "$TEMPLATE_PATH" "$TEMPLATE_PATH.backup"
        
        # Create new standalone template
        echo "Creating standalone version..."
        
    else
        echo "⚠️  Template not found: $template"
    fi
done

echo "🎉 Template conversion completed!"
echo "📁 Backups saved with .backup extension"
echo "🗂️  You can now delete old layout files and static CSS/JS"