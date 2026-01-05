#!/bin/sh
# Script to inject environment variables into React build at container startup

# Replace environment variables in JavaScript files
# This allows runtime configuration without rebuilding the image

ENV_FILE=/usr/share/nginx/html/env-config.js

# Create runtime environment configuration
cat <<EOF > $ENV_FILE
window._env_ = {
  VITE_API_BASE_URL: "${VITE_API_BASE_URL:-http://localhost:8080}",
  VITE_WS_URL: "${VITE_WS_URL:-ws://localhost:8080/ws}",
  VITE_GOOGLE_MAPS_API_KEY: "${VITE_GOOGLE_MAPS_API_KEY:-}",
  VITE_ENV: "${VITE_ENV:-production}",
  VITE_ENABLE_ANALYTICS: "${VITE_ENABLE_ANALYTICS:-false}",
  VITE_ENABLE_REAL_TIME_TRACKING: "${VITE_ENABLE_REAL_TIME_TRACKING:-true}"
};
EOF

echo "Environment variables injected successfully"
cat $ENV_FILE

# Execute the main command (nginx)
exec "$@"
