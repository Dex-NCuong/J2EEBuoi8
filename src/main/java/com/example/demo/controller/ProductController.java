package com.example.demo.controller;

import com.example.demo.model.CartItem;
import com.example.demo.model.Category;
import com.example.demo.model.Product;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Cau 1: Tim kiem theo ten (keyword)
     * Cau 2: Phan trang (5 san pham / trang, Next / Previous)
     * Cau 3: Sap xep theo gia tang dan / giam dan
     * Cau 4: Loc theo category
     */
    @GetMapping
    public String index(
            @RequestParam(value = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "page", required = false, defaultValue = "0") int page,
            @RequestParam(value = "sortField", required = false, defaultValue = "") String sortField,
            @RequestParam(value = "sortDir", required = false, defaultValue = "") String sortDir,
            Model model,
            HttpSession session
    ) {
        int pageSize = 5; // Cau 2: Moi trang 5 san pham

        Page<Product> productPage = productService.searchProducts(
                keyword, categoryId, page, pageSize, sortField, sortDir);

        model.addAttribute("productPage", productPage);
        model.addAttribute("listproduct", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());

        // Truyen lai cac tham so de giu trang thai khi chuyen trang
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);

        // Danh sach category cho dropdown loc (Cau 4)
        model.addAttribute("categories", categoryService.getAll());

        // So luong san pham trong gio
        List<CartItem> cart = getCart(session);
        model.addAttribute("cartCount", cart.stream().mapToInt(CartItem::getQuantity).sum());

        return "product/products";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    @PostMapping("/create")
    public String create(
            @Valid Product newProduct,
            BindingResult result,
            @RequestParam("category_id") Long categoryId,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("product", newProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }

        Category selectedCategory = categoryService.get(categoryId);
        newProduct.setCategory(selectedCategory);
        productService.updateImage(newProduct, imageProduct);
        productService.add(newProduct);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Product find = productService.get(id);
        if (find == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", find);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    @PostMapping("/edit")
    public String edit(
            @Valid Product editProduct,
            BindingResult result,
            @RequestParam("category_id") Long categoryId,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("product", editProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }

        Category selectedCategory = categoryService.get(categoryId);
        editProduct.setCategory(selectedCategory);

        if (imageProduct != null && !imageProduct.isEmpty()) {
            productService.updateImage(editProduct, imageProduct);
        }

        productService.update(editProduct);
        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/products";
    }

    // ============ CÂU 5: THÊM VÀO GIỎ HÀNG ============

    @PostMapping("/add-to-cart")
    public String addToCart(
            @RequestParam("productId") Long productId,
            @RequestParam(value = "quantity", defaultValue = "1") int quantity,
            HttpSession session
    ) {
        Product product = productService.get(productId);
        if (product == null) {
            return "redirect:/products";
        }

        List<CartItem> cart = getCart(session);

        // Kiem tra san pham da co trong gio chua
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }

        if (!found) {
            CartItem newItem = new CartItem(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    product.getImage(),
                    quantity
            );
            cart.add(newItem);
        }

        session.setAttribute("cart", cart);
        return "redirect:/products";
    }

    // Helper lay gio hang tu session
    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
}
