#!/usr/bin/env python
import sys
for line in sys.stdin:
    line = line.strip()
    data = line.split(",")
    if len(data) >= 6:
        crime_type = data[5].strip()
        if crime_type != "" and crime_type != "Primary Type":
            print("%s\t%d" % (crime_type, 1))
