# SOA University – مشروع جاهز مع Web UI

هذا مشروع Microservices بسيط (Student / Grade / Course / Billing / Auth) مع API Gateway وواجهة Web لتجربة الـ APIs.

## منافذ الخدمات

- Web UI: http://localhost:3000
- API Gateway: http://localhost:9090
- Student Service (مباشرة): http://localhost:3001
- Grade Service (مباشرة): http://localhost:8001
- Course Service (مباشرة): http://localhost:8082
- Auth Service (مباشرة): http://localhost:8081
- Billing Service (مباشرة): http://localhost:8083
- PgAdmin: http://localhost:5050

> ملاحظة: المشروع لا يحجز port 8080 على جهازك. الـ billing-service يستعمل 8080 داخل الكونتينر فقط.

## تشغيل المشروع (Docker)

من داخل مجلد المشروع:

```cmd
cd C:\Users\medrh\Videos\DOSSER-FINAL\projet-soa-universite-final
docker compose down --volumes --remove-orphans
docker compose up --build
```

ثم افتح:
- Web UI: http://localhost:3000

## اختبار سريع بالـ curl

إنشاء طالب:

```cmd
curl -X POST http://localhost:9090/students -H "Content-Type: application/json" -d "{\"first_name\":\"Ahmed\",\"last_name\":\"Ali\",\"email\":\"ahmed@test.com\"}"
```

فاتورة طالب (مثال id=1):

```cmd
curl http://localhost:9090/billing/invoice/1
```

## GitHub

- GitHub Pages يشغل فقط صفحات static (الويب). الخدمات الخلفية لن تعمل على GitHub Pages وحده.
- إذا تحب تشغل كل المشروع من GitHub:
  - استعمل GitHub Codespaces (يشغل Docker Compose داخل بيئة سحابية)
  - أو انشر الخدمات على منصة Hosting (Render/Fly.io/Railway) ثم خلي الواجهة تتصل بها.
