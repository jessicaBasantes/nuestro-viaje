from django.urls import reverse
from rest_framework import serializers

from .imaging import InvalidPhoto, compress_photo
from .models import Memory


class MemorySerializer(serializers.ModelSerializer):
    id = serializers.CharField(read_only=True)
    client_id = serializers.UUIDField(required=False)
    photo = serializers.ImageField(write_only=True, required=False, allow_null=True)
    photo_url = serializers.SerializerMethodField()
    created_by = serializers.CharField(source="created_by.username", read_only=True)

    class Meta:
        model = Memory
        fields = [
            "id",
            "client_id",
            "title",
            "quote",
            "memory_date",
            "theme",
            "photo",
            "photo_url",
            "photo_width",
            "photo_height",
            "photo_bytes",
            "created_by",
            "created_at",
            "updated_at",
        ]
        read_only_fields = ["photo_width", "photo_height", "photo_bytes", "created_at", "updated_at"]

    def get_photo_url(self, memory):
        if not memory.has_photo:
            return None
        # The version parameter changes when the photo changes, so the app's
        # image cache knows when to fetch it again.
        path = reverse("memory-photo", kwargs={"pk": str(memory.pk)})
        url = f"{path}?v={int(memory.updated_at.timestamp())}"
        request = self.context.get("request")
        return request.build_absolute_uri(url) if request else url

    def validate_client_id(self, value):
        if self.instance is not None and value != self.instance.client_id:
            raise serializers.ValidationError("client_id cannot be changed.")
        return value

    def _apply_photo(self, validated_data):
        if "photo" not in validated_data:
            return
        upload = validated_data.pop("photo")
        if upload is None:
            validated_data.update(photo=None, photo_width=None, photo_height=None, photo_bytes=None)
            return
        try:
            compressed = compress_photo(upload)
        except InvalidPhoto as exc:
            raise serializers.ValidationError({"photo": str(exc)}) from exc
        validated_data.update(
            photo=compressed.data,
            photo_width=compressed.width,
            photo_height=compressed.height,
            photo_bytes=len(compressed.data),
        )

    def create(self, validated_data):
        self._apply_photo(validated_data)
        return super().create(validated_data)

    def update(self, instance, validated_data):
        validated_data.pop("client_id", None)
        self._apply_photo(validated_data)
        return super().update(instance, validated_data)


class TravelerSerializer(serializers.Serializer):
    id = serializers.CharField()
    username = serializers.CharField()
    first_name = serializers.CharField()
