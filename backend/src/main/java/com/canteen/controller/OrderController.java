// 订单相关接口（扩展）
package com.canteen.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.canteen.dto.CancelOrderDTO;
import com.canteen.dto.OrderCreateDTO;
import com.canteen.entity.Order;
import com.canteen.entity.OrderItem;
import com.canteen.service.OrderService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单接口控制器
 * 接口前缀：/order（最终路径：/api/order）
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 创建订单
     * POST /api/order
     * 请求体：{
     *   "studentId": 1,
     *   "merchantId": 1,
     *   "totalAmount": 20.00,
     *   "deliveryFee": 2.00,
     *   "actualAmount": 22.00,
     *   "deliveryAddress": "XX宿舍楼101",
     *   "contactName": "张三",
     *   "contactPhone": "13800138001",
     *   "orderItems": [
     *     {"productId": 1, "productName": "红烧肉", "quantity": 1, "unitPrice": 20.00, "totalPrice": 20.00}
     *   ]
     * }
     */
    @PostMapping
    public Result<Order> createOrder(@RequestBody OrderCreateDTO orderDTO) {
        Order order = new Order();
        order.setStudentId(orderDTO.getStudentId());
        order.setMerchantId(orderDTO.getMerchantId());
        order.setTotalAmount(orderDTO.getTotalAmount());
        order.setDiscountAmount(orderDTO.getDiscountAmount());
        order.setDeliveryFee(orderDTO.getDeliveryFee());
        order.setActualAmount(orderDTO.getActualAmount());
        order.setDeliveryAddress(orderDTO.getDeliveryAddress());
        order.setContactName(orderDTO.getContactName());
        order.setContactPhone(orderDTO.getContactPhone());
        order.setDeliveryTime(orderDTO.getDeliveryTime());
        order.setOrderNotes(orderDTO.getOrderNotes());
        order.setPaymentMethod(orderDTO.getPaymentMethod());
        return orderService.createOrder(order, orderDTO.getOrderItems());
    }

    /**
     * 分页查询学生订单
     * GET /api/order/student/{studentId}?pageNum=1&pageSize=10
     */
    @GetMapping("/student/{studentId}")
    public Result<IPage<Order>> getOrderByStudentId(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return orderService.getOrderByStudentId(studentId, pageNum, pageSize);
    }

    /**
     * 分页查询商家订单
     * GET /api/order/merchant/{merchantId}?status=1&pageNum=1&pageSize=10
     */
    @GetMapping("/merchant/{merchantId}")
    public Result<IPage<Order>> getOrderByMerchantId(
            @PathVariable Long merchantId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return orderService.getOrderByMerchantId(merchantId, status, pageNum, pageSize);
    }

    /**
     * 根据ID查询订单
     * GET /api/order/{id}
     */
    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    /**
     * 修改订单状态
     * PUT /api/order/status/{id}?status=2
     */
    @PutMapping("/status/{id}")
    public Result<Boolean> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam Integer status
    ) {
        return orderService.updateOrderStatus(id, status);
    }

    /**
     * 取消订单
     * PUT /api/order/cancel/{id}
     * 请求体：{"reason":"不想买了"}
     */
    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancelOrder(
            @PathVariable Long id,
            @RequestBody CancelOrderDTO cancelDTO
    ) {
        return orderService.cancelOrder(id, cancelDTO.getReason());
    }

    /**
     * 分配配送员
     * PUT /api/order/delivery/{orderId}?deliveryPersonId=1
     */
    @PutMapping("/delivery/{orderId}")
    public Result<Boolean> assignDeliveryPerson(
            @PathVariable Long orderId,
            @RequestParam Long deliveryPersonId
    ) {
        return orderService.assignDeliveryPerson(orderId, deliveryPersonId);
    }
}