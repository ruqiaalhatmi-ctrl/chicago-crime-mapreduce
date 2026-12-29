#!/bin/bash
# run_job.sh - submits the Hadoop Streaming job (the Driver)
hadoop jar /usr/lib/hadoop-mapreduce/hadoop-streaming.jar \
-files mapper.py,reducer.py \
-mapper "python mapper.py" \
-reducer "python reducer.py" \
-input /user/cloudera/streaming/input/Crimes_-_2001_to_Present.csv \
-output /user/cloudera/streaming_output
