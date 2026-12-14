# MovieLens Item-to-Item Recommender

[العربية](#العربية) · [English](#english)

## العربية

تطبيق توصية أفلام يستخدم بيانات MovieLens 1M. يتيح اختيار مستخدم، عرض توصياته، وفتح قائمة الأفلام المشابهة. الواجهة تدعم العربية والإنجليزية، وواجهة برمجة التطبيقات والواجهة الأمامية تعملان معًا من تطبيق واحد.

### التقنيات

- الواجهة: React 18 وTypeScript وVite.
- الخادم: Java 17 وSpring Boot 3.3 وMaven.
- البيانات: ملفات JSON محلية لقوائم تقييمات المستخدمين وجيران الأفلام، مع فهرس عناوين الأفلام داخل التطبيق.

### البناء والتشغيل

المتطلبات: Node.js وnpm، وJDK 17، وMaven.

**Windows:** افتح موجه الأوامر في مجلد المشروع ثم نفّذ `BUILD_WEB.bat` للبناء. بعد ذلك شغّل `RUN_WEB.bat` وافتح <http://localhost:8080>.

**Linux أو macOS:**

```bash
cd web
npm ci
npm run build
cd ../api
mvn package
cd ..
java -jar api/target/movie-mining-api.jar
```

افتح <http://localhost:8080>. وللتطوير بواجهة Vite وخادم Spring Boot منفصلين، شغّل `mvn spring-boot:run` من `api/`، ثم `npm run dev` من `web/`. واجهة التطوير تعمل على <http://localhost:5173> وتحوّل طلبات `/api` إلى الخادم على المنفذ 8080.

### واجهات API

- `GET /api/health` — حالة الخادم وعدد المستخدمين والأفلام والتقييمات.
- `GET /api/users?limit=20` — عينة من المستخدمين وعدد تقييمات كل واحد.
- `GET /api/users/{userId}/recommendations?limit=12` — توصيات لمستخدم محدد.
- `GET /api/movies/{movieId}/similar?limit=12` — أفلام مشابهة لفيلم محدد.

### طريقة التوصية

لكل فيلم، تتضمن البيانات قائمة مرتبة بأقرب 50 فيلمًا وفق أنماط التقييم. عند طلب توصيات مستخدم، يجمع الخادم درجات التشابه للأفلام المجاورة للأفلام التي قيّمها المستخدم بأربع أو خمس نجوم. وزن تقييم الخمس نجوم ضعف وزن الأربع نجوم. تُستبعد الأفلام التي قيّمها المستخدم بالفعل، ثم تُرتب النتائج بحسب مجموع الدرجات. تعرض كل نتيجة الفيلم الذي ساهم بأكبر قدر في درجتها لتوضيح سبب التوصية. قائمة الأفلام المشابهة تستخدم ترتيب الجيران المحفوظ للفيلم مباشرة.

## English

A MovieLens 1M movie recommendation app. Choose a user to see personalized recommendations, or open a movie's list of similar titles. The interface supports Arabic and English, and the front end and API run together as one application.

### Stack

- Front end: React 18, TypeScript, and Vite.
- Server: Java 17, Spring Boot 3.3, and Maven.
- Data: local JSON files for user ratings and item neighbours, plus a bundled movie-title catalogue.

### Build and run

Requirements: Node.js and npm, JDK 17, and Maven.

**Windows:** Open Command Prompt in the project directory and run `BUILD_WEB.bat`. Then run `RUN_WEB.bat` and open <http://localhost:8080>.

**Linux or macOS:**

```bash
cd web
npm ci
npm run build
cd ../api
mvn package
cd ..
java -jar api/target/movie-mining-api.jar
```

Open <http://localhost:8080>. For development with Vite and Spring Boot separately, run `mvn spring-boot:run` from `api/`, then `npm run dev` from `web/`. The development UI is at <http://localhost:5173> and proxies `/api` requests to port 8080.

### API endpoints

- `GET /api/health` — server status and user, movie, and rating counts.
- `GET /api/users?limit=20` — a sample of users and each user's rating count.
- `GET /api/users/{userId}/recommendations?limit=12` — recommendations for one user.
- `GET /api/movies/{movieId}/similar?limit=12` — movies similar to one title.

### How recommendations work

The data stores the 50 nearest neighbours for each movie, ranked by rating-pattern similarity. For a user's recommendations, the server adds similarity scores for neighbours of movies the user rated four or five stars. A five-star rating has twice the weight of a four-star rating. Movies the user already rated are excluded, and the remaining movies are sorted by their total scores. Each result names the movie that contributed most to its score as the reason for the recommendation. Similar movies use the saved neighbour ranking directly.
