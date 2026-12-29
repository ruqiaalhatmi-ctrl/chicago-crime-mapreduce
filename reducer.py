#!/usr/bin/env python
import sys
crime_count = {}
for line in sys.stdin:
    line = line.strip()
    data = line.split("\t")
    if len(data) == 2:
        crime_type, count = data
        crime_count[crime_type] = crime_count.get(crime_type, 0) + int(count)
for crime_type in sorted(crime_count):
    print("%s\t%d" % (crime_type, crime_count[crime_type]))
