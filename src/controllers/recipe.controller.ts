import { Request, Response } from "express";
import {
  loadRecipes,
  getUniqueRecipeCount,
  getCountPerRecipe,
  getBusiestPostcode,
  getMatchByName,
} from "../services/recipe.service";

function getFileParam(req: Request): string | undefined {
  const file = req.query.file;
  return typeof file === "string" ? file : undefined;
}

export async function uniqueRecipeCount(req: Request, res: Response) {
  const recipes = await loadRecipes(getFileParam(req));
  res.json({ unique_recipe_count: getUniqueRecipeCount(recipes) });
}

export async function countPerRecipe(req: Request, res: Response) {
  const recipes = await loadRecipes(getFileParam(req));
  res.json({ count_per_recipe: getCountPerRecipe(recipes) });
}

export async function busiestPostcode(req: Request, res: Response) {
  const recipes = await loadRecipes(getFileParam(req));
  res.json({ busiest_postcode: getBusiestPostcode(recipes) });
}

export async function matchByName(req: Request, res: Response) {
  const recipes = await loadRecipes(getFileParam(req));
  const wordsParam = req.query.words;
  const words =
    typeof wordsParam === "string"
      ? wordsParam.split(",").map((w) => w.trim())
      : undefined;
  res.json({ match_by_name: getMatchByName(recipes, words) });
}
