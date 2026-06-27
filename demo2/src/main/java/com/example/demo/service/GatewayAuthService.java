package com.example.demo.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GatewayAuthService {

    // ذاكرة كاش متزامنة آمنة للخيوط
    private final ConcurrentHashMap<String, String> tokenCache = new ConcurrentHashMap<>();

    // ❌ مسار قبل التحسين: يقع في فخ الـ Cache Stampede ويطحن الموارد
    public String beforeAuthGateway(String token) throws Exception {
        // محاكاة تأخير قاعدة البيانات / الشبكة
        Thread.sleep(80);

        // محاكاة استهلاك ثقيل للمعالج CPU (حساب تشفير مثلاً)
        for (int i = 0; i < 50000; i++) {
            Math.random();
        }

        return "Phase: API Gateway -> Auth Service -> User DB -> Success! (No Cache)";
    }

    // ✔️ مسار بعد التحسين: حل ذري يضمن حماية النظام من التدافع المتزامن
    public String afterAuthGateway(String token) {
        // computeIfAbsent تضمن قفل المفتاح (Key-Level Locking) بشكل ذري مية بالمية
        return tokenCache.computeIfAbsent(token, k -> {
            try {
                // هذا البلوك المظلم لن يدخله إلا خيط واحد فقط أول مرة!
                Thread.sleep(80);
                for (int i = 0; i < 50000; i++) {
                    Math.random();
                }
                return "VALID_TOKEN_FROM_DATABASE";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "ERROR";
            }
        });
    }

    public void clearCache() {
        tokenCache.clear();
    }
}