import json
from pathlib import Path

from django.core.management.base import BaseCommand, CommandError
from django.db import transaction

from recipes.models import Dataset, RecipeDelivery


class Command(BaseCommand):
    help = "Import recipe delivery data from a JSON file."

    def add_arguments(self, parser):
        parser.add_argument(
            "file",
            type=str,
            help="Path to the JSON fixture file.",
        )

    @transaction.atomic
    def handle(self, *args, **options):
        file_path = Path(options["file"])

        if not file_path.exists():
            raise CommandError(f"File not found: {file_path}")

        if not file_path.is_file():
            raise CommandError(f"Path is not a file: {file_path}")

        try:
            with file_path.open("r", encoding="utf-8") as file:
                data = json.load(file)
        except json.JSONDecodeError as exc:
            raise CommandError(f"Invalid JSON: {exc}") from exc

        if not isinstance(data, list):
            raise CommandError("JSON root must be an array of records.")

        dataset = Dataset.objects.create(
            filename=file_path.name,
        )

        deliveries = []

        for index, record in enumerate(data, start=1):
            if not isinstance(record, dict):
                raise CommandError(
                    f"Record {index} must be a JSON object."
                )

            required_fields = ("postcode", "recipe", "delivery")

            missing_fields = [
                field for field in required_fields
                if field not in record
            ]

            if missing_fields:
                raise CommandError(
                    f"Record {index} is missing: "
                    f"{', '.join(missing_fields)}"
                )

            deliveries.append(
                RecipeDelivery(
                    dataset=dataset,
                    postcode=str(record["postcode"]),
                    recipe=str(record["recipe"]),
                    delivery=str(record["delivery"]),
                )
            )

        RecipeDelivery.objects.bulk_create(deliveries)

        self.stdout.write(
            self.style.SUCCESS(
                f"Imported {len(deliveries)} records "
                f"from '{file_path.name}'."
            )
        )

        self.stdout.write(
            f"Dataset ID: {dataset.id}"
        )