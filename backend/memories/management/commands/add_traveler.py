import getpass

from django.contrib.auth import get_user_model
from django.contrib.auth.password_validation import validate_password
from django.core.exceptions import ValidationError
from django.core.management.base import BaseCommand, CommandError


class Command(BaseCommand):
    help = "Create (or reset the password of) one of the two travelers allowed into the app."

    def add_arguments(self, parser):
        parser.add_argument("username")
        parser.add_argument("--name", default="", help="Name shown in the app, e.g. 'Jay'.")

    def handle(self, username, name, **options):
        password = getpass.getpass(f"Password for {username}: ")
        if password != getpass.getpass("Repeat it: "):
            raise CommandError("Passwords don't match.")
        User = get_user_model()
        user = User.objects.filter(username=username).first() or User(username=username)
        try:
            validate_password(password, user)
        except ValidationError as exc:
            raise CommandError(" ".join(exc.messages)) from exc
        if name:
            user.first_name = name
        user.set_password(password)
        user.save()
        self.stdout.write(self.style.SUCCESS(f"Traveler '{username}' is ready to board."))
