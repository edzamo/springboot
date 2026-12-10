package com.ezamora.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@SpringBatchTest
class ProductJobTests {

    @Autowired JobLauncherTestUtils launcher;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void clean() { jdbc.update("DELETE FROM product_clean"); }

    @Test
    void importsGoodRows_skipsBadOnes_filtersNegatives() throws Exception {
        JobExecution run = launcher.launchJob();

        assertThat(run.getExitStatus()).isEqualTo(ExitStatus.COMPLETED);
        var step = run.getStepExecutions().iterator().next();
        assertThat(step.getReadCount()).isEqualTo(5);          // las 5 filas se leen (como texto)
        assertThat(step.getProcessSkipCount()).isEqualTo(1);   // "abc" → NumberFormatException saltada
        assertThat(step.getFilterCount()).isEqualTo(1);        // precio negativo → filtrado (processor devolvió null)
        assertThat(step.getWriteCount()).isEqualTo(3);         // manzana, pera, banano

        List<String> names = jdbc.queryForList("SELECT name FROM product_clean ORDER BY name", String.class);
        assertThat(names).containsExactly("BANANO", "MANZANA", "PERA");   // normalizados a mayúsculas
    }
}
