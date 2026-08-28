from django.urls import path

from .views import (
    BusiestPostcodeView,
    RecipeCountPerRecipeView,
    RecipeCountView,
    RecipeSearchView,
)


urlpatterns = [
    path(
        "recipes/count/",
        RecipeCountView.as_view(),
        name="recipe-count",
    ),
    path(
        "recipes/count-per-recipe/",
        RecipeCountPerRecipeView.as_view(),
        name="recipe-count-per-recipe",
    ),
    path(
        "postcodes/busiest/",
        BusiestPostcodeView.as_view(),
        name="busiest-postcode",
    ),
    path(
        "recipes/search/",
        RecipeSearchView.as_view(),
        name="recipe-search",
    ),
]