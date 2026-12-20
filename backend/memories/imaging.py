"""Shrinks uploaded photos so they fit comfortably in MongoDB Atlas' free tier."""

from dataclasses import dataclass
from io import BytesIO

from django.conf import settings
from PIL import Image, ImageOps, UnidentifiedImageError


class InvalidPhoto(ValueError):
    pass


@dataclass(frozen=True)
class CompressedPhoto:
    data: bytes
    width: int
    height: int


def compress_photo(uploaded_file) -> CompressedPhoto:
    """Return the photo as an upright, resized, ~70% quality JPEG.

    Accepts anything Pillow can read (JPEG, PNG, WebP, ...). Transparent areas
    become white, the EXIF orientation is applied, and the metadata (including
    GPS location) is dropped.
    """
    if uploaded_file.size > settings.PHOTO_MAX_UPLOAD_BYTES:
        raise InvalidPhoto("La foto es demasiado grande (máximo 15 MB).")

    try:
        image = Image.open(uploaded_file)
        image.load()
    except (UnidentifiedImageError, OSError, Image.DecompressionBombError) as exc:
        raise InvalidPhoto("El archivo no es una imagen válida.") from exc

    image = ImageOps.exif_transpose(image)

    if image.mode in ("RGBA", "LA") or (image.mode == "P" and "transparency" in image.info):
        rgba = image.convert("RGBA")
        background = Image.new("RGB", rgba.size, (255, 255, 255))
        background.paste(rgba, mask=rgba.getchannel("A"))
        image = background
    elif image.mode != "RGB":
        image = image.convert("RGB")

    max_side = settings.PHOTO_MAX_SIDE_PX
    image.thumbnail((max_side, max_side), Image.Resampling.LANCZOS)

    out = BytesIO()
    image.save(
        out,
        format="JPEG",
        quality=settings.PHOTO_JPEG_QUALITY,
        optimize=True,
        progressive=True,
    )
    return CompressedPhoto(data=out.getvalue(), width=image.width, height=image.height)
