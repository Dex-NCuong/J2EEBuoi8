package com.example.demo.service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product get(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public void add(Product newProduct) {
        productRepository.save(newProduct);
    }

    public void update(Product editProduct) {
        productRepository.save(editProduct);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    /**
     * Tim kiem + loc + sap xep + phan trang
     * @param keyword   tu khoa tim kiem (co the null hoac rong)
     * @param categoryId  id danh muc de loc (co the null)
     * @param page      so trang (bat dau tu 0)
     * @param size      so san pham moi trang
     * @param sortField  truong sap xep (vd: "price")
     * @param sortDir    huong sap xep ("asc" hoac "desc")
     */
    public Page<Product> searchProducts(String keyword, Long categoryId,
                                         int page, int size,
                                         String sortField, String sortDir) {
        Sort sort = Sort.unsorted();
        if (sortField != null && !sortField.isEmpty()) {
            sort = sortDir.equalsIgnoreCase("desc")
                    ? Sort.by(sortField).descending()
                    : Sort.by(sortField).ascending();
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null;

        if (hasKeyword && hasCategory) {
            return productRepository.searchByNameAndCategory(keyword.trim(), categoryId, pageable);
        } else if (hasKeyword) {
            return productRepository.searchByName(keyword.trim(), pageable);
        } else if (hasCategory) {
            return productRepository.findByCategoryId(categoryId, pageable);
        } else {
            return productRepository.findAll(pageable);
        }
    }

    public void updateImage(Product product, MultipartFile imageProduct) {
        if (imageProduct == null || imageProduct.isEmpty()) {
            return;
        }

        String contentType = imageProduct.getContentType();
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Tệp tải lên không phải là hình ảnh!");
        }

        try {
            Path dirImages = Paths.get("src/main/resources/static/images");
            if (!Files.exists(dirImages)) {
                Files.createDirectories(dirImages);
            }

            String newFileName = UUID.randomUUID() + "_" + imageProduct.getOriginalFilename();
            Path pathFileUpload = dirImages.resolve(newFileName);
            Files.copy(imageProduct.getInputStream(), pathFileUpload, StandardCopyOption.REPLACE_EXISTING);

            product.setImage(newFileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
