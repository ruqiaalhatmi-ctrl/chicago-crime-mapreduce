#!/usr/bin/env python
# mapper.py - emits (crime type, 1) for every crime record
import sys
for line in sys.stdin:                  # read the input line by line
    line = line.strip()                 # remove spaces and the newline
    data = line.split(",")              # split the comma-separated columns
    if len(data) >= 6:                  # skip incomplete lines
        crime_type = data[5].strip()    # 6th column = Primary Type
        if crime_type != "" and crime_type != "Primary Type":  # skip header
            print("%s\t%d" % (crime_type, 1))
