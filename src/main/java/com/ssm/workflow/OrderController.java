package com.ssm.workflow;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders/{id}")
    public ResponseEntity<Mono<OrderService.OrderEventResponse>>  createOrder(@RequestBody OrderRequestDTO orderRequest, @PathVariable("id") String orderId) {
        Mono<OrderService.OrderEventResponse> response = orderService.createOrder(orderRequest,orderId);
        return ResponseEntity.ok(response);
    }
}
