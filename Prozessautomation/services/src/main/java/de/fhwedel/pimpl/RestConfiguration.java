package de.fhwedel.pimpl;

import de.fhwedel.pimpl.model.*;
import de.fhwedel.pimpl.model.order.Order;
import de.fhwedel.pimpl.model.order.OrderItem;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

@Configuration
public class RestConfiguration implements RepositoryRestConfigurer {

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        config.exposeIdsFor(Customer.class, Address.class, Product.class, OrderItem.class, Order.class, Client.class, ShipmentOrder.class, ShipmentItem.class);
        config.setDefaultMediaType(MediaType.APPLICATION_JSON);
        config.useHalAsDefaultJsonMediaType(true);
    }

}