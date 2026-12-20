from django.http import HttpResponse
from django.utils.http import quote_etag
from rest_framework import status, viewsets
from rest_framework.decorators import action, api_view, permission_classes
from rest_framework.parsers import FormParser, JSONParser, MultiPartParser
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.response import Response
from rest_framework_simplejwt.views import TokenObtainPairView

from .models import Memory
from .permissions import IsCreatorOrReadOnly
from .serializers import MemorySerializer, TravelerSerializer


class LoginView(TokenObtainPairView):
    """POST username + password, get access and refresh tokens. Rate limited."""

    throttle_scope = "login"


@api_view(["GET"])
@permission_classes([AllowAny])
def health(request):
    return Response({"status": "ok"})


@api_view(["GET"])
@permission_classes([IsAuthenticated])
def me(request):
    user = request.user
    return Response(
        TravelerSerializer({"id": str(user.pk), "username": user.username, "first_name": user.first_name}).data
    )


class MemoryViewSet(viewsets.ModelViewSet):
    serializer_class = MemorySerializer
    permission_classes = [IsAuthenticated, IsCreatorOrReadOnly]
    parser_classes = [MultiPartParser, FormParser, JSONParser]

    def get_queryset(self):
        qs = Memory.objects.select_related("created_by")
        if self.action == "list":
            # The list never sends photo bytes; the app loads each photo by URL.
            qs = qs.defer("photo")
        return qs

    def create(self, request, *args, **kwargs):
        # Idempotent: retrying an upload with the same client_id returns the
        # wagon that was already saved instead of adding a second one.
        client_id = request.data.get("client_id")
        if client_id:
            existing = Memory.objects.filter(client_id=client_id).first()
            if existing is not None:
                if existing.created_by_id != request.user.pk:
                    return Response({"client_id": ["Already used."]}, status=status.HTTP_409_CONFLICT)
                serializer = self.get_serializer(existing)
                return Response(serializer.data, status=status.HTTP_200_OK)
        return super().create(request, *args, **kwargs)

    def perform_create(self, serializer):
        serializer.save(created_by=self.request.user)

    @action(detail=True, methods=["get"], url_path="photo", url_name="photo")
    def photo(self, request, pk=None):
        memory = self.get_object()
        if not memory.has_photo:
            return Response(status=status.HTTP_404_NOT_FOUND)
        etag = quote_etag(f"{memory.pk}-{int(memory.updated_at.timestamp())}")
        if request.headers.get("If-None-Match") == etag:
            return HttpResponse(status=status.HTTP_304_NOT_MODIFIED)
        response = HttpResponse(bytes(memory.photo), content_type="image/jpeg")
        response["ETag"] = etag
        response["Cache-Control"] = "private, max-age=31536000"
        return response
