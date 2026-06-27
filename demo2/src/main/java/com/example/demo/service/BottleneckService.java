package com.example.demo.service;

import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class BottleneckService {

    // مسار قبل التحسين: يسبب اختناق حاد للمعالج (CPU Bottleneck) لأنه يكرر عملية
    // توليد النصوص بشكل متسلسل ومفرط
    public String beforeBottleneck() {
        String result = "";
        // محاكاة عملية معالجة نصوص ثقيلة تستهلك الـ CPU وتأخذ وقتاً
        for (int i = 0; i < 20000; i++) {
            result += UUID.randomUUID().toString().substring(0, 5);
        }
        return "Text Processed (Length: " + result.length() + ")";
    }

    // مسار بعد التحسين: يكسر الاختناق تماماً باستخدام StringBuilder (تحسين إدارة
    // الذاكرة والمعالج)
    public String afterBottleneck() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20000; i++) {
            sb.append(UUID.randomUUID().toString().substring(0, 5));
        }
        return "Text Processed (Length: " + sb.length() + ")";
    }
}
