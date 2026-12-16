# Analyzing Crime Patterns in Chicago Using Hadoop MapReduce

Individual mini project for the module **Programming for Big Data (COMP 20045)**, Middle East College, Fall 2026.

**Student:** Ruqia Rashid Al Hatmi (23F24776)  
**Faculty:** Dr. Puttaswamy M R

## Objective

Count the number of crime incidents recorded for each **Primary Type** of crime in the
*Crimes In Chicago (2001 to 2023)* dataset (7,784,664 records, about 1.7 GB) using a
Hadoop MapReduce job written in Java.

Dataset: [Crimes In Chicago (2001 to 2023)](https://www.kaggle.com/datasets/utkarshx27/crimes-2001-to-present) on Kaggle.
The dataset itself is not included in this repository because of its size.

## Files

| File | Description |
|---|---|
| `CrimeTypeMapper.java` | Mapper: skips the header, parses each CSV line (respecting quoted fields) and emits (Primary Type, 1) |
| `CrimeTypeReducer.java` | Reducer: adds the counts for each Primary Type (also used as the Combiner) |
| `CrimeTypeDriver.java` | Driver: configures and submits the MapReduce job |
| `part-r-00000` | Output of the job: each crime type and its number of incidents |

## Environment

- Cloudera QuickStart VM 5.13.0 on Oracle VM VirtualBox
- Hadoop 2.6.0-cdh5.13.0 (pseudo-distributed, single node)
- Java 1.7.0_67

## How to build and run

```bash
# 1. Load the dataset into HDFS
hdfs dfs -mkdir -p /user/cloudera/chicago/input
hdfs dfs -put Crimes_-_2001_to_Present.csv /user/cloudera/chicago/input/

# 2. Compile and package
mkdir -p classes
javac -classpath $(hadoop classpath) -d classes CrimeType*.java
jar -cvf crimecount.jar -C classes .

# 3. Run the job
hadoop jar crimecount.jar CrimeTypeDriver /user/cloudera/chicago/input /user/cloudera/chicago/output

# 4. View the result
hdfs dfs -cat /user/cloudera/chicago/output/part-r-00000
```

## Results

The job processed all 7,784,664 records and found 36 distinct crime types.
The five most frequent were:

| Primary Type | Incidents |
|---|---:|
| THEFT | 1,642,148 |
| BATTERY | 1,422,913 |
| CRIMINAL DAMAGE | 887,266 |
| NARCOTICS | 747,633 |
| ASSAULT | 507,296 |

The complete output is in `part-r-00000`.
