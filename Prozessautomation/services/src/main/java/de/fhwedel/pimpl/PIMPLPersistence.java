package de.fhwedel.pimpl;

import de.fhwedel.pimpl.model.Address;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.model.Customer;
import de.fhwedel.pimpl.model.Product;
import de.fhwedel.pimpl.model.order.DeliveryType;
import de.fhwedel.pimpl.model.order.Order;
import de.fhwedel.pimpl.model.order.OrderItem;
import de.fhwedel.pimpl.model.order.Status;
import de.fhwedel.pimpl.repos.*;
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
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@Configuration
@EnableJpaRepositories
@EnableTransactionManagement
public class PIMPLPersistence {

    @Bean
    public CommandLineRunner exampleData(PIMPLConfig config, CustomerRepo cs, ProductRepo productRepo, OrderRepo orderRepo, OrderItemRepo orderItemRepo, ClientRepo clientRepo) {
        return (args) -> {
            if (config.isRegenerate()) {


                Product product1 = new Product(0, 100, "product1");
                Product product2 = new Product(1, 200, "product2");
                Product product3 = new Product(2, 300, "product3");
                Product product4 = new Product(2, 400, "product4");
                Product product5 = new Product(4, 500, "product5");
                Product product6 = new Product(4, 600, "product6");
                Product product7 = new Product(5, 700, "product7");
                Product product8 = new Product(6, 800, "product8");
                Product product9 = new Product(7, 900, "product9");
                Product product10 = new Product(10, 1000, "product10");
                Product product11 = new Product(5, 1100, "product11");


                productRepo.saveAll(Arrays.asList(product1, product2, product3, product4, product5, product6, product7, product8, product9, product10,product11));


                //AuftragsPositionen

                //oItem1: price:200, soll:2, ist:0, produkt:p1, stock: 0 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem1 = new OrderItem(200, 2, 0, List.of(), product1); //Offen

                //oItem2: price:400, soll:2, ist:1, produkt:p2, stock: 1 | offen, schließt nach Lagerbestandszuordnung.
                OrderItem orderItem2 = new OrderItem(400, 2, 1, List.of(), product2);//offen

                //oItem3: price:300, soll:5, ist:2, produkt:p3, stock: 2 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem3 = new OrderItem(300, 5, 2, List.of(), product3);

                //oItem4: price:1200, soll:3, ist:2, produkt:p4, stock: 2 | offen, schließt nach Lagerbestandszuordnung.
                OrderItem orderItem4 = new OrderItem(1200, 3, 2, List.of(), product4);

                //oItem5: price:200, soll:1, ist:1, produkt:p8, stock: 6 | abgeschlossen.
                OrderItem orderItem5 = new OrderItem(800, 1, 1, List.of(), product8);

                //oItem6: price:54000, soll:60, ist:1, produkt:p9, stock: 7 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem6 = new OrderItem(54000, 100, 1, List.of(), product9);

                //oItem7: price:25000, soll:50, ist:2, produkt:p5, stock: 4 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem7 = new OrderItem(25000, 50, 2, List.of(), product5);

                //oItem8: price:1000, soll:1, ist:0, produkt:p10, stock: 10 | offen, schließt nach Lagerbestandszuordnung.
                OrderItem orderItem8 = new OrderItem(1000, 1, 0, List.of(), product10);

                //oItem9: price:15000, soll:25, ist:2, produkt:p6, stock: 4 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem9 = new OrderItem(15000, 25, 2, List.of(), product6);

                //oItem10: price:1400, soll:2, ist:0, produkt:p7, stock: 5 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem10 = new OrderItem(1400, 2, 0, List.of(), product7);

                //(Parallelität) 2 Auftragspositionen mit demselben Produkt

                //oItem11: price:55000, soll:50, ist:1, produkt:p11, stock: 5 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem11 = new OrderItem(55000, 50, 1, List.of(), product11);

                //oItem12: price:66000, soll:60, ist:1, produkt:p11, stock: 5 | offen, wartet auf Lagerbestandserhöhung.
                OrderItem orderItem12 = new OrderItem(66000, 60, 1, List.of(), product11);


                Client client = new Client("Client1", "Hamburg", "22609", "Landstraße");

                //o1: Nach Zuordnung abgeschlossen: 1x Versandauftrag mit 1x Versandposition(Menge:2).
                //oItem2: price:400, soll:2, ist:1, produkt:p2, stock: 1 | offen, schließt nach Lagerbestandszuordnung.
                Order order1 = new Order(DeliveryType.COMPLETE, "A01", Status.IN_PROGRESS, List.of(orderItem2));

                //o2: Nach Zuordnung auf Erhöhung oder Stornierung warten.
                //Je nach Zuwachs 1x Versandauftrag mit 1x oder 2 Versandposition.
                Order order2 = new Order(DeliveryType.PARTIAL, "A02", Status.IN_PROGRESS, List.of(orderItem1));


                //Teillieferung mit 2 Artikeln. 1x Artikel mit ausreichendem Lagerbestand. 1x Artikel der auf Bestandserhöhung wartet.
                //Ziel: 2 Versandaufträge.
                Order order3 = new Order(DeliveryType.PARTIAL, "A03", Status.IN_PROGRESS, List.of(orderItem8, orderItem10));


                //Komplettlieferung mit 2 Artikeln. 1x Artikel mit ausreichendem Lagerbestand. 1x Artikel der auf Bestandserhöhung wartet.
                //Ziel: 1 X Versandauftrag.
                Order order4 = new Order(DeliveryType.COMPLETE, "A04", Status.IN_PROGRESS, List.of(orderItem3, orderItem4));//

                //Teillieferung: 1x Artikel mit wenig Bestand. Mehrere Versandaufträge je nach Zuwachs.
                //oItem9: price:15000, soll:25, ist:2, produkt:p6, stock: 4 | offen, wartet auf Lagerbestandserhöhung.
                Order order5 = new Order(DeliveryType.PARTIAL, "A05", Status.IN_PROGRESS, List.of(orderItem9));


                //Teillieferung mit: 1x Artikel der auf Erhöhung lange wartet. Mehrere Versandpositionen & mehrere Versandaufträge.
                //oItem6: price:54000, soll:100, ist:1, produkt:p9, stock: 7 | offen, wartet lange auf Lagerbestandserhöhung.
                Order order6 = new Order(DeliveryType.PARTIAL, "A06", Status.IN_PROGRESS, List.of(orderItem6));

                //Komplettlieferung mit: 1x Artikel der auf Erhöhung lange wartet. Mehrere Versandpositionen & 1x Versandauftrag.
                //oItem7: price:25000, soll:50, ist:2, produkt:p5, stock: 4 | offen, wartet auf Lagerbestandserhöhung.
                Order order7 = new Order(DeliveryType.COMPLETE, "A07", Status.IN_PROGRESS, List.of(orderItem7));


                //2x Komplettlieferungs-Aufträge mit demselben Artikel.
                //oItem11: price:55000, soll:50, ist:1, produkt:p11, stock: 5 | offen, wartet auf Lagerbestandserhöhung.
                Order order8 = new Order(DeliveryType.COMPLETE, "A08", Status.IN_PROGRESS, List.of(orderItem11));

                //oItem12: price:66000, soll:60, ist:1, produkt:p11, stock: 5 | offen, wartet auf Lagerbestandserhöhung.
                Order order9 = new Order(DeliveryType.COMPLETE, "A09", Status.IN_PROGRESS, List.of(orderItem12));


                //Teilliefurng mit einer abgeschlossenen Auftragsposition. //TODO (Endlose Schleife) Soll in diesem Fall ein Versandauftrag angelget werden ? oder direkt abschliessen.
                //oItem5: price:200, soll:1, ist:1, produkt:p8, stock: 6 | abgeschlossen.
                Order order10 = new Order(DeliveryType.PARTIAL, "A10", Status.IN_PROGRESS, List.of(orderItem5));

                //TODO: Wie Soll man solche Fälle behandeln?
                //Auftrag mit einer abgeschlossenen Auftragsposition.
                //Auftrag ohne Auftragspositionen.


                List<Order> orders = new ArrayList<>(Arrays.asList(order1, order2, order3, order4, order5, order6, order7, order8, order9, order10));
                orders.forEach(order -> {
                    client.addOrder(order);
                    order.setClient(client);
                });
                // Shipmentitem shipmentitem1 = new ShipmentItem(1);
//                client.addOrder(order1);
//                order1.setClient(client);
//
//                client.addOrder(order2);
//                order2.setClient(client);
//
//                client.addOrder(order3);
//                order3.setClient(client);

                clientRepo.save(client);
                //orderRepo.saveAll(Arrays.asList(order1, order2));


                for (int i = 0; i < 25; i++) {
                    Customer c = Customer.createRandomCustomer();
                    Address a = new Address("abc", "def", "ghi");
                    Address b = new Address("xyz", "xyz", "xyz");
                    c.addAddress(a);
                    c.addAddress(b);
                    cs.save(c);


                    //Product p = Product.generateRandomProduct();
                    //productRepo.save(p);


                    //OrderItem orderItem = new OrderItem(100, 20, 10, null, p);
                    //orderItemRepo.save(orderItem);

                }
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
