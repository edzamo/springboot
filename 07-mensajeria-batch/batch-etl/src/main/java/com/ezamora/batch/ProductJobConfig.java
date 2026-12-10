package com.ezamora.batch;

import java.math.BigDecimal;
import javax.sql.DataSource;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * ETL clásico: LEER (CSV) → PROCESAR (limpiar/validar) → ESCRIBIR (BD), en bloques (chunks) de 2.
 * Cada chunk es una transacción: si falla, se deshace SOLO ese bloque; lo ya confirmado se conserva.
 */
@Configuration
class ProductJobConfig {

    @Bean
    FlatFileItemReader<RawProduct> reader() {
        return new FlatFileItemReaderBuilder<RawProduct>()
            .name("productReader")
            .resource(new ClassPathResource("products.csv"))
            .delimited().names("name", "price")
            .targetType(RawProduct.class)
            .build();
    }

    /** Devolver null = FILTRAR el elemento (no pasa al writer). Lanzar excepción = error del elemento (se puede SALTAR). */
    @Bean
    ItemProcessor<RawProduct, CleanProduct> processor() {
        return raw -> {
            BigDecimal price = new BigDecimal(raw.price());                  // "abc" → NumberFormatException (se salta)
            if (price.signum() < 0) return null;                             // precio negativo → se filtra
            return new CleanProduct(raw.name().trim().toUpperCase(), price);
        };
    }

    @Bean
    JdbcBatchItemWriter<CleanProduct> writer(DataSource ds) {
        return new JdbcBatchItemWriterBuilder<CleanProduct>()
            .dataSource(ds)
            .sql("INSERT INTO product_clean (name, price) VALUES (:name, :price)")
            .beanMapped()
            .build();
    }

    @Bean
    Step loadProducts(JobRepository repo, JdbcTransactionManager tx,
                      FlatFileItemReader<RawProduct> reader,
                      ItemProcessor<RawProduct, CleanProduct> processor,
                      JdbcBatchItemWriter<CleanProduct> writer) {
        return new StepBuilder("loadProducts", repo)
            .<RawProduct, CleanProduct>chunk(2, tx)                          // tamaño del bloque = frecuencia de commit
            .reader(reader).processor(processor).writer(writer)
            .faultTolerant()
            .skip(NumberFormatException.class).skipLimit(2)                  // tolera hasta 2 filas malas
            .build();
    }

    @Bean
    Job importProducts(JobRepository repo, Step loadProducts) {
        return new JobBuilder("importProducts", repo).start(loadProducts).build();
    }
}
