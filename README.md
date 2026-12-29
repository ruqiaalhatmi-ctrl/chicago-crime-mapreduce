# Analyzing Crime Patterns in Chicago Using Hadoop MapReduce

Individual mini project for the module **Programming for Big Data (COMP 20045)**, Middle East College, Fall 2026.

**Student:** Ruqia Rashid Al Hatmi (23F24776)  
**Faculty:** Dr. Puttaswamy M R

## Objective

Count the number of reported crime incidents for each **Primary Type** in the
*Crimes In Chicago (2001 to 2023)* dataset (7,784,664 records, about 1.7 GB) using a
Hadoop Streaming MapReduce job written in **Python**.

Dataset: [Crimes In Chicago (2001 to 2023)](https://www.kaggle.com/datasets/utkarshx27/crimes-2001-to-present) on Kaggle.
The dataset itself is not included in this repository because of its size.

## Files

| File | Description |
|---|---|
| `mapper.py` | Mapper: reads each line, takes the Primary Type (6th column) and emits `crime_type<TAB>1` (the header is skipped) |
| `reducer.py` | Reducer: adds the counts for each crime type and prints the totals |
| `run_job.sh` | The Hadoop Streaming command used to submit the job (the Driver) |
| `part-00000` | Output of the job: each crime type and its number of incidents |

## Environment

- Cloudera QuickStart VM 5.13.0 on Oracle VM VirtualBox
- Hadoop 2.6.0-cdh5.13.0 (pseudo-distributed, single node), Hadoop Streaming

## How to run

```bash
# 1. Prepare the working directory and load the data into HDFS
mkdir -p ~/hadoop_streaming
cp ~/Downloads/Crimes_-_2001_to_Present.csv mapper.py reducer.py ~/hadoop_streaming/
cd ~/hadoop_streaming
hdfs dfs -mkdir -p /user/cloudera/streaming/input
hdfs dfs -put Crimes_-_2001_to_Present.csv /user/cloudera/streaming/input/

# 2. Give execute permission and test locally
chmod +x mapper.py reducer.py
cat Crimes_-_2001_to_Present.csv | python mapper.py | sort | python reducer.py

# 3. Run the job on Hadoop
bash run_job.sh

# 4. View the result
hdfs dfs -cat /user/cloudera/streaming_output/part-00000
```

## Results

The job processed all 7,784,664 records in about 6 minutes and found 36 crime types.
The five most frequent were:

| Primary Type | Incidents |
|---|---:|
| THEFT | 1,642,148 |
| BATTERY | 1,422,913 |
| CRIMINAL DAMAGE | 887,266 |
| NARCOTICS | 747,633 |
| ASSAULT | 507,296 |

The complete output is in `part-00000`.
