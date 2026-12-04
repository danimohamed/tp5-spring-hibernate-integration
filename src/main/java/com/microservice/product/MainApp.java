package com.microservice.product;

import com.microservice.product.config.AppConfig;
import com.microservice.product.entity.Product;
import com.microservice.product.service.ProductServiceImpl;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;

/**
 * Full usage scenario: Spring IoC wiring + Hibernate persistence + @Transactional service.
 * Run with: {@code mvn -q compile exec:java -Dexec.mainClass=com.microservice.product.MainApp}
 */
public final class MainApp {

    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        System.out.println("=== TP5 - Integration Spring + Hibernate (microservice-product) ===");
        System.out.println("[SPRING] Contexte Spring initialise avec succes (beans : "
                + context.getBeanDefinitionCount() + ")");

        ProductServiceImpl productService = context.getBean(ProductServiceImpl.class);
        resetDemoData(productService);

        // 1. Insert
        Product gateway = new Product("Microservice Gateway", 149.99);
        productService.addProduct(gateway);
        productService.addProduct(new Product("Service Discovery", 99.50));
        productService.addProduct(new Product("Config Server", 79.00));
        productService.addProduct(new Product("Message Broker", 219.90));
        System.out.println("[INSERT] Produit ajoute : " + gateway);
        System.out.println("[COUNT ] Total en base : " + productService.countProducts());

        // 2. Read all
        System.out.println("[READ  ] Liste des produits :");
        productService.getAllProducts().forEach(p -> System.out.println("          " + p));

        // 3. Update inside a transactional service method
        Product toUpdate = productService.getProduct(gateway.getId());
        toUpdate.setPrice(159.99);
        productService.updateProduct(toUpdate);
        System.out.println("[UPDATE] Produit modifie : " + productService.getProduct(gateway.getId()));

        // 4. Business validation (rejected before touching the DB)
        try {
            productService.addProduct(new Product("Produit Invalide", -5));
        } catch (IllegalArgumentException e) {
            System.out.println("[VALID ] Produit refuse (prix negatif) : " + e.getMessage());
        }

        // 5. Delete
        productService.deleteProduct(gateway.getId());
        System.out.println("[DELETE] Produit supprime (id=" + gateway.getId() + ")");

        List<Product> remaining = productService.getAllProducts();
        System.out.println("[READ  ] Liste finale (" + remaining.size() + " produits) :");
        remaining.forEach(p -> System.out.println("          " + p));

        context.close();
        System.out.println("=== Fin du TP5 ===");
    }

    /**
     * Deletes demo rows left by previous executions so every run is deterministic.
     */
    private static void resetDemoData(ProductServiceImpl productService) {
        var existing = productService.getAllProducts();
        for (Product p : existing) {
            productService.deleteProduct(p.getId());
        }
        System.out.println("[RESET ] Suppression de " + existing.size() + " produit(s) de l'execution precedente");
    }
}
