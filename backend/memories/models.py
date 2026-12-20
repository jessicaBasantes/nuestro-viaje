import uuid

from django.conf import settings
from django.db import models


class Theme(models.TextChoices):
    """Color palettes a wagon can wear. The Android app owns the actual colors."""

    PASTEL = "pastel", "Pastel suave"
    NIGHT_SKY = "night_sky", "Cielo nocturno"
    AUTUMN = "autumn", "Otoño"
    OCEAN = "ocean", "Océano"
    FOREST = "forest", "Bosque"
    SUNSET = "sunset", "Atardecer"
    BUNNY = "bunny", "Conejito"


class Memory(models.Model):
    """One wagon of the train: a photo, a quote and a color theme."""

    # Sent by the app with every new memory so a retried upload never creates
    # a duplicate wagon (the same client_id returns the memory already saved).
    client_id = models.UUIDField(default=uuid.uuid4, unique=True, editable=False)

    title = models.CharField(max_length=80)
    quote = models.TextField(max_length=500, blank=True)
    memory_date = models.DateField(null=True, blank=True)
    theme = models.CharField(max_length=20, choices=Theme.choices, default=Theme.PASTEL)

    # Compressed JPEG bytes, stored in the same MongoDB document.
    photo = models.BinaryField(null=True, blank=True, editable=False)
    photo_width = models.PositiveIntegerField(null=True, blank=True, editable=False)
    photo_height = models.PositiveIntegerField(null=True, blank=True, editable=False)
    photo_bytes = models.PositiveIntegerField(null=True, blank=True, editable=False)

    created_by = models.ForeignKey(
        settings.AUTH_USER_MODEL, on_delete=models.PROTECT, related_name="memories"
    )
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "memories"
        ordering = ["memory_date", "created_at"]
        verbose_name = "memory"
        verbose_name_plural = "memories"

    def __str__(self):
        return self.title

    @property
    def has_photo(self):
        return bool(self.photo)
