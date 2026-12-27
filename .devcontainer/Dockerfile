FROM mcr.microsoft.com/devcontainers/java:1-21-bookworm
# The Java image also registers Yarn, which this backend does not use.
RUN if [ -f /etc/apt/sources.list.d/yarn.list ]; then mv /etc/apt/sources.list.d/yarn.list /etc/apt/yarn.list.disabled; fi \
    && apt-get update \
    && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends postgresql openssl curl \
    && rm -rf /var/lib/apt/lists/*
