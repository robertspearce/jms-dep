# Use the official MySQL 8.0 base image
FROM mysql:8.0

# Set environment variables for database configuration
ENV MYSQL_ROOT_PASSWORD=root
ENV MYSQL_DATABASE=mediamanager
ENV MYSQL_USER=mediamanager
ENV MYSQL_PASSWORD=mediamanager

# Copy the initialization SQL script into the container
# MySQL automatically runs scripts in this directory on startup
COPY ./init/create.sql /docker-entrypoint-initdb.d/

EXPOSE 3306