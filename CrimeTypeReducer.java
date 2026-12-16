import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * CrimeTypeReducer
 *
 * Receives every Primary Type together with the list of counts produced
 * for it, adds the counts, and writes the total number of incidents.
 *
 * Input  key-value : (Text primary type, list of IntWritable counts)
 * Output key-value : (Text primary type, IntWritable total incidents)
 *
 * The same class is also used as the Combiner, because addition gives the
 * same result whatever the order and grouping of the values.
 */
public class CrimeTypeReducer extends Reducer<Text, IntWritable, Text, IntWritable> {

    /** Reusable output value object. */
    private final IntWritable total = new IntWritable();

    @Override
    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {

        // Add all the counts received for this Primary Type.
        int sum = 0;
        for (IntWritable value : values) {
            sum += value.get();
        }

        // Emit the pair (Primary Type, total number of incidents).
        total.set(sum);
        context.write(key, total);
    }
}
