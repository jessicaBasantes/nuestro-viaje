import uuid
from io import BytesIO

from django.contrib.auth import get_user_model
from django.core.files.uploadedfile import SimpleUploadedFile
from django.core.cache import cache
from django.test import TestCase
from PIL import Image
from rest_framework.test import APIClient

from .models import Memory


def make_image(size=(3000, 2000), fmt="PNG", mode="RGBA"):
    buf = BytesIO()
    Image.new(mode, size, (200, 120, 180, 128) if mode == "RGBA" else (200, 120, 180)).save(buf, format=fmt)
    return SimpleUploadedFile(f"photo.{fmt.lower()}", buf.getvalue(), content_type=f"image/{fmt.lower()}")


class MemoryApiTests(TestCase):
    def setUp(self):
        cache.clear()
        User = get_user_model()
        self.jay = User.objects.create_user("jay", password="tren-de-amistad-2026")
        self.friend = User.objects.create_user("amiga", password="conejitos-2026!")
        self.client = APIClient()

    def login(self, username, password):
        res = self.client.post("/api/auth/login/", {"username": username, "password": password}, format="json")
        self.assertEqual(res.status_code, 200, res.content)
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {res.data['access']}")

    def test_everything_requires_login(self):
        self.assertEqual(self.client.get("/api/memories/").status_code, 401)
        self.assertEqual(self.client.get("/api/health/").status_code, 200)

    def test_wrong_password_is_rejected(self):
        res = self.client.post("/api/auth/login/", {"username": "jay", "password": "nope"}, format="json")
        self.assertEqual(res.status_code, 401)

    def test_create_compresses_photo_and_list_omits_bytes(self):
        self.login("jay", "tren-de-amistad-2026")
        res = self.client.post(
            "/api/memories/",
            {"title": "El primer viaje", "quote": "Todo empezó aquí", "theme": "sunset",
             "memory_date": "2024-03-15", "photo": make_image()},
            format="multipart",
        )
        self.assertEqual(res.status_code, 201, res.content)
        self.assertEqual(max(res.data["photo_width"], res.data["photo_height"]), 1600)
        self.assertLess(res.data["photo_bytes"], 500 * 1024)
        self.assertEqual(res.data["created_by"], "jay")

        listing = self.client.get("/api/memories/")
        self.assertEqual(listing.status_code, 200)
        self.assertEqual(len(listing.data), 1)
        self.assertNotIn("photo", listing.data[0])

        photo = self.client.get(listing.data[0]["photo_url"])
        self.assertEqual(photo.status_code, 200)
        self.assertEqual(photo["Content-Type"], "image/jpeg")
        self.assertEqual(Image.open(BytesIO(photo.content)).format, "JPEG")

        cached = self.client.get(listing.data[0]["photo_url"], HTTP_IF_NONE_MATCH=photo["ETag"])
        self.assertEqual(cached.status_code, 304)

    def test_retried_upload_does_not_duplicate(self):
        self.login("jay", "tren-de-amistad-2026")
        cid = str(uuid.uuid4())
        first = self.client.post("/api/memories/", {"title": "A", "client_id": cid}, format="json")
        again = self.client.post("/api/memories/", {"title": "A", "client_id": cid}, format="json")
        self.assertEqual(first.status_code, 201)
        self.assertEqual(again.status_code, 200)
        self.assertEqual(first.data["id"], again.data["id"])
        self.assertEqual(Memory.objects.count(), 1)

    def test_only_creator_can_edit_or_delete(self):
        self.login("jay", "tren-de-amistad-2026")
        mem_id = self.client.post("/api/memories/", {"title": "Mío"}, format="json").data["id"]
        self.login("amiga", "conejitos-2026!")
        self.assertEqual(self.client.get(f"/api/memories/{mem_id}/").status_code, 200)
        self.assertEqual(self.client.patch(f"/api/memories/{mem_id}/", {"title": "x"}, format="json").status_code, 403)
        self.assertEqual(self.client.delete(f"/api/memories/{mem_id}/").status_code, 403)
        self.login("jay", "tren-de-amistad-2026")
        self.assertEqual(self.client.patch(f"/api/memories/{mem_id}/", {"title": "Nuevo"}, format="json").data["title"], "Nuevo")
        self.assertEqual(self.client.delete(f"/api/memories/{mem_id}/").status_code, 204)

    def test_invalid_photo_rejected(self):
        self.login("jay", "tren-de-amistad-2026")
        bad = SimpleUploadedFile("x.jpg", b"not an image", content_type="image/jpeg")
        res = self.client.post("/api/memories/", {"title": "Bad", "photo": bad}, format="multipart")
        self.assertEqual(res.status_code, 400)

    def test_bad_theme_rejected(self):
        self.login("jay", "tren-de-amistad-2026")
        res = self.client.post("/api/memories/", {"title": "T", "theme": "neon"}, format="json")
        self.assertEqual(res.status_code, 400)

    def test_me(self):
        self.login("amiga", "conejitos-2026!")
        self.assertEqual(self.client.get("/api/me/").data["username"], "amiga")
