package de.fhwedel.pimpl;

import java.time.Instant;
import java.util.List;
import java.util.Properties;
import java.util.Random;

import de.fhwedel.pimpl.model.AdditionalService;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.model.Room;
import de.fhwedel.pimpl.model.RoomCategory;
import de.fhwedel.pimpl.repos.AdditionalServiceRepo;
import de.fhwedel.pimpl.repos.ClientRepo;
import de.fhwedel.pimpl.repos.RoomCategoryRepo;
import de.fhwedel.pimpl.repos.RoomRepo;
import jakarta.persistence.EntityManagerFactory;
import org.eclipse.persistence.config.PersistenceUnitProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.EclipseLinkJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableJpaRepositories
public class PIMPLPersistence {

    @Bean
    public CommandLineRunner exampleData(PIMPLConfig config, RoomCategoryRepo roomCategoryRepo, AdditionalServiceRepo serviceRepo, RoomRepo roomRepo, ClientRepo clientRepo) {
        return (args) -> {
            if (config.isRegenerate()) {

                //Automaische Erstellung von RoomCategories
                List<RoomCategory> cats = RoomCategory.createCategories();
                roomCategoryRepo.saveAll(cats);

                //Automatische Erstellung von AdditionalServices
                List<AdditionalService> services = AdditionalService.createAdditionalServices();
                serviceRepo.saveAll(services);

                //Rooms für jede Kategorie erstellen
                cats.forEach(cat -> roomRepo.save(new Room(String.valueOf(cats.indexOf(cat) + 1), cat)));

                int count = 6;
                java.util.Random rnd = new java.util.Random();
                java.util.List<Client> list = new java.util.ArrayList<>(count);

                for (int i = 1; i <= count; i++) {

                    String firstName = "Client" + i;
                    String lastName = "lastname" + i;
                    String prefix = "C-";
                    long timestamp = Instant.now().getEpochSecond();
                    int randomNumber = new Random().nextInt(9000) + 1000;

                    String clientNo = prefix + timestamp + randomNumber;
                    String postalCode = String.format("%05d", 10000 + rnd.nextInt(90000));
                    String city = "stadt" + i;


                    int len = 6 + rnd.nextInt(7);
                    StringBuilder letters = new StringBuilder(len);
                    for (int j = 0; j < len; j++) letters.append((char) ('a' + rnd.nextInt(26)));
                    String street = "Straße " + letters;

                    Integer discount = rnd.nextInt(31);

                    list.add(new Client(clientNo, firstName, lastName, street, postalCode, city, discount));
                }

                clientRepo.saveAll(list);

            }
        };
    }


    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(PIMPLConfig config, DataSource dataSource) {
        Properties props = new Properties();

        if (config.isRegenerate()) {
            props.put(PersistenceUnitProperties.DDL_GENERATION, PersistenceUnitProperties.DROP_AND_CREATE);
            props.put(PersistenceUnitProperties.DDL_GENERATION_MODE, PersistenceUnitProperties.DDL_DATABASE_GENERATION);
        }
        props.put(PersistenceUnitProperties.WEAVING, "" + config.getEclipselink().isWeaving());
        props.put(PersistenceUnitProperties.BATCH_WRITING, config.getEclipselink().getJdbcBatchWriting());
        props.put(PersistenceUnitProperties.TARGET_DATABASE, config.getEclipselink().getTargetDatabase());
        props.put(PersistenceUnitProperties.LOGGING_LEVEL, config.getEclipselink().getLoggingLevel());

        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        EclipseLinkJpaVendorAdapter vendorAdapter = new EclipseLinkJpaVendorAdapter();
        factory.setDataSource(dataSource);
        factory.setJpaVendorAdapter(vendorAdapter);
        factory.setPersistenceUnitName(config.getPersistenceunit());
        factory.setJpaProperties(props);
        factory.setPackagesToScan(config.getModelPackage());

        return factory;
    }

    @Bean
    @ConfigurationProperties(prefix = "de.fhwedel.pimpl.datasource")
    public DataSource dataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        return transactionManager;
    }

}
