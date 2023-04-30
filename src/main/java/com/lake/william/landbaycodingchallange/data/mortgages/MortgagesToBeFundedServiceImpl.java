package com.lake.william.landbaycodingchallange.data.mortgages;

import com.lake.william.landbaycodingchallange.CommandLineOptions;
import com.lake.william.landbaycodingchallange.data.utils.CommaSafeCSVReader;
import com.opencsv.bean.CsvToBeanBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

@Component
public class MortgagesToBeFundedServiceImpl implements MortgagesToBeFundedService {

    private static final Logger log = LoggerFactory.getLogger(MortgagesToBeFundedServiceImpl.class);

    @Autowired
    private CommandLineOptions commandLineOptions;
    private List<Mortgage> mortgagesToBeFunded;

    @Override
    public List<Mortgage> getAllMortgage() {
        load();
        return mortgagesToBeFunded;
    }


    private void load() {
        if (mortgagesToBeFunded != null) {
            return;
        }

        String pathToMortgagesToBeFunded = commandLineOptions.getPathToMortgagesToBeFunded();
        log.info("Loading MortgagesToBeFunded from [{}]", pathToMortgagesToBeFunded);

        try (InputStreamReader reader = new FileReader(pathToMortgagesToBeFunded)) {

            mortgagesToBeFunded = new CsvToBeanBuilder<Mortgage>(new CommaSafeCSVReader(reader))
                    .withType(Mortgage.class)
                    .build()
                    .parse();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
