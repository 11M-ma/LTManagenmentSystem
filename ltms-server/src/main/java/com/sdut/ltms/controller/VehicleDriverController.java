package com.sdut.ltms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdut.ltms.common.BusinessException;
import com.sdut.ltms.common.R;
import com.sdut.ltms.entity.Driver;
import com.sdut.ltms.entity.Vehicle;
import com.sdut.ltms.mapper.DriverMapper;
import com.sdut.ltms.mapper.VehicleMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class VehicleDriverController {

    private final VehicleMapper vehicleMapper;
    private final DriverMapper driverMapper;

    // ==================== 车辆管理 ====================

    @GetMapping("/vehicles")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Page<Vehicle>> listVehicles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String plateNumber) {

        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Vehicle::getStatus, status);
        }
        if (StringUtils.hasText(plateNumber)) {
            wrapper.like(Vehicle::getPlateNumber, plateNumber);
        }
        wrapper.orderByDesc(Vehicle::getCreateTime);

        Page<Vehicle> result = vehicleMapper.selectPage(new Page<>(page, size), wrapper);
        return R.ok(result);
    }

    @GetMapping("/vehicles/all")
    @PreAuthorize("hasRole('ADMIN')")
    public R<List<Vehicle>> listAllVehicles() {
        List<Vehicle> vehicles = vehicleMapper.selectList(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getStatus, "空闲")
        );
        return R.ok(vehicles);
    }

    @GetMapping("/vehicles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Vehicle> getVehicle(@PathVariable Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            return R.notFound("车辆不存在");
        }
        return R.ok(vehicle);
    }

    @PostMapping("/vehicles")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Vehicle> createVehicle(@Valid @RequestBody Vehicle vehicle) {
        // 检查车牌号唯一性
        Long count = vehicleMapper.selectCount(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getPlateNumber, vehicle.getPlateNumber())
        );
        if (count > 0) {
            throw new BusinessException(1001, "该车牌号已录入");
        }
        vehicle.setStatus(vehicle.getStatus() == null ? "空闲" : vehicle.getStatus());
        vehicleMapper.insert(vehicle);
        return R.ok("车辆信息录入成功", vehicle);
    }

    @PutMapping("/vehicles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Vehicle> updateVehicle(@PathVariable Long id, @Valid @RequestBody Vehicle vehicle) {
        Vehicle existing = vehicleMapper.selectById(id);
        if (existing == null) {
            return R.notFound("车辆不存在");
        }
        vehicle.setId(id);
        vehicleMapper.updateById(vehicle);
        return R.ok("车辆信息更新成功", vehicle);
    }

    @DeleteMapping("/vehicles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<String> deleteVehicle(@PathVariable Long id) {
        vehicleMapper.deleteById(id);
        return R.ok("车辆删除成功", null);
    }

    // ==================== 司机管理 ====================

    @GetMapping("/drivers")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Page<Driver>> listDrivers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String name) {

        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Driver::getStatus, status);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(Driver::getName, name);
        }
        wrapper.orderByDesc(Driver::getCreateTime);

        Page<Driver> result = driverMapper.selectPage(new Page<>(page, size), wrapper);
        return R.ok(result);
    }

    @GetMapping("/drivers/all")
    @PreAuthorize("hasRole('ADMIN')")
    public R<List<Driver>> listAllDrivers() {
        List<Driver> drivers = driverMapper.selectList(
                new LambdaQueryWrapper<Driver>()
                        .eq(Driver::getStatus, "空闲")
        );
        return R.ok(drivers);
    }

    @GetMapping("/drivers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Driver> getDriver(@PathVariable Long id) {
        Driver driver = driverMapper.selectById(id);
        if (driver == null) {
            return R.notFound("司机不存在");
        }
        return R.ok(driver);
    }

    @PostMapping("/drivers")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Driver> createDriver(@Valid @RequestBody Driver driver) {
        driver.setStatus(driver.getStatus() == null ? "空闲" : driver.getStatus());
        driverMapper.insert(driver);
        return R.ok("司机信息添加成功", driver);
    }

    @PutMapping("/drivers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Driver> updateDriver(@PathVariable Long id, @Valid @RequestBody Driver driver) {
        Driver existing = driverMapper.selectById(id);
        if (existing == null) {
            return R.notFound("司机不存在");
        }
        driver.setId(id);
        driverMapper.updateById(driver);
        return R.ok("司机信息更新成功", driver);
    }

    @DeleteMapping("/drivers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<String> deleteDriver(@PathVariable Long id) {
        driverMapper.deleteById(id);
        return R.ok("司机删除成功", null);
    }
}
