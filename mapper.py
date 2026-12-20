#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
mapper.py - Hadoop Streaming Mapper

Reads the Chicago crime CSV file line by line from standard input and
writes the key-value pair "<Primary Type>\t1" for every valid record.

Input  : one CSV line per record (provided by Hadoop Streaming)
Output : Primary Type <TAB> 1
"""
import sys
import csv

EXPECTED_FIELDS = 22      # number of attributes in a valid record
PRIMARY_TYPE_INDEX = 5    # position of Primary Type (6th column)

header_skipped = 0
malformed_skipped = 0
empty_type_skipped = 0
valid_records = 0

# csv.reader splits each line correctly, keeping quoted values
# (such as the Location field) together even when they contain commas.
for fields in csv.reader(sys.stdin):
    # 1. Skip the header row.
    if fields and fields[0] == "ID":
        header_skipped += 1
        continue

    # 2. Skip lines that do not have the expected number of fields.
    if len(fields) != EXPECTED_FIELDS:
        malformed_skipped += 1
        continue

    # 3. Skip records with an empty Primary Type.
    primary_type = fields[PRIMARY_TYPE_INDEX].strip()
    if not primary_type:
        empty_type_skipped += 1
        continue

    # 4. Emit the pair (Primary Type, 1).
    sys.stdout.write("%s\t1\n" % primary_type)
    valid_records += 1

# Report the totals as Hadoop counters (written once, at the end of the task).
for name, value in [("VALID_RECORDS", valid_records),
                    ("HEADER_SKIPPED", header_skipped),
                    ("MALFORMED_SKIPPED", malformed_skipped),
                    ("EMPTY_TYPE_SKIPPED", empty_type_skipped)]:
    if value > 0:
        sys.stderr.write("reporter:counter:CrimeCounters,%s,%d\n" % (name, value))
