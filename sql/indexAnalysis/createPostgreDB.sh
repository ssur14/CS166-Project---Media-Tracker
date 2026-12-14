#! /bin/bash
echo "creating db named ... "$USER"_perf_DB"
cs166_createdb $USER'_perf_DB'
cs166_db_status

# make the bulk data files and copy them to where COPY ... FROM 'file.dat' looks for them
bash generateData.sh
cp -a *.dat $PGDATA/
