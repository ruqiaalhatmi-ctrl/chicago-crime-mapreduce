import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * CrimeTypeMapper
 *
 * Reads the Chicago crime CSV file one line at a time and emits the
 * key-value pair (Primary Type, 1) for every valid crime record.
 *
 * Input  key-value : (LongWritable byte offset of the line, Text line)
 * Output key-value : (Text primary type, IntWritable 1)
 */
public class CrimeTypeMapper extends Mapper<LongWritable, Text, Text, IntWritable> {

    /** Hadoop counters that report how many lines were processed or skipped. */
    public enum CrimeCounters {
        VALID_RECORDS,       // records that produced an output pair
        HEADER_SKIPPED,      // the header row of the file
        MALFORMED_SKIPPED,   // lines that do not have the expected 22 fields
        EMPTY_TYPE_SKIPPED   // records with an empty Primary Type
    }

    /** Number of attributes in every valid record of the dataset. */
    private static final int EXPECTED_FIELDS = 22;

    /** Position of the Primary Type attribute (the 6th column, index 5). */
    private static final int PRIMARY_TYPE_INDEX = 5;

    /** The constant value 1 that is emitted for every record. */
    private static final IntWritable ONE = new IntWritable(1);

    /** Reusable output key object, so a new object is not created for every record. */
    private final Text crimeType = new Text();

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String line = value.toString();

        // 1. Skip the header row. It is the first line of the file (offset 0)
        //    and starts with the name of the first attribute, "ID".
        if (key.get() == 0 && line.startsWith("ID,")) {
            context.getCounter(CrimeCounters.HEADER_SKIPPED).increment(1);
            return;
        }

        // 2. Split the line into fields while respecting quoted values.
        List<String> fields = parseCsvLine(line);

        // 3. Skip lines that do not have the expected number of fields.
        if (fields.size() != EXPECTED_FIELDS) {
            context.getCounter(CrimeCounters.MALFORMED_SKIPPED).increment(1);
            return;
        }

        // 4. Read the Primary Type and skip the record if it is empty.
        String primaryType = fields.get(PRIMARY_TYPE_INDEX).trim();
        if (primaryType.isEmpty()) {
            context.getCounter(CrimeCounters.EMPTY_TYPE_SKIPPED).increment(1);
            return;
        }

        // 5. Emit the pair (Primary Type, 1).
        crimeType.set(primaryType);
        context.write(crimeType, ONE);
        context.getCounter(CrimeCounters.VALID_RECORDS).increment(1);
    }

    /**
     * Splits one CSV line into its fields. A comma inside double quotation
     * marks (for example in the Location field) is treated as part of the
     * value and not as a separator. The quotation marks are removed.
     */
    static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                // Two quotation marks inside a quoted value stand for one quotation mark.
                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (c == ',' && !insideQuotes) {
                // A comma outside quotes ends the current field.
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString()); // add the last field of the line
        return fields;
    }
}
