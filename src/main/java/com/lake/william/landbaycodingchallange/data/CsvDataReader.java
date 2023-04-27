package com.lake.william.landbaycodingchallange.data;

import com.opencsv.CSVReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ResourceUtils;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.List;

public class CsvDataReader {
    private static final Logger LOG = LoggerFactory.getLogger(CsvDataReader.class);
    private final String fileName;

    public CsvDataReader(String fileName) {
        this.fileName = fileName;
    }

    public List<String[]> readAllLines() {
        try {
            Reader reader = Files.newBufferedReader(ResourceUtils.getFile("classpath:" + fileName).toPath());
            CSVReader csvReader = new CSVReader(reader);
            return csvReader.readAll();
        } catch (IOException e) {
            LOG.error("Exception Reading CSV file");
            return null;
        }
    }
}
