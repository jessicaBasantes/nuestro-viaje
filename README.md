# 🚂 Nuestro Viaje

*The story of a friendship, told as a train.* Every memory is a wagon with its own colors, a photo and a quote. Swipe (or tap **Siguiente vagón**) to ride through the journey, and add new wagons from the phone with the **Memory Maker**.

Made as a Christmas gift. 🎁

## How it fits together

```
 Android app (Kotlin + Jetpack Compose)
      │  HTTPS + JWT login
      ▼
 Django REST API ── compresses photos (≤1600 px, JPEG 70%)
      │
      ▼
 MongoDB Atlas (free tier, 512 MB) via the official Django MongoDB Backend
```

| Part | Stack |
|---|---|
| `android/` | Kotlin, Jetpack Compose (`HorizontalPager` train), Retrofit, kotlinx.serialization, Coil |
| `backend/` | Django 6.1, Django REST Framework, Simple JWT, Pillow, `django-mongodb-backend` |
| Database | MongoDB Atlas. Photos live inside each memory document, already compressed |

## API

All endpoints except `health/` and `auth/login/` need `Authorization: Bearer <access token>`.

| Method | Path | What it does |
|---|---|---|
| `POST` | `/api/auth/login/` | Username + password → access and refresh tokens (rate limited) |
| `POST` | `/api/auth/refresh/` | New access token |
| `GET` | `/api/me/` | Who is logged in |
| `GET` | `/api/memories/` | Every wagon, oldest first (no photo bytes, just `photo_url`) |
| `POST` | `/api/memories/` | Add a wagon (multipart: `title`, `quote`, `theme`, `memory_date`, `photo`, `client_id`). Retrying with the same `client_id` never duplicates it |
| `PATCH`/`DELETE` | `/api/memories/{id}/` | Edit or remove a wagon (only whoever created it) |
| `GET` | `/api/memories/{id}/photo/` | The compressed JPEG (cacheable, ETag) |

Themes: `pastel`, `night_sky`, `autumn`, `ocean`, `forest`, `sunset`, `bunny`.

## Run the backend locally

```bash
cd backend
python -m venv .venv
.venv\Scripts\activate          # Windows (macOS/Linux: source .venv/bin/activate)
pip install -r requirements.txt
copy .env.example .env          # then put your Atlas connection string in it
python manage.py migrate
python manage.py add_traveler jay --name Jay
python manage.py runserver 0.0.0.0:8000
python manage.py test memories  # 8 tests
```

In Atlas, allow your IP under **Network Access**.

## Run the app

Open `android/` in Android Studio and run it. Both debug and release builds use the hosted API at `https://nuestro-viaje-api.onrender.com/api/`; to test against Django on your laptop from the emulator, add `api.debugUrl=http://10.0.2.2:8000/api/` to `android/local.properties`. Log in with a traveler created by `add_traveler`.

The app keeps the last wagons it downloaded in a local file and caches photos, so the train still rides without internet. Expired logins renew themselves with the refresh token.

## Deploy the API (free, on Render)

1. In Atlas **Network Access**, allow `0.0.0.0/0` (Render's IP changes).
2. On [Render](https://render.com): **New > Blueprint**, pick this repo. `render.yaml` sets everything up; paste your Atlas connection string when it asks for `MONGODB_URI`.
3. Create the logins from the service's **Shell**, or locally with the same `MONGODB_URI`: `python manage.py add_traveler <name>`.
4. Put the URL in `android/local.properties`: `api.releaseUrl=https://<your-service>.onrender.com/api/`, then build a signed release APK.

The free plan sleeps after 15 idle minutes, so the first request of the day takes about a minute. The app waits for it.

## Make it yours

Personal touches (song link, surprise messages, the bunny message) live in `android/app/src/main/java/com/nuestroviaje/app/Config.kt`.
Songs for the in-app shuffled playlist go in `android/app/src/main/assets/music/` (mp3, m4a, ogg); use only music you have the right to use.

## Roadmap

- [x] **1. Foundations:** Django API on MongoDB, login, photo compression, Android skeleton with the snapping train
- [x] **2. The train:** login screen, intro train animation, live wagons from the API, detail view, offline cache
- [x] **3. Memory Maker and fun:** add-memory form (photo, quote, date, theme), music (in-app shuffled playlist or open in Brave, no ads), edit wagons, ✨ Surprise button, hidden 🐰 easter egg
- [x] **4. Ship it:** API hosted on Render, signed APK, GitHub release
