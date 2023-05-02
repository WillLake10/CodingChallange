package com.landbay.mortgageallocation.data.utils;

import com.opencsv.CSVReader;

import java.io.IOException;
import java.io.Reader;

/**
 * Extension to the opencsv CSVReader to remove trailing comma's from files to prevent an error where the Number of data
 * fields does not match number of headers
 *
 * @author Will Lake
 */
public class CommaSafeCSVReader extends CSVReader {

    /**
     * A CSVReader extention that allows safe processing of csv files with trailing commas
     *
     * @param reader The reader for a csv file
     */
    public CommaSafeCSVReader(Reader reader) {
        super(reader);
    }

    /**
     * Override the getNextLine method to remove any trailing comma's
     *
     * @return String of the next line in the csv file
     * @throws IOException Thrown if error during file read
     */
    @Override
    public String getNextLine() throws IOException {
        String line = super.getNextLine();
        return line == null ? null : (line.endsWith(",") ? line.substring(0, line.length() - 1) : line);
    }
}
