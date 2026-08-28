from uuid import UUID

from django.db.models import Count
from rest_framework.response import Response
from rest_framework.views import APIView

from .models import RecipeDelivery


def get_dataset_filter(request):
    dataset_id = request.query_params.get("dataset")

    if not dataset_id:
        return {}

    try:
        UUID(dataset_id)
    except ValueError:
        return None

    return {"dataset_id": dataset_id}


class RecipeCountView(APIView):
    def get(self, request):
        dataset_filter = get_dataset_filter(request)

        if dataset_filter is None:
            return Response(
                {"detail": "Invalid dataset UUID."},
                status=400,
            )

        queryset = RecipeDelivery.objects.filter(**dataset_filter)

        unique_recipe_count = queryset.values("recipe").distinct().count()

        return Response({
            "unique_recipe_count": unique_recipe_count,
        })


class RecipeCountPerRecipeView(APIView):
    def get(self, request):
        dataset_filter = get_dataset_filter(request)

        if dataset_filter is None:
            return Response(
                {"detail": "Invalid dataset UUID."},
                status=400,
            )

        queryset = (
            RecipeDelivery.objects
            .filter(**dataset_filter)
            .values("recipe")
            .annotate(count=Count("id"))
            .order_by("recipe")
        )

        return Response({
            "count_per_recipe": [
                {
                    "recipe": item["recipe"],
                    "count": item["count"],
                }
                for item in queryset
            ],
        })


class BusiestPostcodeView(APIView):
    def get(self, request):
        dataset_filter = get_dataset_filter(request)

        if dataset_filter is None:
            return Response(
                {"detail": "Invalid dataset UUID."},
                status=400,
            )

        busiest = (
            RecipeDelivery.objects
            .filter(**dataset_filter)
            .values("postcode")
            .annotate(delivery_count=Count("id"))
            .order_by("-delivery_count", "postcode")
            .first()
        )

        if busiest is None:
            return Response({
                "busiest_postcode": None,
            })

        return Response({
            "busiest_postcode": {
                "postcode": busiest["postcode"],
                "delivery_count": busiest["delivery_count"],
            },
        })


class RecipeSearchView(APIView):
    def get(self, request):
        dataset_filter = get_dataset_filter(request)

        if dataset_filter is None:
            return Response(
                {"detail": "Invalid dataset UUID."},
                status=400,
            )

        search_query = request.query_params.get("q", "").strip()

        if not search_query:
            return Response(
                {"detail": "Query parameter 'q' is required."},
                status=400,
            )

        search_terms = [
            term.strip()
            for term in search_query.split(",")
            if term.strip()
        ]

        if not search_terms:
            return Response(
                {"detail": "At least one search term is required."},
                status=400,
            )

        query = RecipeDelivery.objects.filter(**dataset_filter)

        from django.db.models import Q

        search_filter = Q()

        for term in search_terms:
            search_filter |= Q(recipe__icontains=term)

        recipes = (
            query
            .filter(search_filter)
            .values_list("recipe", flat=True)
            .distinct()
            .order_by("recipe")
        )

        return Response({
            "match_by_name": list(recipes),
        })