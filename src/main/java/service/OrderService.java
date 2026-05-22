package service;


import dto.*;
import entity.*;
import exception.BusinessException;
import exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.CustomerRepository;
import repository.OrderItemRepository;
import repository.OrderRepository;
import repository.ProductRepository;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Покупатель не найден с id: " + request.customerId()));

        Order order = Order.builder()
                .customer(customer)
                .orderDate(LocalDateTime.now())
                .shippingAddress(request.shippingAddress())
                .orderStatus(OrderStatus.PENDING)
                .totalPrice(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemResponse itemReq : request.orderItems()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Продукт не найден с id: " + itemReq.productId()));

            if (product.getQuantityInStock() < itemReq.quantity()) {
                throw new BusinessException("Недостаточно товара на складе: " + product.getName());
            }

            product.setQuantityInStock(product.getQuantityInStock() - itemReq.quantity());
            productRepository.save(product);

            BigDecimal itemPrice = product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));
            total = total.add(itemPrice);

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.quantity())
                    .priceAtOrder(product.getPrice())
                    .build();
            order.addOrderItem(orderItem);
        }
        order.setTotalPrice(total);
        Order saved = orderRepository.save(order);

        try {
            String orderJson = objectMapper.writeValueAsString(saved);
            System.out.println("Создан заказ (JSON): " + orderJson);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с id: " + id));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с id: " + id));
        order.setOrderStatus(newStatus);
        Order updated = orderRepository.save(order);
        return toResponse(updated);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с id: " + id));
        if (order.getOrderStatus() != OrderStatus.SHIPPED && order.getOrderStatus() != OrderStatus.DELIVERED) {
            for (OrderItem item : order.getOrderItems()) {
                Product product = item.getProduct();
                product.setQuantityInStock(product.getQuantityInStock() + item.getQuantity());
                productRepository.save(product);
            }
        }
        orderRepository.delete(order);
    }

    private OrderResponse toResponse(Order order) {
        CustomerResponse customerResp = new CustomerResponse(
                order.getCustomer().getId(),
                order.getCustomer().getFirstName(),
                order.getCustomer().getLastName(),
                order.getCustomer().getEmail(),
                order.getCustomer().getContactNumber()
        );

        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPriceAtOrder()
                ))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                customerResp,
                itemResponses,
                order.getOrderDate(),
                order.getShippingAddress(),
                order.getTotalPrice(),
                order.getOrderStatus()
        );
    }


}
