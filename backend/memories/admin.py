from django.contrib import admin
from django.utils.html import format_html

from .models import Memory


@admin.register(Memory)
class MemoryAdmin(admin.ModelAdmin):
    list_display = ["title", "memory_date", "theme", "created_by", "photo_size"]
    list_filter = ["theme", "created_by"]
    search_fields = ["title", "quote"]
    readonly_fields = ["client_id", "photo_width", "photo_height", "photo_bytes", "created_at", "updated_at"]

    @admin.display(description="photo")
    def photo_size(self, obj):
        if not obj.photo_bytes:
            return "—"
        return format_html("{} KB", round(obj.photo_bytes / 1024))
