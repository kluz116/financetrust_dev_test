import fs from "fs/promises";
import path from "path";
import { Recipe, CountPerRecipe, BusiestPostcode } from "../types/recipe";

const DEFAULT_MATCH_WORDS = ["Potato", "Veggie", "Mushroom"];

export async function loadRecipes(filePath?: string): Promise<Recipe[]> {
  const targetPath = filePath
    ? path.resolve(filePath)
    : path.resolve(process.env.DATA_FILE || "./data.json");

  const raw = await fs.readFile(targetPath, "utf-8");
  return JSON.parse(raw) as Recipe[];
}

export function getUniqueRecipeCount(recipes: Recipe[]): number {
  return new Set(recipes.map((r) => r.recipe)).size;
}

export function getCountPerRecipe(recipes: Recipe[]): CountPerRecipe[] {
  const counts = new Map<string, number>();
  for (const r of recipes) {
    counts.set(r.recipe, (counts.get(r.recipe) || 0) + 1);
  }
  return Array.from(counts.entries())
    .map(([recipe, count]) => ({ recipe, count }))
    .sort((a, b) => a.recipe.localeCompare(b.recipe));
}

export function getBusiestPostcode(recipes: Recipe[]): BusiestPostcode {
  const counts = new Map<string, number>();
  for (const r of recipes) {
    counts.set(r.postcode, (counts.get(r.postcode) || 0) + 1);
  }
  let busiest: BusiestPostcode = { postcode: "", delivery_count: 0 };
  for (const [postcode, delivery_count] of counts.entries()) {
    if (delivery_count > busiest.delivery_count) {
      busiest = { postcode, delivery_count };
    }
  }
  return busiest;
}

export function getMatchByName(
  recipes: Recipe[],
  words: string[] = DEFAULT_MATCH_WORDS,
): string[] {
  const uniqueRecipes = Array.from(new Set(recipes.map((r) => r.recipe)));
  const lowerWords = words.map((w) => w.toLowerCase());

  return uniqueRecipes
    .filter((name) =>
      lowerWords.some((word) => name.toLowerCase().includes(word)),
    )
    .sort((a, b) => a.localeCompare(b));
}
