#!/bin/bash
# ==========================================
# BULK DATA GENERATOR FOR INDEX EXPERIMENTS
# ==========================================
# Generates flat .dat files for fast bulk loading into PostgreSQL:
#   - media.dat   : 200,000 works (mediaID 1001–201000, chained as sequential adaptations)
#   - ingenre.dat : 200,000 genre links (distributed evenly across 10 genres)
#   - review.dat  : 2,000,000 reviews (each of the 10 sample users reviews every work)
#   - tracks.dat  : 2,000,000 tracking entries

echo "generating .dat files ..."
awk 'BEGIN {
  for (m = 1001; m <= 201000; m++) {
    src = (m == 1001) ? "\\N" : m - 1
    print m ",Work " m ",novel,ongoing,100," src                      > "media.dat"
    print m "," (m % 10) + 1                                         > "ingenre.dat"
    for (u = 1; u <= 10; u++) {
      print u "," m "," (m * 7 + u) % 10 + 1                         > "review.dat"
      print u "," m ",Plan to Start,0"                               > "tracks.dat"
    }
  }
}'
wc -l *.dat