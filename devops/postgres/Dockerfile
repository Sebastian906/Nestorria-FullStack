# PostgreSQL 16 with both pgvector and PostGIS.
# Base pgvector/pgvector:pg16 (Debian bookworm + PGDG repo) keeps the vector
# extension used by nestorria_ai; PostGIS is required by the geospatial
# search in nestorria (ST_DWithin / ST_Distance).
FROM pgvector/pgvector:pg16

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        postgresql-16 \
        postgresql-client-16 \
        postgresql-16-postgis-3 \
        postgresql-16-postgis-3-scripts \
    && rm -rf /var/lib/apt/lists/*
