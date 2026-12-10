package com.example.orderservice;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    public OrderService(DiscoveryClient discoveryClient, RestClient restClient) {
        this.discoveryClient = discoveryClient;
        this.restClient = restClient;
    }

    public ProductDTO getProductFromProductService(String productId) {
        // Bước A: Hỏi Eureka danh sách instance của product-service
        List<ServiceInstance> instances = discoveryClient.getInstances("product-service");

        // Bước B: Nếu rỗng thì trả về lỗi 503 Service Unavailable
        if (instances == null || instances.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PRODUCT-SERVICE hiện không khả dụng (Không tìm thấy instance nào)"
            );
        }

        // Bước C & D: Lấy instance đầu tiên và lấy URL gốc (http://...:9090)
        ServiceInstance productInstance = instances.get(0);
        String baseUrl = productInstance.getUri().toString();

        // Bước E: Ghép thành đường dẫn gọi API sản phẩm
        String targetUrl = baseUrl + "/api/v1/products/" + productId;

        // Bước F: Gọi API và trả về dữ liệu sản phẩm
        return restClient.get()
                .uri(targetUrl)
                .retrieve()
                .body(ProductDTO.class);
    }
}