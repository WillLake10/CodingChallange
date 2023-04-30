package com.lake.william.landbaycodingchallange.data.mortgages;

import com.lake.william.landbaycodingchallange.CommandLineOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MortgagesToBeFundedServiceTest {

    @Mock
    CommandLineOptions commandLineOptions;

    @InjectMocks
    MortgagesToBeFundedServiceImpl mortgagesToBeFundedService;
    private List<Mortgage> mortgages;

    @BeforeEach
    void setUp(){
        when(commandLineOptions.getPathToMortgagesToBeFunded()).thenReturn("src/main/resources/mortgages_to_be_funded.csv");
        mortgages = mortgagesToBeFundedService.getAllMortgage();
    }

    @Test
    public void canLoadMortgagesCsv(){
        assertThat(mortgages)
                .isNotEmpty()
                .doesNotHaveDuplicates()
                .hasSize(13);
    }

    @Test
    public void canLoadCorrectDataFromProductsCsv() {
        assertThat(mortgages).contains(new Mortgage("Asterix", "P1", 42000));
    }
}
