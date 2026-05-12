FROM redis:7.4-alpine
COPY .deploy/redis.conf /etc/redis/redis.conf
