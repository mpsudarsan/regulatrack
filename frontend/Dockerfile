# ==============================================================================
# RegulaTrack Frontend Dockerfile (Multi-stage build)
# Stage 1: Node 18 Alpine to build production React bundle
# Stage 2: Nginx Alpine to serve static assets and proxy API calls
# ==============================================================================

# Stage 1: Build React distribution bundle
FROM node:18-alpine AS build
WORKDIR /app

# Install dependencies
COPY package*.json ./
RUN npm install

# Build static assets
COPY . .
RUN npm run build

# Stage 2: Production Nginx web server
FROM nginx:alpine

# Copy custom Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy compiled SPA bundle from build stage
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
