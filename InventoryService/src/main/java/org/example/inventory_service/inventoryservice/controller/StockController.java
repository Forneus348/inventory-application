package org.example.inventory_service.inventoryservice.controller;

import org.example.inventory_service.inventoryservice.entity.Stock;
import org.example.inventory_service.inventoryservice.service.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "api/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    // GET all stocks
    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        List<Stock> stocks = stockService.findAll();
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), stocks));
    }

    // GET stock by ID
    @GetMapping(path = "/{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        Stock stock = stockService.findById(id);
        if (stock == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Stock not found for id: " + id),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), stock));
    }

    // GET stock by product ID
    @GetMapping(path = "/product/{productId}")
    public ResponseEntity<Map<String, Object>> findByProductId(@PathVariable Long productId) {
        Stock stock = stockService.findByProductId(productId);
        if (stock == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Stock not found for product id: " + productId),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), stock));
    }

    // GET stock by product SKU
    @GetMapping(path = "/sku/{sku}")
    public ResponseEntity<Map<String, Object>> findByProductSku(@PathVariable String sku) {
        Stock stock = stockService.findByProductSku(sku);
        if (stock == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Stock not found for product SKU: " + sku),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), stock));
    }

    // GET stocks by quantity greater than
    @GetMapping(path = "/quantity-greater-than/{minQuantity}")
    public ResponseEntity<Map<String, Object>> findByQuantityGreaterThan(@PathVariable Long minQuantity) {
        List<Stock> stocks = stockService.findByQuantityGreaterThan(minQuantity);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                stocks.isEmpty() ? List.of("No stocks found with quantity greater than " + minQuantity) : List.of(),
                stocks);
        return ResponseEntity.ok(response);
    }

    // POST create stock
    @PostMapping
    public ResponseEntity<Map<String, Object>> createStock(@RequestBody Stock stock) {
        Stock createdStock = stockService.create(stock);
        if (createdStock == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Stock already exists for this product or invalid data"),
                    null);
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), createdStock));
    }

    // POST create stock for product
    @PostMapping(path = "/create-for-product/{productId}")
    public ResponseEntity<Map<String, Object>> createStockForProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") Long initialQuantity) {
        Stock createdStock = stockService.createStockForProduct(productId, initialQuantity);
        if (createdStock == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Failed to create stock - product not found or stock already exists"),
                    null);
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), createdStock));
    }

    // PUT update quantity
    @PutMapping(path = "/quantity/{productId}")
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @PathVariable Long productId,
            @RequestParam Long quantity) {
        Stock stock = stockService.updateQuantity(productId, quantity);
        if (stock == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Stock not found for product id: " + productId),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), stock));
    }

    // DELETE stock by product ID
    @DeleteMapping(path = "/product/{productId}")
    public ResponseEntity<Map<String, Object>> deleteByProductId(@PathVariable Long productId) {
        Stock stock = stockService.findByProductId(productId);
        if (stock == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Stock not found for product id: " + productId),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        Stock deletedStock = stockService.deleteByProductId(productId);
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), deletedStock));
    }

    private Map<String, Object> createResponse(int status, List<String> errors, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("errors", errors);
        response.put("data", data);
        return response;
    }
}