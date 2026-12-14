#!/bin/bash


# Saves the EXPLAIN ANALYZE plans without and with indexes for the write up
cs166_psql $USER'_perf_DB' < create_tables.sql > /dev/null
psql -h localhost -p $PGPORT $USER'_perf_DB' < explain_analyze.sql > plans_without_indexes.txt
psql -h localhost -p $PGPORT $USER'_perf_DB' < create_indexes.sql > /dev/null
psql -h localhost -p $PGPORT $USER'_perf_DB' < explain_analyze.sql > plans_with_indexes.txt
echo "Saved plans_without_indexes.txt and plans_with_indexes.txt"
