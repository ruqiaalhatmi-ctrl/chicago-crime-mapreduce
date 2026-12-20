#!/bin/bash
# run_job.sh - Driver script for the Hadoop Streaming job.
# It configures the job (name, Mapper, Combiner, Reducer, number of
# reducers, input and output paths) and submits it to Hadoop.

INPUT=/user/cloudera/streaming/input
OUTPUT=/user/cloudera/streaming/output
STREAMING_JAR=/usr/lib/hadoop-mapreduce/hadoop-streaming.jar

# Hadoop stops if the output directory exists, so remove an old one first.
hdfs dfs -rm -r -f $OUTPUT

hadoop jar $STREAMING_JAR \
  -D mapreduce.job.name="Chicago Crime Count (Python)" \
  -D mapreduce.job.reduces=1 \
  -files mapper.py,reducer.py \
  -mapper mapper.py \
  -combiner reducer.py \
  -reducer reducer.py \
  -input $INPUT \
  -output $OUTPUT
