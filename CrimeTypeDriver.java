import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

/**
 * CrimeTypeDriver
 *
 * Configures and submits the MapReduce job that counts the number of
 * crime incidents for each Primary Type in the Chicago crime dataset.
 *
 * Usage: hadoop jar crimecount.jar CrimeTypeDriver <input path> <output path>
 */
public class CrimeTypeDriver extends Configured implements Tool {

    @Override
    public int run(String[] args) throws Exception {

        // 1. Check that the input and output paths were given.
        if (args.length != 2) {
            System.err.println("Usage: hadoop jar crimecount.jar CrimeTypeDriver <input path> <output path>");
            return -1;
        }
        Path inputPath = new Path(args[0]);
        Path outputPath = new Path(args[1]);

        Configuration conf = getConf();

        // 2. Hadoop stops if the output directory already exists,
        //    so an old output directory is deleted before the job runs.
        FileSystem fs = FileSystem.get(conf);
        if (fs.exists(outputPath)) {
            System.out.println("Deleting existing output directory: " + outputPath);
            fs.delete(outputPath, true);
        }

        // 3. Create the job and give it a name.
        Job job = Job.getInstance(conf, "Chicago Crime Count by Primary Type");
        job.setJarByClass(CrimeTypeDriver.class);

        // 4. Set the Mapper, Combiner and Reducer classes.
        job.setMapperClass(CrimeTypeMapper.class);
        job.setCombinerClass(CrimeTypeReducer.class);
        job.setReducerClass(CrimeTypeReducer.class);

        // 5. Set the key and value types of the Mapper output and the final output.
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(IntWritable.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(IntWritable.class);

        // 6. Set the input and output formats (plain text lines in, tab-separated text out).
        job.setInputFormatClass(TextInputFormat.class);
        job.setOutputFormatClass(TextOutputFormat.class);

        // 7. Use one Reducer so that all results are written to one sorted output file.
        job.setNumReduceTasks(1);

        // 8. Set the input and output paths in HDFS.
        FileInputFormat.addInputPath(job, inputPath);
        FileOutputFormat.setOutputPath(job, outputPath);

        // 9. Submit the job, show its progress, and wait until it finishes.
        boolean success = job.waitForCompletion(true);
        return success ? 0 : 1;
    }

    public static void main(String[] args) throws Exception {
        // ToolRunner reads the standard Hadoop options and then calls run().
        int exitCode = ToolRunner.run(new Configuration(), new CrimeTypeDriver(), args);
        System.exit(exitCode);
    }
}
