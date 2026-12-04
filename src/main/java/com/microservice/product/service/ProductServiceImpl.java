package com.microservice.product.service;

import com.microservice.product.dao.IDao;
import com.microservice.product.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl {

    private final IDao<Product> productDao;

    @Autowired
    public ProductServiceImpl(IDao<Product> productDao) {
        this.productDao = productDao;
    }

    @Transactional
    public void addProduct(Product product) {
        validate(product);
        productDao.save(product);
    }

    @Transactional
    public void updateProduct(Product product) {
        validate(product);
        productDao.update(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productDao.findById(id);
        if (product == null) {
            throw new IllegalArgumentException("Produit introuvable : id=" + id);
        }
        productDao.delete(product);
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long id) {
        return productDao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productDao.findAll();
    }

    @Transactional(readOnly = true)
    public long countProducts() {
        return productDao.count();
    }

    private void validate(Product product) {
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas etre negatif");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
    }
}
