package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.service.*;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.OrderRequest;

@RestController
@RequestMapping("/products")
public class MainController {

    private final ProductService service;
    private final HeavyService heavyService;
    private final ProductBatchService productBatchService;
    private final OrderService orderService;
    private final TransactionService transactionService;
    private final StressTestService stressTestService;
    private final RetryService retryService;
    private final BottleneckService bottleneckService;
    private final GatewayAuthService gatewayAuthService;

    public MainController(
            ProductService service,
            HeavyService heavyService,
            ProductBatchService productBatchService,
            OrderService orderService,
            TransactionService transactionService,
            StressTestService stressTestService,
            RetryService retryService,
            BottleneckService bottleneckService,
            GatewayAuthService gatewayAuthService) {
        this.service = service;
        this.heavyService = heavyService;
        this.productBatchService = productBatchService;
        this.orderService = orderService;
        this.transactionService = transactionService;
        this.stressTestService = stressTestService;
        this.retryService = retryService;
        this.bottleneckService = bottleneckService;
        this.gatewayAuthService = gatewayAuthService;
    }

    // Race Condition
    @PostMapping("/before-buy/{id}")
    public String beforeBuyProduct(@PathVariable Long id) throws Exception {
        return service.beforeBuyProduct(id);
    }

    @PostMapping("/after-buy/{id}")
    public String afterBuyProduct(@PathVariable Long id) throws Exception {
        return service.afterBuyProduct(id);
    }

    // Capacity Control
    @PostMapping("/before-heavy")
    public String beforeHeavy() throws Exception {
        heavyService.beforeHeavy();
        return "Heavy Task Done";
    }

    @PostMapping("/after-heavy")
    public String afterHeavy() throws Exception {
        heavyService.afterHeavy();
        return "Task Submitted Successfully";
    }

    // Async Queue
    @PostMapping("/before-order")
    public String beforeOrder() {
        return orderService.beforeOrder();
    }

    @PostMapping("/after-order")
    public String afterOrder() {
        orderService.afterOrder();
        return "Order Received (Processing in Background)";
    }

    // Batch Processing
    @PostMapping("/before-batch")
    public String beforeBatch() {
        productBatchService.beforeBatchUpdate();
        return "Before Batch Processing Done";
    }

    @PostMapping("/after-batch")
    public String afterBatch() {
        productBatchService.afterBatchUpdate();
        return "After Batch Processing Done";
    }

    // Loading
    @PostMapping("/before-load-balance")
    public String beforeLoadBalance(@RequestBody OrderRequest request) {
        orderService.beforeCreateOrder(request);
        return "Before Load Balancing Done";
    }

    @PostMapping("/after-load-balance")
    public String afterLoadBalance(@RequestBody OrderRequest request) {
        orderService.afterCreateOrder(request);
        return "After Load Balancing Done (Async + Distributed)";
    }

    // Caching
    @GetMapping("/before-cache/{id}")
    public Product beforeCache(@PathVariable Long id) {
        return service.beforeGetProduct(id);
    }

    @GetMapping("/after-cache/{id}")
    public Product afterCache(@PathVariable Long id) {
        return service.afterGetProduct(id);
    }

    // Concurrency Control (lock)
    @PostMapping("/before-lock/{id}")
    public String beforeLock(@PathVariable Long id) throws Exception {
        return service.beforeLock(id);
    }

    @PostMapping("/after-lock/{id}")
    public String afterLock(@PathVariable Long id) throws Exception {
        return service.afterLock(id);
    }

    // ACID transaction
    @PostMapping("/before-transaction/{id}")
    public String beforeTransaction(@PathVariable Long id) {
        return transactionService.beforeTransaction(id);
    }

    @PostMapping("/after-transaction/{id}")
    public String afterTransaction(@PathVariable Long id) {
        return transactionService.afterTransaction(id);
    }

    // FULL SYSTEM STRESS TEST
    @PostMapping("/before-stress")
    public String beforeStress() throws Exception {
        return stressTestService.beforeStress();
    }

    @PostMapping("/after-stress")
    public String afterStress() {
        try {
            stressTestService.afterStress();
            return "Order Received (Processing in Background)";
        } catch (Exception e) {
            return "Server Busy, try again later";
        }
    }

    // RETRY TEST
    @PostMapping("/before-retry")
    public String beforeRetry() {
        return retryService.beforeRetry();
    }

    @PostMapping("/after-retry")
    public String afterRetry() {
        return retryService.afterRetry();
    }

    @PostMapping("/before-bottleneck")
    public String beforeBottleneck() {
        return bottleneckService.beforeBottleneck();
    }

    @PostMapping("/after-bottleneck")
    public String afterBottleneck() {
        return bottleneckService.afterBottleneck();
    }

    // ==========================================
    // GATEWAY AUTHENTICATION & CACHING (REQ 10)
    // ==========================================
    @PostMapping("/before-gateway")
    public String beforeGateway(@RequestParam String token) throws Exception {
        return gatewayAuthService.beforeAuthGateway(token);
    }

    @PostMapping("/after-gateway")
    public String afterGateway(@RequestParam String token) throws Exception {
        return gatewayAuthService.afterAuthGateway(token);
    }

    // ضيف هاد الرابط لتصفير الكاش بضغط زر وحدة قدام المعيدة
    @PostMapping("/clear-auth-cache")
    public String clearAuthCache() {
        gatewayAuthService.clearCache();
        return "Auth Cache Cleared Successfully!";
    }

    @org.springframework.beans.factory.annotation.Autowired
    private com.example.demo.service.MergedStressService mergedStressService;

    @PostMapping("/before-merged-stress")
    public String beforeMergedStress() throws Exception {
        return mergedStressService.executeBeforeStress();
    }

    @PostMapping("/after-merged-stress")
    public String afterMergedStress() throws Exception {
        mergedStressService.executeAfterStress();
        return "Task Distributed to Cluster";
    }

}