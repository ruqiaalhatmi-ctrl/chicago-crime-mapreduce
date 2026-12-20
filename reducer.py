#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
reducer.py - Hadoop Streaming Reducer (also used as the Combiner)

Hadoop sorts the Mapper output by key, so all lines of the same
Primary Type arrive one after another. The Reducer adds their counts
and writes "<Primary Type>\t<total>" for each type.

Input  : Primary Type <TAB> count   (sorted by Primary Type)
Output : Primary Type <TAB> total number of incidents
"""
import sys

current_type = None
current_total = 0

for line in sys.stdin:
    # Split the line into the key and the value at the tab character.
    crime_type, _, value = line.rstrip("\n").partition("\t")
    try:
        count = int(value)
    except ValueError:
        continue  # ignore a line that does not contain a number

    if crime_type == current_type:
        # Same key as the previous line: add to the running total.
        current_total += count
    else:
        # A new key has started: write the total of the previous key.
        if current_type is not None:
            sys.stdout.write("%s\t%d\n" % (current_type, current_total))
        current_type = crime_type
        current_total = count

# Write the total of the last key.
if current_type is not None:
    sys.stdout.write("%s\t%d\n" % (current_type, current_total))
