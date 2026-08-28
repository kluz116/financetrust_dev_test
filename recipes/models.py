import uuid

from django.db import models


class Dataset(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    filename = models.CharField(max_length=255)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return self.filename


class RecipeDelivery(models.Model):
    dataset = models.ForeignKey(
        Dataset,
        on_delete=models.CASCADE,
        related_name="deliveries",
    )
    postcode = models.CharField(max_length=20)
    recipe = models.CharField(max_length=255)
    delivery = models.CharField(max_length=255)

    def __str__(self):
        return f"{self.recipe} - {self.postcode}"