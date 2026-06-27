package com.example.demo.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class StressTestService {

    // دالة قبل التحسين: تسبب انهيار الذاكرة والسيرفر عند طلبها 100 مرة متزامنة
    public String beforeStress() throws Exception {
        // سيناريو الانهيار: كل مستخدم يطلب مصفوفة ضخمة جداً في الذاكرة لتوليد أرقام
        // عشوائية
        // مع تجميد الخيط لمدة 5 ثوانٍ لحجز الذاكرة ومنع تنظيفها (Garbage Collection)
        List<byte[]> memoryHog = new ArrayList<>();

        // حجز حوالي 50 ميغابايت رام لكل طلب
        for (int i = 0; i < 50; i++) {
            memoryHog.add(new byte[1024 * 1024]);
        }

        Thread.sleep(5000); // تجميد الخيط لضمان تراكم الطلبات الـ 100 معاً
        return "Process Done (If you see this, server survived)";
    }

    // دالة بعد التحسين: تستخدم التفرعية وحوض الخيوط المحدود لحماية السيرفر من
    // الانهيار
    @Async("serverPoolExecutor") // سنربطها بحوض الخيوط المكتوب في ServerPoolConfig لديك
    public void afterStress() throws Exception {
        // نفس العملية الثقيلة
        List<byte[]> memoryHog = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            memoryHog.add(new byte[1024 * 1024]);
        }
        Thread.sleep(5000);
        System.out.println("Thread safely processed under capacity control.");
    }
}
