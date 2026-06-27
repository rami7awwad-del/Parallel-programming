package com.example.demo.service;

import com.example.demo.entity.AppOrder;
import com.example.demo.repository.AppOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AppOrderService {

    private final AppOrderRepository orderRepository;

    public AppOrderService(AppOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // السيناريو المصاب بالاختناق (N+1 Query)
    @Transactional(readOnly = true)
    public int getOrdersWithNPlusOne() {
        // الاستعلام الـ 1 الرئيسي لجلب الـ 30 طلب
        List<AppOrder> orders = orderRepository.findAll();

        int dummyCounter = 0;
        for (AppOrder order : orders) {
            // هنا تحدث الكارثة: في كل لفة، الـ Hibernate يضطر لعمل استعلام منفصل لجلب اسم
            // المستخدم!
            if (order.getUser() != null) {
                dummyCounter += order.getUser().getUsername().length();
            }
            // محاكاة زمن انتقال الشبكة (Network Round-Trip) لكل استعلام فرعي
            try {
                Thread.sleep(30);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return orders.size();
    }

    // السيناريو المحسّن والمحمي (Optimized with JOIN FETCH)
    @Transactional(readOnly = true)
    public int getOrdersOptimized() {
        // استعلام واحد ذكي وموحد يجلب الطلبات وأصحابها معاً بضربة واحدة!
        List<AppOrder> orders = orderRepository.findAllWithUserFetch();

        int dummyCounter = 0;
        for (AppOrder order : orders) {
            if (order.getUser() != null) {
                dummyCounter += order.getUser().getUsername().length();
            }
        }
        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return orders.size();
    }
}