package com.microservice.product.service;

import com.microservice.product.config.AppConfig;
import com.microservice.product.entity.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.UUID;

/**
 * Verifies the Spring + Hibernate wiring and the @Transactional service contract.
 * Requires a reachable database (see src/test/resources/application.properties).
 */
public class ProductServiceTest {

    @Test
    public void testSpringContextAndTransactionalCrud() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            ProductServiceImpl service = context.getBean(ProductServiceImpl.class);
            long before = service.countProducts();

            Product product = new Product("Test-" + UUID.randomUUID().toString().substring(0, 8), 12.5);
            service.addProduct(product);
            Assertions.assertNotNull(product.getId());
            Assertions.assertEquals(before + 1, service.countProducts());

            Product loaded = service.getProduct(product.getId());
            Assertions.assertNotNull(loaded);

            loaded.setPrice(19.9);
            service.updateProduct(loaded);
            Assertions.assertEquals(19.9, service.getProduct(product.getId()).getPrice(), 0.001);

            service.deleteProduct(product.getId());
            Assertions.assertNull(service.getProduct(product.getId()));
        }
    }

    @Test
    public void testNegativePriceIsRejected() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            ProductServiceImpl service = context.getBean(ProductServiceImpl.class);
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> service.addProduct(new Product("Invalide", -1)));
        }
    }
}
