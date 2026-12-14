package com.ecommerce.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.model.Product;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductDAO productDAO;

    public ProductServiceImpl(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    @Override
    public void saveProduct(Product product) {
        InputChecks.validate(product);
        productDAO.saveProduct(product);
    }

    @Override
    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    @Override
    public Product getProductById(int id) {
        Product result = productDAO.getProductById(id);
        if (result == null) throw new com.ecommerce.dao.MissingRecordException();
        return result;
    }

    @Override
    public void updateProduct(Product product) {
        InputChecks.validate(product);
        productDAO.updateProduct(product);
    }

    @Override
    public void deleteProduct(int id) {
        productDAO.deleteProduct(id);
    }
}
