#/bin/bash
set -xe
# 1. Stop all active containers
docker stop $(docker ps -aq) 2>/dev/null

# 2. Remove all containers (including their volumes)
docker rm -vf $(docker ps -aq) 2>/dev/null

# 3. Delete all local images
docker rmi -f $(docker images -aq) 2>/dev/null

# 4. Delete any remaining volumes and networks
docker volume rm $(docker volume ls -q)  2>/dev/null
docker network rm $(docker network ls -q) 2>/dev/null