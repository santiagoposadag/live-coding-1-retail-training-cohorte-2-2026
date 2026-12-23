package com.example.demo.infrastructure.entrypoints.http;

import com.example.demo.application.customer.CustomerNotFoundException;
import com.example.demo.application.order.OrderNotFoundException;
import com.example.demo.application.order.OrderService;
import com.example.demo.domain.Channel;
import com.example.demo.domain.Order;
import com.example.demo.domain.OrderItem;
import com.example.demo.domain.OrderStatus;
import com.example.demo.domain.order.state.InvalidTransitionException;
import com.example.demo.domain.order.state.OrderAction;
import com.example.demo.domain.order.state.OrderStates;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {
    private final OrderService orderService;

    record CreateOrderRequest(String customerId, Channel channel) {
    }

    record OrderItemRequest(Long productId, Integer quantity) {
    }

    record UpdateItemsRequest(List<OrderItemRequest> items) {
    }

    record OrderResponse(Long id, String customerId, Channel channel, OrderStatus status, BigDecimal total,
                         Instant createdAt, List<OrderItem> items, List<String> allowedActions) {
        static OrderResponse of(Order order) {
            // Named as the last segment of the route that applies them.
            List<String> allowedActions = OrderStates.of(order.status()).allowedActions(order.channel()).stream()
                    .map(action -> action.name().toLowerCase(Locale.ROOT))
                    .toList();
            return new OrderResponse(order.id(), order.customerId(), order.channel(), order.status(),
                    order.total(), order.createdAt(), order.items(), allowedActions);
        }
    }

    record ErrorResponse(String code, String message) {
    }

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@RequestBody CreateOrderRequest request) {
        System.out.println("POST /api/orders body=" + request);
        if (request.customerId() == null || request.customerId().isBlank() || request.channel() == null) {
            throw new IllegalArgumentException("customerId and channel are required");
        }
        return OrderResponse.of(orderService.create(request.customerId(), request.channel()));
    }

    /** Stub endpoint: it only prints its input. */
    @PutMapping("/{id}/items")
    public void updateItems(@PathVariable Long id, @RequestBody UpdateItemsRequest request) {
        System.out.println("PUT /api/orders/{id}/items id=" + id + " body=" + request);
    }

    // Any other action does not match the route, so it is answered with 404.
    @PostMapping("/{id}/{action:confirm|pay|dispatch|deliver|cancel}")
    public OrderResponse applyAction(@PathVariable Long id, @PathVariable String action) {
        System.out.println("POST /api/orders/{id}/{action} id=" + id + " action=" + action);
        return OrderResponse.of(orderService.apply(id, OrderAction.valueOf(action.toUpperCase(Locale.ROOT))));
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id) {
        System.out.println("GET /api/orders/{id} id=" + id);
        return OrderResponse.of(orderService.findById(id));
    }

    @GetMapping
    public List<OrderResponse> findByCustomer(@RequestParam String customerId) {
        System.out.println("GET /api/orders?customerId= customerId=" + customerId);
        if (customerId.isBlank()) {
            throw new IllegalArgumentException("customerId is required");
        }
        return orderService.findByCustomerId(customerId).stream().map(OrderResponse::of).toList();
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handle(InvalidTransitionException exception) {
        return new ErrorResponse("INVALID_TRANSITION", exception.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handle(OrderNotFoundException exception) {
        return new ErrorResponse("ORDER_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handle(CustomerNotFoundException exception) {
        return new ErrorResponse("CUSTOMER_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidInput(Exception exception) {
        return new ErrorResponse("INVALID_INPUT", "Missing or invalid input");
    }
}
