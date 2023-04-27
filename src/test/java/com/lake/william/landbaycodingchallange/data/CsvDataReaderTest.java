package com.lake.william.landbaycodingchallange.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CsvDataReaderTest {

    @Test
    public void canReadCsv() {
        CsvDataReader csvDataReader = new CsvDataReader("products.csv");
        assertArrayEquals(new String[]{"P1", "2.50%", "Fixed rate 5 years"}, csvDataReader.readAllLines().get(1));
    }

    @Test
    public void returnsNullOnError() {
        CsvDataReader csvDataReader = new CsvDataReader("fake.csv");
        assertNull(csvDataReader.readAllLines());
    }
}
