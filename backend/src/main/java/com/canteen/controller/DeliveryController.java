// 配送相关接口
package com.canteen.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.canteen.entity.DeliveryPerson;
import com.canteen.service.DeliveryService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

/**
 * 配送相关接口控制器
 * 接口前缀：/delivery（最终路径：/api/delivery）
 */
@RestController
@RequestMapping("/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    /**
     * 分页查询配送员
     * GET /api/delivery/person?pageNum=1&pageSize=10
     */
    @GetMapping("/person")
    public Result<IPage<DeliveryPerson>> getDeliveryPersons(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return deliveryService.getDeliveryPersons(pageNum, pageSize);
    }

    /**
     * 根据ID查询配送员
     * GET /api/delivery/person/{id}
     */
    @GetMapping("/person/{id}")
    public Result<DeliveryPerson> getDeliveryPersonById(@PathVariable Long id) {
        return deliveryService.getDeliveryPersonById(id);
    }

    /**
     * 新增配送员
     * POST /api/delivery/person
     * 请求体：{
     *   "name": "配送员张三",
     *   "phone": "13800138001",
     *   "status": 1
     * }
     */
    @PostMapping("/person")
    public Result<DeliveryPerson> addDeliveryPerson(@RequestBody DeliveryPerson deliveryPerson) {
        return deliveryService.addDeliveryPerson(deliveryPerson);
    }

    /**
     * 更新配送员信息
     * PUT /api/delivery/person/{id}
     * 请求体：{
     *   "name": "配送员张三",
     *   "phone": "13800138001",
     *   "status": 1
     * }
     */
    @PutMapping("/person/{id}")
    public Result<Boolean> updateDeliveryPerson(
            @PathVariable Long id,
            @RequestBody DeliveryPerson deliveryPerson
    ) {
        deliveryPerson.setId(id);
        return deliveryService.updateDeliveryPerson(deliveryPerson);
    }

    /**
     * 删除配送员
     * DELETE /api/delivery/person/{id}
     */
    @DeleteMapping("/person/{id}")
    public Result<Boolean> deleteDeliveryPerson(@PathVariable Long id) {
        return deliveryService.deleteDeliveryPerson(id);
    }

    /**
     * 更新配送状态
     * PUT /api/delivery/status/{orderId}?status=6
     * status: 5-配送中, 6-已送达
     */
    @PutMapping("/status/{orderId}")
    public Result<Boolean> updateDeliveryStatus(
            @PathVariable Long orderId,
            @RequestParam Integer status
    ) {
        return deliveryService.updateDeliveryStatus(orderId, status);
    }

    /**
     * 分页查询配送员的订单
     * GET /api/delivery/orders/{deliveryPersonId}?pageNum=1&pageSize=10
     */
    @GetMapping("/orders/{deliveryPersonId}")
    public Result<IPage<?>> getDeliveryPersonOrders(
            @PathVariable Long deliveryPersonId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return deliveryService.getDeliveryPersonOrders(deliveryPersonId, pageNum, pageSize);
    }
}
