#!/usr/bin/env python
# reducer.py - adds the counts of each crime type
import sys
crime_count = {}                        # one total for each crime type
for line in sys.stdin:                  # read the sorted Mapper output
    line = line.strip()
    data = line.split("\t")             # split into crime type and count
    if len(data) == 2:
        crime_type, count = data
        crime_count[crime_type] = crime_count.get(crime_type, 0) + int(count)
for crime_type in sorted(crime_count):  # print the totals in A-Z order
    print("%s\t%d" % (crime_type, crime_count[crime_type]))
