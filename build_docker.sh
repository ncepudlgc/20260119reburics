#!/bin/bash
set -e

# Default image name if none provided
DOCKER_TAG=${1:-cluegame}
DOCKER_PLATFORM=${2:-linux/amd64}

echo "🐳 Building Docker image: $DOCKER_TAG"
echo "📋 Platform: $DOCKER_PLATFORM"
echo ""

echo "🔨 Building image: $DOCKER_TAG"

# Build the image with platform specification
docker build --platform $DOCKER_PLATFORM -t $DOCKER_TAG .

echo ""
echo "✅ Docker image '$DOCKER_TAG' built successfully!"
echo ""
echo "📋 Next steps:"
echo "  • Interactive shell: docker run -it $DOCKER_TAG /bin/bash"
echo ""